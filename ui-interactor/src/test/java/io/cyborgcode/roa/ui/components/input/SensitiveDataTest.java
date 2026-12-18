package io.cyborgcode.roa.ui.components.input;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;
import io.cyborgcode.roa.ui.config.UiConfig;
import io.cyborgcode.roa.ui.config.UiConfigHolder;
import org.aeonbits.owner.ConfigFactory;
import org.mockito.MockedStatic;
import java.util.Map;

import static org.mockito.Mockito.mockStatic;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SensitiveDataTest {

   @Test
   void consumerConfigurationAddsLiteralNamesWithoutRemovingDefaults() {
      UiConfig config = ConfigFactory.create(UiConfig.class,
            Map.of("reporting.sensitive.keys", "nationalId, account.id"));
      try (MockedStatic<UiConfigHolder> holder = mockStatic(UiConfigHolder.class)) {
         holder.when(UiConfigHolder::getUiConfig).thenReturn(config);
         assertThat(SensitiveData.forReport("private-id", "NATIONALID")).isEqualTo("[REDACTED]");
         assertThat(SensitiveData.isSensitive("customer.account.id")).isTrue();
         assertThat(SensitiveData.isSensitive("accountXid")).isFalse();
         assertThat(SensitiveData.forReport("private-password", "password")).isEqualTo("[REDACTED]");
         assertThat(SensitiveData.forReport("ordinary", "name")).isEqualTo("ordinary");
         assertThat(SensitiveData.isSensitive(null)).isFalse();
      }
   }

   @Test
   void masksOnlyMarkedValuesAndRestoresOrdinaryLogging() {
      SensitiveData data = SensitiveData.of("private-input");
      assertThat(data.toString()).isEqualTo("[REDACTED]");
      assertThat(data.value()).isEqualTo("private-input");
      data.runMasked(() -> {
         assertThat(SensitiveData.forReport(data.value())).isEqualTo("[REDACTED]");
         assertThat(SensitiveData.forReport("ordinary-input")).isEqualTo("ordinary-input");
      });
      assertThat(SensitiveData.forReport(data.value())).isEqualTo(data.value());
      assertThatThrownBy(() -> SensitiveData.of(null)).isInstanceOf(NullPointerException.class);
   }

   @Test
   void nestedScopesPreserveOuterMaskingAndRestoreItAfterFailure() {
      SensitiveData.of("outer").runMasked(() -> {
         assertThatThrownBy(() -> SensitiveData.of("inner").runMasked(() -> {
            assertThat(SensitiveData.forReport("outer")).isEqualTo("[REDACTED]");
            assertThat(SensitiveData.forReport("inner")).isEqualTo("[REDACTED]");
            throw new IllegalStateException("insertion failed");
         })).isInstanceOf(IllegalStateException.class);
         assertThat(SensitiveData.forReport("outer")).isEqualTo("[REDACTED]");
         assertThat(SensitiveData.forReport("inner")).isEqualTo("inner");
      });
      assertThat(SensitiveData.forReport("outer")).isEqualTo("outer");
   }

   @Test
   void failingOutermostScopeDoesNotMaskLaterOperations() {
      assertThatThrownBy(() -> SensitiveData.of("secret").runMasked(() -> {
         throw new IllegalStateException("insertion failed");
      })).isInstanceOf(IllegalStateException.class);
      assertThat(SensitiveData.forReport("secret")).isEqualTo("secret");
   }

   @Test
   void maskingDoesNotCrossTestThreads() throws Exception {
      ExecutorService executor = Executors.newSingleThreadExecutor();
      try {
         String otherThreadValue = SensitiveData.of("private-input").callMasked(() -> {
            try {
               return executor.submit(() -> SensitiveData.forReport("private-input")).get();
            } catch (Exception exception) {
               throw new IllegalStateException(exception);
            }
         });
         assertThat(otherThreadValue).isEqualTo("private-input");
      } finally {
         executor.shutdownNow();
      }
   }

}
