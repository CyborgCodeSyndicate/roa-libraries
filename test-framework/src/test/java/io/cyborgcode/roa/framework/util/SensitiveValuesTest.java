package io.cyborgcode.roa.framework.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import io.cyborgcode.roa.framework.config.FrameworkConfig;
import io.cyborgcode.roa.framework.config.FrameworkConfigHolder;
import org.aeonbits.owner.ConfigFactory;
import org.mockito.MockedStatic;
import java.util.Map;

import static org.mockito.Mockito.mockStatic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@DisplayName("SensitiveValues tests")
class SensitiveValuesTest {

    @Test
    void consumerConfigurationExtendsFieldMaskingWithoutReplacingDefaults() {
        FrameworkConfig config = ConfigFactory.create(FrameworkConfig.class,
              Map.of("reporting.sensitive.keys", "nationalId, account.id"));
        try (MockedStatic<FrameworkConfigHolder> holder = mockStatic(FrameworkConfigHolder.class)) {
            holder.when(FrameworkConfigHolder::getFrameworkConfig).thenReturn(config);
            assertEquals("[REDACTED]", SensitiveValues.maskIfSensitive("NATIONALID", "private-id"));
            assertEquals("[REDACTED]", SensitiveValues.maskIfSensitive("customer.account.id", "private-id"));
            assertEquals("visible", SensitiveValues.maskIfSensitive("accountXid", "visible"));
            assertEquals("[REDACTED]", SensitiveValues.maskIfSensitive("password", "private-password"));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"username", "password", "passwd", "secret", "token", "authorization", "cookie",
          "site.password", "accessToken", "Proxy-Authorization", "SESSION_COOKIE"})
    @DisplayName("Should mask the values of sensitive names")
    void shouldMaskSensitiveNames(String name) {
        assertEquals("[REDACTED]", SensitiveValues.maskIfSensitive(name, "private-value"));
    }

    @Test
    @DisplayName("Should return the value of an ordinary name unchanged")
    void shouldKeepOrdinaryValue() {
        assertEquals("tester", SensitiveValues.maskIfSensitive("displayName", "tester"));
    }

    @Test
    @DisplayName("Should keep null for a sensitive name")
    void shouldKeepNull() {
        assertNull(SensitiveValues.maskIfSensitive("password", null));
    }
}
