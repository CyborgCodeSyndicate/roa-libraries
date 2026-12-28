package io.cyborgcode.roa.ui.playwright.session.config;

import com.microsoft.playwright.Browser;
import java.util.function.Consumer;
import lombok.Builder;
import lombok.Getter;

/**
 * Immutable configuration class for Playwright browser sessions.
 *
 * <p>This class encapsulates all the settings needed to create and configure
 * a Playwright {@code Browser}, {@code BrowserContext}, and {@code Page}.
 *
 * <p>Instances are created using the builder pattern provided by Lombok's {@link Builder}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Getter
@Builder
public class SessionConfig {

   /**
    * The browser channel to use (e.g., "chrome", "msedge").
    * When empty, the default Playwright-bundled browser is used.
    */
   @Builder.Default
   private final String browserChannel = "";

   /**
    * Whether to run the browser in headless mode.
    */
   @Builder.Default
   private final boolean headless = false;

   /**
    * Whether to connect to a remote browser instance.
    */
   @Builder.Default
   private final boolean remote = false;

   /**
    * The WebSocket URL for connecting to a remote browser.
    */
   @Builder.Default
   private final String remoteBrowserUrl = "";

   /**
    * Whether to enable tracing for the browser context.
    */
   @Builder.Default
   private final boolean enableTracing = false;

   /**
    * The directory where trace files are stored.
    */
   @Builder.Default
   private final String traceDir = "traces";

   /**
    * Whether to record video of the browser session.
    */
   @Builder.Default
   private final boolean recordVideo = false;

   /**
    * The directory where video recordings are stored.
    */
   @Builder.Default
   private final String videoDir = "videos";

   /**
    * The viewport width in pixels.
    */
   @Builder.Default
   private final int viewportWidth = 1920;

   /**
    * The viewport height in pixels.
    */
   @Builder.Default
   private final int viewportHeight = 1080;

   /**
    * The slow motion delay in milliseconds.
    */
   @Builder.Default
   private final double slowMo = 0;

   /**
    * Whether to ignore HTTPS errors.
    */
   @Builder.Default
   private final boolean ignoreHttpsErrors = false;

   /**
    * Base URL used by Playwright to resolve relative navigation and URL matching.
    * Null or blank leaves Playwright's base URL unset. The Spring adapter supplies
    * the existing {@code ui.base.url}; direct builder usage does not load properties.
    */
   @Builder.Default
   private final String baseUrl = "";

   /**
    * Optional customizer applied to fresh context options after ROA defaults and
    * before context creation (and therefore before its first page is created).
    * Explicit settings win over defaults; maps and lists follow Playwright's
    * replacement semantics. Null means no customization. This does not customize
    * browser launch options. Create mutable option values inside the callback
    * when reusing this configuration across sessions.
    */
   private final Consumer<Browser.NewContextOptions> contextOptionsCustomizer;

   /**
    * The default timeout for Playwright actions in milliseconds.
    */
   @Builder.Default
   private final double defaultTimeout = 30000;

   /**
    * The navigation timeout in milliseconds.
    */
   @Builder.Default
   private final double navigationTimeout = 30000;

   /**
    * Optional customizer for the browser launch options.
    * Allows users to apply additional configuration beyond what is provided here.
    */
   @Builder.Default
   private final Consumer<Object> launchOptionsCustomizer = options -> { };

}
