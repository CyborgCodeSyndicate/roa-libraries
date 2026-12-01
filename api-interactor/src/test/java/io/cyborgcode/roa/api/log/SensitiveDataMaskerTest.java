package io.cyborgcode.roa.api.log;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SensitiveDataMaskerTest {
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
   }

   @Test
   void preservesNullAndNonSensitiveContent() {
      assertEquals(null, SensitiveDataMasker.mask(null));
      assertEquals("HTTP 200", SensitiveDataMasker.mask("HTTP 200"));
   }
}
