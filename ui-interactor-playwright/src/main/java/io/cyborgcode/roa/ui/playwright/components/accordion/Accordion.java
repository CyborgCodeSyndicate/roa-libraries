package io.cyborgcode.roa.ui.playwright.components.accordion;

import io.cyborgcode.roa.ui.components.accordion.AccordionCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import java.time.Duration;

/**
 * Playwright-specific accordion component interface.
 *
 * <p>Binds the core generic {@link AccordionCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface Accordion extends AccordionCore<PwElement, PwBy> {

   /**
    * Resolves exactly one live element if and only if getExpanded contains every expected value.
    * Membership is exact, unordered, permits extra values, and ignores repeated expectations.
    */
   default PwElement expandedItemsValidationTarget(PwBy selector, String... values) {
      throw new UnsupportedOperationException(
            "Implement Accordion.expandedItemsValidationTarget or Accordion.prepareExpandedItemsValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareExpandedItemsValidation(PwBy selector, Duration timeout, String... values) {
      return NativeValidation.prepareCount(selector, timeout, locator -> expandedItemsValidationTarget(locator, values),
            "Accordion.expandedItemsValidationTarget", 1);
   }

   /**
    * Resolves exactly one live element if and only if getCollapsed contains every expected value.
    * Membership is exact, unordered, permits extra values, and ignores repeated expectations.
    */
   default PwElement collapsedItemsValidationTarget(PwBy selector, String... values) {
      throw new UnsupportedOperationException(
            "Implement Accordion.collapsedItemsValidationTarget or Accordion.prepareCollapsedItemsValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareCollapsedItemsValidation(PwBy selector, Duration timeout, String... values) {
      return NativeValidation.prepareCount(selector, timeout, locator -> collapsedItemsValidationTarget(locator, values),
            "Accordion.collapsedItemsValidationTarget", 1);
   }

   /**
    * Resolves exactly one live element if and only if getAll contains every expected value.
    * Membership is exact, unordered, permits extra values, and ignores repeated expectations.
    */
   default PwElement allItemsValidationTarget(PwBy selector, String... values) {
      throw new UnsupportedOperationException(
            "Implement Accordion.allItemsValidationTarget or Accordion.prepareAllItemsValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareAllItemsValidation(PwBy selector, Duration timeout, String... values) {
      return NativeValidation.prepareCount(selector, timeout, locator -> allItemsValidationTarget(locator, values),
            "Accordion.allItemsValidationTarget", 1);
   }

   /**
    * Resolves exactly one live element if and only if areEnabled(PwBy...) returns true for the single descriptor locator.
    */
   default PwElement allEnabledValidationTarget(PwBy selector) {
      throw new UnsupportedOperationException(
            "Implement Accordion.allEnabledValidationTarget or Accordion.prepareAllEnabledValidation for native Playwright validation, "
                  + "or set validation.retry.enabled=false");
   }

   /** Prepares one native assertion. Override when the component requires a different equivalent condition. */
   default Runnable prepareAllEnabledValidation(PwBy selector, Duration timeout) {
      return NativeValidation.prepareCount(selector, timeout, locator -> allEnabledValidationTarget(locator),
            "Accordion.allEnabledValidationTarget", 1);
   }
}
