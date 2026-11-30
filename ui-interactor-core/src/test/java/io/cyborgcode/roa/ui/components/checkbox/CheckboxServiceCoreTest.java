package io.cyborgcode.roa.ui.components.checkbox;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CheckboxServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesSelectThroughTheConfiguredComponentType() {
      CheckboxServiceCore<BaseUiElement, Selector> service =
            mock(CheckboxServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = CheckboxServiceCore.DEFAULT_TYPE;

      service.select(container, new String[] {"Text"});
      verify(service).select(type, container, new String[] {"Text"});

      service.select(container, Strategy.FIRST);
      verify(service).select(type, container, Strategy.FIRST);

      service.select(new String[] {"Text"});
      verify(service).select(type, new String[] {"Text"});

      service.select(new Selector[] {locator});
      verify(service).select(type, new Selector[] {locator});

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesDeSelectThroughTheConfiguredComponentType() {
      CheckboxServiceCore<BaseUiElement, Selector> service =
            mock(CheckboxServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = CheckboxServiceCore.DEFAULT_TYPE;

      service.deSelect(container, new String[] {"Text"});
      verify(service).deSelect(type, container, new String[] {"Text"});

      service.deSelect(container, Strategy.FIRST);
      verify(service).deSelect(type, container, Strategy.FIRST);

      service.deSelect(new String[] {"Text"});
      verify(service).deSelect(type, new String[] {"Text"});

      service.deSelect(new Selector[] {locator});
      verify(service).deSelect(type, new Selector[] {locator});

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesAreSelectedThroughTheConfiguredComponentType() {
      CheckboxServiceCore<BaseUiElement, Selector> service =
            mock(CheckboxServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = CheckboxServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).areSelected(type, container, new String[] {"Text"});
      assertTrue(service.areSelected(container, new String[] {"Text"}));
      verify(service).areSelected(type, container, new String[] {"Text"});

      doReturn(true).when(service).areSelected(type, new String[] {"Text"});
      assertTrue(service.areSelected(new String[] {"Text"}));
      verify(service).areSelected(type, new String[] {"Text"});

      doReturn(true).when(service).areSelected(type, new Selector[] {locator});
      assertTrue(service.areSelected(new Selector[] {locator}));
      verify(service).areSelected(type, new Selector[] {locator});

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesAreEnabledThroughTheConfiguredComponentType() {
      CheckboxServiceCore<BaseUiElement, Selector> service =
            mock(CheckboxServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = CheckboxServiceCore.DEFAULT_TYPE;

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
   void routesGetSelectedThroughTheConfiguredComponentType() {
      CheckboxServiceCore<BaseUiElement, Selector> service =
            mock(CheckboxServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = CheckboxServiceCore.DEFAULT_TYPE;

      doReturn(List.of("result")).when(service).getSelected(type, container);
      assertEquals(List.of("result"), service.getSelected(container));
      verify(service).getSelected(type, container);

      doReturn(List.of("result")).when(service).getSelected(type, locator);
      assertEquals(List.of("result"), service.getSelected(locator));
      verify(service).getSelected(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetAllThroughTheConfiguredComponentType() {
      CheckboxServiceCore<BaseUiElement, Selector> service =
            mock(CheckboxServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = CheckboxServiceCore.DEFAULT_TYPE;

      doReturn(List.of("result")).when(service).getAll(type, container);
      assertEquals(List.of("result"), service.getAll(container));
      verify(service).getAll(type, container);

      doReturn(List.of("result")).when(service).getAll(type, locator);
      assertEquals(List.of("result"), service.getAll(locator));
      verify(service).getAll(type, locator);

   }

   private record Selector(String value) { }
}
