package io.cyborgcode.roa.ui.playwright.components.accordion;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.accordion.AccordionComponentType;
import io.cyborgcode.roa.ui.components.accordion.AccordionServiceImplCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;
import java.util.Arrays;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;

/**
 * Provides service-level operations for interacting with accordion components.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class AccordionServiceImpl extends AccordionServiceImplCore<PwElement, Accordion, Page, PwBy>
      implements AccordionService {

   public AccordionServiceImpl(Page page) {
      super(page);
   }

   @Override
   protected Accordion createComponent(final AccordionComponentType accordionComponentType) {
      return ComponentFactory.getAccordionComponent(accordionComponentType, getDriver());
   }

   @Override
   protected PwBy[] componentLocators(Object[] locators) {
      if (locators == null || locators instanceof PwBy[]) {
         return (PwBy[]) locators;
      }
      return Arrays.copyOf(locators, locators.length, PwBy[].class);
   }

   @Override
   public Runnable prepareExpandedItemsValidation(AccordionComponentType componentType, PwBy selector, Duration timeout, String... values) {
      return accordionComponent(componentType).prepareExpandedItemsValidation(selector, timeout, values);
   }

   @Override
   public Runnable prepareCollapsedItemsValidation(AccordionComponentType componentType, PwBy selector, Duration timeout, String... values) {
      return accordionComponent(componentType).prepareCollapsedItemsValidation(selector, timeout, values);
   }

   @Override
   public Runnable prepareAllItemsValidation(AccordionComponentType componentType, PwBy selector, Duration timeout, String... values) {
      return accordionComponent(componentType).prepareAllItemsValidation(selector, timeout, values);
   }

   @Override
   public Runnable prepareAllEnabledValidation(AccordionComponentType componentType, PwBy selector, Duration timeout) {
      return accordionComponent(componentType).prepareAllEnabledValidation(selector, timeout);
   }
}
