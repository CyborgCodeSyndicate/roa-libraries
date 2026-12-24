package io.cyborgcode.roa.ui.playwright.components.checkbox;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Playwright-specific checkbox component interface.
 *
 * <p>Binds the core generic {@link CheckboxCore}
 * to Playwright's {@link PwElement} type and supports native state validation.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface Checkbox extends CheckboxCore<PwElement, PwBy> {

   /** Resolves the live, single logical checkbox used by the component's state methods. */
   default PwElement validationTarget(PwBy checkboxSelector) {
      throw new UnsupportedOperationException(
            "Implement Checkbox.validationTarget(PwBy) to return the actual checkbox for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native validation of the checked state of a single checkbox. */
   default Runnable prepareSelectedValidation(PwBy selector, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::validationTarget, "Checkbox.validationTarget",
            (locator, milliseconds) ->
                  assertThat(locator).isChecked(new LocatorAssertions.IsCheckedOptions().setTimeout(milliseconds)));
   }

   /** Prepares native validation of the enabled state of a single checkbox. */
   default Runnable prepareEnabledValidation(PwBy selector, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::validationTarget, "Checkbox.validationTarget",
            (locator, milliseconds) ->
                  assertThat(locator).isEnabled(new LocatorAssertions.IsEnabledOptions().setTimeout(milliseconds)));
   }
}
