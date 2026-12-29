package io.cyborgcode.roa.ui.playwright.authentication;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.options.Cookie;
import io.cyborgcode.roa.ui.authentication.LoginKey;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.authentication.SessionInfo;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluentCore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BaseLoginClientTest {

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void capturesNativeStateWithOptionalIndexedDbAndPreservesLegacyGetters(boolean indexedDb) {
      RecordingLoginClient client = new RecordingLoginClient();
      SuperUiServiceFluent<?> service = mock(SuperUiServiceFluent.class);
      Page page = mock(Page.class);
      BrowserContext context = mock(BrowserContext.class);
      UiConfig config = mock(UiConfig.class);
      List<Cookie> cookies = List.of(new Cookie("session", "value"));
      when(service.getDriver()).thenReturn(page);
      when(page.context()).thenReturn(context);
      when(context.cookies()).thenReturn(cookies);
      when(page.evaluate(anyString())).thenReturn("{\"token\":\"value\"}");
      when(context.storageState(any())).thenReturn("native-snapshot");
      when(config.useStorageState()).thenReturn(true);
      when(config.includeIndexedDbInStorageState()).thenReturn(indexedDb);
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         SessionInfo<List<Cookie>> snapshot = client.captureSessionInfo(service);
         assertEquals("native-snapshot", snapshot.getStorageState());
         assertSame(cookies, snapshot.getCookies());
         assertEquals("{\"token\":\"value\"}", snapshot.getLocalStorage());
      }
      ArgumentCaptor<BrowserContext.StorageStateOptions> options =
            ArgumentCaptor.forClass(BrowserContext.StorageStateOptions.class);
      verify(context).storageState(options.capture());
      assertEquals(indexedDb, options.getValue().indexedDB);
      assertNull(options.getValue().path);
   }

   @Test
   void disabledNativeModeUsesOnlyLegacyCapture() {
      RecordingLoginClient client = new RecordingLoginClient();
      SuperUiServiceFluent<?> service = mock(SuperUiServiceFluent.class);
      Page page = mock(Page.class);
      BrowserContext context = mock(BrowserContext.class);
      UiConfig config = mock(UiConfig.class);
      when(service.getDriver()).thenReturn(page);
      when(page.context()).thenReturn(context);
      when(context.cookies()).thenReturn(List.of());
      when(page.evaluate(anyString())).thenReturn("{}");
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         assertNull(client.captureSessionInfo(service).getStorageState());
      }
      verify(context, never()).storageState(any());
   }

   @Test
   void contextLookupMatchesTheExistingLegacyKey() {
      RecordingLoginClient client = new RecordingLoginClient();
      SuperUiServiceFluent<?> service = mock(SuperUiServiceFluent.class);
      Page page = mock(Page.class);
      BrowserContext context = mock(BrowserContext.class);
      UiConfig config = mock(UiConfig.class);
      String username = "legacy-" + UUID.randomUUID();
      String password = "password";
      List<Cookie> cookies = List.of(new Cookie("session", "legacy"));
      when(service.getDriver()).thenReturn(page);
      when(page.context()).thenReturn(context);
      when(context.cookies()).thenReturn(cookies);
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         client.login(service, username, password, true);

         SessionInfo<List<Cookie>> cached = client.getAuthentication(context, username, password).orElseThrow();
         assertEquals(cookies, cached.getCookies());
         assertNull(cached.getStorageState());
         assertSame(cached, client.getAuthentication(new LoginKey(username, password, client.getClass())).orElseThrow());
      }
   }

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void restoresNativeSnapshotOnSamePageAndDeletesTemporaryBridgeEvenOnFailure(boolean failRestore) throws Exception {
      RecordingLoginClient client = new RecordingLoginClient();
      SuperUiServiceFluent<?> service = mock(SuperUiServiceFluent.class);
      Page page = mock(Page.class);
      BrowserContext context = mock(BrowserContext.class);
      UiConfig config = mock(UiConfig.class);
      when(service.getDriver()).thenReturn(page);
      when(page.context()).thenReturn(context);
      when(config.useStorageState()).thenReturn(true);
      String state = "{\"cookies\":[],\"origins\":[]}";
      AtomicReference<Path> bridge = new AtomicReference<>();
      RuntimeException failure = new IllegalStateException("native restore failed");
      doAnswer(invocation -> {
         Path path = invocation.getArgument(0);
         bridge.set(path);
         assertEquals(state, Files.readString(path));
         if (failRestore) {
            throw failure;
         }
         return null;
      }).when(context).setStorageState(any());
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         SessionInfo<List<Cookie>> snapshot = new SessionInfo<>(List.of(), "{}", state);
         if (failRestore) {
            assertSame(failure, assertThrows(RuntimeException.class,
                  () -> client.restoreSessionInfo(service, snapshot, "https://app.test/account")));
         } else {
            client.restoreSessionInfo(service, snapshot, "https://app.test/account");
         }
      }
      assertNotNull(bridge.get());
      assertFalse(Files.exists(bridge.get()));
      var order = inOrder(page, context);
      order.verify(page).navigate("about:blank");
      order.verify(context).setStorageState(bridge.get());
      verify(page, times(failRestore ? 0 : 1)).navigate("https://app.test/account");
      verify(context, never()).clearCookies();
      verify(context, never()).addCookies(anyList());
   }

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void legacyRestorationStillWorksWhenNativeModeIsDisabledOrSnapshotIsAbsent(boolean nativeMode) {
      RecordingLoginClient client = new RecordingLoginClient();
      SuperUiServiceFluent<?> service = mock(SuperUiServiceFluent.class);
      Page page = mock(Page.class);
      BrowserContext context = mock(BrowserContext.class);
      UiConfig config = mock(UiConfig.class);
      List<Cookie> cookies = List.of(new Cookie("session", "value"));
      when(service.getDriver()).thenReturn(page);
      when(page.context()).thenReturn(context);
      when(config.useStorageState()).thenReturn(nativeMode);
      SessionInfo<List<Cookie>> snapshot = new SessionInfo<>(cookies, "{}", nativeMode ? null : "native-snapshot");
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         client.restoreSessionInfo(service, snapshot, "https://app.test/account");
      }
      var order = inOrder(page, context);
      order.verify(page).navigate("https://app.test/account");
      order.verify(context).clearCookies();
      order.verify(context).addCookies(cookies);
      order.verify(page).evaluate(contains("window.localStorage.setItem"), eq("{}"));
      order.verify(page).navigate("https://app.test/account");
      verify(context, never()).setStorageState(any());
   }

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
