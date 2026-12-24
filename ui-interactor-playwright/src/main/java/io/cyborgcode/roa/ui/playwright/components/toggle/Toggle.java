package io.cyborgcode.roa.ui.playwright.components.toggle;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.components.toggle.ToggleCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Playwright-specific toggle component interface.
 *
 * <p>Binds the core generic {@link ToggleCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface Toggle extends ToggleCore<PwElement, PwBy> {

   /** Resolves the live element used for enabled validation. */
   default PwElement validationTarget(PwBy selector) {
      throw new UnsupportedOperationException(
            "Implement Toggle.validationTarget(PwBy) for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native enabled validation. Override for component-specific semantics. */
   default Runnable prepareEnabledValidation(PwBy selector, boolean expectedEnabled, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::validationTarget, "Toggle.validationTarget",
            (locator, milliseconds) -> {
               if (expectedEnabled) {
                  assertThat(locator).isEnabled(new LocatorAssertions.IsEnabledOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isDisabled(new LocatorAssertions.IsDisabledOptions().setTimeout(milliseconds));
               }
            });
   }

   /** Resolves the live element used for activated validation. */
   default PwElement activationValidationTarget(PwBy selector) {
      return validationTarget(selector);
   }

   /** Prepares native activated validation. Override for component-specific semantics. */
   default Runnable prepareActivatedValidation(PwBy selector, boolean expectedActivated, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::activationValidationTarget, "Toggle.activationValidationTarget",
            (locator, milliseconds) -> assertThat(locator).isChecked(new LocatorAssertions.IsCheckedOptions()
                        .setChecked(expectedActivated).setTimeout(milliseconds)));
   }
}
