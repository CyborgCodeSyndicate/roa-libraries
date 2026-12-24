package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.button.ButtonServiceCore;
import io.cyborgcode.roa.ui.elements.ButtonUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.button.ButtonService;
import io.cyborgcode.roa.ui.service.fluent.ButtonServiceFluentCore;
import java.time.Duration;
import java.util.Objects;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with button components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class ButtonServiceFluent<T extends UiServiceFluent<?>>
      extends ButtonServiceFluentCore<T, PwBy, Page, PwElement> {

   private final ButtonServiceCore<PwElement, PwBy> buttonService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code ButtonServiceFluent}.
    *
    * @param uiServiceFluent The UI service fluent instance.
    * @param storage         The storage instance for persisting test values.
    * @param buttonService   The button service instance.
    * @param page            The Playwright Page instance.
    */
   public ButtonServiceFluent(T uiServiceFluent, Storage storage,
                              ButtonServiceCore<PwElement, PwBy> buttonService, Page page) {
      this(uiServiceFluent, storage, buttonService, () -> page);
   }

   public ButtonServiceFluent(T uiServiceFluent, Storage storage,
                              ButtonServiceCore<PwElement, PwBy> buttonService,
                              Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, buttonService, pageLookup);
      this.buttonService = buttonService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateIsVisible(ButtonUiElementCore<PwBy, Page> element) {
      return validateIsVisible(element, false);
   }

   @Override
   public T validateIsVisible(ButtonUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsVisible(element, soft);
      }
      return validateButton(element, State.VISIBLE, soft);
   }

   @Override
   public T validateIsHidden(ButtonUiElementCore<PwBy, Page> element) {
      return validateIsHidden(element, false);
   }

   @Override
   public T validateIsHidden(ButtonUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsHidden(element, soft);
      }
      return validateButton(element, State.HIDDEN, soft);
   }

   @Override
   public T validateIsEnabled(ButtonUiElementCore<PwBy, Page> element) {
      return validateIsEnabled(element, false);
   }

   @Override
   public T validateIsEnabled(ButtonUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsEnabled(element, soft);
      }
      return validateButton(element, State.ENABLED, soft);
   }

   @Override
   public T validateIsDisabled(ButtonUiElementCore<PwBy, Page> element) {
      return validateIsDisabled(element, false);
   }

   @Override
   public T validateIsDisabled(ButtonUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsDisabled(element, soft);
      }
      return validateButton(element, State.DISABLED, soft);
   }

   private T validateButton(ButtonUiElementCore<PwBy, Page> element, State state, boolean soft) {
      Objects.requireNonNull(element, "element");
      Duration timeout = NativeComponentValidation.timeout();
      if (!(buttonService instanceof ButtonService nativeService)) {
         throw new IllegalStateException("Native button validation requires a Playwright ButtonService");
      }
      return nativeValidation.validate(element, soft, state.expected,
            () -> "[UI - Button] Validate " + element + " is " + state,
            locator -> state.visibility
                  ? nativeService.prepareVisibilityValidation(element.componentType(), locator, state.expected, timeout)
                  : nativeService.prepareEnabledValidation(element.componentType(), locator, state.expected, timeout),
            locator -> state.visibility
                  ? nativeService.isVisible(element.componentType(), locator)
                  : nativeService.isEnabled(element.componentType(), locator));
   }

   private enum State {
      VISIBLE(true, true), HIDDEN(true, false), ENABLED(false, true), DISABLED(false, false);

      private final boolean visibility;
      private final boolean expected;

      State(boolean visibility, boolean expected) {
         this.visibility = visibility;
         this.expected = expected;
      }
   }

}
