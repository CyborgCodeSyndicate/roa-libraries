package io.cyborgcode.roa.ui.playwright.authentication;

import com.microsoft.playwright.options.Cookie;
import com.microsoft.playwright.options.SameSiteAttribute;
import io.cyborgcode.roa.ui.authentication.LoginKey;
import io.cyborgcode.roa.ui.authentication.SessionInfo;
import io.cyborgcode.roa.ui.exceptions.AuthenticationUiException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationStateFilesTest {
   @TempDir Path directory;

   private static LoginKey key(String user, String scope) {
      return new LoginKey(user, "test-password", BaseLoginClient.class, scope);
   }

   private static SessionInfo<List<Cookie>> session(String value) {
      return new SessionInfo<>(List.of(), "{}", """
            {"cookies":[{"name":"session","value":"test-value","domain":"app.test","path":"/",
            "expires":-1,"httpOnly":true,"secure":false,"sameSite":"Lax"}],
            "origins":[{"origin":"https://app.test","localStorage":[{"name":"user","value":"%s"}]}]}
            """.formatted(value), "https://app.test/account");
   }

   @Test
   void roundTripAndAtomicReplacementPreserveSnapshotAndLegacyGetters() throws Exception {
      LoginKey key = key("admin", "qa");
      assertNull(AuthenticationStateFiles.read(directory, key));
      AuthenticationStateFiles.write(directory, key, session("first"));
      AuthenticationStateFiles.write(directory, key, session("second"));
      SessionInfo<List<Cookie>> loaded = AuthenticationStateFiles.read(directory, key);
      assertNotNull(loaded);
      assertEquals("https://app.test/account", loaded.getUrlAfterLogin());
      assertEquals("{\"user\":\"second\"}", loaded.getLocalStorage());
      assertTrue(loaded.getStorageState().contains("second"));
      assertEquals(SameSiteAttribute.LAX, loaded.getCookies().get(0).sameSite);
      try (var files = Files.list(directory)) {
         assertTrue(files.allMatch(path -> path.getFileName().toString().equals(".roa-auth.lock")
               || path.getFileName().toString().matches("[a-f0-9]{64}\\.json")));
      }
      assertNull(AuthenticationStateFiles.deleteOrReadReplacement(directory, key, loaded));
      assertNull(AuthenticationStateFiles.read(directory, key));
   }

   @Test
   void identitiesSeparateUsersPasswordsAndEnvironments() {
      LoginKey qa = key("admin", "qa");
      LoginKey staging = key("admin", "staging");
      LoginKey otherUser = key("viewer", "qa");
      LoginKey changedPassword = new LoginKey("admin", "different", BaseLoginClient.class, "qa");
      AuthenticationStateFiles.write(directory, qa, session("qa"));
      assertNull(AuthenticationStateFiles.read(directory, staging));
      assertNull(AuthenticationStateFiles.read(directory, otherUser));
      assertNull(AuthenticationStateFiles.read(directory, changedPassword));
   }

   @Test
   void readsAnOlderFileAndPreservesAnIdenticalRewriteWithARevision() throws Exception {
      LoginKey key = key("admin", "qa");
      String identity = AuthenticationStateFiles.identity(key);
      Path file = directory.resolve(identity + ".json");
      Files.writeString(file, """
            {"version":1,"identity":"%s","urlAfterLogin":"https://app.test/account",
             "storageState":{"cookies":[],"origins":[]}}
            """.formatted(identity));
      SessionInfo<List<Cookie>> older = AuthenticationStateFiles.read(directory, key);
      assertEquals("https://app.test/account", older.getUrlAfterLogin());
      assertEquals("{}", older.getLocalStorage());

      AuthenticationStateFiles.write(directory, key, older);
      String rewrittenFile = Files.readString(file);
      SessionInfo<List<Cookie>> replacement = AuthenticationStateFiles.deleteOrReadReplacement(directory, key, older);

      assertNotNull(replacement);
      assertEquals(older.getStorageState(), replacement.getStorageState());
      assertEquals(rewrittenFile, Files.readString(file));
   }

   @Test
   void passwordlessStateCanBeSavedLoadedAndDeletedWithoutConflatingAnEmptyPassword() {
      LoginKey missing = new LoginKey("admin", null, BaseLoginClient.class, "qa");
      LoginKey empty = new LoginKey("admin", "", BaseLoginClient.class, "qa");
      assertNotEquals(AuthenticationStateFiles.identity(missing), AuthenticationStateFiles.identity(empty));
      AuthenticationStateFiles.write(directory, missing, session("sso-user"));
      assertEquals("{\"user\":\"sso-user\"}", AuthenticationStateFiles.read(directory, missing).getLocalStorage());
      assertNull(AuthenticationStateFiles.read(directory, empty));
      AuthenticationStateFiles.delete(directory, missing);
      assertNull(AuthenticationStateFiles.read(directory, missing));
   }

   @Test
   void corruptFileFailsClearlyWithoutLeakingItsContents() throws Exception {
      LoginKey key = key("admin", "qa");
      Path file = directory.resolve(AuthenticationStateFiles.identity(key) + ".json");
      Files.writeString(file, "secret-token-not-valid-json");
      AuthenticationUiException failure = assertThrows(AuthenticationUiException.class,
            () -> AuthenticationStateFiles.read(directory, key));
      assertTrue(failure.getMessage().contains("Invalid authentication state file"));
      assertFalse(failure.toString().contains("secret-token"));
      assertNull(failure.getCause());
   }

   @Test
   void parallelWritersLeaveOneCompleteSnapshotAndNoTemporaryFiles() throws Exception {
      var pool = Executors.newFixedThreadPool(4);
      LoginKey key = key("admin", "parallel");
      try {
         List<Callable<Void>> writes = new ArrayList<>();
         for (int i = 0; i < 12; i++) {
            String value = "writer-" + i;
            writes.add(() -> { AuthenticationStateFiles.write(directory, key, session(value)); return null; });
         }
         for (var result : pool.invokeAll(writes)) {
            result.get();
         }
         assertNotNull(AuthenticationStateFiles.read(directory, key));
         try (var files = Files.list(directory)) {
            assertEquals(2, files.count());
         }
      } finally {
         pool.shutdownNow();
      }
   }

   @Test
   void failedWriteDoesNotCreateAnIncompleteCacheEntry() throws Exception {
      Path blocked = Files.writeString(directory.resolve("regular-file"), "existing");
      assertThrows(AuthenticationUiException.class,
            () -> AuthenticationStateFiles.write(blocked, key("admin", "qa"), session("new")));
      assertEquals("existing", Files.readString(blocked));
   }
}
