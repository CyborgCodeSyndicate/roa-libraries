package io.cyborgcode.roa.db.config;

import java.util.Map;
import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DbConfigTest {

   private static final String USERNAME_KEY = "db.default.username";
   private static final String PASSWORD_KEY = "db.default.password";

   @Test
   @DisplayName("Should resolve environment variables referenced in property values")
   void testEnvironmentVariablePlaceholders_ShouldBeResolved() {
      // Given - any plain variable of the running process, since the environment is read-only
      Map.Entry<String, String> variable = System.getenv().entrySet().stream()
            .filter(entry -> entry.getKey().matches("\\w+") && System.getProperty(entry.getKey()) == null)
            .filter(entry -> !entry.getValue().isBlank() && !entry.getValue().contains("$"))
            .findFirst()
            .orElseThrow();
      String placeholder = "${" + variable.getKey() + "}";

      // When
      DbConfig config = ConfigFactory.create(DbConfig.class,
            Map.of(USERNAME_KEY, placeholder, PASSWORD_KEY, placeholder));

      // Then
      assertEquals(variable.getValue(), config.username());
      assertEquals(variable.getValue(), config.password());
   }

   @Test
   @DisplayName("Should resolve an unset environment variable to an empty string")
   void testUnsetEnvironmentVariablePlaceholder_ShouldBeEmpty() {
      DbConfig config = ConfigFactory.create(DbConfig.class,
            Map.of(PASSWORD_KEY, "${ROA_UNSET_DB_PASSWORD_VARIABLE}"));

      assertEquals("", config.password());
   }
}
