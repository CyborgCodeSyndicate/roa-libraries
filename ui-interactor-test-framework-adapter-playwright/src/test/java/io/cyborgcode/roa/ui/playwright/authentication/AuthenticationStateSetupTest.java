package io.cyborgcode.roa.ui.playwright.authentication;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import io.cyborgcode.roa.ui.authentication.LoginKey;
import io.cyborgcode.roa.ui.authentication.SessionInfo;
import io.cyborgcode.roa.ui.exceptions.AuthenticationUiException;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.playwright.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationStateSetupTest {
   private static final String LOGIN_URL = "https://app.test/sign-in";
   private static final String ACCOUNT_URL = "https://app.test/account";
   private static final String EMPTY_STATE = "{\"cookies\":[],\"origins\":[]}";

   @TempDir Path directory;

   @AfterEach void clearMetadata() { AuthenticationStateSetup.clear(); }

   @Test
   void cachedStateReachesCreationOptionsAndIsNotRestoredTwice() {
      UiConfig config = mock(UiConfig.class);
      when(config.useStorageState()).thenReturn(true);
      when(config.authenticationStateScope()).thenReturn(UUID.randomUUID().toString());
      when(config.authenticationStateDirectory()).thenReturn(directory.toString());
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         TestClient client = new TestClient();
         Browser.NewContextOptions options = new Browser.NewContextOptions().setBaseURL("https://app.test");
         LoginKey key = client.key("user", "password", AuthenticationStateSetup.scope(options.baseURL, null));
         String snapshot = "{\"cookies\":[],\"origins\":[]}";
         AuthenticationStateFiles.write(directory, key, new SessionInfo<>(List.of(), "{}", snapshot,
               "https://app.test/account"));
         AuthenticationStateSetup.prepare(client, "user", "password");
         AuthenticationStateSetup.Prepared prepared = AuthenticationStateSetup.apply(options);
         assertEquals(snapshot, options.storageState);

         BrowserContext context = mock(BrowserContext.class);
         Page page = mock(Page.class);
         when(page.context()).thenReturn(context);
         AuthenticationStateSetup.bind(UiSession.builder().browserContext(context).page(page).build(), prepared);
         SuperUiServiceFluent<?> service = mock(SuperUiServiceFluent.class);
         when(service.getDriver()).thenReturn(page);
         client.restoreSessionInfo(service, client.lookup(key), "https://app.test/account");
         verify(context, never()).setStorageState(any());
         verify(page).navigate("https://app.test/account");
         assertThrows(AuthenticationUiException.class, () -> AuthenticationStateSetup.validateIdentity(context,
               client.key("other-user", "password", key.getScope())));

         AuthenticationStateSetup.clear();
         Browser.NewContextOptions followingTest = new Browser.NewContextOptions().setBaseURL("https://app.test");
         AuthenticationStateSetup.apply(followingTest);
         assertNull(followingTest.storageState);
      }
   }

   @Test
   void contextLookupUsesTheNativeScopeOfTheLogin() {
      UiConfig config = nativeStateConfig();
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         TestClient client = new TestClient();
         AuthenticationStateSetup.prepare(client, "user", "password");
         Browser.NewContextOptions qaOptions = new Browser.NewContextOptions().setBaseURL("https://app.test")
               .setExtraHTTPHeaders(Map.of("X-Tenant", "qa"));
         BrowserContext qa = mock(BrowserContext.class);
         SuperUiServiceFluent<?> service = bindService(qaOptions, qa);
         String state = snapshot("qa");
         when(qa.storageState(any())).thenReturn(state);
         client.login(service, "user", "password", true);

         var cached = client.getAuthentication(qa, "user", "password").orElseThrow();
         assertEquals(state, cached.getStorageState());
         LoginKey explicitKey = client.key("user", "password",
               AuthenticationStateSetup.scope(qaOptions.baseURL, qaOptions.extraHTTPHeaders));
         assertSame(cached, client.getAuthentication(explicitKey).orElseThrow());

         Browser.NewContextOptions stagingOptions = new Browser.NewContextOptions().setBaseURL(qaOptions.baseURL)
               .setExtraHTTPHeaders(Map.of("X-Tenant", "staging"));
         BrowserContext staging = mock(BrowserContext.class);
         bindService(stagingOptions, staging);
         assertTrue(client.getAuthentication(staging, "user", "password").isEmpty());
      }
   }

   @Test
   void cacheMissClearsPreloadedStateBeforeSigningIn() {
      UiConfig config = persistentRecoveryConfig();
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         TestClient client = new TestClient();
         Browser.NewContextOptions options = new Browser.NewContextOptions().setBaseURL("https://app.test");
         LoginKey key = client.key("user", "password", AuthenticationStateSetup.scope(options.baseURL, null));
         String expiredState = snapshot("expired");
         AuthenticationStateSetup.prepare(client, "user", "password");
         BrowserContext initialContext = mock(BrowserContext.class);
         SuperUiServiceFluent<?> initialService = bindService(
               new Browser.NewContextOptions().setBaseURL(options.baseURL), initialContext);
         when(initialContext.storageState(any())).thenReturn(expiredState);
         when(initialService.getDriver().url()).thenReturn(ACCOUNT_URL);
         client.login(initialService, "user", "password", true);
         assertEquals(expiredState, AuthenticationStateFiles.read(directory, key).getStorageState());

         BrowserContext waitingContext = mock(BrowserContext.class);
         SuperUiServiceFluent<?> waitingService = bindService(options, waitingContext);
         assertEquals(expiredState, options.storageState);
         Browser.NewContextOptions rejectedOptions = new Browser.NewContextOptions().setBaseURL(options.baseURL);
         SuperUiServiceFluent<?> rejectedService = bindService(rejectedOptions, mock(BrowserContext.class));
         Page rejectedPage = rejectedService.getDriver();
         showRejectionMarker(rejectedPage);
         when(rejectedPage.waitForSelector("#logged-in")).thenThrow(new TimeoutError("Sign-in failed"));
         assertThrows(AuthenticationUiException.class, () -> client.login(rejectedService, "user", "password", true));
         verify(rejectedPage).navigate(LOGIN_URL);
         assertNull(AuthenticationStateFiles.read(directory, key));
         assertNull(client.lookup(key));

         doAnswer(call -> {
            assertEquals(EMPTY_STATE, Files.readString(call.getArgument(0, Path.class)));
            return null;
         }).when(waitingContext).setStorageState(any());
         client.login(waitingService, "user", "password", true);

         Page waitingPage = waitingService.getDriver();
         var order = inOrder(waitingContext, waitingPage);
         order.verify(waitingContext).setStorageState(any());
         order.verify(waitingPage).navigate(LOGIN_URL);
         verify(waitingPage, times(1)).navigate(LOGIN_URL);
      }
   }

   @ParameterizedTest(name = "replacement accepted: {0}, identical state: {1}")
   @CsvSource({"true, false", "false, false", "true, true"})
   void staleProcessTriesTheNewerSnapshotFromDisk(boolean replacementAccepted, boolean identicalState) {
      UiConfig config = persistentRecoveryConfig();
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         TestClient client = new TestClient();
         Browser.NewContextOptions options = new Browser.NewContextOptions().setBaseURL("https://app.test");
         LoginKey key = client.key("user", "password", AuthenticationStateSetup.scope(options.baseURL, null));
         String expiredState = snapshot("expired");
         String replacementState = identicalState ? expiredState : snapshot("replacement");
         AuthenticationStateFiles.write(directory, key, new SessionInfo<>(List.of(), "{}", expiredState, ACCOUNT_URL));
         AuthenticationStateSetup.prepare(client, "user", "password");
         BrowserContext context = mock(BrowserContext.class);
         SuperUiServiceFluent<?> service = bindService(options, context);
         assertEquals(expiredState, options.storageState);

         // Another process writes the file without changing this process's memory cache.
         AuthenticationStateFiles.write(directory, key,
               new SessionInfo<>(List.of(), "{}", replacementState, ACCOUNT_URL));
         Page page = service.getDriver();
         showRejectionMarker(page);
         var verification = when(page.waitForSelector("#logged-in")).thenThrow(new TimeoutError("Expired"));
         List<String> appliedSnapshots = new ArrayList<>();
         doAnswer(call -> {
            appliedSnapshots.add(Files.readString(call.getArgument(0, Path.class)));
            return null;
         }).when(context).setStorageState(any());

         if (replacementAccepted) {
            verification.thenAnswer(call -> null);
            client.login(service, "user", "password", true);

            assertEquals(List.of(replacementState), appliedSnapshots);
            verify(page, times(2)).waitForSelector("#logged-in");
            verify(page, never()).navigate(LOGIN_URL);
            assertEquals(replacementState, AuthenticationStateFiles.read(directory, key).getStorageState());
            assertEquals(replacementState, client.getAuthentication(key).orElseThrow().getStorageState());
         } else {
            String latestState = snapshot("latest");
            verification.thenAnswer(call -> {
               AuthenticationStateFiles.write(directory, key, new SessionInfo<>(List.of(), "{}", latestState, ACCOUNT_URL));
               throw new TimeoutError("Replacement rejected");
            }).thenThrow(new TimeoutError("Fresh login failed"));
            assertThrows(AuthenticationUiException.class, () -> client.login(service, "user", "password", true));

            assertEquals(List.of(replacementState, EMPTY_STATE), appliedSnapshots);
            verify(page, times(3)).waitForSelector("#logged-in");
            verify(page).navigate(LOGIN_URL);
            assertEquals(latestState, AuthenticationStateFiles.read(directory, key).getStorageState());
            assertTrue(client.getAuthentication(key).isEmpty());
         }
      }
   }

   @Test
   void cacheMissWithoutPreloadedStateSignsInWithoutResettingContext() {
      UiConfig config = nativeStateConfig();
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         TestClient client = new TestClient();
         AuthenticationStateSetup.prepare(client, "user", "password");
         Browser.NewContextOptions options = new Browser.NewContextOptions().setBaseURL("https://app.test");
         BrowserContext context = mock(BrowserContext.class);
         SuperUiServiceFluent<?> service = bindService(options, context);
         assertNull(options.storageState);

         client.login(service, "user", "password", true);

         verify(context, never()).setStorageState(any());
         verify(service.getDriver()).navigate(LOGIN_URL);
         verify(service.getDriver(), never()).navigate("about:blank");
      }
   }

   @Test
   void explicitStateAndAutomaticLoginCachingFailClearlyWithoutOverwritingEither() {
      UiConfig config = mock(UiConfig.class);
      when(config.useStorageState()).thenReturn(true);
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         AuthenticationStateSetup.prepare(new TestClient(), "user", "password");
         Browser.NewContextOptions options = new Browser.NewContextOptions().setStorageState("explicit-state");
         assertThrows(AuthenticationUiException.class, () -> AuthenticationStateSetup.apply(options));
         assertEquals("explicit-state", options.storageState);
      }
   }

   @Test
   void headerNamesAreCaseInsensitiveAndTenantValuesSeparateScopes() {
      UiConfig config = mock(UiConfig.class);
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         assertEquals(AuthenticationStateSetup.scope("https://app.test", Map.of("X-Tenant", "a")),
               AuthenticationStateSetup.scope("https://app.test", Map.of("x-tenant", "a")));
         assertNotEquals(AuthenticationStateSetup.scope("https://app.test", Map.of("X-Tenant", "a")),
               AuthenticationStateSetup.scope("https://app.test", Map.of("X-Tenant", "b")));
      }
   }

   @Test
   void selectedTenantHeaderSeparatesTenantsWhileIgnoringChangingRequestIds() {
      UiConfig config = mock(UiConfig.class);
      when(config.authenticationStateIdentityHeaders()).thenReturn(new String[]{" x-TENANT "});
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         String first = AuthenticationStateSetup.scope("https://app.test",
               Map.of("X-Tenant", "a", "X-Request-ID", "request-1"));
         assertEquals(first, AuthenticationStateSetup.scope("https://app.test",
               Map.of("x-tenant", "a", "X-Request-ID", "request-2")));
         assertNotEquals(first, AuthenticationStateSetup.scope("https://app.test",
               Map.of("X-Tenant", "b", "X-Request-ID", "request-2")));
      }
   }

   @Test
   void wildcardPreservesExistingIsolationAndEmptySelectionUsesBaseUrlAndExplicitScope() {
      UiConfig config = mock(UiConfig.class);
      when(config.authenticationStateIdentityHeaders()).thenReturn(new String[]{"*"});
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         assertNotEquals(AuthenticationStateSetup.scope("https://app.test", Map.of("X-Request-ID", "one")),
               AuthenticationStateSetup.scope("https://app.test", Map.of("X-Request-ID", "two")));
         when(config.authenticationStateIdentityHeaders()).thenReturn(new String[0]);
         when(config.authenticationStateScope()).thenReturn("qa-admin");
         String first = AuthenticationStateSetup.scope("https://app.test", Map.of("X-Request-ID", "one"));
         assertEquals(first, AuthenticationStateSetup.scope("https://app.test", Map.of("X-Request-ID", "two")));
         assertNotEquals(first, AuthenticationStateSetup.scope("https://staging.test", null));
         when(config.authenticationStateScope()).thenReturn("staging-admin");
         assertNotEquals(first, AuthenticationStateSetup.scope("https://app.test", null));
      }
   }

   private UiConfig nativeStateConfig() {
      UiConfig config = mock(UiConfig.class);
      when(config.useStorageState()).thenReturn(true);
      when(config.authenticationStateScope()).thenReturn(UUID.randomUUID().toString());
      return config;
   }

   private UiConfig persistentRecoveryConfig() {
      UiConfig config = nativeStateConfig();
      when(config.authenticationStateDirectory()).thenReturn(directory.toString());
      when(config.reloginOnRejectedState()).thenReturn(true);
      when(config.authenticationRejectedSelector()).thenReturn("#sign-in");
      return config;
   }

   private void showRejectionMarker(Page page) {
      Locator loginForm = mock(Locator.class);
      when(page.locator("#sign-in")).thenReturn(loginForm);
      when(loginForm.isVisible()).thenReturn(true);
   }

   private String snapshot(String token) {
      return "{\"cookies\":[],\"origins\":[{\"origin\":\"https://app.test\","
            + "\"localStorage\":[{\"name\":\"token\",\"value\":\"" + token + "\"}]}]}";
   }

   private SuperUiServiceFluent<?> bindService(Browser.NewContextOptions options, BrowserContext context) {
      Page page = mock(Page.class);
      when(page.context()).thenReturn(context);
      AuthenticationStateSetup.bind(UiSession.builder().browserContext(context).page(page).build(),
            AuthenticationStateSetup.apply(options));
      SuperUiServiceFluent<?> service = mock(SuperUiServiceFluent.class);
      when(service.getDriver()).thenReturn(page);
      return service;
   }

   private static class TestClient extends BaseLoginClient {
      @Override protected <T extends SuperUiServiceFluent<?>> void loginImpl(T service, String user, String password) {
         service.getDriver().navigate(LOGIN_URL);
      }
      @Override protected String successfulLoginSelector() { return "#logged-in"; }
   }
}
