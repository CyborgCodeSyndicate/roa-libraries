package io.cyborgcode.roa.ui.playwright.components.tab;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.components.tab.TabCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Playwright-specific tab component interface.
 *
 * <p>Binds the core generic {@link TabCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface Tab extends TabCore<PwElement, PwBy> {

   /** Resolves the live element used for enabled validation. */
   default PwElement validationTarget(PwBy selector) {
      throw new UnsupportedOperationException(
            "Implement Tab.validationTarget(PwBy) for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native enabled validation. Override for component-specific semantics. */
   default Runnable prepareEnabledValidation(PwBy selector, boolean expectedEnabled, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::validationTarget, "Tab.validationTarget",
            (locator, milliseconds) -> {
               if (expectedEnabled) {
                  assertThat(locator).isEnabled(new LocatorAssertions.IsEnabledOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isDisabled(new LocatorAssertions.IsDisabledOptions().setTimeout(milliseconds));
               }
            });
   }

   /** Resolves the live element used for visibility validation. */
   default PwElement visibilityValidationTarget(PwBy selector) {
      return validationTarget(selector);
   }

   /** Prepares native visibility validation. Override for component-specific semantics. */
   default Runnable prepareVisibilityValidation(PwBy selector, boolean expectedVisible, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::visibilityValidationTarget, "Tab.visibilityValidationTarget",
            (locator, milliseconds) -> {
               if (expectedVisible) {
                  assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(milliseconds));
               }
            });
   }

   /** Resolves the live element used for selected validation. */
   default PwElement selectionValidationTarget(PwBy selector) {
      return validationTarget(selector);
   }

   /** Prepares native selected validation. Override for component-specific semantics. */
   default Runnable prepareSelectedValidation(PwBy selector, boolean expectedSelected, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::selectionValidationTarget, "Tab.selectionValidationTarget",
            (locator, milliseconds) -> assertThat(locator).hasAttribute("aria-selected", Boolean.toString(expectedSelected),
                        new LocatorAssertions.HasAttributeOptions().setTimeout(milliseconds)));
   }
}
