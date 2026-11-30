package io.cyborgcode.roa.ui.components.alert;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AlertServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesGetValueThroughTheConfiguredComponentType() {
      AlertServiceCore<BaseUiElement, Selector> service =
            mock(AlertServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = AlertServiceCore.DEFAULT_TYPE;

      doReturn("result").when(service).getValue(type, container);
      assertEquals("result", service.getValue(container));
      verify(service).getValue(type, container);

      doReturn("result").when(service).getValue(type, locator);
      assertEquals("result", service.getValue(locator));
      verify(service).getValue(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesIsVisibleThroughTheConfiguredComponentType() {
      AlertServiceCore<BaseUiElement, Selector> service =
            mock(AlertServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = AlertServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isVisible(type, container);
      assertTrue(service.isVisible(container));
      verify(service).isVisible(type, container);

      doReturn(true).when(service).isVisible(type, locator);
      assertTrue(service.isVisible(locator));
      verify(service).isVisible(type, locator);

   }

   private record Selector(String value) { }
}
