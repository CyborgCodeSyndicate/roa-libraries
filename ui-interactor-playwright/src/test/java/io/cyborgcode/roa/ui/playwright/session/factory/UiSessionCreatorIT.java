package io.cyborgcode.roa.ui.playwright.session.factory;

import com.microsoft.playwright.options.Cookie;
import com.sun.net.httpserver.HttpServer;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import io.cyborgcode.roa.ui.playwright.session.config.SessionConfig;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Explicit local browser test: -Dtest=UiSessionCreatorIT -Dplaywright.test.channel=chrome. */
class UiSessionCreatorIT {

   @Test
   void firstNavigationUsesContextSettingsAndSessionsRemainIsolatedAndCloseIndependently() throws Exception {
      HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
      server.createContext("/", exchange -> {
         String tenant = exchange.getRequestHeaders().getFirst("X-Test-Tenant");
         String content = tenant == null ? "no-tenant" : tenant;
         byte[] body = ("<html><body>" + content + "</body></html>").getBytes(StandardCharsets.UTF_8);
         exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
         exchange.sendResponseHeaders(200, body.length);
         try (var output = exchange.getResponseBody()) {
            output.write(body);
         } finally {
            exchange.close();
         }
      });
      server.start();
      String baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
      try {
         SessionConfig customized = SessionConfig.builder().headless(true)
               .browserChannel(System.getProperty("playwright.test.channel", ""))
               .baseUrl(baseUrl + "/default/")
               .contextOptionsCustomizer(options -> options.setBaseURL(baseUrl + "/override/")
                     .setViewportSize(800, 600)
                     .setExtraHTTPHeaders(Map.of("X-Test-Tenant", "tenant-a"))
                     .setPermissions(List.of("geolocation")))
               .build();
         SessionConfig defaults = SessionConfig.builder().headless(true)
               .browserChannel(System.getProperty("playwright.test.channel", ""))
               .baseUrl(baseUrl + "/default/").build();
         UiSession closedSession;
         try (UiSession first = UiSessionFactory.createSession("CHROMIUM", customized);
              UiSession second = UiSessionFactory.createSession("CHROMIUM", defaults)) {
            closedSession = first;
            assertEquals(1, first.getBrowserContext().pages().size());
            assertEquals(1, second.getBrowserContext().pages().size());
            assertNotSame(first.getBrowserContext(), second.getBrowserContext());

            first.getPage().navigate("./orders");
            assertEquals(baseUrl + "/override/orders", first.getPage().url());
            assertEquals("tenant-a", first.getPage().locator("body").textContent());
            assertEquals(800, first.getPage().viewportSize().width);
            assertEquals("granted", first.getPage().evaluate(
                  "async () => (await navigator.permissions.query({name: 'geolocation'})).state"));
            first.getPage().evaluate("localStorage.setItem('tenant', 'tenant-a')");
            first.getBrowserContext().addCookies(List.of(new Cookie("tenant", "tenant-a").setUrl(baseUrl)));

            second.getPage().navigate("./orders");
            assertEquals(baseUrl + "/default/orders", second.getPage().url());
            assertEquals("no-tenant", second.getPage().locator("body").textContent());
            assertEquals(1920, second.getPage().viewportSize().width);
            assertEquals("prompt", second.getPage().evaluate(
                  "async () => (await navigator.permissions.query({name: 'geolocation'})).state"));
            assertNull(second.getPage().evaluate("localStorage.getItem('tenant')"));
            assertTrue(second.getBrowserContext().cookies().stream().noneMatch(cookie -> "tenant".equals(cookie.name)));

            first.close();
            assertTrue(first.getPage().isClosed());
            assertFalse(first.getBrowser().isConnected());
            assertTrue(second.getBrowser().isConnected());
            second.getPage().reload();
            assertEquals("no-tenant", second.getPage().locator("body").textContent());
         }
         assertTrue(closedSession.getPage().isClosed());
         assertFalse(closedSession.getBrowser().isConnected());
      } finally {
         server.stop(0);
      }
   }
}
