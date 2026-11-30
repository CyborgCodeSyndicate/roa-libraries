package io.cyborgcode.roa.ui.util;

import io.cyborgcode.roa.framework.util.ResourceLoader;
import io.cyborgcode.roa.ui.components.interceptor.ApiResponse;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ResponseFormatterTest {

   @Test
   void countsStatusesAndEscapesResponseBodies() {
      try (var resources = template()) {
         String html = ResponseFormatter.formatResponses(List.of(
               response("https://example.test/ok", 200, "<script>"),
               response("https://example.test/redirect", 302, "moved"),
               response("https://example.test/fail", 500, "failed")));

         assertTrue(html.startsWith("3|1|1|1"));
         assertTrue(html.contains("/ok"));
         assertTrue(html.contains("status-warning"));
         assertTrue(html.contains("status-error"));
         assertTrue(html.contains("&lt;script&gt;"));
         assertFalse(html.contains("<pre><script>"));
      }
   }

   @Test
   void truncatesLargeBodiesAndRendersNullBodies() {
      try (var resources = template()) {
         String html = ResponseFormatter.formatResponses(List.of(
               response("https://example.test/large", 200, "x".repeat(10001)),
               response("https://example.test/empty", 200, null)));

         assertTrue(html.contains("x".repeat(1000) + "..."));
         assertFalse(html.contains("x".repeat(1001)));
         assertTrue(html.contains("<pre></pre>"));
      }
   }

   @Test
   void skipsUnreadableResponsesAndKeepsInvalidUrlsAsText() {
      ApiResponse unreadable = mock(ApiResponse.class);
      when(unreadable.getUrl()).thenThrow(new IllegalStateException("unavailable"));
      try (var resources = template()) {
         String html = ResponseFormatter.formatResponses(List.of(
               unreadable, response("not-a-url", 0, "body")));

         assertTrue(html.startsWith("1|0|0|0"));
         assertTrue(html.contains("not-a-url"));
         assertFalse(html.contains("content-1"));
      }
   }

   private static ApiResponse response(String url, int status, String body) {
      ApiResponse response = new ApiResponse(url, "GET", status);
      response.setBody(body);
      return response;
   }

   private static org.mockito.MockedStatic<ResourceLoader> template() {
      var resources = mockStatic(ResourceLoader.class);
      resources.when(() -> ResourceLoader.loadResourceFile("allure/html/intercepted-responses.html"))
            .thenReturn("{{total}}|{{success}}|{{warning}}|{{error}}");
      return resources;
   }
}
