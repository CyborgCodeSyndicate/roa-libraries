package io.cyborgcode.roa.ui.authentication;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.exceptions.AuthenticationUiException;
import io.cyborgcode.roa.ui.service.fluent.SuperUiServiceFluentCore;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluentCore;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class BaseLoginClientCoreTest {

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void parallelCacheRequestsPerformOneLoginAndRestoreIndependentRequests(boolean perIdentity) throws Exception {
      TestClient client = new TestClient() {
         @Override protected boolean usePerIdentityAuthenticationLock() { return perIdentity; }
      };
      String username = "parallel-user-" + UUID.randomUUID();
      var pool = Executors.newFixedThreadPool(4);
      try {
         List<Callable<Void>> requests = new ArrayList<>();
         for (int i = 0; i < 8; i++) {
            requests.add(() -> { client.login(null, username, "password", true); return null; });
         }
         for (var result : pool.invokeAll(requests)) result.get();
         assertEquals(1, client.events.stream().filter("login"::equals).count());
         assertEquals(7, client.events.stream().filter("restoreCookies"::equals).count());
         assertEquals(8, client.events.stream().filter("wait"::equals).count());
      } finally {
         pool.shutdownNow();
      }
   }

   @Test
   void blockedLoginDoesNotDelayAnotherIdentityWhenEnabled() throws Exception {
      String alice = "alice-" + UUID.randomUUID();
      String bob = "bob-" + UUID.randomUUID();
      CountDownLatch entered = new CountDownLatch(1);
      CountDownLatch release = new CountDownLatch(1);
      TestClient client = new TestClient() {
         @Override protected boolean usePerIdentityAuthenticationLock() { return true; }
         @Override protected <T extends UiServiceFluentCore<String, Object, BaseUiElement, ?>> void loginImpl(
               T service, String username, String password) {
            if (alice.equals(username)) {
               entered.countDown();
               try {
                  assertTrue(release.await(15, TimeUnit.SECONDS));
               } catch (InterruptedException e) {
                  Thread.currentThread().interrupt();
                  throw new AssertionError(e);
               }
            }
            super.loginImpl(service, username, password);
         }
      };
      var pool = Executors.newFixedThreadPool(2);
      try {
         var first = pool.submit(() -> client.login(null, alice, "password", true));
         assertTrue(entered.await(5, TimeUnit.SECONDS));
         pool.submit(() -> client.login(null, bob, "password", true)).get(5, TimeUnit.SECONDS);
         assertFalse(first.isDone());
         assertTrue(client.getAuthentication(new LoginKey(bob, "password", client.getClass())).isPresent());
         release.countDown();
         first.get(5, TimeUnit.SECONDS);
      } finally {
         release.countDown();
         pool.shutdownNow();
         assertTrue(pool.awaitTermination(5, TimeUnit.SECONDS));
      }
   }

   @Test
   void failedLoginReleasesIdentityForAnotherThreadToRetry() throws Exception {
      RuntimeException failure = new IllegalStateException("login failed");
      AtomicInteger attempts = new AtomicInteger();
      TestClient client = new TestClient() {
         @Override protected boolean usePerIdentityAuthenticationLock() { return true; }
         @Override protected <T extends UiServiceFluentCore<String, Object, BaseUiElement, ?>> void loginImpl(
               T service, String username, String password) {
            if (attempts.incrementAndGet() == 1) throw failure;
            super.loginImpl(service, username, password);
         }
      };
      String username = "retry-" + UUID.randomUUID();
      assertSame(failure, assertThrows(RuntimeException.class,
            () -> client.login(null, username, "password", true)));
      var pool = Executors.newSingleThreadExecutor(task -> {
         Thread worker = new Thread(task);
         worker.setDaemon(true);
         return worker;
      });
      try {
         pool.submit(() -> client.login(null, username, "password", true)).get(5, TimeUnit.SECONDS);
         assertEquals(2, attempts.get());
         assertTrue(client.getAuthentication(new LoginKey(username, "password", client.getClass())).isPresent());
      } finally {
         pool.shutdownNow();
      }
   }

   @Test
   void cachesAFirstLoginAndRestoresTheNextSession() {
      TestClient client = new TestClient();

      client.login(null, "cached-user", "password", true);
      assertEquals(List.of("login", "keep", "wait", "url", "cookies", "storage"), client.events);
      SessionInfo<String> cached = client.getAuthentication(new LoginKey("cached-user", "password",
            TestClient.class)).orElseThrow();
      assertEquals("cookie-data", cached.getCookies());
      assertEquals("local-data", cached.getLocalStorage());
      assertNull(cached.getStorageState());

      client.events.clear();
      client.login(null, "cached-user", "password", true);
      assertEquals(List.of("navigate", "clear", "restoreCookies", "restoreStorage", "navigate", "wait"),
            client.events);
   }

   @Test
   void performsFreshLoginWhenCachingIsDisabled() {
      TestClient client = new TestClient();

      client.login(null, "fresh-user", "password", false);
      client.login(null, "fresh-user", "password", false);

      assertEquals(2, client.events.stream().filter("login"::equals).count());
   }

   @Test
   void wrapsFailedLoginVerificationWithoutCapturingSession() {
      TestClient client = new TestClient();
      client.failVerification = true;

      AuthenticationUiException failure = assertThrows(AuthenticationUiException.class,
            () -> client.login(null, "failed-user", "password", true));

      assertEquals("Logging in was not successful", failure.getMessage());
      assertTrue(client.getAuthentication(new LoginKey("failed-user", "password", TestClient.class)).isEmpty());
      assertFalse(client.events.contains("cookies"));
   }

   @Test
   void wrapsFailedSessionRestoration() {
      TestClient client = new TestClient();
      client.login(null, "restore-user", "password", true);
      client.events.clear();
      client.failRestoration = true;

      AuthenticationUiException failure = assertThrows(AuthenticationUiException.class,
            () -> client.login(null, "restore-user", "password", true));

      assertEquals("Restoring session was not successful", failure.getMessage());
      assertEquals(List.of("navigate", "clear"), client.events);
   }

   @Test
   void optionalSnapshotHooksUseTheExistingCacheAndStillVerifyRestoration() {
      TestClient client = new TestClient() {
         @Override
         protected SessionInfo<String> captureSessionInfo(
               SuperUiServiceFluentCore<String, Object, BaseUiElement, ?> service) {
            return new SessionInfo<>("cookie-data", "local-data", "native-snapshot");
         }

         @Override
         protected void restoreSessionInfo(SuperUiServiceFluentCore<String, Object, BaseUiElement, ?> service,
                                           SessionInfo<String> session, String url) {
            assertEquals("native-snapshot", session.getStorageState());
            assertEquals("https://example.test/home", url);
            ((TestClient) this).events.add("restoreSnapshot");
         }
      };
      client.login(null, "snapshot-user", "password", true);
      assertEquals("native-snapshot", client.getAuthentication(
            new LoginKey("snapshot-user", "password", client.getClass())).orElseThrow().getStorageState());
      client.events.clear();
      client.login(null, "snapshot-user", "password", true);
      assertEquals(List.of("restoreSnapshot", "wait"), client.events);
   }

   @Test
   void snapshotCaptureFailureDoesNotCacheAnIncompleteLogin() {
      RuntimeException failure = new IllegalStateException("snapshot failed");
      TestClient client = new TestClient() {
         @Override
         protected SessionInfo<String> captureSessionInfo(
               SuperUiServiceFluentCore<String, Object, BaseUiElement, ?> service) {
            throw failure;
         }
      };
      assertSame(failure, assertThrows(RuntimeException.class,
            () -> client.login(null, "snapshot-failed-user", "password", true)));
      assertTrue(client.getAuthentication(
            new LoginKey("snapshot-failed-user", "password", client.getClass())).isEmpty());
   }

   private static class TestClient extends BaseLoginClientCore<String, String, Object, BaseUiElement> {
      private final List<String> events = new ArrayList<>();
      private boolean failVerification;
      private boolean failRestoration;

      @Override protected <T extends UiServiceFluentCore<String, Object, BaseUiElement, ?>> void loginImpl(
            T service, String username, String password) { events.add("login"); }
      @Override protected void waitForSuccessfulLogin(SuperUiServiceFluentCore<String, Object,
            BaseUiElement, ?> service) {
         events.add("wait");
         if (failVerification) throw new IllegalStateException("login rejected");
      }
      @Override protected String getCurrentUrl(SuperUiServiceFluentCore<String, Object,
            BaseUiElement, ?> service) { events.add("url"); return "https://example.test/home"; }
      @Override protected String captureCookies(SuperUiServiceFluentCore<String, Object,
            BaseUiElement, ?> service) { events.add("cookies"); return "cookie-data"; }
      @Override protected String captureLocalStorage(SuperUiServiceFluentCore<String, Object,
            BaseUiElement, ?> service) { events.add("storage"); return "local-data"; }
      @Override protected void clearCookies(SuperUiServiceFluentCore<String, Object,
            BaseUiElement, ?> service) { events.add("clear"); if (failRestoration) throw new IllegalStateException("clear failed"); }
      @Override protected void restoreCookies(SuperUiServiceFluentCore<String, Object,
            BaseUiElement, ?> service, String cookies) { events.add("restoreCookies"); }
      @Override protected void restoreLocalStorage(SuperUiServiceFluentCore<String, Object,
            BaseUiElement, ?> service, String storage) { events.add("restoreStorage"); }
      @Override protected void navigateTo(SuperUiServiceFluentCore<String, Object,
            BaseUiElement, ?> service, String url) { events.add("navigate"); }
      @Override protected void markDriverAsKept(SuperUiServiceFluentCore<String, Object,
            BaseUiElement, ?> service) { events.add("keep"); }
   }
}
