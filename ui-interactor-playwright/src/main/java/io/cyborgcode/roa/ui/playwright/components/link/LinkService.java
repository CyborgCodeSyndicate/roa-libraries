package io.cyborgcode.roa.ui.playwright.components.link;

import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.link.LinkServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific link service interface.
 *
 * <p>Binds the core generic {@link LinkServiceCore}
 * to Playwright's {@link PwElement} type.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface LinkService extends LinkServiceCore<PwElement, PwBy> {

   /** Prepares native visible/hidden validation from the selected component. */
   default Runnable prepareVisibilityValidation(ButtonComponentType componentType, PwBy selector,
                                                boolean expectedVisible, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright link service does not support native validation");
   }

   /** Prepares native enabled/disabled validation from the selected component. */
   default Runnable prepareEnabledValidation(ButtonComponentType componentType, PwBy selector,
                                             boolean expectedEnabled, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright link service does not support native validation");
   }

}
