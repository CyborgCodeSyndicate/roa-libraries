package io.cyborgcode.roa.api.log;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SensitiveDataMaskerTest {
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
