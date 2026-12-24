package io.cyborgcode.roa.ui.playwright.components.modal;

import io.cyborgcode.roa.ui.components.modal.ModalComponentType;
import io.cyborgcode.roa.ui.components.modal.ModalServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific modal service interface.
 *
 * <p>Binds the core generic {@link ModalServiceCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface ModalService extends ModalServiceCore<PwElement, PwBy> {

   /** Prepares native opened validation from the selected component. */
   default Runnable prepareOpenedValidation(ModalComponentType componentType,
                                            boolean expectedOpened, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright modal service does not support native validation");
   }

   /** Prepares native title validation from the selected component. */
   default Runnable prepareTitleValidation(ModalComponentType componentType, String expectedTitle, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright modal service does not support native validation");
   }

   /** Prepares native content title validation from the selected component. */
   default Runnable prepareContentTitleValidation(ModalComponentType componentType,
                                                  String expectedContentTitle, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright modal service does not support native validation");
   }

   /** Prepares native body text validation from the selected component. */
   default Runnable prepareBodyTextValidation(ModalComponentType componentType,
                                              String expectedBodyText, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright modal service does not support native validation");
   }
}
