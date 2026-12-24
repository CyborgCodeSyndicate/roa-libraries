package io.cyborgcode.roa.ui.playwright.components.select;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.components.select.SelectCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Playwright-specific select component interface.
 *
 * <p>Binds the core generic {@link SelectCore}
 * to Playwright's {@link PwElement} type and supports native option state validation.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface Select extends SelectCore<PwElement, PwBy> {

   /** Resolves the live, single logical dropdown option used by the component's state methods. */
   default PwElement validationTarget(PwBy selector, String value) {
      throw new UnsupportedOperationException(
            "Implement Select.validationTarget(PwBy, String) for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native enabled validation. Override for component-specific semantics. */
   default Runnable prepareEnabledValidation(PwBy selector, String value, boolean expectedEnabled, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, locator -> validationTarget(locator, value),
            "Select.validationTarget", (locator, milliseconds) -> {
               if (expectedEnabled) {
                  assertThat(locator).isEnabled(new LocatorAssertions.IsEnabledOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isDisabled(new LocatorAssertions.IsDisabledOptions().setTimeout(milliseconds));
               }
            });
   }

   /** Resolves the live element used for visibility validation. */
   default PwElement visibilityValidationTarget(PwBy selector, String value) {
      return validationTarget(selector, value);
   }

   /** Prepares native visibility validation. Override when missing options have different semantics. */
   default Runnable prepareVisibilityValidation(PwBy selector, String value, boolean expectedVisible, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, locator -> visibilityValidationTarget(locator, value),
            "Select.visibilityValidationTarget", (locator, milliseconds) -> {
               if (expectedVisible) {
                  assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(milliseconds));
               }
            });
   }

   /**
    * Resolves exactly one live element if and only if getAvailableOptions contains every expected value.
    * Membership is exact, unordered, permits extra values, and ignores repeated expectations.
    */
   default PwElement availableOptionsValidationTarget(PwBy selector, String... values) {
      throw new UnsupportedOperationException(
            "Implement Select.availableOptionsValidationTarget or Select.prepareAvailableOptionsValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareAvailableOptionsValidation(PwBy selector, Duration timeout, String... values) {
      return NativeValidation.prepareCount(selector, timeout, locator -> availableOptionsValidationTarget(locator, values),
            "Select.availableOptionsValidationTarget", 1);
   }

   /**
    * Resolves the exact live collection returned by getAvailableOptions.
    * Zero matches must be equivalent to an empty getter result, including an absent container.
    */
   default PwElement availableOptionsCountValidationTarget(PwBy selector) {
      throw new UnsupportedOperationException(
            "Implement Select.availableOptionsCountValidationTarget or Select.prepareAvailableOptionsCountValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareAvailableOptionsCountValidation(PwBy selector, int count, Duration timeout) {
      return NativeValidation.prepareCount(selector, timeout, locator -> availableOptionsCountValidationTarget(locator),
            "Select.availableOptionsCountValidationTarget", count);
   }

   /**
    * Resolves exactly one live element if and only if getSelectedOptions contains every expected value.
    * Membership is exact, unordered, permits extra values, and ignores repeated expectations.
    */
   default PwElement selectedOptionsValidationTarget(PwBy selector, String... values) {
      throw new UnsupportedOperationException(
            "Implement Select.selectedOptionsValidationTarget or Select.prepareSelectedOptionsValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareSelectedOptionsValidation(PwBy selector, Duration timeout, String... values) {
      return NativeValidation.prepareCount(selector, timeout, locator -> selectedOptionsValidationTarget(locator, values),
            "Select.selectedOptionsValidationTarget", 1);
   }
}
