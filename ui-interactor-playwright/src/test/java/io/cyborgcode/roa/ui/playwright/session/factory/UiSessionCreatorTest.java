package io.cyborgcode.roa.ui.playwright.session.factory;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import java.util.concurrent.atomic.AtomicBoolean;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import io.cyborgcode.roa.ui.playwright.session.base.BrowserProvider;
import io.cyborgcode.roa.ui.playwright.session.config.SessionConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UiSessionCreatorTest {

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
