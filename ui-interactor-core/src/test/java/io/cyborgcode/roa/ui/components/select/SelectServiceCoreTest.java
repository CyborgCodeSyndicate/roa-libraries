package io.cyborgcode.roa.ui.components.select;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SelectServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesSelectOptionsThroughTheConfiguredComponentType() {
      SelectServiceCore<BaseUiElement, Selector> service =
            mock(SelectServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = SelectServiceCore.DEFAULT_TYPE;

      service.selectOptions(container, new String[] {"Text"});
      verify(service).selectOptions(type, container, new String[] {"Text"});

      doReturn(List.of("result")).when(service).selectOptions(type, container, Strategy.FIRST);
      assertEquals(List.of("result"), service.selectOptions(container, Strategy.FIRST));
      verify(service).selectOptions(type, container, Strategy.FIRST);

      service.selectOptions(locator, new String[] {"Text"});
      verify(service).selectOptions(type, locator, new String[] {"Text"});

      doReturn(List.of("result")).when(service).selectOptions(type, locator, Strategy.FIRST);
      assertEquals(List.of("result"), service.selectOptions(locator, Strategy.FIRST));
      verify(service).selectOptions(type, locator, Strategy.FIRST);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetAvailableOptionsThroughTheConfiguredComponentType() {
      SelectServiceCore<BaseUiElement, Selector> service =
            mock(SelectServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = SelectServiceCore.DEFAULT_TYPE;

      doReturn(List.of("result")).when(service).getAvailableOptions(type, container);
      assertEquals(List.of("result"), service.getAvailableOptions(container));
      verify(service).getAvailableOptions(type, container);

      doReturn(List.of("result")).when(service).getAvailableOptions(type, locator);
      assertEquals(List.of("result"), service.getAvailableOptions(locator));
      verify(service).getAvailableOptions(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetSelectedOptionsThroughTheConfiguredComponentType() {
      SelectServiceCore<BaseUiElement, Selector> service =
            mock(SelectServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = SelectServiceCore.DEFAULT_TYPE;

      doReturn(List.of("result")).when(service).getSelectedOptions(type, container);
      assertEquals(List.of("result"), service.getSelectedOptions(container));
      verify(service).getSelectedOptions(type, container);

      doReturn(List.of("result")).when(service).getSelectedOptions(type, locator);
      assertEquals(List.of("result"), service.getSelectedOptions(locator));
      verify(service).getSelectedOptions(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesIsOptionVisibleThroughTheConfiguredComponentType() {
      SelectServiceCore<BaseUiElement, Selector> service =
            mock(SelectServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = SelectServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isOptionVisible(type, container, "Text");
      assertTrue(service.isOptionVisible(container, "Text"));
      verify(service).isOptionVisible(type, container, "Text");

      doReturn(true).when(service).isOptionVisible(type, locator, "Text");
      assertTrue(service.isOptionVisible(locator, "Text"));
      verify(service).isOptionVisible(type, locator, "Text");

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesIsOptionEnabledThroughTheConfiguredComponentType() {
      SelectServiceCore<BaseUiElement, Selector> service =
            mock(SelectServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = SelectServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isOptionEnabled(type, container, "Text");
      assertTrue(service.isOptionEnabled(container, "Text"));
      verify(service).isOptionEnabled(type, container, "Text");

      doReturn(true).when(service).isOptionEnabled(type, locator, "Text");
      assertTrue(service.isOptionEnabled(locator, "Text"));
      verify(service).isOptionEnabled(type, locator, "Text");

   }

   private record Selector(String value) { }
}
