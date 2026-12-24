package io.cyborgcode.roa.ui.playwright.components.loader;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.components.loader.LoaderCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Playwright-specific loader component interface.
 *
 * <p>Binds the core generic {@link LoaderCore}
 * to Playwright's {@link PwElement} type and supports native visibility validation.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface Loader extends LoaderCore<PwElement, PwBy> {

   /** Resolves the live loader whose visibility is checked by the component, including inside containers. */
   default PwElement validationTarget(PwBy loaderSelector) {
      throw new UnsupportedOperationException(
            "Implement Loader.validationTarget(PwBy) to return the actual loader for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native visible/hidden validation for the actual loader. */
   default Runnable prepareVisibilityValidation(PwBy selector, boolean expectedVisible, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, this::validationTarget, "Loader.validationTarget",
            (locator, milliseconds) -> {
               if (expectedVisible) {
                  assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(milliseconds));
               }
            });
   }
}
