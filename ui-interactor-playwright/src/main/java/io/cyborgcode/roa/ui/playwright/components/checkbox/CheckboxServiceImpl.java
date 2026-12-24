package io.cyborgcode.roa.ui.playwright.components.checkbox;

import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxServiceImplCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import com.microsoft.playwright.Page;
import java.time.Duration;
import java.util.Arrays;

/**
 * Provides service-level operations for interacting with checkbox components.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class CheckboxServiceImpl extends CheckboxServiceImplCore<PwElement, Checkbox, Page, PwBy>
      implements CheckboxService {

   public CheckboxServiceImpl(Page page) {
      super(page);
   }

   @Override
   protected Checkbox createComponent(final CheckboxComponentType componentType) {
      return ComponentFactory.getCheckBoxComponent(componentType, getDriver());
   }

   @Override
   protected PwBy[] componentLocators(Object[] locators) {
      if (locators == null || locators instanceof PwBy[]) {
         return (PwBy[]) locators;
      }
      return Arrays.copyOf(locators, locators.length, PwBy[].class);
   }

   @Override
   public Runnable prepareSelectedValidation(CheckboxComponentType componentType, PwBy selector,
                                             Duration timeout) {
      return checkboxComponent(componentType).prepareSelectedValidation(selector, timeout);
   }

   @Override
   public Runnable prepareEnabledValidation(CheckboxComponentType componentType, PwBy selector,
                                            Duration timeout) {
      return checkboxComponent(componentType).prepareEnabledValidation(selector, timeout);
   }

}
