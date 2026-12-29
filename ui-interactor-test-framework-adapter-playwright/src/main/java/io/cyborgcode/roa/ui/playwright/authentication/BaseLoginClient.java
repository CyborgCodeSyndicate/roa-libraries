package io.cyborgcode.roa.ui.playwright.authentication;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.Cookie;
import io.cyborgcode.roa.ui.authentication.BaseLoginClientCore;
import io.cyborgcode.roa.ui.authentication.LoginKey;
import io.cyborgcode.roa.ui.authentication.SessionInfo;
import io.cyborgcode.roa.ui.exceptions.AuthenticationUiException;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.SuperUiServiceFluentCore;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluentCore;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;
import static io.cyborgcode.roa.ui.config.UiConfigHolderCore.getUiConfig;

/**
 * Abstract base class for Playwright-based UI authentication clients.
 *
 * <p>This class provides the Playwright-specific implementations for capturing and restoring
 * browser session data (cookies and local storage) through the {@link com.microsoft.playwright.BrowserContext}
 * and {@link Page} APIs. Subclasses must implement {@link #loginImpl} to define the actual login
 * interaction and {@link #successfulLoginSelector()} to provide a CSS selector that indicates
 * a successful login.
 *
 * <p>Unlike the Selenium adapter, Playwright captures cookies as plain data objects, so the
 * original session does not need to remain alive for caching purposes. The
 * {@link #markDriverAsKept(SuperUiServiceFluentCore)} method is therefore a no-op.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public abstract class BaseLoginClient extends BaseLoginClientCore<List<Cookie>, PwBy, Page, PwElement> {

   @Override
   protected boolean usePerIdentityAuthenticationLock() {
      return getPlaywrightConfig().useStorageState();
   }

   @Override
   protected LoginKey createLoginKey(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService,
                                    String username, String password) {
      if (!getPlaywrightConfig().useStorageState()) {
         return super.createLoginKey(uiService, username, password);
      }
      BrowserContext context = getPage(uiService).context();
      LoginKey key = scopedLoginKey(context, username, password);
      AuthenticationStateSetup.validateIdentity(context, key);
      return key;
   }

   /**
    * Looks up an in-memory login using the scope of the browser context that signed in.
    * Legacy mode uses the existing unscoped key. A missing entry returns an empty result.
    *
    * @param context the browser context used for the login
    * @param username the login username
    * @param password the login password, or null for a passwordless login
    * @return the cached session, if present
    */
   public Optional<SessionInfo<List<Cookie>>> getAuthentication(BrowserContext context, String username, String password) {
      Objects.requireNonNull(context, "context");
      LoginKey loginKey = getPlaywrightConfig().useStorageState()
            ? scopedLoginKey(context, username, password) : key(username, password, null);
      return getAuthentication(loginKey);
   }

   private LoginKey scopedLoginKey(BrowserContext context, String username, String password) {
      return key(username, password, AuthenticationStateSetup.scopeFor(context, getUiConfig().baseUrl()));
   }

   LoginKey key(String username, String password, String scope) {
      return new LoginKey(username, password, getClass(), scope);
   }

   SessionInfo<List<Cookie>> lookup(LoginKey key) {
      return cachedOrLoad(key);
   }

   private Path stateDirectory() {
      String directory = getPlaywrightConfig().authenticationStateDirectory();
      return directory == null || directory.isBlank() ? null : Path.of(directory);
   }

   @Override
   protected SessionInfo<List<Cookie>> loadSessionInfo(LoginKey key) {
      Path directory = stateDirectory();
      return getPlaywrightConfig().useStorageState() && directory != null
            ? AuthenticationStateFiles.read(directory, key) : null;
   }

   @Override
   protected SessionInfo<List<Cookie>> prepareSessionInfoForPersistence(SessionInfo<List<Cookie>> session) {
      return getPlaywrightConfig().useStorageState() && session.getStorageState() != null && stateDirectory() != null
            ? AuthenticationStateFiles.prepareWrite(session) : session;
   }

   @Override
   protected void saveSessionInfo(LoginKey key, SessionInfo<List<Cookie>> session) {
      Path directory = stateDirectory();
      if (getPlaywrightConfig().useStorageState() && directory != null && session.getStorageState() != null) {
         AuthenticationStateFiles.write(directory, key, session);
      }
   }

   @Override
   protected SessionInfo<List<Cookie>> invalidateStoredAuthentication(LoginKey key, SessionInfo<List<Cookie>> rejected) {
      Path directory = stateDirectory();
      return directory != null && getPlaywrightConfig().useStorageState()
            ? AuthenticationStateFiles.deleteOrReadReplacement(directory, key, rejected)
            : super.invalidateStoredAuthentication(key, rejected);
   }

   @Override
   protected void beforeFreshLoginOnCacheMiss(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService) {
      if (getPlaywrightConfig().useStorageState()) {
         BrowserContext context = getPage(uiService).context();
         AuthenticationStateSetup.clearPreloadedSnapshot(context, () -> resetRejectedAuthentication(uiService));
      }
   }

   @Override
   protected boolean shouldRefreshAuthentication(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService,
                                                 Exception verificationFailure) {
      return getPlaywrightConfig().useStorageState() && getPlaywrightConfig().reloginOnRejectedState()
            && verificationFailure instanceof TimeoutError && isAuthenticationRejected(uiService);
   }

   /** Override for application-specific positive rejection detection; absence of success alone is insufficient. */
   protected boolean isAuthenticationRejected(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService) {
      String selector = getPlaywrightConfig().authenticationRejectedSelector();
      return selector != null && !selector.isBlank() && getPage(uiService).locator(selector).isVisible();
   }

   @Override
   protected void resetRejectedAuthentication(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService) {
      try {
         restoreStorageState(getPage(uiService), "{\"cookies\":[],\"origins\":[]}");
      } catch (IOException e) {
         throw new AuthenticationUiException("Could not clear rejected authentication state", e);
      }
   }

   /**
    * Adds an optional native snapshot to the same cache entry used by existing
    * login clients. Legacy getters remain populated for callers using them.
    */
   @Override
   protected SessionInfo<List<Cookie>> captureSessionInfo(
         SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService) {
      SessionInfo<List<Cookie>> session = super.captureSessionInfo(uiService);
      if (!getPlaywrightConfig().useStorageState()) {
         return session;
      }
      String storageState = getPage(uiService).context().storageState(new BrowserContext.StorageStateOptions()
            .setIndexedDB(getPlaywrightConfig().includeIndexedDbInStorageState()));
      return new SessionInfo<>(session.getCookies(), session.getLocalStorage(), storageState);
   }

   /**
    * Restores a native snapshot when enabled, otherwise retains the legacy path.
    * The page is parked on about:blank while context storage is replaced, then
    * navigated to the cached URL before the core verifies successful login.
    * This keeps existing services bound to their original page and context.
    */
   @Override
   protected void restoreSessionInfo(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService,
                                     SessionInfo<List<Cookie>> session, String urlAfterLogging) {
      if (!getPlaywrightConfig().useStorageState() || session.getStorageState() == null) {
         super.restoreSessionInfo(uiService, session, urlAfterLogging);
         return;
      }
      try {
         Page page = getPage(uiService);
         if (!AuthenticationStateSetup.consume(page.context(), session.getStorageState())) {
            restoreStorageState(page, session.getStorageState());
         }
      } catch (IOException e) {
         throw new AuthenticationUiException("Could not restore native authentication state", e);
      }
      navigateTo(uiService, urlAfterLogging);
   }

   // The installed Java API accepts a Path for setStorageState. This temporary
   // bridge is always deleted; it is not persistent authentication-file reuse.
   // Preserve the original failure if deleting the temporary file also fails.
   @SuppressWarnings("java:S1181")
   private void restoreStorageState(Page page, String storageState) throws IOException {
      Path temporaryState = Files.createTempFile("roa-auth-state-", ".json");
      try {
         Files.writeString(temporaryState, storageState);
         page.navigate("about:blank");
         page.context().setStorageState(temporaryState);
      } catch (IOException | RuntimeException | Error failure) {
         try {
            Files.deleteIfExists(temporaryState);
         } catch (IOException cleanupFailure) {
            failure.addSuppressed(cleanupFailure);
         }
         throw failure;
      }
      Files.deleteIfExists(temporaryState);
   }

   /**
    * JavaScript expression to capture local storage as a JSON string.
    */
   private static final String GET_LOCAL_STORAGE = "JSON.stringify(window.localStorage)";

   /**
    * JavaScript function to restore local storage from a JSON string argument.
    */
   private static final String UPDATE_LOCAL_STORAGE =
         "json => { let data = JSON.parse(json); for (let key in data) {"
               + " window.localStorage.setItem(key, data[key]); } }";


   @Override
   protected <T extends UiServiceFluentCore<PwBy, Page, PwElement, ?>> void loginImpl(T uiService, String username, String password) {
      loginImpl(((SuperUiServiceFluent<?>) uiService), username, password);
   }

   // Intentional typed overload: the core override above delegates to this Playwright extension point.
   @SuppressWarnings("java:S2177")
   protected abstract <T extends SuperUiServiceFluent<?>> void loginImpl(T uiService, String username, String password);
   /**
    * Waits for the element identified by {@link #successfulLoginSelector()} to appear on the page,
    * indicating a successful login.
    *
    * @param uiService The UI service used for browser interactions.
    */
   @Override
   protected void waitForSuccessfulLogin(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService) {
      getPage(uiService).waitForSelector(successfulLoginSelector());
   }

   /**
    * Retrieves the current URL from the Playwright page.
    *
    * @param uiService The UI service used for browser interactions.
    * @return The current browser URL.
    */
   @Override
   protected String getCurrentUrl(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService) {
      return getPage(uiService).url();
   }

   /**
    * Captures all cookies from the current browser context.
    *
    * @param uiService The UI service used for browser interactions.
    * @return A list of cookies from the current browser context.
    */
   @Override
   protected List<Cookie> captureCookies(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService) {
      return getPage(uiService).context().cookies();
   }

   /**
    * Captures local storage data from the current page as a JSON string.
    *
    * @param uiService The UI service used for browser interactions.
    * @return The JSON representation of local storage data.
    */
   @Override
   protected String captureLocalStorage(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService) {
      return (String) getPage(uiService).evaluate(GET_LOCAL_STORAGE);
   }

   /**
    * Clears all cookies from the current browser context.
    *
    * @param uiService The UI service used for browser interactions.
    */
   @Override
   protected void clearCookies(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService) {
      getPage(uiService).context().clearCookies();
   }

   /**
    * Restores previously captured cookies into the current browser context.
    *
    * @param uiService The UI service used for browser interactions.
    * @param cookies   The list of cookies to restore.
    */
   @Override
   protected void restoreCookies(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService, List<Cookie> cookies) {
      getPage(uiService).context().addCookies(cookies);
   }

   /**
    * Restores local storage data into the current page by evaluating JavaScript.
    *
    * @param uiService        The UI service used for browser interactions.
    * @param localStorageJson The JSON representation of local storage data to restore.
    */
   @Override
   protected void restoreLocalStorage(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService, String localStorageJson) {
      getPage(uiService).evaluate(UPDATE_LOCAL_STORAGE, localStorageJson);
   }

   /**
    * Navigates the Playwright page to the specified URL.
    *
    * @param uiService The UI service used for browser interactions.
    * @param url       The URL to navigate to.
    */
   @Override
   protected void navigateTo(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService, String url) {
      getPage(uiService).navigate(url);
   }

   /**
    * No-op for Playwright.
    *
    * <p>Unlike Selenium, Playwright captures cookies as plain data objects through the
    * {@link com.microsoft.playwright.BrowserContext} API, so the original session does not
    * need to remain alive for other sessions to reuse the cached credentials.
    *
    * @param uiService The UI service used for browser interactions.
    */
   @Override
   protected void markDriverAsKept(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService) {
      // No-op: Playwright cookies are captured as data; session does not need to stay alive.
   }


   /**
    * Provides a CSS selector for an element that indicates a successful login.
    *
    * <p>This method should return a selector that identifies an element which only
    * appears after a successful login, such as a dashboard element or a user profile menu.
    *
    * @return A CSS selector string for the post-login verification element.
    */
   protected abstract String successfulLoginSelector();


   /**
    * Extracts the Playwright {@link Page} from the UI service.
    *
    * @param uiService The UI service whose driver is a Playwright {@link Page}.
    * @return The Playwright {@link Page} instance.
    */
   private Page getPage(SuperUiServiceFluentCore<PwBy, Page, PwElement, ?> uiService) {
      return uiService.getDriver();
   }

}
