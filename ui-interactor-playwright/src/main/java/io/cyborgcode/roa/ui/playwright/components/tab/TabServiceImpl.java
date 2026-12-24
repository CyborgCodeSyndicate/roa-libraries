package io.cyborgcode.roa.ui.playwright.components.tab;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.tab.TabComponentType;
import io.cyborgcode.roa.ui.components.tab.TabServiceImplCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import java.time.Duration;

/**
 * Provides service-level operations for interacting with tab components.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class TabServiceImpl extends TabServiceImplCore<PwElement, Tab, Page, PwBy>
      implements TabService {

   public TabServiceImpl(Page page) {
      super(page);
   }

   @Override
   protected Tab createComponent(final TabComponentType componentType) {
      return ComponentFactory.getTabComponent(componentType, getDriver());
   }

   @Override
   public Runnable prepareEnabledValidation(ButtonComponentType componentType, PwBy selector,
                                            boolean expectedEnabled, Duration timeout) {
      return tabComponent(componentType).prepareEnabledValidation(selector, expectedEnabled, timeout);
   }

   @Override
   public Runnable prepareVisibilityValidation(ButtonComponentType componentType, PwBy selector,
                                               boolean expectedVisible, Duration timeout) {
      return tabComponent(componentType).prepareVisibilityValidation(selector, expectedVisible, timeout);
   }

   @Override
   public Runnable prepareSelectedValidation(TabComponentType componentType, PwBy selector,
                                             boolean expectedSelected, Duration timeout) {
      return tabComponent(componentType).prepareSelectedValidation(selector, expectedSelected, timeout);
   }
}
