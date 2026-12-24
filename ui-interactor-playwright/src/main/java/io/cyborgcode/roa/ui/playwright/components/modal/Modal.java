package io.cyborgcode.roa.ui.playwright.components.modal;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.components.modal.ModalCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Playwright-specific modal component interface.
 *
 * <p>Binds the core generic {@link ModalCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface Modal extends ModalCore<PwElement, PwBy> {

   /** Resolves the live element used for opened validation. */
   default PwElement validationTarget() {
      throw new UnsupportedOperationException(
            "Implement Modal.validationTarget() for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native opened validation. Override for component-specific semantics. */
   default Runnable prepareOpenedValidation(boolean expectedOpened, Duration timeout) {
      return NativeValidation.prepare(timeout, this::validationTarget, "Modal.validationTarget",
            (locator, milliseconds) -> {
               if (expectedOpened) {
                  assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(milliseconds));
               }
            });
   }

   /** Resolves the live element used for title validation. */
   default PwElement titleValidationTarget() {
      throw new UnsupportedOperationException(
            "Implement Modal.titleValidationTarget() for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native title validation. Override for component-specific semantics. */
   default Runnable prepareTitleValidation(String expectedTitle, Duration timeout) {
      if (expectedTitle == null) {
         throw new IllegalArgumentException("Expected modal title must not be null for native validation");
      }
      return NativeValidation.prepare(timeout, this::titleValidationTarget, "Modal.titleValidationTarget",
            (locator, milliseconds) -> assertThat(locator).hasJSProperty("innerText", expectedTitle,
                        new LocatorAssertions.HasJSPropertyOptions().setTimeout(milliseconds)));
   }

   /** Resolves the live element used for content title validation. */
   default PwElement contentTitleValidationTarget() {
      throw new UnsupportedOperationException(
            "Implement Modal.contentTitleValidationTarget() for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native content title validation. Override for component-specific semantics. */
   default Runnable prepareContentTitleValidation(String expectedContentTitle, Duration timeout) {
      if (expectedContentTitle == null) {
         throw new IllegalArgumentException("Expected modal content title must not be null for native validation");
      }
      return NativeValidation.prepare(timeout, this::contentTitleValidationTarget, "Modal.contentTitleValidationTarget",
            (locator, milliseconds) -> assertThat(locator).hasJSProperty("innerText", expectedContentTitle,
                        new LocatorAssertions.HasJSPropertyOptions().setTimeout(milliseconds)));
   }

   /** Resolves the live element used for body text validation. */
   default PwElement bodyTextValidationTarget() {
      throw new UnsupportedOperationException(
            "Implement Modal.bodyTextValidationTarget() for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native body text validation. Override for component-specific semantics. */
   default Runnable prepareBodyTextValidation(String expectedBodyText, Duration timeout) {
      if (expectedBodyText == null) {
         throw new IllegalArgumentException("Expected modal body text must not be null for native validation");
      }
      return NativeValidation.prepare(timeout, this::bodyTextValidationTarget, "Modal.bodyTextValidationTarget",
            (locator, milliseconds) -> assertThat(locator).hasJSProperty("innerText", expectedBodyText,
                        new LocatorAssertions.HasJSPropertyOptions().setTimeout(milliseconds)));
   }
}
