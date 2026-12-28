package io.cyborgcode.roa.ui.playwright.session.factory;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import io.cyborgcode.roa.ui.log.LogUi;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import io.cyborgcode.roa.ui.playwright.session.base.BrowserProvider;
import io.cyborgcode.roa.ui.playwright.session.config.SessionConfig;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Responsible for creating and configuring {@link UiSession} instances.
 *
 * <p>This class orchestrates the creation of the full Playwright session lifecycle:
 * {@link Playwright} → {@link Browser} → {@link BrowserContext} → {@link Page}.
 *
 * <p>It applies configuration from {@link SessionConfig} including headless mode,
 * browser channel, viewport, tracing, video recording, and timeouts.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class UiSessionCreator {

   private static final Pattern BASE_URL_AUTHORITY = Pattern.compile("[a-zA-Z][a-zA-Z0-9+.-]*://([^/?#\\\\]+)");

   /**
    * Creates a new {@link UiSession} using the specified configuration and browser provider.
    *
    * @param config   The session configuration.
    * @param provider The browser provider for the desired browser type.
    * @return A fully initialized {@link UiSession}.
    */
   // Cleanup partially created resources for any failure, then rethrow the same Error without recovery.
   @SuppressWarnings("java:S1181")
   public UiSession createSession(final SessionConfig config, final BrowserProvider provider) {
      LogUi.info("Creating Playwright session for browser type: '{}'", provider.getBrowserType());

      final Playwright playwright = Playwright.create();
      Browser browser = null;
      BrowserContext browserContext = null;
      try {
         browser = createBrowser(playwright, config, provider);
         final Browser.NewContextOptions contextOptions = createContextOptions(config);
         browserContext = browser.newContext(contextOptions);
         final Page page = createPage(browserContext, config);

         if (config.isEnableTracing()) {
            startTracing(browserContext);
         }

         LogUi.info("Playwright session created successfully for browser type: '{}'", provider.getBrowserType());
         return UiSession.builder()
               .playwright(playwright)
               .browser(browser)
               .browserContext(browserContext)
               .page(page)
               .build();
      } catch (RuntimeException | Error failure) {
         try {
            UiSession.builder().playwright(playwright).browser(browser)
                  .browserContext(browserContext).build().close();
         } catch (RuntimeException cleanupFailure) {
            failure.addSuppressed(cleanupFailure);
         }
         throw failure;
      }
   }

   /**
    * Creates and configures the browser instance.
    *
    * @param playwright The Playwright instance.
    * @param config     The session configuration.
    * @param provider   The browser provider.
    * @return The launched {@link Browser} instance.
    */
   private Browser createBrowser(final Playwright playwright, final SessionConfig config,
                                 final BrowserProvider provider) {
      if (config.isRemote() && config.getRemoteBrowserUrl() != null && !config.getRemoteBrowserUrl().isEmpty()) {
         LogUi.info("Connecting to remote browser at: '{}'", config.getRemoteBrowserUrl());
         return provider.getBrowserTypeInstance(playwright)
               .connect(config.getRemoteBrowserUrl());
      }

      final BrowserType.LaunchOptions options = provider.createDefaultLaunchOptions();
      provider.applyDefaultArguments(options);

      if (config.isHeadless()) {
         provider.applyHeadlessArguments(options);
      } else {
         options.setHeadless(false);
      }

      if (config.getBrowserChannel() != null && !config.getBrowserChannel().isEmpty()) {
         options.setChannel(config.getBrowserChannel());
         LogUi.info("Using browser channel: '{}'", config.getBrowserChannel());
      }

      if (config.getSlowMo() > 0) {
         options.setSlowMo(config.getSlowMo());
         LogUi.info("Slow motion enabled: {} ms", config.getSlowMo());
      }

      config.getLaunchOptionsCustomizer().accept(options);

      return provider.launch(playwright, options);
   }

   /**
    * Builds context options, applying the customizer exactly once before context creation.
    *
    * @param config The session configuration.
    * @return The resolved native options.
    */
   private Browser.NewContextOptions createContextOptions(final SessionConfig config) {
      final Browser.NewContextOptions contextOptions = new Browser.NewContextOptions()
            .setViewportSize(config.getViewportWidth(), config.getViewportHeight())
            .setIgnoreHTTPSErrors(config.isIgnoreHttpsErrors());

      if (config.getBaseUrl() != null && !config.getBaseUrl().isBlank()) {
         contextOptions.setBaseURL(config.getBaseUrl());
      }

      if (config.isRecordVideo()) {
         contextOptions.setRecordVideoDir(Paths.get(config.getVideoDir()));
         LogUi.info("Video recording enabled. Output directory: '{}'", config.getVideoDir());
      }

      Optional.ofNullable(config.getContextOptionsCustomizer()).ifPresent(customizer -> customizer.accept(contextOptions));
      validateBaseUrlPort(contextOptions.baseURL);

      return contextOptions;
   }

   private static void validateBaseUrlPort(String baseUrl) {
      if (baseUrl == null) {
         return;
      }
      var url = BASE_URL_AUTHORITY.matcher(baseUrl.strip());
      if (!url.lookingAt()) {
         return;
      }
      String authority = url.group(1);
      int portSeparator = authority.lastIndexOf(':');
      if (portSeparator <= Math.max(authority.lastIndexOf('@'), authority.lastIndexOf(']'))
            || portSeparator == authority.length() - 1) {
         return;
      }

      String port = authority.substring(portSeparator + 1);
      if (!port.matches("0*[0-9]{1,5}") || Integer.parseInt(port) > 65_535) {
         throw new IllegalArgumentException("Playwright base URL (ui.base.url or setBaseURL) must use a port from 0 to 65535.");
      }
   }

   /**
    * Creates a new page within the given browser context and applies timeout settings.
    *
    * @param browserContext The browser context.
    * @param config         The session configuration.
    * @return The created {@link Page}.
    */
   private Page createPage(final BrowserContext browserContext, final SessionConfig config) {
      final Page page = browserContext.newPage();
      page.setDefaultTimeout(config.getDefaultTimeout());
      page.setDefaultNavigationTimeout(config.getNavigationTimeout());
      return page;
   }

   /**
    * Starts tracing on the browser context for debugging purposes.
    *
    * @param browserContext The browser context on which to start tracing.
    */
   private void startTracing(final BrowserContext browserContext) {
      browserContext.tracing().start(new Tracing.StartOptions()
            .setScreenshots(true)
            .setSnapshots(true)
            .setSources(true));
      LogUi.info("Tracing enabled for browser context.");
   }

}
