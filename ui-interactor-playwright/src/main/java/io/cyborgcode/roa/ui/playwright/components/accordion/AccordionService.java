package io.cyborgcode.roa.ui.playwright.components.accordion;

import io.cyborgcode.roa.ui.components.accordion.AccordionComponentType;
import io.cyborgcode.roa.ui.components.accordion.AccordionServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific accordion service interface.
 *
 * <p>Binds the core generic {@link AccordionServiceCore}
 * to Playwright's {@link PwElement} type. Regular operations are inherited from core.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface AccordionService extends AccordionServiceCore<PwElement, PwBy> {

   /** Prepares native validation from the selected component. */
   default Runnable prepareExpandedItemsValidation(AccordionComponentType componentType, PwBy selector, Duration timeout, String... values) {
      throw new UnsupportedOperationException("This Playwright accordion service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareCollapsedItemsValidation(AccordionComponentType componentType, PwBy selector, Duration timeout, String... values) {
      throw new UnsupportedOperationException("This Playwright accordion service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareAllItemsValidation(AccordionComponentType componentType, PwBy selector, Duration timeout, String... values) {
      throw new UnsupportedOperationException("This Playwright accordion service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareAllEnabledValidation(AccordionComponentType componentType, PwBy selector, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright accordion service does not support native validation");
   }
}
