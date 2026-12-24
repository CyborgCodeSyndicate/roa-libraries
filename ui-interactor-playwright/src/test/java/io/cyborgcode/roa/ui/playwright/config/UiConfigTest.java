package io.cyborgcode.roa.ui.playwright.config;

import java.util.Map;
import org.aeonbits.owner.ConfigFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UiConfigTest {

   @Test
   void buttonValidationsRetryByDefault() {
      UiConfig config = ConfigFactory.create(UiConfig.class);
      assertTrue(config.validationRetryEnabled());
      assertEquals(5000L, config.validationTimeout());
   }

   @Test
   void buttonRetryModeAndTimeoutCanBeConfigured() {
      UiConfig config = ConfigFactory.create(UiConfig.class, Map.of(
            "validation.retry.enabled", "false",
            "validation.timeout", "240"));
      assertFalse(config.validationRetryEnabled());
      assertEquals(240L, config.validationTimeout());
   }
}
