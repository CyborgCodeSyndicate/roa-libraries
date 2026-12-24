package io.cyborgcode.roa.ui.playwright.components.alert;

import io.cyborgcode.roa.ui.components.alert.AlertComponentType;
import io.cyborgcode.roa.ui.components.alert.AlertServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific alert service interface.
 *
 * <p>Binds the core generic {@link AlertServiceCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface AlertService extends AlertServiceCore<PwElement, PwBy> {

   /** Prepares native visibility validation from the selected component. */
   default Runnable prepareVisibilityValidation(AlertComponentType componentType, PwBy selector,
                                                boolean expectedVisible, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright alert service does not support native validation");
   }

   /** Prepares native value validation from the selected component. */
   default Runnable prepareValueValidation(AlertComponentType componentType, PwBy selector,
                                           String expectedValue, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright alert service does not support native validation");
   }
}
