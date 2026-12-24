package io.cyborgcode.roa.ui.playwright.components.button;

import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.button.ButtonServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific button service interface.
 *
 * <p>Binds the core generic {@link ButtonServiceCore}
 * to Playwright's {@link PwElement} type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface ButtonService extends ButtonServiceCore<PwElement, PwBy> {

   /** Prepares native visible/hidden validation from the selected component. */
   default Runnable prepareVisibilityValidation(ButtonComponentType componentType, PwBy selector,
                                                boolean expectedVisible, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright button service does not support native validation");
   }

   /** Prepares native enabled/disabled validation from the selected component. */
   default Runnable prepareEnabledValidation(ButtonComponentType componentType, PwBy selector,
                                             boolean expectedEnabled, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright button service does not support native validation");
   }

}
