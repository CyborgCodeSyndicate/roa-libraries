package io.cyborgcode.roa.ui.authentication;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.exceptions.AuthenticationUiException;
import io.cyborgcode.roa.ui.service.fluent.SuperUiServiceFluentCore;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluentCore;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BaseLoginClientCoreTest {

   @Test
   void cachesAFirstLoginAndRestoresTheNextSession() {
      TestClient client = new TestClient();

      client.login(null, "cached-user", "password", true);
      assertEquals(List.of("login", "keep", "wait", "url", "cookies", "storage"), client.events);
      SessionInfo<String> cached = client.getAuthentication(new LoginKey("cached-user", "password",
            TestClient.class)).orElseThrow();
      assertEquals("cookie-data", cached.getCookies());
      assertEquals("local-data", cached.getLocalStorage());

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
