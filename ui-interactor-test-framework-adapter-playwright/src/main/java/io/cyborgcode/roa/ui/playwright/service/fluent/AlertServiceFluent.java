package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.alert.AlertServiceCore;
import io.cyborgcode.roa.ui.elements.AlertUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.alert.AlertService;
import io.cyborgcode.roa.ui.service.fluent.AlertServiceFluentCore;
import java.time.Duration;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with alert components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class AlertServiceFluent<T extends UiServiceFluent<?>>
      extends AlertServiceFluentCore<T, PwBy, Page, PwElement> {

   private final AlertServiceCore<PwElement, PwBy> alertService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code AlertServiceFluent}.
    *
    * @param uiServiceFluent The UI service fluent instance.
    * @param storage         The storage instance for persisting test values.
    * @param alertService    The alert service instance.
    * @param page            The Playwright Page instance.
    */
   public AlertServiceFluent(T uiServiceFluent, Storage storage,
                             AlertServiceCore<PwElement, PwBy> alertService, Page page) {
      this(uiServiceFluent, storage, alertService, () -> page);
   }

   public AlertServiceFluent(T uiServiceFluent, Storage storage,
                             AlertServiceCore<PwElement, PwBy> alertService,
                             Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, alertService, pageLookup);
      this.alertService = alertService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateIsVisible(AlertUiElementCore<PwBy, Page> element) {
      return validateIsVisible(element, false);
   }

   @Override
   public T validateIsVisible(AlertUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsVisible(element, soft);
      }
      return validateVisibility(element, true, soft);
   }

   @Override
   public T validateIsHidden(AlertUiElementCore<PwBy, Page> element) {
      return validateIsHidden(element, false);
   }

   @Override
   public T validateIsHidden(AlertUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsHidden(element, soft);
      }
      return validateVisibility(element, false, soft);
   }

   private T validateVisibility(AlertUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      AlertService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Alert] Validate " + (expected ? "visible" : "hidden") + " for " + element,
            locator -> service.prepareVisibilityValidation(element.componentType(), locator, expected, timeout),
            locator -> service.isVisible(element.componentType(), locator));
   }

   @Override
   public T validateValue(AlertUiElementCore<PwBy, Page> element, String expected) {
      return validateValue(element, expected, false);
   }

   @Override
   public T validateValue(AlertUiElementCore<PwBy, Page> element, String expected, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateValue(element, expected, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      AlertService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Alert] Validate value for " + element,
            locator -> service.prepareValueValidation(element.componentType(), locator, expected, timeout),
            locator -> service.getValue(element.componentType(), locator));
   }

   private AlertService nativeService() {
      if (!(alertService instanceof AlertService service)) {
         throw new IllegalStateException("Native alert validation requires a Playwright AlertService");
      }
      return service;
   }
}
