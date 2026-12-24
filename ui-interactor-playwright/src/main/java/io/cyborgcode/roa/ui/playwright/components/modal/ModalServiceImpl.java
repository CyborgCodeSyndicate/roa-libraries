package io.cyborgcode.roa.ui.playwright.components.modal;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.modal.ModalComponentType;
import io.cyborgcode.roa.ui.components.modal.ModalServiceImplCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import java.time.Duration;

/**
 * Provides service-level operations for interacting with modal components.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class ModalServiceImpl extends ModalServiceImplCore<PwElement, Modal, Page, PwBy>
      implements ModalService {

   public ModalServiceImpl(Page page) {
      super(page);
   }

   @Override
   protected Modal createComponent(final ModalComponentType componentType) {
      return ComponentFactory.getModalComponent(componentType, getDriver());
   }

   @Override
   public Runnable prepareOpenedValidation(ModalComponentType componentType,
                                           boolean expectedOpened, Duration timeout) {
      return modalComponent(componentType).prepareOpenedValidation(expectedOpened, timeout);
   }

   @Override
   public Runnable prepareTitleValidation(ModalComponentType componentType, String expectedTitle, Duration timeout) {
      return modalComponent(componentType).prepareTitleValidation(expectedTitle, timeout);
   }

   @Override
   public Runnable prepareContentTitleValidation(ModalComponentType componentType,
                                                 String expectedContentTitle, Duration timeout) {
      return modalComponent(componentType).prepareContentTitleValidation(expectedContentTitle, timeout);
   }

   @Override
   public Runnable prepareBodyTextValidation(ModalComponentType componentType,
                                             String expectedBodyText, Duration timeout) {
      return modalComponent(componentType).prepareBodyTextValidation(expectedBodyText, timeout);
   }
}
