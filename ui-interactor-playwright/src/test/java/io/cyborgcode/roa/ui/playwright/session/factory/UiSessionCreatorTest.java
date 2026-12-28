package io.cyborgcode.roa.ui.playwright.session.factory;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.options.ClientCertificate;
import com.microsoft.playwright.options.HttpCredentials;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import io.cyborgcode.roa.ui.playwright.session.base.BrowserProvider;
import io.cyborgcode.roa.ui.playwright.session.config.SessionConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UiSessionCreatorTest {

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void contextCustomizerOverridesDefaultsBeforeContextAndPageCreation(boolean remote) {
      Playwright playwright = mock(Playwright.class);
      BrowserType browserType = mock(BrowserType.class);
      Browser browser = mock(Browser.class);
      BrowserContext context = mock(BrowserContext.class);
      Page page = mock(Page.class);
      BrowserProvider provider = mock(BrowserProvider.class);
      when(provider.createDefaultLaunchOptions()).thenReturn(new BrowserType.LaunchOptions());
      when(provider.launch(eq(playwright), any())).thenReturn(browser);
      when(provider.getBrowserTypeInstance(playwright)).thenReturn(browserType);
      when(browserType.connect("ws://browser.test")).thenReturn(browser);
      when(browser.newContext(any())).thenReturn(context);
      when(context.newPage()).thenReturn(page);
      ClientCertificate certificate = new ClientCertificate("https://app.test")
            .setPfxPath(Path.of("client.pfx"));
      AtomicBoolean customized = new AtomicBoolean();
      SessionConfig config = SessionConfig.builder().remote(remote).remoteBrowserUrl("ws://browser.test")
            .baseUrl("https://default.test").viewportWidth(1280).viewportHeight(720)
            .recordVideo(true).videoDir("test-videos")
            .contextOptionsCustomizer(options -> {
               verify(browser, never()).newContext(any());
               verify(context, never()).newPage();
               assertEquals("https://default.test", options.baseURL);
               assertEquals(1280, options.viewportSize.orElseThrow().width);
               assertEquals(720, options.viewportSize.orElseThrow().height);
               assertFalse(options.ignoreHTTPSErrors);
               assertEquals(Path.of("test-videos"), options.recordVideoDir);
               options.setBaseURL("https://app.test").setViewportSize(800, 600).setOffline(true)
                     .setIgnoreHTTPSErrors(true).setRecordVideoDir(Path.of("override-videos"))
                     .setExtraHTTPHeaders(Map.of("X-Tenant", "tenant-a"))
                     .setHttpCredentials("http-user", "http-password")
                     .setPermissions(List.of("geolocation"))
                     .setClientCertificates(List.of(certificate));
               assertTrue(customized.compareAndSet(false, true), "Customizer must run exactly once");
            }).build();
      when(browser.newContext(any())).thenAnswer(invocation -> {
         assertTrue(customized.get());
         Browser.NewContextOptions options = invocation.getArgument(0);
         assertEquals("https://app.test", options.baseURL);
         assertTrue(options.offline);
         assertEquals(800, options.viewportSize.orElseThrow().width);
         assertEquals(600, options.viewportSize.orElseThrow().height);
         assertTrue(options.ignoreHTTPSErrors);
         assertEquals(Path.of("override-videos"), options.recordVideoDir);
         assertEquals(Map.of("X-Tenant", "tenant-a"), options.extraHTTPHeaders);
         HttpCredentials credentials = assertInstanceOf(HttpCredentials.class, options.httpCredentials);
         assertEquals("http-user", credentials.username);
         assertEquals("http-password", credentials.password);
         assertEquals(List.of("geolocation"), options.permissions);
         assertEquals(List.of(certificate), options.clientCertificates);
         return context;
      });

      try (var factory = mockStatic(Playwright.class)) {
         factory.when(Playwright::create).thenReturn(playwright);
         try (UiSession session = new UiSessionCreator().createSession(config, provider)) {
            assertSame(page, session.getPage());
            var order = inOrder(browser, context);
            order.verify(browser).newContext(any());
            order.verify(context).newPage();
         }
      }
      verify(provider, times(remote ? 0 : 1)).launch(eq(playwright), any());
      verify(browserType, times(remote ? 1 : 0)).connect("ws://browser.test");
   }

   @ParameterizedTest
   @NullAndEmptySource
   @ValueSource(strings = {"   "})
   void absentBaseUrlAndCustomizerPreserveDefaults(String baseUrl) {
      Playwright playwright = mock(Playwright.class);
      Browser browser = mock(Browser.class);
      BrowserContext context = mock(BrowserContext.class);
      BrowserProvider provider = mock(BrowserProvider.class);
      when(provider.createDefaultLaunchOptions()).thenReturn(new BrowserType.LaunchOptions());
      when(provider.launch(eq(playwright), any())).thenReturn(browser);
      when(context.newPage()).thenReturn(mock(Page.class));
      when(browser.newContext(any())).thenAnswer(invocation -> {
         Browser.NewContextOptions options = invocation.getArgument(0);
         assertNull(options.baseURL);
         assertEquals(1920, options.viewportSize.orElseThrow().width);
         assertEquals(1080, options.viewportSize.orElseThrow().height);
         assertFalse(options.ignoreHTTPSErrors);
         assertNull(options.recordVideoDir);
         assertNull(options.extraHTTPHeaders);
         assertNull(options.permissions);
         return context;
      });
      SessionConfig config = SessionConfig.builder().baseUrl(baseUrl).contextOptionsCustomizer(null).build();
      assertEquals("", SessionConfig.builder().build().getBaseUrl());

      try (var factory = mockStatic(Playwright.class)) {
         factory.when(Playwright::create).thenReturn(playwright);
         new UiSessionCreator().createSession(config, provider).close();
      }
   }

   @Test
   void reusingSessionConfigCreatesFreshContextOptions() {
      Playwright playwright = mock(Playwright.class);
      Browser browser = mock(Browser.class);
      BrowserContext context = mock(BrowserContext.class);
      BrowserProvider provider = mock(BrowserProvider.class);
      when(provider.createDefaultLaunchOptions()).thenReturn(new BrowserType.LaunchOptions());
      when(provider.launch(eq(playwright), any())).thenReturn(browser);
      when(browser.newContext(any())).thenReturn(context);
      when(context.newPage()).thenReturn(mock(Page.class));
      List<Browser.NewContextOptions> seen = new ArrayList<>();
      SessionConfig config = SessionConfig.builder().baseUrl("https://default.test")
            .contextOptionsCustomizer(options -> {
               assertEquals("https://default.test", options.baseURL);
               assertNull(options.extraHTTPHeaders);
               seen.add(options);
               if (seen.size() == 1) {
                  options.setBaseURL("https://first.test").setExtraHTTPHeaders(Map.of("X-Tenant", "a"));
               }
            }).build();
      try (var factory = mockStatic(Playwright.class)) {
         factory.when(Playwright::create).thenReturn(playwright);
         UiSessionCreator creator = new UiSessionCreator();
         creator.createSession(config, provider).close();
         creator.createSession(config, provider).close();
      }
      assertEquals(2, seen.size());
      assertNotSame(seen.get(0), seen.get(1));
      assertEquals("https://default.test", seen.get(1).baseURL);
      assertNull(seen.get(1).extraHTTPHeaders);
   }

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void releasesBrowserAndRuntimeIfCustomizerOrContextCreationFails(boolean failInCustomizer) {
      Playwright playwright = mock(Playwright.class);
      Browser browser = mock(Browser.class);
      BrowserProvider provider = mock(BrowserProvider.class);
      when(provider.createDefaultLaunchOptions()).thenReturn(new BrowserType.LaunchOptions());
      when(provider.launch(eq(playwright), any())).thenReturn(browser);
      RuntimeException failure = new RuntimeException("context configuration failed");
      if (!failInCustomizer) {
         when(browser.newContext(any())).thenThrow(failure);
      }
      SessionConfig config = SessionConfig.builder().contextOptionsCustomizer(options -> {
         if (failInCustomizer) {
            throw failure;
         }
      }).build();
      try (var factory = mockStatic(Playwright.class)) {
         factory.when(Playwright::create).thenReturn(playwright);
         assertSame(failure, assertThrows(RuntimeException.class,
               () -> new UiSessionCreator().createSession(config, provider)));
      }
      verify(browser, times(failInCustomizer ? 0 : 1)).newContext(any());
      var order = inOrder(browser, playwright);
      order.verify(browser).close();
      order.verify(playwright).close();
   }

   @Test
   void remoteSessionConnectsWithoutLaunchingAndStartsTracing() {
      Playwright playwright = mock(Playwright.class);
      BrowserType browserType = mock(BrowserType.class);
      Browser browser = mock(Browser.class);
      BrowserContext context = mock(BrowserContext.class);
      Page page = mock(Page.class);
      Tracing tracing = mock(Tracing.class);
      BrowserProvider provider = mock(BrowserProvider.class);
      when(provider.getBrowserTypeInstance(playwright)).thenReturn(browserType);
      when(browserType.connect("ws://browser.test")).thenReturn(browser);
      when(browser.newContext(any())).thenReturn(context);
      when(context.newPage()).thenReturn(page);
      when(context.tracing()).thenReturn(tracing);
      SessionConfig config = SessionConfig.builder().remote(true).remoteBrowserUrl("ws://browser.test")
            .enableTracing(true).recordVideo(true).videoDir("videos").defaultTimeout(1200)
            .navigationTimeout(2400).build();

      try (var factory = mockStatic(Playwright.class)) {
         factory.when(Playwright::create).thenReturn(playwright);
         UiSession session = new UiSessionCreator().createSession(config, provider);

         assertSame(page, session.getPage());
         verify(provider, never()).launch(any(), any());
         verify(tracing).start(any(Tracing.StartOptions.class));
         verify(page).setDefaultTimeout(1200);
         verify(page).setDefaultNavigationTimeout(2400);
      }
   }

   @Test
   void localSessionAppliesLaunchCustomizerAndHeadlessMode() {
      Playwright playwright = mock(Playwright.class);
      Browser browser = mock(Browser.class);
      BrowserContext context = mock(BrowserContext.class);
      BrowserProvider provider = mock(BrowserProvider.class);
      when(provider.createDefaultLaunchOptions()).thenReturn(new BrowserType.LaunchOptions());
      when(provider.launch(eq(playwright), any())).thenReturn(browser);
      when(browser.newContext(any())).thenReturn(context);
      when(context.newPage()).thenReturn(mock(Page.class));
      AtomicBoolean customized = new AtomicBoolean();
      SessionConfig config = SessionConfig.builder().headless(true).browserChannel("chrome")
            .slowMo(50).launchOptionsCustomizer(options -> customized.set(true)).build();

      try (var factory = mockStatic(Playwright.class)) {
         factory.when(Playwright::create).thenReturn(playwright);
         new UiSessionCreator().createSession(config, provider);
      }

      assertTrue(customized.get());
      verify(provider).applyDefaultArguments(any(BrowserType.LaunchOptions.class));
      verify(provider).applyHeadlessArguments(any(BrowserType.LaunchOptions.class));
      verify(provider).launch(eq(playwright), any(BrowserType.LaunchOptions.class));
   }

   @Test
   void successfulCreationTransfersAllResourcesToTheSession() {
      Playwright playwright = mock(Playwright.class);
      Browser browser = mock(Browser.class);
      BrowserContext context = mock(BrowserContext.class);
      Page page = mock(Page.class);
      BrowserProvider provider = mock(BrowserProvider.class);
      when(provider.createDefaultLaunchOptions()).thenReturn(new BrowserType.LaunchOptions());
      when(provider.launch(eq(playwright), any())).thenReturn(browser);
      when(browser.newContext(any())).thenReturn(context);
      when(context.newPage()).thenReturn(page);

      try (var factory = mockStatic(Playwright.class)) {
         factory.when(Playwright::create).thenReturn(playwright);
         UiSession session = new UiSessionCreator().createSession(SessionConfig.builder().build(), provider);

         assertSame(playwright, session.getPlaywright());
         assertSame(browser, session.getBrowser());
         assertSame(context, session.getBrowserContext());
         assertSame(page, session.getPage());
         session.close();
         var order = inOrder(context, browser, playwright);
         order.verify(context).close();
         order.verify(browser).close();
         order.verify(playwright).close();
      }
   }

   @Test
   void releasesRuntimeIfBrowserLaunchFails() {
      Playwright playwright = mock(Playwright.class);
      BrowserProvider provider = mock(BrowserProvider.class);
      when(provider.createDefaultLaunchOptions()).thenReturn(new BrowserType.LaunchOptions());
      RuntimeException failure = new RuntimeException("launch failed");
      when(provider.launch(eq(playwright), any())).thenThrow(failure);
      try (var factory = mockStatic(Playwright.class)) {
         factory.when(Playwright::create).thenReturn(playwright);
         UiSessionCreator creator = new UiSessionCreator();
         SessionConfig config = SessionConfig.builder().build();
         assertSame(failure, assertThrows(RuntimeException.class,
               () -> creator.createSession(config, provider)));
         verify(playwright).close();
      }
   }

   @Test
   void releasesAllCreatedResourcesIfPageCreationFails() {
      Playwright playwright = mock(Playwright.class);
      Browser browser = mock(Browser.class);
      BrowserContext context = mock(BrowserContext.class);
      BrowserProvider provider = mock(BrowserProvider.class);
      when(provider.createDefaultLaunchOptions()).thenReturn(new BrowserType.LaunchOptions());
      when(provider.launch(eq(playwright), any())).thenReturn(browser);
      when(browser.newContext(any())).thenReturn(context);
      RuntimeException failure = new RuntimeException("page creation failed");
      when(context.newPage()).thenThrow(failure);
      try (var factory = mockStatic(Playwright.class)) {
         factory.when(Playwright::create).thenReturn(playwright);
         UiSessionCreator creator = new UiSessionCreator();
         SessionConfig config = SessionConfig.builder().build();
         assertSame(failure, assertThrows(RuntimeException.class,
               () -> creator.createSession(config, provider)));
         var order = inOrder(context, browser, playwright);
         order.verify(context).close();
         order.verify(browser).close();
         order.verify(playwright).close();
      }
   }

   @Test
   void preservesCreationFailureWhenCleanupAlsoFails() {
      Playwright playwright = mock(Playwright.class);
      Browser browser = mock(Browser.class);
      BrowserContext context = mock(BrowserContext.class);
      BrowserProvider provider = mock(BrowserProvider.class);
      RuntimeException creationFailure = new RuntimeException("page creation failed");
      RuntimeException cleanupFailure = new RuntimeException("context close failed");
      when(provider.createDefaultLaunchOptions()).thenReturn(new BrowserType.LaunchOptions());
      when(provider.launch(eq(playwright), any())).thenReturn(browser);
      when(browser.newContext(any())).thenReturn(context);
      when(context.newPage()).thenThrow(creationFailure);
      doThrow(cleanupFailure).when(context).close();

      try (var factory = mockStatic(Playwright.class)) {
         factory.when(Playwright::create).thenReturn(playwright);

         UiSessionCreator creator = new UiSessionCreator();
         SessionConfig config = SessionConfig.builder().build();
         assertSame(creationFailure, assertThrows(RuntimeException.class,
               () -> creator.createSession(config, provider)));
      }

      assertArrayEquals(new Throwable[] {cleanupFailure}, creationFailure.getSuppressed());
      verify(browser).close();
      verify(playwright).close();
   }
}
