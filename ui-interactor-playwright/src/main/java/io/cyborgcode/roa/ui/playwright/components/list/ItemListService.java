package io.cyborgcode.roa.ui.playwright.components.list;

import io.cyborgcode.roa.ui.components.list.ItemListComponentType;
import io.cyborgcode.roa.ui.components.list.ItemListServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific list service interface.
 *
 * <p>Binds the core generic {@link ItemListServiceCore}
 * to Playwright's {@link PwElement} type with native validation preparation support.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface ItemListService extends ItemListServiceCore<PwElement, PwBy> {

   /** Prepares native enabled validation from the selected component. */
   default Runnable prepareEnabledValidation(ItemListComponentType componentType, PwBy selector, String value,
                                             boolean expected, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright list service does not support native validation");
   }

   /** Prepares native visibility validation from the selected component. */
   default Runnable prepareVisibilityValidation(ItemListComponentType componentType, PwBy selector, String value,
                                             boolean expected, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright list service does not support native validation");
   }

   /** Prepares native selected validation from the selected component. */
   default Runnable prepareSelectedValidation(ItemListComponentType componentType, PwBy selector, String value,
                                             boolean expected, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright list service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareSelectedItemsValidation(ItemListComponentType componentType, PwBy selector, Duration timeout, String... values) {
      throw new UnsupportedOperationException("This Playwright list service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareAllItemsValidation(ItemListComponentType componentType, PwBy selector, Duration timeout, String... values) {
      throw new UnsupportedOperationException("This Playwright list service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareAllSelectedValidation(ItemListComponentType componentType, PwBy selector, Duration timeout, String... values) {
      throw new UnsupportedOperationException("This Playwright list service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareAllEnabledValidation(ItemListComponentType componentType, PwBy selector, Duration timeout, String... values) {
      throw new UnsupportedOperationException("This Playwright list service does not support native validation");
   }

   /** Prepares native validation from the selected component. */
   default Runnable prepareAllVisibleValidation(ItemListComponentType componentType, PwBy selector, Duration timeout, String... values) {
      throw new UnsupportedOperationException("This Playwright list service does not support native validation");
   }
}
