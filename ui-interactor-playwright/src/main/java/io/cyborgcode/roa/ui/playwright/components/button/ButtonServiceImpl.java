package io.cyborgcode.roa.ui.playwright.components.button;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.button.ButtonServiceImplCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import java.time.Duration;

/**
 * Provides service-level operations for interacting with button components.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class ButtonServiceImpl extends ButtonServiceImplCore<PwElement, Button, Page, PwBy>
      implements ButtonService {

   public ButtonServiceImpl(Page page) {
      super(page);
   }

   @Override
   protected Button createComponent(final ButtonComponentType componentType) {
      return ComponentFactory.getButtonComponent(componentType, getDriver());
   }

   @Override
   public Runnable prepareVisibilityValidation(ButtonComponentType componentType, PwBy selector,
                                               boolean expectedVisible, Duration timeout) {
      return buttonComponent(componentType).prepareVisibilityValidation(selector, expectedVisible, timeout);
   }

   @Override
   public Runnable prepareEnabledValidation(ButtonComponentType componentType, PwBy selector,
                                            boolean expectedEnabled, Duration timeout) {
      return buttonComponent(componentType).prepareEnabledValidation(selector, expectedEnabled, timeout);
   }

}
