package io.cyborgcode.roa.ui.playwright.components.input;

import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.components.input.InputServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific input service interface.
 *
 * <p>Binds the core generic {@link InputServiceCore}
 * to Playwright's {@link PwElement} type and exposes native validation preparation.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface InputService extends InputServiceCore<PwElement, PwBy> {

   /** Prepares native enabled validation from the selected component. */
   default Runnable prepareEnabledValidation(InputComponentType componentType, PwBy selector,
                                             boolean expectedEnabled, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright input service does not support native validation");
   }

   /** Prepares native value validation from the selected component. */
   default Runnable prepareValueValidation(InputComponentType componentType, PwBy selector,
                                           String expectedValue, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright input service does not support native validation");
   }

   /** Prepares native error message validation from the selected component. */
   default Runnable prepareErrorMessageValidation(InputComponentType componentType, PwBy selector,
                                                  String expectedMessage, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright input service does not support native validation");
   }

}
