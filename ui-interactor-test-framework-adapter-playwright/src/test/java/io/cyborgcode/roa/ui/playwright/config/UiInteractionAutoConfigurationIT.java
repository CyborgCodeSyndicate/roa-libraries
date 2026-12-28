package io.cyborgcode.roa.ui.playwright.config;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.Cookie;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Explicit local browser test: -Dtest=UiInteractionAutoConfigurationIT -Dplaywright.test.channel=chrome. */
class UiInteractionAutoConfigurationIT {

   @Test
   void springSettingsApplyToFirstPageWithoutLeakingToOtherSessionsOrConfigurations() {
      UiConfigCore core = mock(UiConfigCore.class);
      UiConfig playwright = mock(UiConfig.class);
      when(core.browserType()).thenReturn("CHROMIUM");
      when(core.headless()).thenReturn(true);
      when(core.baseUrl()).thenReturn("http://roa.test/default/");
      when(playwright.browserChannel()).thenReturn(System.getProperty("playwright.test.channel", ""));
      when(playwright.viewportWidth()).thenReturn(1280);
      when(playwright.viewportHeight()).thenReturn(720);
      when(playwright.defaultTimeout()).thenReturn(3000.0);
      when(playwright.navigationTimeout()).thenReturn(3000.0);

      try (var coreHolder = mockStatic(UiConfigHolderCore.class);
           var playwrightHolder = mockStatic(UiConfigHolder.class)) {
         coreHolder.when(UiConfigHolderCore::getUiConfig).thenReturn(core);
         playwrightHolder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(playwright);
         try (var customized = new AnnotationConfigApplicationContext(
                    UiInteractionAutoConfiguration.class, ContextSettings.class);
              var defaults = new AnnotationConfigApplicationContext(UiInteractionAutoConfiguration.class)) {
            ContextSettings settings = customized.getBean(ContextSettings.class);
            assertTrue(settings.observedDefaults.isEmpty());
            UiSession first = customized.getBean(UiSession.class);
            try (first;
                 UiSession second = customized.getBean(UiSession.class);
                 UiSession plain = defaults.getBean(UiSession.class)) {
               assertEquals(List.of("http://roa.test/default/", "http://roa.test/default/"), settings.observedDefaults);
               assertEquals(1, first.getBrowserContext().pages().size());
               assertEquals(1, second.getBrowserContext().pages().size());
               assertNotSame(first.getBrowserContext(), second.getBrowserContext());
               navigateWithEchoedHeader(first.getPage());
               assertEquals("http://roa.test/customized/orders", first.getPage().url());
               assertEquals("tenant-a", first.getPage().locator("body").textContent());
               assertEquals(800, first.getPage().viewportSize().width);
               first.getPage().evaluate("localStorage.setItem('tenant', 'tenant-a')");
               first.getBrowserContext().addCookies(List.of(
                     new Cookie("tenant", "tenant-a").setUrl("http://roa.test")));

               navigateWithEchoedHeader(second.getPage());
               assertEquals("tenant-a", second.getPage().locator("body").textContent());
               assertNull(second.getPage().evaluate("localStorage.getItem('tenant')"));
               assertTrue(second.getBrowserContext().cookies().isEmpty());

               navigateWithEchoedHeader(plain.getPage());
               assertEquals("http://roa.test/default/orders", plain.getPage().url());
               assertEquals("none", plain.getPage().locator("body").textContent());
               assertEquals(1280, plain.getPage().viewportSize().width);

               first.close();
               assertTrue(first.getPage().isClosed());
               assertFalse(first.getBrowser().isConnected());
               second.getPage().reload();
               assertTrue(second.getBrowser().isConnected());
               assertEquals("tenant-a", second.getPage().locator("body").textContent());
            }
            assertTrue(first.getPage().isClosed());
         }
      }
   }

   private static void navigateWithEchoedHeader(Page page) {
      page.route("**/*", route -> route.fulfill(new Route.FulfillOptions()
            .setContentType("text/html")
            .setBody("<html><body>" + route.request().headers().getOrDefault("x-test-tenant", "none")
                  + "</body></html>")));
      page.navigate("./orders");
   }

   @Configuration
   static class ContextSettings {
      private final List<String> observedDefaults = new ArrayList<>();

      @Bean("playwrightContextOptionsCustomizer")
      Consumer<Browser.NewContextOptions> contextOptions() {
         return options -> {
            observedDefaults.add(options.baseURL);
            assertEquals(1280, options.viewportSize.orElseThrow().width);
            options.setBaseURL("http://roa.test/customized/").setViewportSize(800, 600)
                  .setExtraHTTPHeaders(Map.of("X-Test-Tenant", "tenant-a"));
         };
      }
   }
}
