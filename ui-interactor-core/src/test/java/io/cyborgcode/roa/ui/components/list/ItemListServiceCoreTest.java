package io.cyborgcode.roa.ui.components.list;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ItemListServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void usesTheConfiguredTypeForElementSelectionAndStateQueries() {
      ItemListServiceCore<BaseUiElement, Selector> service =
            mock(ItemListServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      ItemListComponentType type = ItemListServiceCore.DEFAULT_TYPE;
      doReturn(true).when(service).areSelected(type, container, "Alice");
      doReturn(true).when(service).areEnabled(type, container, "Alice");
      doReturn(true).when(service).areVisible(type, container, "Alice");

      service.select(container, "Alice");
      service.select(container, Strategy.FIRST);
      service.deSelect(container, "Alice");
      service.deSelect(container, Strategy.LAST);
      assertTrue(service.areSelected(container, "Alice"));
      assertTrue(service.areEnabled(container, "Alice"));
      assertTrue(service.areVisible(container, "Alice"));
      service.getSelected(container);
      service.getAll(container);

      verify(service).select(type, container, "Alice");
      verify(service).select(type, container, Strategy.FIRST);
      verify(service).deSelect(type, container, "Alice");
      verify(service).deSelect(type, container, Strategy.LAST);
      verify(service).getSelected(type, container);
      verify(service).getAll(type, container);
   }

   @Test
   @SuppressWarnings("unchecked")
   void usesTheConfiguredTypeForLocatorSelectionAndStateQueries() {
      ItemListServiceCore<BaseUiElement, Selector> service =
            mock(ItemListServiceCore.class, CALLS_REAL_METHODS);
      ItemListComponentType type = ItemListServiceCore.DEFAULT_TYPE;
      Selector locator = new Selector("#menu");
      doReturn(true).when(service).areSelected(type, locator, "Alice");
      doReturn(true).when(service).areEnabled(type, locator, "Alice");
      doReturn(true).when(service).areVisible(type, locator, "Alice");

      service.select(locator, "Alice");
      service.select(locator, Strategy.FIRST);
      service.select(new Selector[] {locator});
      service.deSelect(locator, "Alice");
      service.deSelect(locator, Strategy.LAST);
      service.deSelect(new Selector[] {locator});
      assertTrue(service.areSelected(locator, "Alice"));
      assertTrue(service.areEnabled(locator, "Alice"));
      assertTrue(service.areVisible(locator, "Alice"));
      service.areSelected(new Selector[] {locator});
      service.areEnabled(new Selector[] {locator});
      service.areVisible(new Selector[] {locator});
      service.getSelected(locator);
      service.getAll(locator);

      verify(service).select(type, locator, "Alice");
      verify(service).select(type, locator, Strategy.FIRST);
      verify(service).select(type, new Selector[] {locator});
      verify(service).deSelect(type, locator, "Alice");
      verify(service).deSelect(type, locator, Strategy.LAST);
      verify(service).deSelect(type, new Selector[] {locator});
      verify(service).getSelected(type, locator);
      verify(service).getAll(type, locator);
   }

   private record Selector(String value) { }
}
