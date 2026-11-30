package io.cyborgcode.roa.ui.components.link;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class LinkServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesDoubleClickThroughTheConfiguredComponentType() {
      LinkServiceCore<BaseUiElement, Selector> service =
            mock(LinkServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = LinkServiceCore.DEFAULT_TYPE;

      service.doubleClick(container, "Text");
      verify(service).doubleClick(type, container, "Text");

      service.doubleClick(container);
      verify(service).doubleClick(type, container);

      service.doubleClick("Text");
      verify(service).doubleClick(type, "Text");

      service.doubleClick(locator);
      verify(service).doubleClick(type, locator);

   }

   private record Selector(String value) { }
}
