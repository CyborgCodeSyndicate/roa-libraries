package io.cyborgcode.roa.ui.playwright.components.radio;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.components.radio.RadioCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Playwright-specific radio component interface.
 *
 * <p>Binds the core generic {@link RadioCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface Radio extends RadioCore<PwElement, PwBy> {

   /** Resolves the live element used for enabled validation. */
   default PwElement validationTarget(PwBy selector) {
      throw new UnsupportedOperationException(
            "Implement Radio.validationTarget(PwBy) for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native enabled validation. Override for component-specific semantics. */
   default Runnable prepareEnabledValidation(PwBy selector, boolean expectedEnabled, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::validationTarget, "Radio.validationTarget",
            (locator, milliseconds) -> {
               if (expectedEnabled) {
                  assertThat(locator).isEnabled(new LocatorAssertions.IsEnabledOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isDisabled(new LocatorAssertions.IsDisabledOptions().setTimeout(milliseconds));
               }
            });
   }

   /** Resolves the live element used for selected validation. */
   default PwElement selectionValidationTarget(PwBy selector) {
      return validationTarget(selector);
   }

   /** Prepares native selected validation. Override for component-specific semantics. */
   default Runnable prepareSelectedValidation(PwBy selector, boolean expectedSelected, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::selectionValidationTarget, "Radio.selectionValidationTarget",
            (locator, milliseconds) -> assertThat(locator).isChecked(new LocatorAssertions.IsCheckedOptions()
                        .setChecked(expectedSelected).setTimeout(milliseconds)));
   }

   /** Resolves the live element used for visibility validation. */
   default PwElement visibilityValidationTarget(PwBy selector) {
      return validationTarget(selector);
   }

   /** Prepares native visibility validation. Override for component-specific semantics. */
   default Runnable prepareVisibilityValidation(PwBy selector, boolean expectedVisible, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::visibilityValidationTarget, "Radio.visibilityValidationTarget",
            (locator, milliseconds) -> {
               if (expectedVisible) {
                  assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(milliseconds));
               }
            });
   }

   /**
    * Resolves exactly one live element if and only if getAll contains every expected value.
    * Membership is exact, unordered, permits extra values, and ignores repeated expectations.
    */
   default PwElement allRadioInputsValidationTarget(PwBy selector, String... values) {
      throw new UnsupportedOperationException(
            "Implement Radio.allRadioInputsValidationTarget or Radio.prepareAllRadioInputsValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareAllRadioInputsValidation(PwBy selector, Duration timeout, String... values) {
      return NativeValidation.prepareCount(selector, timeout, locator -> allRadioInputsValidationTarget(locator, values),
            "Radio.allRadioInputsValidationTarget", 1);
   }

   /**
    * Resolves exactly one live element if and only if getSelected returns the exact expected value.
    */
   default PwElement selectedValueValidationTarget(PwBy selector, String value) {
      throw new UnsupportedOperationException(
            "Implement Radio.selectedValueValidationTarget or Radio.prepareSelectedValueValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareSelectedValueValidation(PwBy selector, String value, Duration timeout) {
      return NativeValidation.prepareCount(selector, timeout, locator -> selectedValueValidationTarget(locator, value),
            "Radio.selectedValueValidationTarget", 1);
   }
}
