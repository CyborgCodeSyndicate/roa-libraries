package io.cyborgcode.roa.ui.playwright.authentication;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.options.Cookie;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluentCore;
import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BaseLoginClientTest {

   @Test
   void coreLoginHookDelegatesToThePlaywrightServiceHook() {
      RecordingLoginClient client = new RecordingLoginClient();
      SuperUiServiceFluent<?> playwrightService = mock(SuperUiServiceFluent.class);
      UiServiceFluentCore<PwBy, Page, PwElement, ?> coreView = playwrightService;

      client.loginImpl(coreView, "user", "secret");

      assertSame(playwrightService, client.receivedService);
      assertEquals("user", client.receivedUsername);
      assertEquals("secret", client.receivedPassword);
   }

   @Test
   void capturesBrowserCredentialsAsData() {
      RecordingLoginClient client = new RecordingLoginClient();
      SuperUiServiceFluent<?> service = mock(SuperUiServiceFluent.class);
      Page page = mock(Page.class);
      BrowserContext context = mock(BrowserContext.class);
      List<Cookie> cookies = List.of(new Cookie("session", "value"));
      when(service.getDriver()).thenReturn(page);
      when(page.context()).thenReturn(context);
      when(context.cookies()).thenReturn(cookies);
      when(page.evaluate(anyString())).thenReturn("{\"token\":\"value\"}");
      when(page.url()).thenReturn("https://example.test/account");

      assertSame(cookies, client.captureCookies(service));
      assertEquals("{\"token\":\"value\"}", client.captureLocalStorage(service));
      assertEquals("https://example.test/account", client.getCurrentUrl(service));
      verify(page).evaluate("JSON.stringify(window.localStorage)");
   }

   @Test
   void restoresCredentialsAndWaitsForAuthenticatedPage() {
      RecordingLoginClient client = new RecordingLoginClient();
      SuperUiServiceFluent<?> service = mock(SuperUiServiceFluent.class);
      Page page = mock(Page.class);
      BrowserContext context = mock(BrowserContext.class);
      List<Cookie> cookies = List.of(new Cookie("session", "value"));
      when(service.getDriver()).thenReturn(page);
      when(page.context()).thenReturn(context);

      client.clearCookies(service);
      client.restoreCookies(service, cookies);
      client.restoreLocalStorage(service, "{\"token\":\"value\"}");
      client.navigateTo(service, "https://example.test/account");
      client.waitForSuccessfulLogin(service);
      client.markDriverAsKept(service);

      verify(context).clearCookies();
      verify(context).addCookies(cookies);
      verify(page).evaluate(contains("window.localStorage.setItem"), eq("{\"token\":\"value\"}"));
      verify(page).navigate("https://example.test/account");
      verify(page).waitForSelector("#logged-in");
   }

   private static class RecordingLoginClient extends BaseLoginClient {
      private SuperUiServiceFluent<?> receivedService;
      private String receivedUsername;
      private String receivedPassword;

      @Override
      protected <T extends SuperUiServiceFluent<?>> void loginImpl(T uiService, String username, String password) {
         receivedService = uiService;
         receivedUsername = username;
         receivedPassword = password;
      }

      @Override
      protected String successfulLoginSelector() {
         return "#logged-in";
      }
   }
}
