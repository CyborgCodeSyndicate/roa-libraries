package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxServiceCore;
import io.cyborgcode.roa.ui.elements.CheckboxUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.checkbox.CheckboxService;
import io.cyborgcode.roa.ui.service.fluent.CheckboxServiceFluentCore;
import java.time.Duration;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with checkbox components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class CheckboxServiceFluent<T extends UiServiceFluent<?>>
      extends CheckboxServiceFluentCore<T, PwBy, Page, PwElement> {

   private final CheckboxServiceCore<PwElement, PwBy> checkboxService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code CheckboxServiceFluent}.
    *
    * @param uiServiceFluent  The UI service fluent instance.
    * @param storage          The storage instance for persisting test values.
    * @param checkboxService  The checkbox service instance.
    * @param page             The Playwright Page instance.
    */
   public CheckboxServiceFluent(T uiServiceFluent, Storage storage,
                                CheckboxServiceCore<PwElement, PwBy> checkboxService, Page page) {
      this(uiServiceFluent, storage, checkboxService, () -> page);
   }

   public CheckboxServiceFluent(T uiServiceFluent, Storage storage,
                                CheckboxServiceCore<PwElement, PwBy> checkboxService,
                                Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, checkboxService, pageLookup);
      this.checkboxService = checkboxService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateIsSelected(CheckboxUiElementCore<PwBy, Page> element) {
      return validateIsSelected(element, false);
   }

   @Override
   public T validateIsSelected(CheckboxUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsSelected(element, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      CheckboxService nativeService = nativeService();
      return nativeValidation.validate(element, soft, true,
            () -> "[UI - Checkbox] Validate checkbox is selected for " + element,
            locator -> nativeService.prepareSelectedValidation(element.componentType(), locator, timeout),
            locator -> nativeService.areSelected((CheckboxComponentType) element.componentType(), locator));
   }

   @Override
   public T validateIsEnabled(CheckboxUiElementCore<PwBy, Page> element) {
      return validateIsEnabled(element, false);
   }

   @Override
   public T validateIsEnabled(CheckboxUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsEnabled(element, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      CheckboxService nativeService = nativeService();
      return nativeValidation.validate(element, soft, true,
            () -> "[UI - Checkbox] Validate checkbox is enabled for " + element,
            locator -> nativeService.prepareEnabledValidation(element.componentType(), locator, timeout),
            locator -> nativeService.areEnabled((CheckboxComponentType) element.componentType(), locator));
   }

   private CheckboxService nativeService() {
      if (!(checkboxService instanceof CheckboxService service)) {
         throw new IllegalStateException("Native checkbox validation requires a Playwright CheckboxService");
      }
      return service;
   }
}
