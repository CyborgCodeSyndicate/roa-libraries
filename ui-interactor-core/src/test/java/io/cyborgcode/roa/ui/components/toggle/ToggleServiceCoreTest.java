package io.cyborgcode.roa.ui.components.toggle;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ToggleServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesActivateThroughTheConfiguredComponentType() {
      ToggleServiceCore<BaseUiElement, Selector> service =
            mock(ToggleServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = ToggleServiceCore.DEFAULT_TYPE;

      service.activate(container, "Text");
      verify(service).activate(type, container, "Text");

      service.activate("Text");
      verify(service).activate(type, "Text");

      service.activate(locator);
      verify(service).activate(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesDeactivateThroughTheConfiguredComponentType() {
      ToggleServiceCore<BaseUiElement, Selector> service =
            mock(ToggleServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = ToggleServiceCore.DEFAULT_TYPE;

      service.deactivate(container, "Text");
      verify(service).deactivate(type, container, "Text");

      service.deactivate("Text");
      verify(service).deactivate(type, "Text");

      service.deactivate(locator);
      verify(service).deactivate(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesIsEnabledThroughTheConfiguredComponentType() {
      ToggleServiceCore<BaseUiElement, Selector> service =
            mock(ToggleServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = ToggleServiceCore.DEFAULT_TYPE;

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
   void routesIsActivatedThroughTheConfiguredComponentType() {
      ToggleServiceCore<BaseUiElement, Selector> service =
            mock(ToggleServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = ToggleServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isActivated(type, container, "Text");
      assertTrue(service.isActivated(container, "Text"));
      verify(service).isActivated(type, container, "Text");

      doReturn(true).when(service).isActivated(type, "Text");
      assertTrue(service.isActivated("Text"));
      verify(service).isActivated(type, "Text");

      doReturn(true).when(service).isActivated(type, locator);
      assertTrue(service.isActivated(locator));
      verify(service).isActivated(type, locator);

   }

   private record Selector(String value) { }
}
