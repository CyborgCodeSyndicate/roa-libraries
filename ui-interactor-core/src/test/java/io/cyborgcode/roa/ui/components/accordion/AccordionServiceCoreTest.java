package io.cyborgcode.roa.ui.components.accordion;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccordionServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesExpandThroughTheConfiguredComponentType() {
      AccordionServiceCore<BaseUiElement, Selector> service =
            mock(AccordionServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = AccordionServiceCore.DEFAULT_TYPE;

      service.expand(container, new String[] {"Text"});
      verify(service).expand(type, container, new String[] {"Text"});

      service.expand(container, Strategy.FIRST);
      verify(service).expand(type, container, Strategy.FIRST);

      service.expand(new Selector[] {locator});
      verify(service).expand(type, new Selector[] {locator});

      service.expand(new String[] {"Text"});
      verify(service).expand(type, new String[] {"Text"});

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesCollapseThroughTheConfiguredComponentType() {
      AccordionServiceCore<BaseUiElement, Selector> service =
            mock(AccordionServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = AccordionServiceCore.DEFAULT_TYPE;

      service.collapse(container, new String[] {"Text"});
      verify(service).collapse(type, container, new String[] {"Text"});

      service.collapse(container, Strategy.FIRST);
      verify(service).collapse(type, container, Strategy.FIRST);

      service.collapse(new Selector[] {locator});
      verify(service).collapse(type, new Selector[] {locator});

      service.collapse(new String[] {"Text"});
      verify(service).collapse(type, new String[] {"Text"});

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesAreEnabledThroughTheConfiguredComponentType() {
      AccordionServiceCore<BaseUiElement, Selector> service =
            mock(AccordionServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = AccordionServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).areEnabled(type, container, new String[] {"Text"});
      assertTrue(service.areEnabled(container, new String[] {"Text"}));
      verify(service).areEnabled(type, container, new String[] {"Text"});

      doReturn(true).when(service).areEnabled(type, new String[] {"Text"});
      assertTrue(service.areEnabled(new String[] {"Text"}));
      verify(service).areEnabled(type, new String[] {"Text"});

      doReturn(true).when(service).areEnabled(type, new Selector[] {locator});
      assertTrue(service.areEnabled(new Selector[] {locator}));
      verify(service).areEnabled(type, new Selector[] {locator});

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetExpandedThroughTheConfiguredComponentType() {
      AccordionServiceCore<BaseUiElement, Selector> service =
            mock(AccordionServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = AccordionServiceCore.DEFAULT_TYPE;

      doReturn(List.of("result")).when(service).getExpanded(type, container);
      assertEquals(List.of("result"), service.getExpanded(container));
      verify(service).getExpanded(type, container);

      doReturn(List.of("result")).when(service).getExpanded(type, locator);
      assertEquals(List.of("result"), service.getExpanded(locator));
      verify(service).getExpanded(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetCollapsedThroughTheConfiguredComponentType() {
      AccordionServiceCore<BaseUiElement, Selector> service =
            mock(AccordionServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = AccordionServiceCore.DEFAULT_TYPE;

      doReturn(List.of("result")).when(service).getCollapsed(type, container);
      assertEquals(List.of("result"), service.getCollapsed(container));
      verify(service).getCollapsed(type, container);

      doReturn(List.of("result")).when(service).getCollapsed(type, locator);
      assertEquals(List.of("result"), service.getCollapsed(locator));
      verify(service).getCollapsed(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetAllThroughTheConfiguredComponentType() {
      AccordionServiceCore<BaseUiElement, Selector> service =
            mock(AccordionServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = AccordionServiceCore.DEFAULT_TYPE;

      doReturn(List.of("result")).when(service).getAll(type, container);
      assertEquals(List.of("result"), service.getAll(container));
      verify(service).getAll(type, container);

      doReturn(List.of("result")).when(service).getAll(type, locator);
      assertEquals(List.of("result"), service.getAll(locator));
      verify(service).getAll(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetTitleThroughTheConfiguredComponentType() {
      AccordionServiceCore<BaseUiElement, Selector> service =
            mock(AccordionServiceCore.class, CALLS_REAL_METHODS);
      Selector locator = new Selector("#element");
      var type = AccordionServiceCore.DEFAULT_TYPE;

      doReturn("result").when(service).getTitle(type, locator);
      assertEquals("result", service.getTitle(locator));
      verify(service).getTitle(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetTextThroughTheConfiguredComponentType() {
      AccordionServiceCore<BaseUiElement, Selector> service =
            mock(AccordionServiceCore.class, CALLS_REAL_METHODS);
      Selector locator = new Selector("#element");
      var type = AccordionServiceCore.DEFAULT_TYPE;

      doReturn("result").when(service).getText(type, locator);
      assertEquals("result", service.getText(locator));
      verify(service).getText(type, locator);

   }

   private record Selector(String value) { }
}
