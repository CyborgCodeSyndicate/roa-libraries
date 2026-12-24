package io.cyborgcode.roa.ui.playwright.components.radio;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.components.radio.RadioServiceImplCore;
import io.cyborgcode.roa.ui.log.LogUi;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import java.time.Duration;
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
      return ComponentFactory.getRadioComponent(componentType, getDriver());
   }

   @Override
   public void insertion(ComponentType componentType, PwBy selector, Object... values) {
      if (!(componentType instanceof RadioComponentType radioType)) {
         throw new IllegalArgumentException("Component type needs to be from: RadioComponentType.");
      }
      LogUi.step(String.format(INSERT_RADIO_VALUES_LOCATOR, Arrays.toString(values), componentType, selector));
      select(radioType, selector);
   }

   @Override
   public Runnable prepareEnabledValidation(RadioComponentType componentType, PwBy selector,
                                            boolean expectedEnabled, Duration timeout) {
      return radioComponent(componentType).prepareEnabledValidation(selector, expectedEnabled, timeout);
   }

   @Override
   public Runnable prepareSelectedValidation(RadioComponentType componentType, PwBy selector,
                                             boolean expectedSelected, Duration timeout) {
      return radioComponent(componentType).prepareSelectedValidation(selector, expectedSelected, timeout);
   }

   @Override
   public Runnable prepareVisibilityValidation(RadioComponentType componentType, PwBy selector,
                                               boolean expectedVisible, Duration timeout) {
      return radioComponent(componentType).prepareVisibilityValidation(selector, expectedVisible, timeout);
   }

   @Override
   public Runnable prepareAllRadioInputsValidation(RadioComponentType componentType, PwBy selector, Duration timeout, String... values) {
      return radioComponent(componentType).prepareAllRadioInputsValidation(selector, timeout, values);
   }

   @Override
   public Runnable prepareSelectedValueValidation(RadioComponentType componentType, PwBy selector, String value, Duration timeout) {
      return radioComponent(componentType).prepareSelectedValueValidation(selector, value, timeout);
   }
}
