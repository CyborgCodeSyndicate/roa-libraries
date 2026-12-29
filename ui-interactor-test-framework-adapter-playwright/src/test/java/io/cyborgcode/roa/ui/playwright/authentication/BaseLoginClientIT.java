package io.cyborgcode.roa.ui.playwright.authentication;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.Cookie;
import io.cyborgcode.roa.ui.authentication.LoginKey;
import io.cyborgcode.roa.ui.authentication.SessionInfo;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.playwright.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Explicit local browser tests: -Dtest=BaseLoginClientIT -Dplaywright.test.channel=chrome. */
class BaseLoginClientIT {

   private static final String APP = "http://app.roa.test/account";
   private static final String IDENTITY = "http://identity.roa.test/account";
   private static Playwright playwright;
   private static Browser browser;

   @BeforeAll
   static void startBrowser() {
      playwright = Playwright.create(new Playwright.CreateOptions()
            .setEnv(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1")));
      BrowserType.LaunchOptions options = new BrowserType.LaunchOptions().setHeadless(true);
      String channel = System.getProperty("playwright.test.channel", "");
      if (!channel.isBlank()) {
         options.setChannel(channel);
      }
      browser = playwright.chromium().launch(options);
   }

   @AfterAll
   static void stopBrowser() {
      try {
         if (browser != null) {
            browser.close();
         }
      } finally {
         if (playwright != null) {
            playwright.close();
         }
      }
   }

   @ParameterizedTest
   @CsvSource({"false,false", "true,false", "true,true"})
   void reusesLoginInIsolatedContextsAfterOriginalCloses(boolean nativeState, boolean indexedDb) {
      UiConfig config = mock(UiConfig.class);
      when(config.useStorageState()).thenReturn(nativeState);
      when(config.includeIndexedDbInStorageState()).thenReturn(indexedDb);
      String username = "user-" + UUID.randomUUID();
      FixtureLoginClient firstClient = new FixtureLoginClient();

      try (var holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
         UiSession first = newSession();
         try (first) {
            firstClient.login(service(first.getPage()), username, "test-password", true);
            assertEquals(1, firstClient.logins);
            SessionInfo<List<Cookie>> cached = firstClient.getAuthentication(
                  firstClient.createLoginKey(service(first.getPage()), username, "test-password")).orElseThrow();
            assertEquals(nativeState, cached.getStorageState() != null);
            assertFalse(cached.getCookies().isEmpty());
            assertTrue(cached.getLocalStorage().contains(username));
         }
         assertTrue(first.getPage().isClosed());

         UiSession second = newSession();
         try (second) {
            Page page = second.getPage();
            page.navigate(APP);
            page.evaluate("localStorage.setItem('stale', 'old-data')");
            second.getBrowserContext().addCookies(List.of(new Cookie("stale", "old-data").setUrl(APP)));
            FixtureLoginClient restoredClient = new FixtureLoginClient();
            restoredClient.login(service(page), username, "test-password", true);
            assertEquals(0, restoredClient.logins);
            assertSame(page, second.getPage());
            assertEquals(1, second.getBrowserContext().pages().size());
            assertEquals(username, page.locator("#logged-in").textContent());
            assertTrue(second.getBrowserContext().cookies().stream()
                  .anyMatch(cookie -> "session".equals(cookie.name) && username.equals(cookie.value)));
            assertTrue(second.getBrowserContext().cookies().stream().noneMatch(cookie -> "stale".equals(cookie.name)));
            if (nativeState) {
               assertNull(page.evaluate("localStorage.getItem('stale')"));
            }

            for (String url : List.of(APP, IDENTITY)) {
               page.navigate(url);
               boolean shouldRestore = nativeState || APP.equals(url);
               assertEquals(shouldRestore ? username : null, page.evaluate("localStorage.getItem('user')"));
               assertEquals(indexedDb ? username : null, readIndexedDb(page));
            }

            page.navigate(APP);
            page.evaluate("localStorage.setItem('user', 'changed-in-second-test')");
            try (UiSession third = newSession()) {
               new FixtureLoginClient().login(service(third.getPage()), username, "test-password", true);
               assertEquals(username, third.getPage().locator("#logged-in").textContent());
               assertEquals("changed-in-second-test", page.evaluate("localStorage.getItem('user')"));
               assertNotSame(second.getBrowserContext(), third.getBrowserContext());
            }
            assertFalse(page.isClosed());
         }
         assertTrue(second.getPage().isClosed());
      }
   }

   private static UiSession newSession() {
      var context = browser.newContext();
      context.route("**/*", route -> route.fulfill(new Route.FulfillOptions().setContentType("text/html").setBody("""
            <html><body><script>
            if (localStorage.getItem('user')) {
               const marker = document.createElement('div');
               marker.id = 'logged-in'; marker.textContent = localStorage.getItem('user');
               document.body.append(marker);
            }
            </script></body></html>
            """)));
      Page page = context.newPage();
      page.setDefaultTimeout(3000);
      return UiSession.builder().browserContext(context).page(page).build();
   }

   private static SuperUiServiceFluent<?> service(Page page) {
      SuperUiServiceFluent<?> service = mock(SuperUiServiceFluent.class);
      when(service.getDriver()).thenReturn(page);
      return service;
   }

   private static Object readIndexedDb(Page page) {
      return page.evaluate("""
            () => new Promise((resolve, reject) => {
               const open = indexedDB.open('auth-db', 1);
               open.onerror = () => reject(open.error);
               open.onsuccess = () => {
                  const db = open.result;
                  if (!db.objectStoreNames.contains('tokens')) { db.close(); resolve(null); return; }
                  const read = db.transaction('tokens').objectStore('tokens').get('user');
                  read.onerror = () => { db.close(); reject(read.error); };
                  read.onsuccess = () => { db.close(); resolve(read.result ?? null); };
               };
            })
            """);
   }

   private static class FixtureLoginClient extends BaseLoginClient {
      private int logins;

      @Override
      protected <T extends SuperUiServiceFluent<?>> void loginImpl(T ui, String username, String password) {
         logins++;
         Page page = ui.getDriver();
         for (String url : List.of(IDENTITY, APP)) {
            page.navigate(url);
            page.evaluate("user => localStorage.setItem('user', user)", username);
            page.evaluate("""
                  user => new Promise((resolve, reject) => {
                     const open = indexedDB.open('auth-db', 1);
                     open.onupgradeneeded = () => open.result.createObjectStore('tokens');
                     open.onerror = () => reject(open.error);
                     open.onsuccess = () => {
                        const db = open.result;
                        const tx = db.transaction('tokens', 'readwrite');
                        tx.objectStore('tokens').put(user, 'user');
                        tx.oncomplete = () => { db.close(); resolve(true); };
                        tx.onerror = () => { db.close(); reject(tx.error); };
                     };
                  })
                  """, username);
         }
         page.context().addCookies(List.of(new Cookie("session", username).setUrl(APP)));
         page.navigate(APP);
      }

      @Override
      protected String successfulLoginSelector() {
         return "#logged-in";
      }
   }
}
