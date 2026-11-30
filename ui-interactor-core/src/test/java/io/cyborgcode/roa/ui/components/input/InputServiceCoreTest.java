package io.cyborgcode.roa.ui.components.input;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InputServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesInsertThroughTheConfiguredComponentType() {
      InputServiceCore<BaseUiElement, Selector> service =
            mock(InputServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = InputServiceCore.DEFAULT_TYPE;

      service.insert(container, "Text");
      verify(service).insert(type, container, "Text");

      service.insert(container, "Text", "Text");
      verify(service).insert(type, container, "Text", "Text");

      service.insert("Text", "Text");
      verify(service).insert(type, "Text", "Text");

      service.insert(locator, "Text");
      verify(service).insert(type, locator, "Text");

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesClearThroughTheConfiguredComponentType() {
      InputServiceCore<BaseUiElement, Selector> service =
            mock(InputServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = InputServiceCore.DEFAULT_TYPE;

      service.clear(container);
      verify(service).clear(type, container);

      service.clear(container, "Text");
      verify(service).clear(type, container, "Text");

      service.clear("Text");
      verify(service).clear(type, "Text");

      service.clear(locator);
      verify(service).clear(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetValueThroughTheConfiguredComponentType() {
      InputServiceCore<BaseUiElement, Selector> service =
            mock(InputServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = InputServiceCore.DEFAULT_TYPE;

      doReturn("result").when(service).getValue(type, container);
      assertEquals("result", service.getValue(container));
      verify(service).getValue(type, container);

      doReturn("result").when(service).getValue(type, container, "Text");
      assertEquals("result", service.getValue(container, "Text"));
      verify(service).getValue(type, container, "Text");

      doReturn("result").when(service).getValue(type, "Text");
      assertEquals("result", service.getValue("Text"));
      verify(service).getValue(type, "Text");

      doReturn("result").when(service).getValue(type, locator);
      assertEquals("result", service.getValue(locator));
      verify(service).getValue(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesIsEnabledThroughTheConfiguredComponentType() {
      InputServiceCore<BaseUiElement, Selector> service =
            mock(InputServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = InputServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isEnabled(type, container);
      assertTrue(service.isEnabled(container));
      verify(service).isEnabled(type, container);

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
   void routesGetErrorMessageThroughTheConfiguredComponentType() {
      InputServiceCore<BaseUiElement, Selector> service =
            mock(InputServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = InputServiceCore.DEFAULT_TYPE;

      doReturn("result").when(service).getErrorMessage(type, container);
      assertEquals("result", service.getErrorMessage(container));
      verify(service).getErrorMessage(type, container);

      doReturn("result").when(service).getErrorMessage(type, container, "Text");
      assertEquals("result", service.getErrorMessage(container, "Text"));
      verify(service).getErrorMessage(type, container, "Text");

      doReturn("result").when(service).getErrorMessage(type, "Text");
      assertEquals("result", service.getErrorMessage("Text"));
      verify(service).getErrorMessage(type, "Text");

      doReturn("result").when(service).getErrorMessage(type, locator);
      assertEquals("result", service.getErrorMessage(locator));
      verify(service).getErrorMessage(type, locator);

   }

   private record Selector(String value) { }
}
