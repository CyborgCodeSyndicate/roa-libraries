package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.link.LinkServiceCore;
import io.cyborgcode.roa.ui.elements.LinkUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.link.LinkService;
import io.cyborgcode.roa.ui.service.fluent.LinkServiceFluentCore;
import java.time.Duration;
import java.util.Objects;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with link components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class LinkServiceFluent<T extends UiServiceFluent<?>>
      extends LinkServiceFluentCore<T, PwBy, Page, PwElement> {

   private final LinkServiceCore<PwElement, PwBy> linkService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code LinkServiceFluent}.
    *
    * @param uiServiceFluent The UI service fluent instance.
    * @param storage         The storage instance for persisting test values.
    * @param linkService     The link service instance.
    * @param page            The Playwright Page instance.
    */
   public LinkServiceFluent(T uiServiceFluent, Storage storage,
                            LinkServiceCore<PwElement, PwBy> linkService, Page page) {
      this(uiServiceFluent, storage, linkService, () -> page);
   }

   public LinkServiceFluent(T uiServiceFluent, Storage storage,
                            LinkServiceCore<PwElement, PwBy> linkService,
                            Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, linkService, pageLookup);
      this.linkService = linkService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateIsVisible(LinkUiElementCore<PwBy, Page> element) {
      return validateIsVisible(element, false);
   }

   @Override
   public T validateIsVisible(LinkUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsVisible(element, soft);
      }
      return validateLink(element, State.VISIBLE, soft);
   }

   @Override
   public T validateIsHidden(LinkUiElementCore<PwBy, Page> element) {
      return validateIsHidden(element, false);
   }

   @Override
   public T validateIsHidden(LinkUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsHidden(element, soft);
      }
      return validateLink(element, State.HIDDEN, soft);
   }

   @Override
   public T validateIsEnabled(LinkUiElementCore<PwBy, Page> element) {
      return validateIsEnabled(element, false);
   }

   @Override
   public T validateIsEnabled(LinkUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsEnabled(element, soft);
      }
      return validateLink(element, State.ENABLED, soft);
   }

   @Override
   public T validateIsDisabled(LinkUiElementCore<PwBy, Page> element) {
      return validateIsDisabled(element, false);
   }

   @Override
   public T validateIsDisabled(LinkUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsDisabled(element, soft);
      }
      return validateLink(element, State.DISABLED, soft);
   }

   private T validateLink(LinkUiElementCore<PwBy, Page> element, State state, boolean soft) {
      Objects.requireNonNull(element, "element");
      Duration timeout = NativeComponentValidation.timeout();
      if (!(linkService instanceof LinkService nativeService)) {
         throw new IllegalStateException("Native link validation requires a Playwright LinkService");
      }
      return nativeValidation.validate(element, soft, state.expected,
            () -> "[UI - Link] Validate " + element + " is " + state,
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
