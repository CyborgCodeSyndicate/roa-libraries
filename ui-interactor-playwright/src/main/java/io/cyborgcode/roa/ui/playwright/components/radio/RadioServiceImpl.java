package io.cyborgcode.roa.ui.playwright.components.radio;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.components.radio.RadioServiceImplCore;
import io.cyborgcode.roa.ui.log.LogUi;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import com.microsoft.playwright.Page;
import java.util.Arrays;

/**
 * Provides service-level operations for interacting with radio button components.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class RadioServiceImpl extends RadioServiceImplCore<PwElement, Radio, Page, PwBy>
      implements RadioService {

   private static final String INSERT_RADIO_VALUES_LOCATOR =
         "Inserting values %s for radio component %s using locator %s";

   public RadioServiceImpl(Page page) {
      super(page);
   }

   @Override
   protected Radio createComponent(final RadioComponentType componentType) {
      return ComponentFactory.getRadioComponent(componentType, driver);
   }

   @Override
   public void insertion(ComponentType componentType, PwBy selector, Object... values) {
      if (!(componentType instanceof RadioComponentType radioType)) {
         throw new IllegalArgumentException("Component type needs to be from: RadioComponentType.");
      }
      LogUi.step(String.format(INSERT_RADIO_VALUES_LOCATOR, Arrays.toString(values), componentType, selector));
      select(radioType, selector);
   }
}
