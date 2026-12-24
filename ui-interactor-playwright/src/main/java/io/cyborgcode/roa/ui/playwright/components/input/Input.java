package io.cyborgcode.roa.ui.playwright.components.input;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.components.input.InputCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Playwright-specific input component interface.
 *
 * <p>Binds the core generic {@link InputCore}
 * to Playwright's {@link PwElement} type and supports native input validation.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface Input extends InputCore<PwElement, PwBy> {

   /** Resolves the live input used by the component's value and enabled-state methods. */
   default PwElement validationTarget(PwBy inputSelector) {
      throw new UnsupportedOperationException(
            "Implement Input.validationTarget(PwBy) to return the actual input for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Resolves the live message element whose innerText represents getErrorMessage(PwBy). */
   default PwElement errorMessageValidationTarget(PwBy inputSelector) {
      throw new UnsupportedOperationException(
            "Implement Input.errorMessageValidationTarget(PwBy) to return the actual error message "
                  + "for native Playwright validation, or set validation.retry.enabled=false");
   }

   /** Prepares native enabled/disabled validation for the actual input. */
   default Runnable prepareEnabledValidation(PwBy selector, boolean expectedEnabled, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::validationTarget, "Input.validationTarget",
            (locator, milliseconds) -> {
               if (expectedEnabled) {
                  assertThat(locator).isEnabled(new LocatorAssertions.IsEnabledOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isDisabled(new LocatorAssertions.IsDisabledOptions().setTimeout(milliseconds));
               }
            });
   }

   /** Prepares native validation of the exact input value. */
   default Runnable prepareValueValidation(PwBy selector, String expectedValue, Duration timeout) {
      if (expectedValue == null) {
         throw new IllegalArgumentException("Expected input value must not be null for native validation");
      }
      return NativeValidation.prepare(selector, timeout, this::validationTarget, "Input.validationTarget",
            (locator, milliseconds) -> assertThat(locator).hasValue(expectedValue,
                  new LocatorAssertions.HasValueOptions().setTimeout(milliseconds)));
   }

   /**
    * Prepares native validation of the message element's exact innerText, including whitespace.
    * Components that retrieve messages differently can override this preparation method.
    */
   default Runnable prepareErrorMessageValidation(PwBy selector, String expectedMessage, Duration timeout) {
      if (expectedMessage == null) {
         throw new IllegalArgumentException("Expected input error message must not be null for native validation");
      }
      return NativeValidation.prepare(selector, timeout, this::errorMessageValidationTarget,
            "Input.errorMessageValidationTarget", (locator, milliseconds) ->
                  assertThat(locator).hasJSProperty("innerText", expectedMessage,
                        new LocatorAssertions.HasJSPropertyOptions().setTimeout(milliseconds)));
   }
}
