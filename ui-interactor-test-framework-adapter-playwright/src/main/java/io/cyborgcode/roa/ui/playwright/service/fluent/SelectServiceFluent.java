package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.select.SelectServiceCore;
import io.cyborgcode.roa.ui.elements.SelectUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.select.SelectService;
import io.cyborgcode.roa.ui.service.fluent.SelectServiceFluentCore;
import java.time.Duration;
import java.util.Arrays;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with select/dropdown components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class SelectServiceFluent<T extends UiServiceFluent<?>>
      extends SelectServiceFluentCore<T, PwBy, Page, PwElement> {

   private final SelectServiceCore<PwElement, PwBy> selectService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code SelectServiceFluent}.
    *
    * @param uiServiceFluent The UI service fluent instance.
    * @param storage         The storage instance for persisting test values.
    * @param selectService   The select service instance.
    * @param page            The Playwright Page instance.
    */
   public SelectServiceFluent(T uiServiceFluent, Storage storage,
                              SelectServiceCore<PwElement, PwBy> selectService, Page page) {
      this(uiServiceFluent, storage, selectService, () -> page);
   }

   public SelectServiceFluent(T uiServiceFluent, Storage storage,
                              SelectServiceCore<PwElement, PwBy> selectService,
                              Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, selectService, pageLookup);
      this.selectService = selectService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateIsOptionVisible(SelectUiElementCore<PwBy, Page> element, String value) {
      return validateIsOptionVisible(element, value, false);
   }

   @Override
   public T validateIsOptionVisible(SelectUiElementCore<PwBy, Page> element, String value, boolean soft) {
      if (value == null || !getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsOptionVisible(element, value, soft);
      }
      return validateVisibility(element, value, true, soft);
   }

   @Override
   public T validateIsOptionHidden(SelectUiElementCore<PwBy, Page> element, String value) {
      return validateIsOptionHidden(element, value, false);
   }

   @Override
   public T validateIsOptionHidden(SelectUiElementCore<PwBy, Page> element, String value, boolean soft) {
      if (value == null || !getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsOptionHidden(element, value, soft);
      }
      return validateVisibility(element, value, false, soft);
   }

   @Override
   public T validateIsOptionEnabled(SelectUiElementCore<PwBy, Page> element, String value) {
      return validateIsOptionEnabled(element, value, false);
   }

   @Override
   public T validateIsOptionEnabled(SelectUiElementCore<PwBy, Page> element, String value, boolean soft) {
      if (value == null || !getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsOptionEnabled(element, value, soft);
      }
      return validateEnabled(element, value, true, soft);
   }

   @Override
   public T validateIsOptionDisabled(SelectUiElementCore<PwBy, Page> element, String value) {
      return validateIsOptionDisabled(element, value, false);
   }

   @Override
   public T validateIsOptionDisabled(SelectUiElementCore<PwBy, Page> element, String value, boolean soft) {
      if (value == null || !getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsOptionDisabled(element, value, soft);
      }
      return validateEnabled(element, value, false, soft);
   }

   private T validateVisibility(SelectUiElementCore<PwBy, Page> element, String value, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      SelectService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Select] Validate option " + value + " is " + (expected ? "visible" : "hidden") + " for " + element,
            locator -> service.prepareVisibilityValidation(element.componentType(), locator, value, expected, timeout),
            locator -> service.isOptionVisible(element.componentType(), locator, value));
   }

   private T validateEnabled(SelectUiElementCore<PwBy, Page> element, String value, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      SelectService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Select] Validate option " + value + " is " + (expected ? "enabled" : "disabled") + " for " + element,
            locator -> service.prepareEnabledValidation(element.componentType(), locator, value, expected, timeout),
            locator -> service.isOptionEnabled(element.componentType(), locator, value));
   }

   private SelectService nativeService() {
      if (!(selectService instanceof SelectService service)) {
         throw new IllegalStateException("Native select validation requires a Playwright SelectService");
      }
      return service;
   }

   @Override
   public T validateAvailableOptions(SelectUiElementCore<PwBy, Page> element, String... values) {
      return validateAvailableOptions(element, false, values);
   }

   @Override
   public T validateAvailableOptions(SelectUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!NativeComponentValidation.useNativeValues(values)) {
         return super.validateAvailableOptions(element, soft, values);
      }
      Duration timeout = NativeComponentValidation.timeout();
      SelectService service = nativeService();
      return nativeValidation.validateCollection(element, soft,
            () -> "[UI - Select] Validate available options contain " + Arrays.toString(values) + " for " + element,
            locator -> service.prepareAvailableOptionsValidation(element.componentType(), locator, timeout, values),
            locator -> service.getAvailableOptions(element.componentType(), locator));
   }

   @Override
   public T validateAvailableOptions(SelectUiElementCore<PwBy, Page> element, int count) {
      return validateAvailableOptions(element, false, count);
   }

   @Override
   public T validateAvailableOptions(SelectUiElementCore<PwBy, Page> element, boolean soft, int count) {
      if (count < 0 || !getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateAvailableOptions(element, soft, count);
      }
      Duration timeout = NativeComponentValidation.timeout();
      SelectService service = nativeService();
      return nativeValidation.validateCollection(element, soft,
            () -> "[UI - Select] Validate available option count is " + count + " for " + element,
            locator -> service.prepareAvailableOptionsCountValidation(element.componentType(), locator, count, timeout),
            locator -> service.getAvailableOptions(element.componentType(), locator));
   }

   @Override
   public T validateSelectedOptions(SelectUiElementCore<PwBy, Page> element, String... values) {
      return validateSelectedOptions(element, false, values);
   }

   @Override
   public T validateSelectedOptions(SelectUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!NativeComponentValidation.useNativeValues(values)) {
         return super.validateSelectedOptions(element, soft, values);
      }
      Duration timeout = NativeComponentValidation.timeout();
      SelectService service = nativeService();
      return nativeValidation.validateCollection(element, soft,
            () -> "[UI - Select] Validate selected options contain " + Arrays.toString(values) + " for " + element,
            locator -> service.prepareSelectedOptionsValidation(element.componentType(), locator, timeout, values),
            locator -> service.getSelectedOptions(element.componentType(), locator));
   }
}
