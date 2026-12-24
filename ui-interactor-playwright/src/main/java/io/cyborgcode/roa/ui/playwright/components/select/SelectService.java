package io.cyborgcode.roa.ui.playwright.components.select;

import io.cyborgcode.roa.ui.components.select.SelectComponentType;
import io.cyborgcode.roa.ui.components.select.SelectServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific select service interface.
 *
 * <p>Binds the core generic {@link SelectServiceCore}
 * to Playwright's {@link PwElement} type with native validation preparation support.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface SelectService extends SelectServiceCore<PwElement, PwBy> {

   /** Prepares native enabled validation from the selected component. */
   default Runnable prepareEnabledValidation(SelectComponentType componentType, PwBy selector, String value,
                                             boolean expected, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright select service does not support native validation");
   }

   /** Prepares native visibility validation from the selected component. */
   default Runnable prepareVisibilityValidation(SelectComponentType componentType, PwBy selector, String value,
                                             boolean expected, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright select service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareAvailableOptionsValidation(SelectComponentType componentType, PwBy selector, Duration timeout, String... values) {
      throw new UnsupportedOperationException("This Playwright select service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareAvailableOptionsCountValidation(SelectComponentType componentType, PwBy selector, int count, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright select service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareSelectedOptionsValidation(SelectComponentType componentType, PwBy selector, Duration timeout, String... values) {
      throw new UnsupportedOperationException("This Playwright select service does not support native validation");
   }
}
