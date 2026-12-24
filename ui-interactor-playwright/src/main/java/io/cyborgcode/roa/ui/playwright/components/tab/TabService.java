package io.cyborgcode.roa.ui.playwright.components.tab;

import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.tab.TabComponentType;
import io.cyborgcode.roa.ui.components.tab.TabServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific tab service interface.
 *
 * <p>Binds the core generic {@link TabServiceCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface TabService extends TabServiceCore<PwElement, PwBy> {

   /** Prepares native enabled validation from the selected component. */
   default Runnable prepareEnabledValidation(ButtonComponentType componentType, PwBy selector,
                                             boolean expectedEnabled, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright tab service does not support native validation");
   }

   /** Prepares native visibility validation from the selected component. */
   default Runnable prepareVisibilityValidation(ButtonComponentType componentType, PwBy selector,
                                                boolean expectedVisible, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright tab service does not support native validation");
   }

   /** Prepares native selected validation from the selected component. */
   default Runnable prepareSelectedValidation(TabComponentType componentType, PwBy selector,
                                              boolean expectedSelected, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright tab service does not support native validation");
   }
}
