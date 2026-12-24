package io.cyborgcode.roa.ui.playwright.components.loader;

import io.cyborgcode.roa.ui.components.loader.LoaderComponentType;
import io.cyborgcode.roa.ui.components.loader.LoaderServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;

/**
 * Playwright-specific loader service interface.
 *
 * <p>Binds the core generic {@link LoaderServiceCore}
 * to Playwright's {@link PwElement} type and exposes native validation preparation.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public interface LoaderService extends LoaderServiceCore<PwElement, PwBy> {

   /** Prepares native visibility validation from the selected component. */
   default Runnable prepareVisibilityValidation(LoaderComponentType componentType, PwBy selector,
                                                boolean expectedVisible, Duration timeout) {
      throw new UnsupportedOperationException("This Playwright loader service does not support native validation");
   }

}
