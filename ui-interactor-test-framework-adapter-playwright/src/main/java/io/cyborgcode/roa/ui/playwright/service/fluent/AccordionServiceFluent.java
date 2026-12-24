package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.accordion.AccordionComponentType;
import io.cyborgcode.roa.ui.components.accordion.AccordionServiceCore;
import io.cyborgcode.roa.ui.elements.AccordionUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.accordion.AccordionService;
import io.cyborgcode.roa.ui.service.fluent.AccordionServiceFluentCore;
import java.time.Duration;
import java.util.Arrays;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with accordion components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class AccordionServiceFluent<T extends UiServiceFluent<?>>
      extends AccordionServiceFluentCore<T, PwBy, Page, PwElement> {

   private final AccordionServiceCore<PwElement, PwBy> accordionService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code AccordionServiceFluent}.
    *
    * @param uiServiceFluent  The UI service fluent instance.
    * @param storage          The storage instance for persisting test values.
    * @param accordionService The accordion service instance.
    * @param page             The Playwright Page instance.
    */
   public AccordionServiceFluent(T uiServiceFluent, Storage storage,
                                 AccordionServiceCore<PwElement, PwBy> accordionService, Page page) {
      this(uiServiceFluent, storage, accordionService, () -> page);
   }

   public AccordionServiceFluent(T uiServiceFluent, Storage storage,
                                 AccordionServiceCore<PwElement, PwBy> accordionService,
                                 Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, accordionService, pageLookup);
      this.accordionService = accordionService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   private AccordionService nativeService() {
      if (!(accordionService instanceof AccordionService service)) {
         throw new IllegalStateException("Native accordion validation requires a Playwright AccordionService");
      }
      return service;
   }

   @Override
   public T validateExpandedItems(AccordionUiElementCore<PwBy, Page> element, String... values) {
      return validateExpandedItems(element, false, values);
   }

   @Override
   public T validateExpandedItems(AccordionUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!NativeComponentValidation.useNativeValues(values)) {
         return super.validateExpandedItems(element, soft, values);
      }
      Duration timeout = NativeComponentValidation.timeout();
      AccordionService service = nativeService();
      return nativeValidation.validateCollection(element, soft,
            () -> "[UI - Accordion] Validate expanded items contain " + Arrays.toString(values) + " for " + element,
            locator -> service.prepareExpandedItemsValidation(element.componentType(), locator, timeout, values),
            locator -> service.getExpanded(element.componentType(), locator));
   }

   @Override
   public T validateCollapsedItems(AccordionUiElementCore<PwBy, Page> element, String... values) {
      return validateCollapsedItems(element, false, values);
   }

   @Override
   public T validateCollapsedItems(AccordionUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!NativeComponentValidation.useNativeValues(values)) {
         return super.validateCollapsedItems(element, soft, values);
      }
      Duration timeout = NativeComponentValidation.timeout();
      AccordionService service = nativeService();
      return nativeValidation.validateCollection(element, soft,
            () -> "[UI - Accordion] Validate collapsed items contain " + Arrays.toString(values) + " for " + element,
            locator -> service.prepareCollapsedItemsValidation(element.componentType(), locator, timeout, values),
            locator -> service.getCollapsed(element.componentType(), locator));
   }

   @Override
   public T validateAllItems(AccordionUiElementCore<PwBy, Page> element, String... values) {
      return validateAllItems(element, false, values);
   }

   @Override
   public T validateAllItems(AccordionUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!NativeComponentValidation.useNativeValues(values)) {
         return super.validateAllItems(element, soft, values);
      }
      Duration timeout = NativeComponentValidation.timeout();
      AccordionService service = nativeService();
      return nativeValidation.validateCollection(element, soft,
            () -> "[UI - Accordion] Validate all items contain " + Arrays.toString(values) + " for " + element,
            locator -> service.prepareAllItemsValidation(element.componentType(), locator, timeout, values),
            locator -> service.getAll(element.componentType(), locator));
   }

   @Override
   public T validateAreEnabled(AccordionUiElementCore<PwBy, Page> element) {
      return validateAreEnabled(element, false);
   }

   @Override
   public T validateAreEnabled(AccordionUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateAreEnabled(element, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      AccordionService service = nativeService();
      return nativeValidation.validate(element, soft, true,
            () -> "[UI - Accordion] Validate accordion items are enabled for " + element,
            locator -> service.prepareAllEnabledValidation(element.componentType(), locator, timeout),
            locator -> service.areEnabled(element.<AccordionComponentType>componentType(), locator));
   }
}
