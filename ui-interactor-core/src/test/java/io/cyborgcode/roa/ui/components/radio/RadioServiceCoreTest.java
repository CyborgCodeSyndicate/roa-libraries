package io.cyborgcode.roa.ui.components.radio;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RadioServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesSelectThroughTheConfiguredComponentType() {
      RadioServiceCore<BaseUiElement, Selector> service =
            mock(RadioServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = RadioServiceCore.DEFAULT_TYPE;

      service.select(container, "Text");
      verify(service).select(type, container, "Text");

      service.select(container, Strategy.FIRST);
      verify(service).select(type, container, Strategy.FIRST);

      service.select("Text");
      verify(service).select(type, "Text");

      service.select(locator);
      verify(service).select(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesIsEnabledThroughTheConfiguredComponentType() {
      RadioServiceCore<BaseUiElement, Selector> service =
            mock(RadioServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = RadioServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isEnabled(type, container, "Text");
      assertTrue(service.isEnabled(container, "Text"));
      verify(service).isEnabled(type, container, "Text");

      doReturn(true).when(service).isEnabled(type, "Text");
      assertTrue(service.isEnabled("Text"));
      verify(service).isEnabled(type, "Text");

      doReturn(true).when(service).isEnabled(type, locator);
      assertTrue(service.isEnabled(locator));
      verify(service).isEnabled(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesIsSelectedThroughTheConfiguredComponentType() {
      RadioServiceCore<BaseUiElement, Selector> service =
            mock(RadioServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = RadioServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isSelected(type, container, "Text");
      assertTrue(service.isSelected(container, "Text"));
      verify(service).isSelected(type, container, "Text");

      doReturn(true).when(service).isSelected(type, "Text");
      assertTrue(service.isSelected("Text"));
      verify(service).isSelected(type, "Text");

      doReturn(true).when(service).isSelected(type, locator);
      assertTrue(service.isSelected(locator));
      verify(service).isSelected(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesIsVisibleThroughTheConfiguredComponentType() {
      RadioServiceCore<BaseUiElement, Selector> service =
            mock(RadioServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = RadioServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isVisible(type, container, "Text");
      assertTrue(service.isVisible(container, "Text"));
      verify(service).isVisible(type, container, "Text");

      doReturn(true).when(service).isVisible(type, "Text");
      assertTrue(service.isVisible("Text"));
      verify(service).isVisible(type, "Text");

      doReturn(true).when(service).isVisible(type, locator);
      assertTrue(service.isVisible(locator));
      verify(service).isVisible(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetSelectedThroughTheConfiguredComponentType() {
      RadioServiceCore<BaseUiElement, Selector> service =
            mock(RadioServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = RadioServiceCore.DEFAULT_TYPE;

      doReturn("result").when(service).getSelected(type, container);
      assertEquals("result", service.getSelected(container));
      verify(service).getSelected(type, container);

      doReturn("result").when(service).getSelected(type, locator);
      assertEquals("result", service.getSelected(locator));
      verify(service).getSelected(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetAllThroughTheConfiguredComponentType() {
      RadioServiceCore<BaseUiElement, Selector> service =
            mock(RadioServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = RadioServiceCore.DEFAULT_TYPE;

      doReturn(List.of("result")).when(service).getAll(type, container);
      assertEquals(List.of("result"), service.getAll(container));
      verify(service).getAll(type, container);

      doReturn(List.of("result")).when(service).getAll(type, locator);
      assertEquals(List.of("result"), service.getAll(locator));
      verify(service).getAll(type, locator);

   }

   private record Selector(String value) { }
}
