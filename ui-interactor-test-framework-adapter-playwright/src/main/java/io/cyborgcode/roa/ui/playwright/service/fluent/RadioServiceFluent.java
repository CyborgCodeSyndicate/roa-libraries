package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.radio.RadioServiceCore;
import io.cyborgcode.roa.ui.elements.RadioUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.radio.RadioService;
import io.cyborgcode.roa.ui.service.fluent.RadioServiceFluentCore;
import java.time.Duration;
import java.util.Arrays;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with radio button components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class RadioServiceFluent<T extends UiServiceFluent<?>>
      extends RadioServiceFluentCore<T, PwBy, Page, PwElement> {

   private final RadioServiceCore<PwElement, PwBy> radioService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code RadioServiceFluent}.
    *
    * @param uiServiceFluent The UI service fluent instance.
    * @param storage         The storage instance for persisting test values.
    * @param radioService    The radio service instance.
    * @param page            The Playwright Page instance.
    */
   public RadioServiceFluent(T uiServiceFluent, Storage storage,
                             RadioServiceCore<PwElement, PwBy> radioService, Page page) {
      this(uiServiceFluent, storage, radioService, () -> page);
   }

   public RadioServiceFluent(T uiServiceFluent, Storage storage,
                             RadioServiceCore<PwElement, PwBy> radioService,
                             Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, radioService, pageLookup);
      this.radioService = radioService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateIsEnabled(RadioUiElementCore<PwBy, Page> element) {
      return validateIsEnabled(element, false);
   }

   @Override
   public T validateIsEnabled(RadioUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsEnabled(element, soft);
      }
      return validateEnabled(element, true, soft);
   }

   @Override
   public T validateIsDisabled(RadioUiElementCore<PwBy, Page> element) {
      return validateIsDisabled(element, false);
   }

   @Override
   public T validateIsDisabled(RadioUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsDisabled(element, soft);
      }
      return validateEnabled(element, false, soft);
   }

   private T validateEnabled(RadioUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      RadioService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Radio] Validate " + (expected ? "enabled" : "disabled") + " for " + element,
            locator -> service.prepareEnabledValidation(element.componentType(), locator, expected, timeout),
            locator -> service.isEnabled(element.componentType(), locator));
   }

   @Override
   public T validateIsSelected(RadioUiElementCore<PwBy, Page> element) {
      return validateIsSelected(element, false);
   }

   @Override
   public T validateIsSelected(RadioUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsSelected(element, soft);
      }
      return validateSelected(element, true, soft);
   }

   @Override
   public T validateIsNotSelected(RadioUiElementCore<PwBy, Page> element) {
      return validateIsNotSelected(element, false);
   }

   @Override
   public T validateIsNotSelected(RadioUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsNotSelected(element, soft);
      }
      return validateSelected(element, false, soft);
   }

   private T validateSelected(RadioUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      RadioService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Radio] Validate " + (expected ? "selected" : "not selected") + " for " + element,
            locator -> service.prepareSelectedValidation(element.componentType(), locator, expected, timeout),
            locator -> service.isSelected(element.componentType(), locator));
   }

   @Override
   public T validateIsVisible(RadioUiElementCore<PwBy, Page> element) {
      return validateIsVisible(element, false);
   }

   @Override
   public T validateIsVisible(RadioUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsVisible(element, soft);
      }
      return validateVisibility(element, true, soft);
   }

   @Override
   public T validateIsHidden(RadioUiElementCore<PwBy, Page> element) {
      return validateIsHidden(element, false);
   }

   @Override
   public T validateIsHidden(RadioUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsHidden(element, soft);
      }
      return validateVisibility(element, false, soft);
   }

   private T validateVisibility(RadioUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      RadioService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Radio] Validate " + (expected ? "visible" : "hidden") + " for " + element,
            locator -> service.prepareVisibilityValidation(element.componentType(), locator, expected, timeout),
            locator -> service.isVisible(element.componentType(), locator));
   }

   private RadioService nativeService() {
      if (!(radioService instanceof RadioService service)) {
         throw new IllegalStateException("Native radio validation requires a Playwright RadioService");
      }
      return service;
   }

   @Override
   public T validateAllRadioInputs(RadioUiElementCore<PwBy, Page> element, String... values) {
      return validateAllRadioInputs(element, false, values);
   }

   @Override
   public T validateAllRadioInputs(RadioUiElementCore<PwBy, Page> element, boolean soft, String... values) {
      if (!NativeComponentValidation.useNativeValues(values)) {
         return super.validateAllRadioInputs(element, soft, values);
      }
      Duration timeout = NativeComponentValidation.timeout();
      RadioService service = nativeService();
      return nativeValidation.validateCollection(element, soft,
            () -> "[UI - Radio] Validate radio inputs contain " + Arrays.toString(values) + " for " + element,
            locator -> service.prepareAllRadioInputsValidation(element.componentType(), locator, timeout, values),
            locator -> service.getAll(element.componentType(), locator));
   }

   @Override
   public T validateSelected(RadioUiElementCore<PwBy, Page> element, String value) {
      return validateSelected(element, value, false);
   }

   @Override
   public T validateSelected(RadioUiElementCore<PwBy, Page> element, String value, boolean soft) {
      if (value == null || !getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateSelected(element, value, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      RadioService service = nativeService();
      return nativeValidation.validate(element, soft, value,
            () -> "[UI - Radio] Validate selected radio value is " + value + " for " + element,
            locator -> service.prepareSelectedValueValidation(element.componentType(), locator, value, timeout),
            locator -> service.getSelected(element.componentType(), locator));
   }
}
