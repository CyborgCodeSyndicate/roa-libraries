package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.list.ItemListServiceCore;
import io.cyborgcode.roa.ui.elements.ListUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.list.ItemListService;
import io.cyborgcode.roa.ui.service.fluent.ListServiceFluentCore;
import java.time.Duration;
import java.util.Arrays;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with list components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class ListServiceFluent<T extends UiServiceFluent<?>>
      extends ListServiceFluentCore<T, PwBy, Page, PwElement> {

   private final ItemListServiceCore<PwElement, PwBy> itemListService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code ListServiceFluent}.
    *
    * @param uiServiceFluent  The UI service fluent instance.
    * @param storage          The storage instance for persisting test values.
    * @param itemListService  The item list service instance.
    * @param page             The Playwright Page instance.
    */
   public ListServiceFluent(T uiServiceFluent, Storage storage,
                            ItemListServiceCore<PwElement, PwBy> itemListService, Page page) {
      this(uiServiceFluent, storage, itemListService, () -> page);
   }

   public ListServiceFluent(T uiServiceFluent, Storage storage,
                            ItemListServiceCore<PwElement, PwBy> itemListService,
                            Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, itemListService, pageLookup);
      this.itemListService = itemListService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateIsSelected(ListUiElementCore<PwBy, Page> element, String value) {
      return validateIsSelected(element, false, value);
   }

   @Override
   public T validateIsSelected(ListUiElementCore<PwBy, Page> element, boolean soft, String value) {
      if (!shouldUseNativeValidation(value)) {
         return super.validateIsSelected(element, soft, value);
      }
      return validateSelected(element, value, true, soft);
   }

   @Override
   public T validateAreSelected(ListUiElementCore<PwBy, Page> element, String... values) {
      return validateAreSelected(element, false, values);
   }

   @Override
   public T validateAreSelected(ListUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!NativeComponentValidation.useNativeValues(values)) {
         return super.validateAreSelected(element, soft, values);
      }
      if (values.length == 1) {
         return validateSelected(element, values[0], true, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      ItemListService service = nativeService();
      return nativeValidation.validate(element, soft, true,
            () -> "[UI - List] Validate items " + Arrays.toString(values) + " are selected for " + element,
            locator -> service.prepareAllSelectedValidation(element.componentType(), locator, timeout, values),
            locator -> service.areSelected(element.componentType(), locator, values));
   }

   @Override
   public T validateIsNotSelected(ListUiElementCore<PwBy, Page> element, String value) {
      return validateIsNotSelected(element, false, value);
   }

   @Override
   public T validateIsNotSelected(ListUiElementCore<PwBy, Page> element, boolean soft, String value) {
      if (!shouldUseNativeValidation(value)) {
         return super.validateIsNotSelected(element, soft, value);
      }
      return validateSelected(element, value, false, soft);
   }

   @Override
   public T validateAreNotSelected(ListUiElementCore<PwBy, Page> element, String... values) {
      return validateAreNotSelected(element, false, values);
   }

   @Override
   public T validateAreNotSelected(ListUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!shouldUseNativeValidation(values)) {
         return super.validateAreNotSelected(element, soft, values);
      }
      return validateSelected(element, values[0], false, soft);
   }

   @Override
   public T validateIsEnabled(ListUiElementCore<PwBy, Page> element, String value) {
      return validateIsEnabled(element, false, value);
   }

   @Override
   public T validateIsEnabled(ListUiElementCore<PwBy, Page> element, boolean soft, String value) {
      if (!shouldUseNativeValidation(value)) {
         return super.validateIsEnabled(element, soft, value);
      }
      return validateEnabled(element, value, true, soft);
   }

   @Override
   public T validateAreEnabled(ListUiElementCore<PwBy, Page> element, String... values) {
      return validateAreEnabled(element, false, values);
   }

   @Override
   public T validateAreEnabled(ListUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!NativeComponentValidation.useNativeValues(values)) {
         return super.validateAreEnabled(element, soft, values);
      }
      if (values.length == 1) {
         return validateEnabled(element, values[0], true, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      ItemListService service = nativeService();
      return nativeValidation.validate(element, soft, true,
            () -> "[UI - List] Validate items " + Arrays.toString(values) + " are enabled for " + element,
            locator -> service.prepareAllEnabledValidation(element.componentType(), locator, timeout, values),
            locator -> service.areEnabled(element.componentType(), locator, values));
   }

   @Override
   public T validateIsDisabled(ListUiElementCore<PwBy, Page> element, String value) {
      return validateIsDisabled(element, false, value);
   }

   @Override
   public T validateIsDisabled(ListUiElementCore<PwBy, Page> element, boolean soft, String value) {
      if (!shouldUseNativeValidation(value)) {
         return super.validateIsDisabled(element, soft, value);
      }
      return validateEnabled(element, value, false, soft);
   }

   @Override
   public T validateAreDisabled(ListUiElementCore<PwBy, Page> element, String... values) {
      return validateAreDisabled(element, false, values);
   }

   @Override
   public T validateAreDisabled(ListUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!shouldUseNativeValidation(values)) {
         return super.validateAreDisabled(element, soft, values);
      }
      return validateEnabled(element, values[0], false, soft);
   }

   @Override
   public T validateIsVisible(ListUiElementCore<PwBy, Page> element, String value) {
      return validateIsVisible(element, false, value);
   }

   @Override
   public T validateIsVisible(ListUiElementCore<PwBy, Page> element, boolean soft, String value) {
      if (!shouldUseNativeValidation(value)) {
         return super.validateIsVisible(element, soft, value);
      }
      return validateVisibility(element, value, true, soft);
   }

   @Override
   public T validateAreVisible(ListUiElementCore<PwBy, Page> element, String... values) {
      return validateAreVisible(element, false, values);
   }

   @Override
   public T validateAreVisible(ListUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!NativeComponentValidation.useNativeValues(values)) {
         return super.validateAreVisible(element, soft, values);
      }
      if (values.length == 1) {
         return validateVisibility(element, values[0], true, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      ItemListService service = nativeService();
      return nativeValidation.validate(element, soft, true,
            () -> "[UI - List] Validate items " + Arrays.toString(values) + " are visible for " + element,
            locator -> service.prepareAllVisibleValidation(element.componentType(), locator, timeout, values),
            locator -> service.areVisible(element.componentType(), locator, values));
   }

   @Override
   public T validateIsHidden(ListUiElementCore<PwBy, Page> element, String value) {
      return validateIsHidden(element, false, value);
   }

   @Override
   public T validateIsHidden(ListUiElementCore<PwBy, Page> element, boolean soft, String value) {
      if (!shouldUseNativeValidation(value)) {
         return super.validateIsHidden(element, soft, value);
      }
      return validateVisibility(element, value, false, soft);
   }

   @Override
   public T validateAreHidden(ListUiElementCore<PwBy, Page> element, String... values) {
      return validateAreHidden(element, false, values);
   }

   @Override
   public T validateAreHidden(ListUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!shouldUseNativeValidation(values)) {
         return super.validateAreHidden(element, soft, values);
      }
      return validateVisibility(element, values[0], false, soft);
   }

   private T validateSelected(ListUiElementCore<PwBy, Page> element, String value, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      ItemListService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - List] Validate item " + value + " is " + (expected ? "selected" : "not selected") + " for " + element,
            locator -> service.prepareSelectedValidation(element.componentType(), locator, value, expected, timeout),
            locator -> service.areSelected(element.componentType(), locator, value));
   }

   private T validateEnabled(ListUiElementCore<PwBy, Page> element, String value, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      ItemListService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - List] Validate item " + value + " is " + (expected ? "enabled" : "disabled") + " for " + element,
            locator -> service.prepareEnabledValidation(element.componentType(), locator, value, expected, timeout),
            locator -> service.areEnabled(element.componentType(), locator, value));
   }

   private T validateVisibility(ListUiElementCore<PwBy, Page> element, String value, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      ItemListService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - List] Validate item " + value + " is " + (expected ? "visible" : "hidden") + " for " + element,
            locator -> service.prepareVisibilityValidation(element.componentType(), locator, value, expected, timeout),
            locator -> service.areVisible(element.componentType(), locator, value));
   }

   private boolean shouldUseNativeValidation(String... values) {
      return values != null && values.length == 1 && values[0] != null
            && getPlaywrightConfig().validationRetryEnabled();
   }

   private ItemListService nativeService() {
      if (!(itemListService instanceof ItemListService service)) {
         throw new IllegalStateException("Native list validation requires a Playwright ItemListService");
      }
      return service;
   }

   @Override
   public T validateSelectedItems(ListUiElementCore<PwBy, Page> element, String... values) {
      return validateSelectedItems(element, false, values);
   }

   @Override
   public T validateSelectedItems(ListUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!NativeComponentValidation.useNativeValues(values)) {
         return super.validateSelectedItems(element, soft, values);
      }
      Duration timeout = NativeComponentValidation.timeout();
      ItemListService service = nativeService();
      return nativeValidation.validateCollection(element, soft,
            () -> "[UI - List] Validate selected items contain " + Arrays.toString(values) + " for " + element,
            locator -> service.prepareSelectedItemsValidation(element.componentType(), locator, timeout, values),
            locator -> service.getSelected(element.componentType(), locator));
   }

   @Override
   public T validateAllItems(ListUiElementCore<PwBy, Page> element, String... values) {
      return validateAllItems(element, false, values);
   }

   @Override
   public T validateAllItems(ListUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!NativeComponentValidation.useNativeValues(values)) {
         return super.validateAllItems(element, soft, values);
      }
      Duration timeout = NativeComponentValidation.timeout();
      ItemListService service = nativeService();
      return nativeValidation.validateCollection(element, soft,
            () -> "[UI - List] Validate all items contain " + Arrays.toString(values) + " for " + element,
            locator -> service.prepareAllItemsValidation(element.componentType(), locator, timeout, values),
            locator -> service.getAll(element.componentType(), locator));
   }
}
