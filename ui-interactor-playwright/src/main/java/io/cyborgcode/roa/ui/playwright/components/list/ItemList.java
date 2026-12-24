package io.cyborgcode.roa.ui.playwright.components.list;

import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.components.list.ItemListCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * Playwright-specific list component interface.
 *
 * <p>Binds the core generic {@link ItemListCore}
 * to Playwright's {@link PwElement} type and supports native item state validation.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface ItemList extends ItemListCore<PwElement, PwBy> {

   /** Resolves the live, single logical list item used by the component's state methods. */
   default PwElement validationTarget(PwBy selector, String value) {
      throw new UnsupportedOperationException(
            "Implement ItemList.validationTarget(PwBy, String) for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares native enabled validation. Override for component-specific semantics. */
   default Runnable prepareEnabledValidation(PwBy selector, String value, boolean expectedEnabled, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, locator -> validationTarget(locator, value),
            "ItemList.validationTarget", (locator, milliseconds) -> {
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

   /** Prepares native visibility validation. Override when missing items have different semantics. */
   default Runnable prepareVisibilityValidation(PwBy selector, String value, boolean expectedVisible, Duration timeout) {
      return NativeValidation.prepare(selector, timeout, locator -> visibilityValidationTarget(locator, value),
            "ItemList.visibilityValidationTarget", (locator, milliseconds) -> {
               if (expectedVisible) {
                  assertThat(locator).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(milliseconds));
               } else {
                  assertThat(locator).isHidden(new LocatorAssertions.IsHiddenOptions().setTimeout(milliseconds));
               }
            });
   }

   /**
    * Prepares native selection validation using the component's own selection semantics.
    *
    * <p>Resolve and check the live target during preparation, then return a {@link Runnable}
    * that executes the native assertion with the requested state and timeout. The caller executes
    * the returned assertion within the validation lifecycle, including soft assertion handling.
    * {@link NativeValidation#prepare(PwBy, Duration, java.util.function.Function, String, java.util.function.BiConsumer)}
    * provides this preparation and deferred execution pattern.
    */
   default Runnable prepareSelectedValidation(PwBy selector, String value, boolean expectedSelected, Duration timeout) {
      throw new UnsupportedOperationException(
            "Implement ItemList.prepareSelectedValidation(PwBy, String, boolean, Duration) "
                  + "for the list's selection mechanism, or set validation.retry.enabled=false");
   }

   /**
    * Resolves exactly one live element if and only if getSelected contains every expected value.
    * Membership is exact, unordered, permits extra values, and ignores repeated expectations.
    */
   default PwElement selectedItemsValidationTarget(PwBy selector, String... values) {
      throw new UnsupportedOperationException(
            "Implement ItemList.selectedItemsValidationTarget or ItemList.prepareSelectedItemsValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareSelectedItemsValidation(PwBy selector, Duration timeout, String... values) {
      return NativeValidation.prepareCount(selector, timeout, locator -> selectedItemsValidationTarget(locator, values),
            "ItemList.selectedItemsValidationTarget", 1);
   }

   /**
    * Resolves exactly one live element if and only if getAll contains every expected value.
    * Membership is exact, unordered, permits extra values, and ignores repeated expectations.
    */
   default PwElement allItemsValidationTarget(PwBy selector, String... values) {
      throw new UnsupportedOperationException(
            "Implement ItemList.allItemsValidationTarget or ItemList.prepareAllItemsValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareAllItemsValidation(PwBy selector, Duration timeout, String... values) {
      return NativeValidation.prepareCount(selector, timeout, locator -> allItemsValidationTarget(locator, values),
            "ItemList.allItemsValidationTarget", 1);
   }

   /**
    * Resolves exactly one live element if and only if areSelected returns true for the requested items.
    */
   default PwElement allSelectedValidationTarget(PwBy selector, String... values) {
      throw new UnsupportedOperationException(
            "Implement ItemList.allSelectedValidationTarget or ItemList.prepareAllSelectedValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareAllSelectedValidation(PwBy selector, Duration timeout, String... values) {
      return NativeValidation.prepareCount(selector, timeout, locator -> allSelectedValidationTarget(locator, values),
            "ItemList.allSelectedValidationTarget", 1);
   }

   /**
    * Resolves exactly one live element if and only if areEnabled returns true for the requested items.
    */
   default PwElement allEnabledValidationTarget(PwBy selector, String... values) {
      throw new UnsupportedOperationException(
            "Implement ItemList.allEnabledValidationTarget or ItemList.prepareAllEnabledValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareAllEnabledValidation(PwBy selector, Duration timeout, String... values) {
      return NativeValidation.prepareCount(selector, timeout, locator -> allEnabledValidationTarget(locator, values),
            "ItemList.allEnabledValidationTarget", 1);
   }

   /**
    * Resolves exactly one live element if and only if areVisible returns true for the requested items.
    */
   default PwElement allVisibleValidationTarget(PwBy selector, String... values) {
      throw new UnsupportedOperationException(
            "Implement ItemList.allVisibleValidationTarget or ItemList.prepareAllVisibleValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareAllVisibleValidation(PwBy selector, Duration timeout, String... values) {
      return NativeValidation.prepareCount(selector, timeout, locator -> allVisibleValidationTarget(locator, values),
            "ItemList.allVisibleValidationTarget", 1);
   }
}
