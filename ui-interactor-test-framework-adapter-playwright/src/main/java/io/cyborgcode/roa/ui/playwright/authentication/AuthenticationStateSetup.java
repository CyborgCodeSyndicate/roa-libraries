package io.cyborgcode.roa.ui.playwright.authentication;

import com.google.gson.Gson;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.options.Cookie;
import io.cyborgcode.roa.ui.authentication.LoginKey;
import io.cyborgcode.roa.ui.authentication.SessionInfo;
import io.cyborgcode.roa.ui.exceptions.AuthenticationUiException;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.WeakHashMap;
import java.util.stream.Collectors;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/** Bridges early JUnit metadata to context creation; the core remains the sole login cache. */
public final class AuthenticationStateSetup {
   private static final ThreadLocal<Request> REQUEST = new ThreadLocal<>();
   private static final ThreadLocal<List<UiSession>> OWNED = new ThreadLocal<>();
   private static final Map<BrowserContext, Prepared> BOUND = Collections.synchronizedMap(new WeakHashMap<>());

   private AuthenticationStateSetup() { }

   public static void begin() {
      clear();
      OWNED.set(new ArrayList<>());
   }

   public static void prepare(BaseLoginClient client, String username, String password) {
      if (OWNED.get() == null) {
         OWNED.set(new ArrayList<>());
      }
      REQUEST.set(new Request(client, username, password));
   }

   /** Runs after the user customizer and before Browser.newContext. */
   public static Prepared apply(Browser.NewContextOptions options) {
      if (!getPlaywrightConfig().useStorageState()) {
         return null;
      }
      String scope = scope(options.baseURL, options.extraHTTPHeaders);
      Request request = REQUEST.get();
      if (request == null) {
         return new Prepared(scope, null, null);
      }
      if (options.storageState != null || options.storageStatePath != null) {
         throw new AuthenticationUiException("Choose automatic login caching or explicit context storage state, not both", null);
      }
      LoginKey key = request.client.key(request.username, request.password, scope);
      SessionInfo<List<Cookie>> session = request.client.lookup(key);
      if (session != null && session.getStorageState() != null) {
         options.setStorageState(session.getStorageState());
      }
      return new Prepared(scope, key, session == null ? null : session.getStorageState());
   }

   /** Associates context metadata and tracks complete session owners only while a test is active. */
   public static void bind(UiSession session, Prepared prepared) {
      if (prepared != null) {
         BOUND.put(session.getBrowserContext(), prepared);
      }
      if (OWNED.get() != null) {
         OWNED.get().add(session);
      }
   }

   /** The extension owns cleanup; standalone sessions are never added to this test-scoped list. */
   public static List<UiSession> testSessions() {
      return OWNED.get() == null ? List.of() : List.copyOf(OWNED.get());
   }

   static String scopeFor(BrowserContext context, String fallbackBaseUrl) {
      Prepared prepared = BOUND.get(context);
      return prepared == null ? scope(fallbackBaseUrl, null) : prepared.scope;
   }

   static void validateIdentity(BrowserContext context, LoginKey key) {
      Prepared prepared = BOUND.get(context);
      if (prepared != null && prepared.key != null && !prepared.key.equals(key)) {
         throw new AuthenticationUiException("This context was prepared for a different authentication identity", null);
      }
   }

   static boolean consume(BrowserContext context, String snapshot) {
      Prepared prepared = BOUND.get(context);
      if (prepared == null || prepared.consumed
            || snapshot == null || !snapshot.equals(prepared.snapshot)) {
         return false;
      }
      prepared.consumed = true;
      return true;
   }

   static void clearPreloadedSnapshot(BrowserContext context, Runnable clearStorage) {
      Prepared prepared = BOUND.get(context);
      if (prepared != null && prepared.snapshot != null) {
         clearStorage.run();
         prepared.snapshot = null;
      }
   }

   static String scope(String baseUrl, Map<String, String> headers) {
      String[] configured = getPlaywrightConfig().authenticationStateIdentityHeaders();
      Set<String> selected = configured == null ? Set.of("*") : Arrays.stream(configured)
            .filter(java.util.Objects::nonNull)
            .map(name -> name.trim().toLowerCase(Locale.ROOT))
            .filter(name -> !name.isEmpty())
            .collect(Collectors.toSet());
      Map<String, String> normalized = new TreeMap<>();
      if (headers != null) {
         headers.forEach((name, value) -> {
            String normalizedName = name.toLowerCase(Locale.ROOT);
            if (selected.contains("*") || selected.contains(normalizedName)) {
               normalized.put(normalizedName, value);
            }
         });
      }
      return new Gson().toJson(List.of(baseUrl == null ? "" : baseUrl,
            getPlaywrightConfig().authenticationStateScope() == null ? "" : getPlaywrightConfig().authenticationStateScope(),
            getPlaywrightConfig().includeIndexedDbInStorageState(), normalized));
   }

   public static void clear() {
      if (OWNED.get() != null) {
         for (UiSession session : OWNED.get()) {
            BOUND.remove(session.getBrowserContext());
         }
      }
      OWNED.remove();
      REQUEST.remove();
   }

   private record Request(BaseLoginClient client, String username, String password) { }

   /** Opaque creation metadata. Does not own a browser, page or a second cache. */
   public static final class Prepared {
      private final String scope;
      private final LoginKey key;
      private String snapshot;
      private boolean consumed;

      private Prepared(String scope, LoginKey key, String snapshot) {
         this.scope = scope;
         this.key = key;
         this.snapshot = snapshot;
      }
   }
}
