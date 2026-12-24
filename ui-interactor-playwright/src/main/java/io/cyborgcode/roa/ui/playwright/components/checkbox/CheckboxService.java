package io.cyborgcode.roa.ui.playwright.components.checkbox;

import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific checkbox service interface.
 *
 * <p>Binds the core generic {@link CheckboxServiceCore}
 * to Playwright's {@link PwElement} type and exposes native validation preparation.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface CheckboxService extends CheckboxServiceCore<PwElement, PwBy> {

   /** Prepares native selected validation from the selected component. */
   default Runnable prepareSelectedValidation(CheckboxComponentType componentType, PwBy selector,
                                              Duration timeout) {
      throw new UnsupportedOperationException("This Playwright checkbox service does not support native validation");
   }

   /** Prepares native enabled validation from the selected component. */
   default Runnable prepareEnabledValidation(CheckboxComponentType componentType, PwBy selector,
                                             Duration timeout) {
      throw new UnsupportedOperationException("This Playwright checkbox service does not support native validation");
   }

}
