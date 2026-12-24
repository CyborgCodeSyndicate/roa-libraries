package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.tab.TabServiceCore;
import io.cyborgcode.roa.ui.elements.TabUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.tab.TabService;
import io.cyborgcode.roa.ui.service.fluent.TabServiceFluentCore;
import java.time.Duration;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with tab components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class TabServiceFluent<T extends UiServiceFluent<?>>
      extends TabServiceFluentCore<T, PwBy, Page, PwElement> {

   private final TabServiceCore<PwElement, PwBy> tabService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code TabServiceFluent}.
    *
    * @param uiServiceFluent The UI service fluent instance.
    * @param storage         The storage instance for persisting test values.
    * @param tabService      The tab service instance.
    * @param page            The Playwright Page instance.
    */
   public TabServiceFluent(T uiServiceFluent, Storage storage,
                           TabServiceCore<PwElement, PwBy> tabService, Page page) {
      this(uiServiceFluent, storage, tabService, () -> page);
   }

   public TabServiceFluent(T uiServiceFluent, Storage storage,
                           TabServiceCore<PwElement, PwBy> tabService,
                           Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, tabService, pageLookup);
      this.tabService = tabService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateIsEnabled(TabUiElementCore<PwBy, Page> element) {
      return validateIsEnabled(element, false);
   }

   @Override
   public T validateIsEnabled(TabUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsEnabled(element, soft);
      }
      return validateEnabled(element, true, soft);
   }

   @Override
   public T validateIsDisabled(TabUiElementCore<PwBy, Page> element) {
      return validateIsDisabled(element, false);
   }

   @Override
   public T validateIsDisabled(TabUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsDisabled(element, soft);
      }
      return validateEnabled(element, false, soft);
   }

   private T validateEnabled(TabUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      TabService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Tab] Validate " + (expected ? "enabled" : "disabled") + " for " + element,
            locator -> service.prepareEnabledValidation(element.componentType(), locator, expected, timeout),
            locator -> service.isEnabled(element.componentType(), locator));
   }

   @Override
   public T validateIsVisible(TabUiElementCore<PwBy, Page> element) {
      return validateIsVisible(element, false);
   }

   @Override
   public T validateIsVisible(TabUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsVisible(element, soft);
      }
      return validateVisibility(element, true, soft);
   }

   @Override
   public T validateIsHidden(TabUiElementCore<PwBy, Page> element) {
      return validateIsHidden(element, false);
   }

   @Override
   public T validateIsHidden(TabUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsHidden(element, soft);
      }
      return validateVisibility(element, false, soft);
   }

   private T validateVisibility(TabUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      TabService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Tab] Validate " + (expected ? "visible" : "hidden") + " for " + element,
            locator -> service.prepareVisibilityValidation(element.componentType(), locator, expected, timeout),
            locator -> service.isVisible(element.componentType(), locator));
   }

   @Override
   public T validateIsSelected(TabUiElementCore<PwBy, Page> element) {
      return validateIsSelected(element, false);
   }

   @Override
   public T validateIsSelected(TabUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsSelected(element, soft);
      }
      return validateSelected(element, true, soft);
   }

   @Override
   public T validateIsNotSelected(TabUiElementCore<PwBy, Page> element) {
      return validateIsNotSelected(element, false);
   }

   @Override
   public T validateIsNotSelected(TabUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsNotSelected(element, soft);
      }
      return validateSelected(element, false, soft);
   }

   private T validateSelected(TabUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      TabService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Tab] Validate " + (expected ? "selected" : "not selected") + " for " + element,
            locator -> service.prepareSelectedValidation(element.componentType(), locator, expected, timeout),
            locator -> service.isSelected(element.componentType(), locator));
   }

   private TabService nativeService() {
      if (!(tabService instanceof TabService service)) {
         throw new IllegalStateException("Native tab validation requires a Playwright TabService");
      }
      return service;
   }
}
