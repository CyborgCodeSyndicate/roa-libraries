package io.cyborgcode.roa.ui.components.button;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ButtonServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesClickThroughTheConfiguredComponentType() {
      ButtonServiceCore<BaseUiElement, Selector> service =
            mock(ButtonServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = ButtonServiceCore.DEFAULT_TYPE;

      service.click(container, "Text");
      verify(service).click(type, container, "Text");

      service.click(container);
      verify(service).click(type, container);

      service.click(locator);
      verify(service).click(type, locator);

      service.click("Text");
      verify(service).click(type, "Text");

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesIsEnabledThroughTheConfiguredComponentType() {
      ButtonServiceCore<BaseUiElement, Selector> service =
            mock(ButtonServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = ButtonServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isEnabled(type, container, "Text");
      assertTrue(service.isEnabled(container, "Text"));
      verify(service).isEnabled(type, container, "Text");

      doReturn(true).when(service).isEnabled(type, container);
      assertTrue(service.isEnabled(container));
      verify(service).isEnabled(type, container);

      doReturn(true).when(service).isEnabled(type, locator);
      assertTrue(service.isEnabled(locator));
      verify(service).isEnabled(type, locator);

      doReturn(true).when(service).isEnabled(type, "Text");
      assertTrue(service.isEnabled("Text"));
      verify(service).isEnabled(type, "Text");

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesIsVisibleThroughTheConfiguredComponentType() {
      ButtonServiceCore<BaseUiElement, Selector> service =
            mock(ButtonServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = ButtonServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isVisible(type, container, "Text");
      assertTrue(service.isVisible(container, "Text"));
      verify(service).isVisible(type, container, "Text");

      doReturn(true).when(service).isVisible(type, container);
      assertTrue(service.isVisible(container));
      verify(service).isVisible(type, container);

      doReturn(true).when(service).isVisible(type, locator);
      assertTrue(service.isVisible(locator));
      verify(service).isVisible(type, locator);

      doReturn(true).when(service).isVisible(type, "Text");
      assertTrue(service.isVisible("Text"));
      verify(service).isVisible(type, "Text");

   }

   private record Selector(String value) { }
}
