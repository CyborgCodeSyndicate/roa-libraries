package io.cyborgcode.roa.ui.playwright.components.alert;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.components.alert.AlertCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Playwright-specific alert component interface.
 *
 * <p>Binds the core generic {@link AlertCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface Alert extends AlertCore<PwElement, PwBy> {

   /** Resolves the live element used for visibility validation. */
   default PwElement validationTarget(PwBy selector) {
      throw new UnsupportedOperationException(
            "Implement Alert.validationTarget(PwBy) for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native visibility validation. Override for component-specific semantics. */
   default Runnable prepareVisibilityValidation(PwBy selector, boolean expectedVisible, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::validationTarget, "Alert.validationTarget",
            (locator, milliseconds) -> {
               if (expectedVisible) {
                  assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(milliseconds));
               }
            });
   }

   /** Resolves the live element used for value validation. */
   default PwElement valueValidationTarget(PwBy selector) {
      throw new UnsupportedOperationException(
            "Implement Alert.valueValidationTarget(PwBy) for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native value validation. Override for component-specific semantics. */
   default Runnable prepareValueValidation(PwBy selector, String expectedValue, Duration timeout) {
      if (expectedValue == null) {
         throw new IllegalArgumentException("Expected alert value must not be null for native validation");
      }
      return NativeValidation.prepare(selector, timeout, this::valueValidationTarget, "Alert.valueValidationTarget",
            (locator, milliseconds) -> assertThat(locator).hasJSProperty("innerText", expectedValue,
                        new LocatorAssertions.HasJSPropertyOptions().setTimeout(milliseconds)));
   }
}
