package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.input.InputServiceCore;
import io.cyborgcode.roa.ui.elements.InputUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.input.InputService;
import io.cyborgcode.roa.ui.service.fluent.InputServiceFluentCore;
import java.time.Duration;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with input components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class InputServiceFluent<T extends UiServiceFluent<?>>
      extends InputServiceFluentCore<T, PwBy, Page, PwElement> {

   private final InputServiceCore<PwElement, PwBy> inputService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code InputServiceFluent}.
    *
    * @param uiServiceFluent The UI service fluent instance.
    * @param storage         The storage instance for persisting test values.
    * @param inputService    The input service instance.
    * @param page            The Playwright Page instance.
    */
   public InputServiceFluent(T uiServiceFluent, Storage storage,
                             InputServiceCore<PwElement, PwBy> inputService, Page page) {
      this(uiServiceFluent, storage, inputService, () -> page);
   }

   public InputServiceFluent(T uiServiceFluent, Storage storage,
                             InputServiceCore<PwElement, PwBy> inputService,
                             Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, inputService, pageLookup);
      this.inputService = inputService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateValue(InputUiElementCore<PwBy, Page> element, String expectedValue) {
      return validateValue(element, expectedValue, false);
   }

   @Override
   public T validateValue(InputUiElementCore<PwBy, Page> element, String expectedValue, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateValue(element, expectedValue, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      InputService nativeService = nativeService();
      return nativeValidation.validate(element, soft, expectedValue,
            () -> "[UI - Input] Validate input value for " + element,
            locator -> nativeService.prepareValueValidation(element.componentType(), locator, expectedValue, timeout),
            locator -> nativeService.getValue(element.componentType(), locator));
   }

   @Override
   public T validateIsEnabled(InputUiElementCore<PwBy, Page> element) {
      return validateIsEnabled(element, false);
   }

   @Override
   public T validateIsEnabled(InputUiElementCore<PwBy, Page> element, boolean soft) {
      return validateEnabled(element, true, soft);
   }

   @Override
   public T validateIsDisabled(InputUiElementCore<PwBy, Page> element) {
      return validateIsDisabled(element, false);
   }

   @Override
   public T validateIsDisabled(InputUiElementCore<PwBy, Page> element, boolean soft) {
      return validateEnabled(element, false, soft);
   }

   private T validateEnabled(InputUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return expected ? super.validateIsEnabled(element, soft) : super.validateIsDisabled(element, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      InputService nativeService = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Input] Validate input is " + (expected ? "enabled" : "disabled") + " for " + element,
            locator -> nativeService.prepareEnabledValidation(element.componentType(), locator, expected, timeout),
            locator -> nativeService.isEnabled(element.componentType(), locator));
   }

   @Override
   public T validateErrorMessage(InputUiElementCore<PwBy, Page> element, String expectedMessage) {
      return validateErrorMessage(element, expectedMessage, false);
   }

   @Override
   public T validateErrorMessage(InputUiElementCore<PwBy, Page> element, String expectedMessage, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateErrorMessage(element, expectedMessage, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      InputService nativeService = nativeService();
      return nativeValidation.validate(element, soft, expectedMessage,
            () -> "[UI - Input] Validate input error message for " + element,
            locator -> nativeService.prepareErrorMessageValidation(element.componentType(), locator, expectedMessage,
                  timeout),
            locator -> nativeService.getErrorMessage(element.componentType(), locator));
   }

   private InputService nativeService() {
      if (!(inputService instanceof InputService service)) {
         throw new IllegalStateException("Native input validation requires a Playwright InputService");
      }
      return service;
   }

}
