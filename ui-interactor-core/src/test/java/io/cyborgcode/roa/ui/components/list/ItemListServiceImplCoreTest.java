package io.cyborgcode.roa.ui.components.list;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ItemListServiceImplCoreTest {

   @Test
   void selectsAndDeselectsByStrategyWithinAContainer() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);

      service.select(Type.MENU, container, Strategy.FIRST);
      service.deSelect(Type.MENU, container, Strategy.LAST);

      verify(service.component).select(container, Strategy.FIRST);
      verify(service.component).deSelect(container, Strategy.LAST);
      assertEquals(1, service.creations);
   }

   @Test
   void readsSelectedAndAvailableItemsFromTheSameComponent() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.getSelected(container)).thenReturn(List.of("Alice"));
      when(service.component.getAll(container)).thenReturn(List.of("Alice", "Bob"));
      when(service.component.areSelected(container, "Alice")).thenReturn(true);
      when(service.component.areEnabled(container, "Bob")).thenReturn(true);
      when(service.component.areVisible(container, "Bob")).thenReturn(true);

      assertEquals(List.of("Alice"), service.getSelected(Type.MENU, container));
      assertEquals(List.of("Alice", "Bob"), service.getAll(Type.MENU, container));
      assertTrue(service.areSelected(Type.MENU, container, "Alice"));
      assertTrue(service.areEnabled(Type.MENU, container, "Bob"));
      assertTrue(service.areVisible(Type.MENU, container, "Bob"));
      assertEquals(1, service.creations);
   }

   @Test
   void usesTheSelectorPathForStrategyAndStateQueries() {
      TestService service = new TestService();
      Selector selector = new Selector("#menu");
      when(service.component.getSelected(selector)).thenReturn(List.of("Alice"));
      when(service.component.areSelected(selector, "Alice")).thenReturn(true);

      service.select(Type.MENU, selector, Strategy.FIRST);
      assertTrue(service.areSelected(Type.MENU, selector, "Alice"));
      assertEquals(List.of("Alice"), service.getSelected(Type.MENU, selector));
      service.deSelect(Type.MENU, selector, Strategy.FIRST);

      verify(service.component).select(selector, Strategy.FIRST);
      verify(service.component).deSelect(selector, Strategy.FIRST);
      assertEquals(1, service.creations);
   }

   @Test
   void selectsNamedItemsWithoutAContainerAndReadsTheirState() {
      TestService service = new TestService();
      when(service.component.areSelected("Alice")).thenReturn(true);
      when(service.component.areEnabled("Alice")).thenReturn(true);
      when(service.component.areVisible("Alice")).thenReturn(true);

      service.select(Type.MENU, "Alice");
      assertTrue(service.areSelected(Type.MENU, "Alice"));
      assertTrue(service.areEnabled(Type.MENU, "Alice"));
      assertTrue(service.areVisible(Type.MENU, "Alice"));
      service.deSelect(Type.MENU, "Alice");

      verify(service.component).select("Alice");
      verify(service.component).deSelect("Alice");
      assertEquals(1, service.creations);
   }

   @Test
   void selectsLocatorItemsAndReadsAvailableItems() {
      TestService service = new TestService();
      Selector item = new Selector("#alice");
      Selector container = new Selector("#menu");
      when(service.component.areSelected(new Selector[] {item})).thenReturn(true);
      when(service.component.areEnabled(new Selector[] {item})).thenReturn(true);
      when(service.component.areVisible(new Selector[] {item})).thenReturn(true);
      when(service.component.getAll(container)).thenReturn(List.of("Alice", "Bob"));

      service.select(Type.MENU, new Selector[] {item});
      assertTrue(service.areSelected(Type.MENU, new Selector[] {item}));
      assertTrue(service.areEnabled(Type.MENU, new Selector[] {item}));
      assertTrue(service.areVisible(Type.MENU, new Selector[] {item}));
      assertEquals(List.of("Alice", "Bob"), service.getAll(Type.MENU, container));
      service.deSelect(Type.MENU, new Selector[] {item});

      verify(service.component).select(new Selector[] {item});
      verify(service.component).deSelect(new Selector[] {item});
      assertEquals(1, service.creations);
   }

   @Test
   void selectsNamedItemsWithinAnElementContainer() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);

      service.select(Type.MENU, container, "Alice");
      service.deSelect(Type.MENU, container, "Alice");

      verify(service.component).select(container, "Alice");
      verify(service.component).deSelect(container, "Alice");
      assertEquals(1, service.creations);
   }

   @Test
   void selectsNamedItemsWithinALocatorContainerAndChecksTheirState() {
      TestService service = new TestService();
      Selector container = new Selector("#menu");
      when(service.component.areEnabled(container, "Alice")).thenReturn(true);
      when(service.component.areVisible(container, "Alice")).thenReturn(true);

      service.select(Type.MENU, container, "Alice");
      assertTrue(service.areEnabled(Type.MENU, container, "Alice"));
      assertTrue(service.areVisible(Type.MENU, container, "Alice"));
      service.deSelect(Type.MENU, container, "Alice");

      verify(service.component).select(container, "Alice");
      verify(service.component).deSelect(container, "Alice");
      assertEquals(1, service.creations);
   }

   private enum Type implements ItemListComponentType {
      MENU;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends ItemListServiceImplCore<BaseUiElement,
         ItemListCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final ItemListCore<BaseUiElement, Selector> component = mock(ItemListCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected ItemListCore<BaseUiElement, Selector> createComponent(ItemListComponentType type) {
         creations++;
         return component;
      }
      @Override public void insertion(ComponentType type, Selector selector, Object... values) {
         throw new UnsupportedOperationException();
      }
   }
}
