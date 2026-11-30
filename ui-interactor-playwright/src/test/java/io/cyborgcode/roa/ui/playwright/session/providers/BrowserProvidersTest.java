package io.cyborgcode.roa.ui.playwright.session.providers;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import io.cyborgcode.roa.ui.playwright.session.base.BrowserProvider;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BrowserProvidersTest {

   @Test
   void chromiumUsesChromiumTypeAndAppliesContainerArguments() {
      Playwright playwright = mock(Playwright.class);
      BrowserType browserType = mock(BrowserType.class);
      Browser browser = mock(Browser.class);
      when(playwright.chromium()).thenReturn(browserType);
      BrowserProvider provider = new ChromiumBrowserProvider();
      BrowserType.LaunchOptions options = provider.createDefaultLaunchOptions();
      provider.applyDefaultArguments(options);
      provider.applyHeadlessArguments(options);
      when(browserType.launch(options)).thenReturn(browser);

      assertEquals("CHROMIUM", provider.getBrowserType());
      assertSame(browserType, provider.getBrowserTypeInstance(playwright));
      assertTrue(options.headless);
      assertTrue(options.args.contains("--no-sandbox"));
      assertSame(browser, provider.launch(playwright, options));
   }

   @Test
   void firefoxUsesFirefoxTypeWithoutChromiumArguments() {
      verifyProvider(new FirefoxBrowserProvider(), "FIREFOX", true);
   }

   @Test
   void webKitUsesWebKitTypeWithoutChromiumArguments() {
      verifyProvider(new WebKitBrowserProvider(), "WEBKIT", false);
   }

   private static void verifyProvider(BrowserProvider provider, String expectedType, boolean firefox) {
      Playwright playwright = mock(Playwright.class);
      BrowserType browserType = mock(BrowserType.class);
      Browser browser = mock(Browser.class);
      if (firefox) {
         when(playwright.firefox()).thenReturn(browserType);
      } else {
         when(playwright.webkit()).thenReturn(browserType);
      }
      BrowserType.LaunchOptions options = provider.createDefaultLaunchOptions();
      provider.applyDefaultArguments(options);
      provider.applyHeadlessArguments(options);
      when(browserType.launch(options)).thenReturn(browser);

      assertEquals(expectedType, provider.getBrowserType());
      assertSame(browserType, provider.getBrowserTypeInstance(playwright));
      assertTrue(options.headless);
      assertNull(options.args);
      assertSame(browser, provider.launch(playwright, options));
   }
}
