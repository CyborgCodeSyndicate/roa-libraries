package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.toggle.ToggleServiceCore;
import io.cyborgcode.roa.ui.elements.ToggleUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.toggle.ToggleService;
import io.cyborgcode.roa.ui.service.fluent.ToggleServiceFluentCore;
import java.time.Duration;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with toggle components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class ToggleServiceFluent<T extends UiServiceFluent<?>>
      extends ToggleServiceFluentCore<T, PwBy, Page, PwElement> {

   private final ToggleServiceCore<PwElement, PwBy> toggleService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code ToggleServiceFluent}.
    *
    * @param uiServiceFluent The UI service fluent instance.
    * @param storage         The storage instance for persisting test values.
    * @param toggleService   The toggle service instance.
    * @param page            The Playwright Page instance.
    */
   public ToggleServiceFluent(T uiServiceFluent, Storage storage,
                              ToggleServiceCore<PwElement, PwBy> toggleService, Page page) {
      this(uiServiceFluent, storage, toggleService, () -> page);
   }

   public ToggleServiceFluent(T uiServiceFluent, Storage storage,
                              ToggleServiceCore<PwElement, PwBy> toggleService,
                              Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, toggleService, pageLookup);
      this.toggleService = toggleService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateIsEnabled(ToggleUiElementCore<PwBy, Page> element) {
      return validateIsEnabled(element, false);
   }

   @Override
   public T validateIsEnabled(ToggleUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsEnabled(element, soft);
      }
      return validateEnabled(element, true, soft);
   }

   @Override
   public T validateIsDisabled(ToggleUiElementCore<PwBy, Page> element) {
      return validateIsDisabled(element, false);
   }

   @Override
   public T validateIsDisabled(ToggleUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsDisabled(element, soft);
      }
      return validateEnabled(element, false, soft);
   }

   private T validateEnabled(ToggleUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      ToggleService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Toggle] Validate " + (expected ? "enabled" : "disabled") + " for " + element,
            locator -> service.prepareEnabledValidation(element.componentType(), locator, expected, timeout),
            locator -> service.isEnabled(element.componentType(), locator));
   }

   @Override
   public T validateIsActivated(ToggleUiElementCore<PwBy, Page> element) {
      return validateIsActivated(element, false);
   }

   @Override
   public T validateIsActivated(ToggleUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsActivated(element, soft);
      }
      return validateActivated(element, true, soft);
   }

   @Override
   public T validateIsDeactivated(ToggleUiElementCore<PwBy, Page> element) {
      return validateIsDeactivated(element, false);
   }

   @Override
   public T validateIsDeactivated(ToggleUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsDeactivated(element, soft);
      }
      return validateActivated(element, false, soft);
   }

   private T validateActivated(ToggleUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      ToggleService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Toggle] Validate " + (expected ? "activated" : "deactivated") + " for " + element,
            locator -> service.prepareActivatedValidation(element.componentType(), locator, expected, timeout),
            locator -> service.isActivated(element.componentType(), locator));
   }

   private ToggleService nativeService() {
      if (!(toggleService instanceof ToggleService service)) {
         throw new IllegalStateException("Native toggle validation requires a Playwright ToggleService");
      }
      return service;
   }
}
