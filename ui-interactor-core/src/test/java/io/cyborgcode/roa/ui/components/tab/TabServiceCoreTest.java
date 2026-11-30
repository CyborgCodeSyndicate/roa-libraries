package io.cyborgcode.roa.ui.components.tab;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TabServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesIsSelectedThroughTheConfiguredComponentType() {
      TabServiceCore<BaseUiElement, Selector> service =
            mock(TabServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = TabServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isSelected(type, container, "Text");
      assertTrue(service.isSelected(container, "Text"));
      verify(service).isSelected(type, container, "Text");

      doReturn(true).when(service).isSelected(type, container);
      assertTrue(service.isSelected(container));
      verify(service).isSelected(type, container);

      doReturn(true).when(service).isSelected(type, "Text");
      assertTrue(service.isSelected("Text"));
      verify(service).isSelected(type, "Text");

      doReturn(true).when(service).isSelected(type, locator);
      assertTrue(service.isSelected(locator));
      verify(service).isSelected(type, locator);

   }

   private record Selector(String value) { }
}
