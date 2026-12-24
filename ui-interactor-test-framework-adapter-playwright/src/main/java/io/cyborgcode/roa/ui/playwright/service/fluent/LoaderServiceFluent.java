package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.loader.LoaderServiceCore;
import io.cyborgcode.roa.ui.elements.LoaderUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.loader.LoaderService;
import io.cyborgcode.roa.ui.service.fluent.LoaderServiceFluentCore;
import java.time.Duration;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with loader components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class LoaderServiceFluent<T extends UiServiceFluent<?>>
      extends LoaderServiceFluentCore<T, PwBy, Page, PwElement> {

   private final LoaderServiceCore<PwElement, PwBy> loaderService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code LoaderServiceFluent}.
    *
    * @param uiServiceFluent The UI service fluent instance.
    * @param storage         The storage instance for persisting test values.
    * @param loaderService   The loader service instance.
    * @param page            The Playwright Page instance.
    */
   public LoaderServiceFluent(T uiServiceFluent, Storage storage,
                              LoaderServiceCore<PwElement, PwBy> loaderService, Page page) {
      this(uiServiceFluent, storage, loaderService, () -> page);
   }

   public LoaderServiceFluent(T uiServiceFluent, Storage storage,
                              LoaderServiceCore<PwElement, PwBy> loaderService,
                              Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, loaderService, pageLookup);
      this.loaderService = loaderService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateIsVisible(LoaderUiElementCore<PwBy, Page> element) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsVisible(element);
      }
      return validateIsVisible(element, false);
   }

   @Override
   public T validateIsVisible(LoaderUiElementCore<PwBy, Page> element, boolean soft) {
      return validateVisibility(element, true, soft);
   }

   @Override
   public T validateIsHidden(LoaderUiElementCore<PwBy, Page> element) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsHidden(element);
      }
      return validateIsHidden(element, false);
   }

   @Override
   public T validateIsHidden(LoaderUiElementCore<PwBy, Page> element, boolean soft) {
      return validateVisibility(element, false, soft);
   }

   private T validateVisibility(LoaderUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return expected ? super.validateIsVisible(element, soft) : super.validateIsHidden(element, soft);
      }
      Duration timeout = NativeComponentValidation.timeout();
      if (!(loaderService instanceof LoaderService nativeService)) {
         throw new IllegalStateException("Native loader validation requires a Playwright LoaderService");
      }
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Loader] Validate loader is " + (expected ? "visible" : "hidden") + " for " + element,
            locator -> nativeService.prepareVisibilityValidation(element.componentType(), locator, expected, timeout),
            locator -> nativeService.isVisible(element.componentType(), locator));
   }
}
