package io.cyborgcode.roa.ui.components.input;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.table.filters.FilterStrategy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InputServiceImplCoreTest {

   @Test
   void reusesTheComponentAcrossDifferentOperations() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);

      service.insert(Type.TEXT, container, "Alice");
      service.clear(Type.TEXT, container);

      verify(service.component).insert(container, "Alice");
      verify(service.component).clear(container);
      assertEquals(1, service.creations);
   }

   @Test
   void passesTableInsertionAndFilteringToTheResolvedComponent() {
      TestService service = new TestService();
      BaseUiElement cell = mock(BaseUiElement.class);

      service.tableInsertion(cell, Type.TEXT, "updated");
      service.tableFilter(cell, Type.TEXT, FilterStrategy.SELECT_ONLY, "Active");

      verify(service.component).tableInsertion(cell, "updated");
      verify(service.component).tableFilter(cell, FilterStrategy.SELECT_ONLY, "Active");
      assertEquals(1, service.creations);
   }

   @Test
   void readsValueStateAndErrorFromAnElementContainer() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.getValue(container)).thenReturn("Alice");
      when(service.component.isEnabled(container)).thenReturn(true);
      when(service.component.getErrorMessage(container)).thenReturn("Required");

      assertEquals("Alice", service.getValue(Type.TEXT, container));
      assertTrue(service.isEnabled(Type.TEXT, container));
      assertEquals("Required", service.getErrorMessage(Type.TEXT, container));
      assertEquals(1, service.creations);
   }

   @Test
   void usesTheSelectorInputPathForInsertClearAndQueries() {
      TestService service = new TestService();
      Selector selector = new Selector("#name");
      when(service.component.getValue(selector)).thenReturn("Alice");
      when(service.component.isEnabled(selector)).thenReturn(true);
      when(service.component.getErrorMessage(selector)).thenReturn("Required");

      service.insert(Type.TEXT, selector, "Alice");
      assertEquals("Alice", service.getValue(Type.TEXT, selector));
      assertTrue(service.isEnabled(Type.TEXT, selector));
      assertEquals("Required", service.getErrorMessage(Type.TEXT, selector));
      service.clear(Type.TEXT, selector);

      verify(service.component).insert(selector, "Alice");
      verify(service.component).clear(selector);
      assertEquals(1, service.creations);
   }

   @Test
   void usesTheLabelWithinAContainer() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.getValue(container, "Name")).thenReturn("Alice");
      when(service.component.isEnabled(container, "Name")).thenReturn(true);
      when(service.component.getErrorMessage(container, "Name")).thenReturn("Required");

      service.insert(Type.TEXT, container, "Name", "Alice");
      assertEquals("Alice", service.getValue(Type.TEXT, container, "Name"));
      assertTrue(service.isEnabled(Type.TEXT, container, "Name"));
      assertEquals("Required", service.getErrorMessage(Type.TEXT, container, "Name"));
      service.clear(Type.TEXT, container, "Name");

      verify(service.component).insert(container, "Name", "Alice");
      verify(service.component).clear(container, "Name");
      assertEquals(1, service.creations);
   }

   @Test
   void rejectsAComponentTypeFromAnotherServiceBeforeCreatingAComponent() {
      TestService service = new TestService();
      ComponentType wrongType = mock(ComponentType.class);
      BaseUiElement cell = mock(BaseUiElement.class);

      assertThrows(IllegalArgumentException.class, () -> service.tableInsertion(cell, wrongType, "value"));
      assertThrows(IllegalArgumentException.class,
            () -> service.tableFilter(cell, wrongType, FilterStrategy.SELECT_ONLY, "value"));
      assertEquals(0, service.creations);
   }

   @Test
   void usesFieldLabelsWithoutAContainerForInputAndValidation() {
      TestService service = new TestService();
      when(service.component.getValue("Name")).thenReturn("Alice");
      when(service.component.isEnabled("Name")).thenReturn(true);
      when(service.component.getErrorMessage("Name")).thenReturn("Required");

      service.insert(Type.TEXT, "Name", "Alice");
      assertEquals("Alice", service.getValue(Type.TEXT, "Name"));
      assertTrue(service.isEnabled(Type.TEXT, "Name"));
      assertEquals("Required", service.getErrorMessage(Type.TEXT, "Name"));
      service.clear(Type.TEXT, "Name");

      verify(service.component).insert("Name", "Alice");
      verify(service.component).clear("Name");
      assertEquals(1, service.creations);
   }

   private enum Type implements InputComponentType {
      TEXT;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends InputServiceImplCore<BaseUiElement, InputCore<BaseUiElement, Selector>,
         Object, Selector> {
      @SuppressWarnings("unchecked")
      private final InputCore<BaseUiElement, Selector> component = mock(InputCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected InputCore<BaseUiElement, Selector> createComponent(InputComponentType type) {
         creations++;
         return component;
      }
      @Override public void insertion(ComponentType type, Selector selector, Object... values) {
         throw new UnsupportedOperationException();
      }
   }
}
