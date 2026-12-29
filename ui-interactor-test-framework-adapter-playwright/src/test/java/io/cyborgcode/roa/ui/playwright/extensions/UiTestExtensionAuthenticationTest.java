package io.cyborgcode.roa.ui.playwright.extensions;

import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.authentication.BaseLoginClientCore;
import io.cyborgcode.roa.ui.authentication.LoginCredentials;
import io.cyborgcode.roa.ui.playwright.authentication.AuthenticationStateSetup;
import io.cyborgcode.roa.ui.playwright.authentication.BaseLoginClient;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.playwright.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import com.microsoft.playwright.Page;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UiTestExtensionAuthenticationTest {

   @Test
   void cleanupContinuesAfterACloseFailureClearsOwnershipAndPreservesKeptAndStandaloneSessions() throws Exception {
      UiConfig config = mock(UiConfig.class);
      UiTestExtension extension = new UiTestExtension();
      Map<ExtensionContext.Namespace, Map<Object, Object>> values = new HashMap<>();
      ExtensionContext context = context("cached", values);
      UiSession first = mock(UiSession.class);
      UiSession second = mock(UiSession.class);
      UiSession kept = mock(UiSession.class);
      Page keptPage = mock(Page.class);
      when(first.getPage()).thenReturn(mock(Page.class));
      when(second.getPage()).thenReturn(mock(Page.class));
      when(kept.getPage()).thenReturn(keptPage);
      RuntimeException failure = new IllegalStateException("close failed");
      doThrow(failure).when(first).close();
      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         BaseLoginClientCore.getKeptDrivers().add(keptPage);
         try {
            extension.beforeEach(context);
            AuthenticationStateSetup.bind(first, null);
            AuthenticationStateSetup.bind(second, null);
            AuthenticationStateSetup.bind(kept, null);
            assertSame(failure, assertThrows(RuntimeException.class, () -> extension.afterEach(context)));
            verify(first).close();
            verify(second).close();
            verify(kept, never()).close();
            assertTrue(AuthenticationStateSetup.testSessions().isEmpty());
            assertTrue(values.values().stream().allMatch(Map::isEmpty));

            UiSession standalone = mock(UiSession.class);
            AuthenticationStateSetup.bind(standalone, null);
            extension.afterEach(context);
            verify(standalone, never()).close();
         } finally {
            BaseLoginClientCore.getKeptDrivers().remove(keptPage);
            AuthenticationStateSetup.clear();
         }
      }
   }

   @Test
   void nativeSetupResolvesProviderAndValuesOncePerTestAndRemovesThemAtTeardown() throws Exception {
      UiConfig config = mock(UiConfig.class);
      when(config.useStorageState()).thenReturn(true);
      UiTestExtension extension = new UiTestExtension();
      try (var holder = mockStatic(UiConfigHolder.class);
           var construction = mockConstruction(Credentials.class, (provider, creation) -> {
              when(provider.username()).thenReturn("account-" + creation.getCount(), "changed-account");
              when(provider.password()).thenReturn("password-" + creation.getCount(), "changed-password");
           })) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         for (int i = 1; i <= 2; i++) {
            Map<ExtensionContext.Namespace, Map<Object, Object>> values = new HashMap<>();
            ExtensionContext context = context("cached", values);
            try {
               extension.beforeEach(context);
               LoginCredentials resolved = extension.resolveLoginCredentials(context, annotation("cached"));
               assertEquals("account-" + i, resolved.username());
               assertEquals("password-" + i, resolved.password());
               assertSame(resolved, extension.resolveLoginCredentials(context, annotation("cached")));
               assertEquals(i, construction.constructed().size());
               verify(construction.constructed().get(i - 1), times(1)).username();
               verify(construction.constructed().get(i - 1), times(1)).password();
            } finally {
               extension.afterEach(context);
            }
            assertTrue(values.values().stream().allMatch(Map::isEmpty));
         }
      }
   }

   @ParameterizedTest
   @CsvSource({"false,cached", "true,uncached", "false,uncached"})
   void legacyAndUncachedLoginKeepExistingCredentialResolution(boolean nativeState, String method) throws Exception {
      UiConfig config = mock(UiConfig.class);
      when(config.useStorageState()).thenReturn(nativeState);
      UiTestExtension extension = new UiTestExtension();
      ExtensionContext context = context(method, new HashMap<>());
      try (var holder = mockStatic(UiConfigHolder.class);
           var construction = mockConstruction(Credentials.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         try {
            extension.beforeEach(context);
            assertTrue(construction.constructed().isEmpty());
            LoginCredentials first = extension.resolveLoginCredentials(context, annotation(method));
            LoginCredentials second = extension.resolveLoginCredentials(context, annotation(method));
            assertNotSame(first, second);
            assertEquals(2, construction.constructed().size());
            // The default hook leaves getter evaluation at the existing login-callback stage.
            verifyNoInteractions(first, second);
         } finally {
            extension.afterEach(context);
         }
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   private static ExtensionContext context(String method, Map<ExtensionContext.Namespace, Map<Object, Object>> values)
         throws Exception {
      ExtensionContext context = mock(ExtensionContext.class);
      when(context.getTestMethod()).thenReturn(Optional.of(Methods.class.getDeclaredMethod(method)));
      Map<ExtensionContext.Namespace, ExtensionContext.Store> stores = new HashMap<>();
      when(context.getStore(any())).thenAnswer(call -> {
         ExtensionContext.Namespace namespace = call.getArgument(0);
         return stores.computeIfAbsent(namespace, key -> {
            Map<Object, Object> entries = values.computeIfAbsent(key, ignored -> new HashMap<>());
            ExtensionContext.Store store = mock(ExtensionContext.Store.class);
            when(store.get(any())).thenAnswer(get -> entries.get(get.getArgument(0)));
            when(store.get(any(), any(Class.class))).thenAnswer(get -> entries.get(get.getArgument(0)));
            doAnswer(put -> { entries.put(put.getArgument(0), put.getArgument(1)); return null; })
                  .when(store).put(any(), any());
            when(store.remove(any())).thenAnswer(remove -> entries.remove(remove.getArgument(0)));
            return store;
         });
      });
      return context;
   }

   private static AuthenticateViaUi annotation(String method) throws Exception {
      return Methods.class.getDeclaredMethod(method).getAnnotation(AuthenticateViaUi.class);
   }

   public static class Credentials implements LoginCredentials {
      public String username() { return "admin"; }
      public String password() { return "password"; }
   }

   public static class Client extends BaseLoginClient {
      @Override protected <T extends SuperUiServiceFluent<?>> void loginImpl(T ui, String username, String password) { }
      @Override protected String successfulLoginSelector() { return "#logged-in"; }
   }

   static class Methods {
      @AuthenticateViaUi(credentials = Credentials.class, type = Client.class, cacheCredentials = true)
      void cached() { }

      @AuthenticateViaUi(credentials = Credentials.class, type = Client.class, cacheCredentials = false)
      void uncached() { }
   }
}
