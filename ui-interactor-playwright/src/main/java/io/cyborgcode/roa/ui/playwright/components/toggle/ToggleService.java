package io.cyborgcode.roa.ui.playwright.components.toggle;

import io.cyborgcode.roa.ui.components.toggle.ToggleComponentType;
import io.cyborgcode.roa.ui.components.toggle.ToggleServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific toggle service interface.
 *
 * <p>Binds the core generic {@link ToggleServiceCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface ToggleService extends ToggleServiceCore<PwElement, PwBy> {

   /** Prepares native enabled validation from the selected component. */
   default Runnable prepareEnabledValidation(ToggleComponentType componentType, PwBy selector,
                                             boolean expectedEnabled, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright toggle service does not support native validation");
   }

   /** Prepares native activated validation from the selected component. */
   default Runnable prepareActivatedValidation(ToggleComponentType componentType, PwBy selector,
                                               boolean expectedActivated, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright toggle service does not support native validation");
   }
}
