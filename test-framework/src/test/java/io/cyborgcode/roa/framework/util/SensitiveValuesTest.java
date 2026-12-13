package io.cyborgcode.roa.framework.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@DisplayName("SensitiveValues tests")
class SensitiveValuesTest {

    @ParameterizedTest
    @ValueSource(strings = {"password", "passwd", "secret", "token", "authorization", "cookie",
          "site.password", "accessToken", "Proxy-Authorization", "SESSION_COOKIE"})
    @DisplayName("Should mask the values of sensitive names")
    void shouldMaskSensitiveNames(String name) {
        assertEquals("[REDACTED]", SensitiveValues.maskIfSensitive(name, "private-value"));
    }

    @Test
    @DisplayName("Should return the value of an ordinary name unchanged")
    void shouldKeepOrdinaryValue() {
        assertEquals("tester", SensitiveValues.maskIfSensitive("username", "tester"));
    }

    @Test
    @DisplayName("Should keep null for a sensitive name")
    void shouldKeepNull() {
        assertNull(SensitiveValues.maskIfSensitive("password", null));
    }
}
