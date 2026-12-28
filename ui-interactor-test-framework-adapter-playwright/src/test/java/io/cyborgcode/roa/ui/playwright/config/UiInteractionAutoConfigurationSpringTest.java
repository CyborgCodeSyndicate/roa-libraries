package io.cyborgcode.roa.ui.playwright.config;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import io.cyborgcode.roa.ui.playwright.session.config.SessionConfig;
import io.cyborgcode.roa.ui.playwright.session.factory.UiSessionFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UiInteractionAutoConfigurationSpringTest {

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void optionalNamedCustomizerReachesEachLazyPrototypeSession(boolean customizerPresent) {
      UiConfigCore core = mock(UiConfigCore.class);
      UiConfig playwright = mock(UiConfig.class);
      when(core.browserType()).thenReturn("CHROMIUM");
      when(core.baseUrl()).thenReturn("https://default.test");
      when(playwright.viewportWidth()).thenReturn(1280);
      when(playwright.viewportHeight()).thenReturn(720);
      List<SessionConfig> configs = new ArrayList<>();

      try (var coreHolder = mockStatic(UiConfigHolderCore.class);
           var playwrightHolder = mockStatic(UiConfigHolder.class);
           var factory = mockStatic(UiSessionFactory.class);
           var context = new AnnotationConfigApplicationContext()) {
         coreHolder.when(UiConfigHolderCore::getUiConfig).thenReturn(core);
         playwrightHolder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(playwright);
         factory.when(() -> UiSessionFactory.createSession(eq("CHROMIUM"), any(SessionConfig.class)))
               .thenAnswer(invocation -> {
                  configs.add(invocation.getArgument(1));
                  return mock(UiSession.class);
               });
         context.register(UiInteractionAutoConfiguration.class, UnrelatedConfiguration.class);
         if (customizerPresent) {
            context.register(ContextSettings.class);
         }
         context.refresh();
         factory.verifyNoInteractions();
         if (customizerPresent) {
            assertEquals(0, context.getBean(ContextSettings.class).calls);
         }

         assertNotSame(context.getBean(UiSession.class), context.getBean(UiSession.class));
         assertEquals(2, configs.size());
         for (SessionConfig config : configs) {
            assertEquals("https://default.test", config.getBaseUrl());
            assertEquals(1280, config.getViewportWidth());
            assertEquals(720, config.getViewportHeight());
            if (customizerPresent) {
               assertNotNull(config.getContextOptionsCustomizer());
               Browser.NewContextOptions options = new Browser.NewContextOptions();
               config.getContextOptionsCustomizer().accept(options);
               assertEquals("en-GB", options.locale);
            } else {
               Browser.NewContextOptions options = new Browser.NewContextOptions();
               config.getContextOptionsCustomizer().accept(options);
               assertNull(options.locale);
            }
         }
         if (customizerPresent) {
            assertEquals(2, context.getBean(ContextSettings.class).calls);
         }
      }
   }

   @ParameterizedTest
   @CsvSource({
         "https://default.test:8443, https://custom.test:65536, true",
         "https://default.test:8443, https://custom.test:abc, true",
         "https://default.test:8443, https://[::1]:-1, true",
         "https://default.test:8443, https://custom.test:999999999999, true",
         "https://default.test:65536, https://[::1]:65535/checkout, false",
         "https://default.test:65536, https://custom.test/checkout?value=:65536, false"
   })
   void validatesTheBaseUrlPortAfterSpringOverridesIt(String configuredUrl, String overriddenUrl, boolean invalidPort) {
      UiConfigCore core = mock(UiConfigCore.class);
      UiConfig playwrightConfig = mock(UiConfig.class);
      Playwright playwright = mock(Playwright.class);
      Browser browser = mock(Browser.class);
      BrowserType chromium = mock(BrowserType.class);
      BrowserContext browserContext = mock(BrowserContext.class);
      when(core.browserType()).thenReturn("CHROMIUM");
      when(core.baseUrl()).thenReturn(configuredUrl);
      when(playwright.chromium()).thenReturn(chromium);
      when(chromium.launch(any(BrowserType.LaunchOptions.class))).thenReturn(browser);
      when(browser.newContext(any(Browser.NewContextOptions.class))).thenReturn(browserContext);
      when(browserContext.newPage()).thenReturn(mock(Page.class));

      try (var coreHolder = mockStatic(UiConfigHolderCore.class);
           var playwrightHolder = mockStatic(UiConfigHolder.class);
           var engine = mockStatic(Playwright.class);
           var spring = new AnnotationConfigApplicationContext()) {
         coreHolder.when(UiConfigHolderCore::getUiConfig).thenReturn(core);
         playwrightHolder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(playwrightConfig);
         engine.when(Playwright::create).thenReturn(playwright);
         spring.register(UiInteractionAutoConfiguration.class);
         spring.registerBean(BaseUrlOverride.class, () -> new BaseUrlOverride(overriddenUrl));
         spring.refresh();

         if (invalidPort) {
            var failure = assertThrows(BeanCreationException.class, () -> spring.getBean(UiSession.class));
            var cause = assertInstanceOf(IllegalArgumentException.class, failure.getMostSpecificCause());
            assertTrue(cause.getMessage().contains("ui.base.url"));
            assertTrue(cause.getMessage().contains("port"));
            verify(browser, never()).newContext(any());
            verify(browser).close();
            verify(playwright).close();
         } else {
            try (UiSession session = spring.getBean(UiSession.class)) {
               assertSame(browserContext, session.getBrowserContext());
               verify(browser).newContext(argThat(options -> overriddenUrl.equals(options.baseURL)));
            }
         }
      }
   }

   static class BaseUrlOverride {
      private final String baseUrl;

      BaseUrlOverride(String baseUrl) {
         this.baseUrl = baseUrl;
      }

      @Bean("playwrightContextOptionsCustomizer")
      Consumer<Browser.NewContextOptions> contextOptions() {
         return options -> options.setBaseURL(baseUrl);
      }
   }

   @Configuration
   static class ContextSettings {
      private int calls;

      @Bean("playwrightContextOptionsCustomizer")
      Consumer<Browser.NewContextOptions> contextOptions() {
         return options -> {
            calls++;
            options.setLocale("en-GB");
         };
      }
   }

   @Configuration
   static class UnrelatedConfiguration {
      @Bean
      Consumer<Browser.NewContextOptions> unrelatedCustomizer() {
         return options -> fail("An unrelated consumer must not customize Playwright sessions");
      }
   }
}
