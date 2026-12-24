package io.cyborgcode.roa.ui.playwright.components.radio;

import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.components.radio.RadioServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific radio service interface.
 *
 * <p>Binds the core generic {@link RadioServiceCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface RadioService extends RadioServiceCore<PwElement, PwBy> {

   /** Prepares native enabled validation from the selected component. */
   default Runnable prepareEnabledValidation(RadioComponentType componentType, PwBy selector,
                                             boolean expectedEnabled, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright radio service does not support native validation");
   }

   /** Prepares native selected validation from the selected component. */
   default Runnable prepareSelectedValidation(RadioComponentType componentType, PwBy selector,
                                              boolean expectedSelected, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright radio service does not support native validation");
   }

   /** Prepares native visibility validation from the selected component. */
   default Runnable prepareVisibilityValidation(RadioComponentType componentType, PwBy selector,
                                                boolean expectedVisible, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright radio service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareAllRadioInputsValidation(RadioComponentType componentType, PwBy selector, Duration timeout, String... values) {
      throw new UnsupportedOperationException("This Playwright radio service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareSelectedValueValidation(RadioComponentType componentType, PwBy selector, String value, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright radio service does not support native validation");
   }
}
