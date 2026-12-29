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

   @Test
   void nativeAuthenticationStateAndIndexedDbAreOptIn() {
      UiConfig config = ConfigFactory.create(UiConfig.class);
      assertFalse(config.useStorageState());
      assertFalse(config.includeIndexedDbInStorageState());
      assertEquals("", config.authenticationStateDirectory());
      assertEquals("", config.authenticationStateScope());
      assertArrayEquals(new String[]{"*"}, config.authenticationStateIdentityHeaders());
      assertFalse(config.reloginOnRejectedState());
      assertEquals("", config.authenticationRejectedSelector());
   }

   @Test
   void existingConfigurationCanEnableNativeStateAndIndexedDb() {
      UiConfig config = ConfigFactory.create(UiConfig.class, Map.of(
            "authentication.storage.state.enabled", "true",
            "authentication.storage.state.indexeddb", "true"));
      assertTrue(config.useStorageState());
      assertTrue(config.includeIndexedDbInStorageState());
   }

   @Test
   void headerSelectionUsesExistingPropertyConfigurationAndSupportsAnEmptySelection() {
      UiConfig selected = ConfigFactory.create(UiConfig.class,
            Map.of("authentication.storage.state.identity.headers", "X-Tenant;X-Account"));
      assertArrayEquals(new String[]{"X-Tenant", "X-Account"}, selected.authenticationStateIdentityHeaders());
      UiConfig none = ConfigFactory.create(UiConfig.class,
            Map.of("authentication.storage.state.identity.headers", ""));
      assertTrue(java.util.Arrays.stream(none.authenticationStateIdentityHeaders()).allMatch(String::isBlank));
   }
}
