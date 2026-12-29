package io.cyborgcode.roa.ui.playwright.authentication;

import com.microsoft.playwright.options.Cookie;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.playwright.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.authentication.LoginKey;
import io.cyborgcode.roa.ui.authentication.SessionInfo;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Uses a separate process because overlapping locks in one JVM fail instead of waiting. */
public class AuthenticationStateFilesConcurrencyIT {

   @Test
   void blockedNativeLookupDoesNotDelayAnotherIdentity(@TempDir Path root) throws Exception {
      Path blocked = Files.createDirectories(root.resolve("blocked"));
      Path independent = Files.createDirectories(root.resolve("independent"));
      LoginKey firstKey = new LookupClient().key("alice-" + UUID.randomUUID(), "password", "parallel");
      LoginKey secondKey = new LookupClient().key("bob-" + UUID.randomUUID(), "password", "parallel");
      AuthenticationStateFiles.write(independent, secondKey, new SessionInfo<>(List.of(), "{}",
            "{\"cookies\":[],\"origins\":[]}", "https://app.test/account"));
      String java = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
      String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
      Process owner = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", java).toString(),
            "-cp", classpath, getClass().getName(), blocked.toString()).redirectErrorStream(true).start();
      var workers = Executors.newFixedThreadPool(2);
      try {
         assertEquals("LOCKED", workers.submit(() -> owner.inputReader().readLine()).get(15, TimeUnit.SECONDS));
         AtomicReference<Thread> firstThread = new AtomicReference<>();
         CountDownLatch started = new CountDownLatch(1);
         var waiting = workers.submit(() -> lookup(blocked, firstKey, firstThread, started));
         assertTrue(started.await(5, TimeUnit.SECONDS));
         awaitOsLock(firstThread.get());
         var loaded = workers.submit(() -> lookup(independent, secondKey, new AtomicReference<>(), new CountDownLatch(1)))
               .get(5, TimeUnit.SECONDS);
         assertNotNull(loaded);
         assertEquals("https://app.test/account", loaded.getUrlAfterLogin());
         assertFalse(waiting.isDone());
         owner.getOutputStream().write(1);
         owner.getOutputStream().flush();
         assertTrue(owner.waitFor(5, TimeUnit.SECONDS));
         assertEquals(0, owner.exitValue());
         assertNull(waiting.get(5, TimeUnit.SECONDS));
      } finally {
         owner.destroyForcibly();
         workers.shutdownNow();
         assertTrue(workers.awaitTermination(10, TimeUnit.SECONDS));
      }
   }

   private static SessionInfo<List<Cookie>> lookup(Path directory, LoginKey key, AtomicReference<Thread> thread,
                                                  CountDownLatch started) {
      UiConfig config = mock(UiConfig.class);
      when(config.useStorageState()).thenReturn(true);
      when(config.authenticationStateDirectory()).thenReturn(directory.toString());
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         thread.set(Thread.currentThread());
         started.countDown();
         return new LookupClient().lookup(key);
      }
   }

   public static class LookupClient extends BaseLoginClient {
      @Override protected <T extends SuperUiServiceFluent<?>> void loginImpl(T service, String username, String password) { }
      @Override protected String successfulLoginSelector() { return "#logged-in"; }
   }

   @Test
   void lockedDirectoryDoesNotBlockOtherDirectoriesAndAliasesShareCoordination(@TempDir Path root) throws Exception {
      Path blocked = Files.createDirectories(root.resolve("blocked"));
      Path independent = root.resolve("independent");
      String java = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
      String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
      Process owner = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", java).toString(),
            "-cp", classpath, getClass().getName(), blocked.toString()).redirectErrorStream(true).start();
      var workers = Executors.newFixedThreadPool(3);
      try {
         assertEquals("LOCKED", workers.submit(() -> owner.inputReader().readLine()).get(15, TimeUnit.SECONDS));
         LoginKey key = new LoginKey("admin", "password", BaseLoginClient.class, "parallel");
         SessionInfo<List<Cookie>> session = new SessionInfo<>(List.of(), "{}", "{\"cookies\":[],\"origins\":[]}",
               "https://app.test/account");
         AtomicReference<Thread> writer = new AtomicReference<>();
         CountDownLatch started = new CountDownLatch(1);
         var pendingWrite = workers.submit(() -> {
            writer.set(Thread.currentThread());
            started.countDown();
            AuthenticationStateFiles.write(blocked, key, session);
         });
         assertTrue(started.await(5, TimeUnit.SECONDS));
         awaitOsLock(writer.get());

         // A path alias must wait for the same JVM lock rather than throw OverlappingFileLockException.
         var pendingRead = workers.submit(() -> AuthenticationStateFiles.read(blocked.resolve("..").resolve("blocked"), key));
         assertThrows(TimeoutException.class, () -> pendingRead.get(200, TimeUnit.MILLISECONDS));

         workers.submit(() -> {
            AuthenticationStateFiles.write(independent, key, session);
            assertNotNull(AuthenticationStateFiles.read(independent, key));
            AuthenticationStateFiles.delete(independent, key);
            assertNull(AuthenticationStateFiles.read(independent, key));
         }).get(5, TimeUnit.SECONDS);
         assertFalse(pendingWrite.isDone());

         owner.getOutputStream().write(1);
         owner.getOutputStream().flush();
         assertTrue(owner.waitFor(5, TimeUnit.SECONDS));
         assertEquals(0, owner.exitValue());
         pendingWrite.get(5, TimeUnit.SECONDS);
         assertNotNull(pendingRead.get(5, TimeUnit.SECONDS));
      } finally {
         owner.destroyForcibly();
         workers.shutdownNow();
         assertTrue(workers.awaitTermination(10, TimeUnit.SECONDS));
      }
   }

   private static void awaitOsLock(Thread writer) throws InterruptedException {
      long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
      while (System.nanoTime() < deadline) {
         if (Arrays.stream(writer.getStackTrace()).anyMatch(frame -> frame.getClassName().equals("sun.nio.ch.FileChannelImpl")
               && frame.getMethodName().equals("lock"))) {
            return;
         }
         Thread.sleep(10);
      }
      fail("The write did not reach the OS directory lock");
   }

   public static void main(String[] args) throws Exception {
      try (FileChannel channel = FileChannel.open(Path.of(args[0]).resolve(".roa-auth.lock"),
            StandardOpenOption.CREATE, StandardOpenOption.WRITE);
           FileLock lock = channel.lock()) {
         System.out.println("LOCKED");
         System.out.flush();
         System.in.read();
      }
   }
}
