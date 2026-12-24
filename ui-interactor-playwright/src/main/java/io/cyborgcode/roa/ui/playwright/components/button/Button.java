package io.cyborgcode.roa.ui.playwright.components.button;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.components.button.ButtonCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Playwright-specific button component interface.
 *
 * <p>Binds the core generic {@link ButtonCore}
 * to Playwright's {@link PwElement} type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface Button extends ButtonCore<PwElement, PwBy> {

   /**
    * Resolves the live button used by native validation, including when the
    * descriptor identifies a container. Use the same target as the component's
    * click/state methods; do not cache a DOM handle or an observed boolean.
    *
    * <p>Existing components still compile, but must implement this method before
    * using native fluent validation. There is no implicit container fallback.
    */
   default PwElement validationTarget(PwBy buttonSelector) {
      throw new UnsupportedOperationException(
            "Implement Button.validationTarget(PwBy) to return the actual button for native Playwright validation");
   }

   /**
    * Resolves and checks the locator before returning the native visibility assertion.
    * The caller can then execute the assertion inside its hard/soft validation flow.
    */
   default Runnable prepareVisibilityValidation(PwBy selector, boolean expectedVisible, Duration timeout) {
      return prepareValidation(selector, true, expectedVisible, timeout);
   }

   /** Resolves and checks the locator before returning the native enabled/disabled assertion. */
   default Runnable prepareEnabledValidation(PwBy selector, boolean expectedEnabled, Duration timeout) {
      return prepareValidation(selector, false, expectedEnabled, timeout);
   }

   private Runnable prepareValidation(PwBy selector, boolean visibility, boolean expected, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::validationTarget, "Button.validationTarget",
            (locator, milliseconds) -> {
               if (visibility) {
                  if (expected) {
                     assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(milliseconds));
                  } else {
                     assertThat(locator).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(milliseconds));
                  }
               } else if (expected) {
                  assertThat(locator).isEnabled(new LocatorAssertions.IsEnabledOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isDisabled(new LocatorAssertions.IsDisabledOptions().setTimeout(milliseconds));
               }
            });
   }

}
