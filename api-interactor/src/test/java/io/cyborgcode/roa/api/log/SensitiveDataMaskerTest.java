package io.cyborgcode.roa.api.log;

import org.junit.jupiter.api.Test;
import io.cyborgcode.roa.api.config.ApiConfig;
import io.cyborgcode.roa.api.config.ApiConfigHolder;
import org.aeonbits.owner.ConfigFactory;
import org.mockito.MockedStatic;
import java.util.Map;

import static org.mockito.Mockito.mockStatic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SensitiveDataMaskerTest {
   @Test
   void preservesMaskingContextAcrossLargeAndSplitDiagnosticWrites() {
      java.io.ByteArrayOutputStream captured = new java.io.ByteArrayOutputStream();
      String secret = "private-".repeat(3000);
      try (java.io.PrintStream output = SensitiveDataMasker.output(new java.io.PrintStream(captured))) {
         output.println("{\"password\":\"" + secret + "\",\"name\":\"visible\"}");
         output.print("password=");
         output.flush();
         output.print("first,second");
         output.flush();
         output.println("&name=ordinary");
      }
      String reported = captured.toString(java.nio.charset.StandardCharsets.UTF_8);
      assertFalse(reported.contains("private-"));
      assertFalse(reported.contains("first"));
      assertFalse(reported.contains("second"));
      assertTrue(reported.contains("visible"));
      assertTrue(reported.contains("ordinary"));
   }
   @Test
   void routesMaskedDiagnosticsThroughTheFrameworkLogger() {
      try (MockedStatic<LogApi> logger = mockStatic(LogApi.class);
           java.io.PrintStream output = SensitiveDataMasker.loggerOutput()) {
         output.print("password=private-value&name=visible");
         output.flush();
         logger.verify(() -> LogApi.info("{}", "password=\"[REDACTED]\"&name=visible"));
      }
   }
   @Test
   void masksCompleteFormValuesAndJsonContainers() {
      assertEquals("https://example.test/?password=\"[REDACTED]\"&name=visible",
            SensitiveDataMasker.mask("https://example.test/?password=first,second;third&name=visible"));
      assertEquals("{\"tokens\":\"[REDACTED]\",\"name\":\"visible\"}",
            SensitiveDataMasker.mask("{\"tokens\":[\"first\",\"second\"],\"name\":\"visible\"}"));
      assertEquals("{\"secret\":\"[REDACTED]\",\"name\":\"visible\"}",
            SensitiveDataMasker.mask("{\"secret\":{\"nested\":[\"first\",{\"value\":\"second\"}]},\"name\":\"visible\"}"));
      assertFalse(SensitiveDataMasker.mask("Body:\n{\"tokens\":[\"first,}\\\"\",\"second\"]}").contains("second"));
      assertFalse(SensitiveDataMasker.mask("{\"secret\":[\"unterminated").contains("unterminated"));
      assertEquals("password=\"[REDACTED]\"", SensitiveDataMasker.mask("password="));
      assertEquals("password=\"[REDACTED]\"&name=visible",
            SensitiveDataMasker.mask("password=\"first\",second&name=visible"));
   }
   @Test
   void consumerConfigurationExtendsJsonFormHeaderAndParameterMasking() {
      ApiConfig config = ConfigFactory.create(ApiConfig.class,
            Map.of("reporting.sensitive.keys", "nationalId, account.id, x-api-key"));
      try (MockedStatic<ApiConfigHolder> holder = mockStatic(ApiConfigHolder.class)) {
         holder.when(ApiConfigHolder::getApiConfig).thenReturn(config);
         String json = SensitiveDataMasker.mask("{\"NATIONALID\":\"private-id\",\"name\":\"visible\"}");
         assertFalse(json.contains("private-id"));
         assertTrue(json.contains("visible"));
         assertFalse(SensitiveDataMasker.mask("account.id=private-id&name=visible").contains("private-id"));
         assertTrue(SensitiveDataMasker.mask("accountXid=visible").contains("visible"));
         assertFalse(SensitiveDataMasker.mask("X-API-Key: private header with spaces").contains("private"));
         assertFalse(SensitiveDataMasker.maskParameters(Map.of("nationalId", "private-id")).contains("private-id"));
         assertFalse(SensitiveDataMasker.mask("password=private-password").contains("private-password"));
      }
   }
   @Test
   void masksOptionalDiagnosticOutput() {
      java.io.ByteArrayOutputStream captured = new java.io.ByteArrayOutputStream();
      try (java.io.PrintStream output = SensitiveDataMasker.output(new java.io.PrintStream(captured))) {
         output.println("Authorization: Bearer private-token");
         output.println("{\"password\":\"private-password\"}");
      }
      String reported = captured.toString(java.nio.charset.StandardCharsets.UTF_8);
      assertFalse(reported.contains("private-token"));
      assertFalse(reported.contains("private-password"));
      assertTrue(reported.contains("[REDACTED]"));
   }
   @Test
   void masksEntireParameterValuesIncludingWhitespace() {
      String masked = SensitiveDataMasker.maskParameters(
            java.util.Map.of("password", "two words", "name", "ordinary name"));
      assertFalse(masked.contains("two"));
      assertFalse(masked.contains("words"));
      assertTrue(masked.contains("ordinary name"));
   }
   @Test
   void masksAuthenticationHeadersAndKeepsStatusInformation() {
      String actual = SensitiveDataMasker.mask(
            "Authorization: Basic private-value\nCookie: session=private-cookie\nContent-Type: application/json");
      assertFalse(actual.contains("private-value"));
      assertFalse(actual.contains("private-cookie"));
      assertTrue(actual.contains("Content-Type: application/json"));
   }

   @Test
   void masksUsernameAndOtherLoginFieldsInFormBody() {
      assertEquals("_token=\"[REDACTED]\"&username=\"[REDACTED]\"&password=\"[REDACTED]\"&name=visible",
            SensitiveDataMasker.mask("_token=private-csrf&username=private-user&password=private-password&name=visible"));
   }

   @Test
   void masksJsonAndFormPasswordsWithoutChangingOrdinaryFields() {
      String json = SensitiveDataMasker.mask("{\"password\":\"private-value\",\"name\":\"test\"}");
      assertFalse(json.contains("private-value"));
      assertTrue(json.contains("\"name\":\"test\""));
      assertFalse(SensitiveDataMasker.mask("_token=private-token&password=private-value")
            .contains("private-"));
      assertFalse(SensitiveDataMasker.mask("{\"Authorization\":\"Bearer private-value\"}")
            .contains("private-value"));
   }

   @Test
   void preservesNullAndNonSensitiveContent() {
      assertEquals(null, SensitiveDataMasker.mask(null));
      assertEquals("HTTP 200", SensitiveDataMasker.mask("HTTP 200"));
   }
}
