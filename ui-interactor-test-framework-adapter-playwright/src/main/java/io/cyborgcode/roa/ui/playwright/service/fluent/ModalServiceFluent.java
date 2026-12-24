package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.modal.ModalServiceCore;
import io.cyborgcode.roa.ui.elements.ModalUiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.modal.ModalService;
import io.cyborgcode.roa.ui.service.fluent.ModalServiceFluentCore;
import java.time.Duration;
import java.util.function.Supplier;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;

/**
 * Playwright-specific fluent API for interacting with modal components.
 *
 * @param <T> The fluent UI service type for method chaining.
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class ModalServiceFluent<T extends UiServiceFluent<?>>
      extends ModalServiceFluentCore<T, PwBy, Page, PwElement> {

   private final ModalServiceCore<PwElement, PwBy> modalService;
   private final NativeComponentValidation<T> nativeValidation;

   /**
    * Constructs an instance of {@code ModalServiceFluent}.
    *
    * @param uiServiceFluent The UI service fluent instance.
    * @param storage         The storage instance for persisting test values.
    * @param modalService    The modal service instance.
    * @param page            The Playwright Page instance.
    */
   public ModalServiceFluent(T uiServiceFluent, Storage storage,
                             ModalServiceCore<PwElement, PwBy> modalService, Page page) {
      this(uiServiceFluent, storage, modalService, () -> page);
   }

   public ModalServiceFluent(T uiServiceFluent, Storage storage,
                             ModalServiceCore<PwElement, PwBy> modalService,
                             Supplier<Page> pageLookup) {
      super(uiServiceFluent, storage, modalService, pageLookup);
      this.modalService = modalService;
      this.nativeValidation = new NativeComponentValidation<>(uiServiceFluent, storage, pageLookup);
   }

   @Override
   public T validateIsOpened(ModalUiElementCore<PwBy, Page> element) {
      return validateIsOpened(element, false);
   }

   @Override
   public T validateIsOpened(ModalUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsOpened(element, soft);
      }
      return validateOpened(element, true, soft);
   }

   @Override
   public T validateIsClosed(ModalUiElementCore<PwBy, Page> element) {
      return validateIsClosed(element, false);
   }

   @Override
   public T validateIsClosed(ModalUiElementCore<PwBy, Page> element, boolean soft) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateIsClosed(element, soft);
      }
      return validateOpened(element, false, soft);
   }

   private T validateOpened(ModalUiElementCore<PwBy, Page> element, boolean expected, boolean soft) {
      Duration timeout = NativeComponentValidation.timeout();
      ModalService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Modal] Validate " + (expected ? "opened" : "closed") + " for " + element,
            () -> service.prepareOpenedValidation(element.componentType(), expected, timeout),
            () -> service.isOpened(element.componentType()));
   }

   @Override
   public T validateTitle(ModalUiElementCore<PwBy, Page> element, String expected) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateTitle(element, expected);
      }
      return validateTitle(element, false, expected);
   }

   @Override
   public T validateTitle(ModalUiElementCore<PwBy, Page> element, boolean soft, String expected) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateTitle(element, soft, expected);
      }
      Duration timeout = NativeComponentValidation.timeout();
      ModalService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Modal] Validate title for " + element,
            () -> service.prepareTitleValidation(element.componentType(), expected, timeout),
            () -> service.getTitle(element.componentType()));
   }

   @Override
   public T validateContentTitle(ModalUiElementCore<PwBy, Page> element, String expected) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateContentTitle(element, expected);
      }
      return validateContentTitle(element, false, expected);
   }

   @Override
   public T validateContentTitle(ModalUiElementCore<PwBy, Page> element, boolean soft, String expected) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateContentTitle(element, soft, expected);
      }
      Duration timeout = NativeComponentValidation.timeout();
      ModalService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Modal] Validate content title for " + element,
            () -> service.prepareContentTitleValidation(element.componentType(), expected, timeout),
            () -> service.getContentTitle(element.componentType()));
   }

   @Override
   public T validateBodyText(ModalUiElementCore<PwBy, Page> element, String expected) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateBodyText(element, expected);
      }
      return validateBodyText(element, false, expected);
   }

   @Override
   public T validateBodyText(ModalUiElementCore<PwBy, Page> element, boolean soft, String expected) {
      if (!getPlaywrightConfig().validationRetryEnabled()) {
         return super.validateBodyText(element, soft, expected);
      }
      Duration timeout = NativeComponentValidation.timeout();
      ModalService service = nativeService();
      return nativeValidation.validate(element, soft, expected,
            () -> "[UI - Modal] Validate body text for " + element,
            () -> service.prepareBodyTextValidation(element.componentType(), expected, timeout),
            () -> service.getBodyText(element.componentType()));
   }

   private ModalService nativeService() {
      if (!(modalService instanceof ModalService service)) {
         throw new IllegalStateException("Native modal validation requires a Playwright ModalService");
      }
      return service;
   }
}
