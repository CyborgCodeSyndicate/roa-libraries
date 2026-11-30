package io.cyborgcode.roa.ui.components.checkbox;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CheckboxServiceImplCoreTest {

   @Test
   void selectsAndDeselectsWithinAContainerThenReadsState() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.areSelected(container, "Savings")).thenReturn(true);
      when(service.component.areEnabled(container, "Savings")).thenReturn(true);
      when(service.component.getSelected(container)).thenReturn(List.of("Savings"));

      service.select(Type.ACCOUNTS, container, Strategy.FIRST);
      assertTrue(service.areSelected(Type.ACCOUNTS, container, "Savings"));
      assertTrue(service.areEnabled(Type.ACCOUNTS, container, "Savings"));
      assertEquals(List.of("Savings"), service.getSelected(Type.ACCOUNTS, container));
      service.deSelect(Type.ACCOUNTS, container, "Savings");

      verify(service.component).select(container, Strategy.FIRST);
      verify(service.component).deSelect(container, "Savings");
      assertEquals(1, service.creations);
   }

   @Test
   void insertionUsesTheCheckboxValueAndRejectsAnotherComponentType() {
      TestService service = new TestService();
      Selector selector = new Selector("#savings");

      service.insertion(Type.ACCOUNTS, selector, "Savings");
      assertThrows(IllegalArgumentException.class,
            () -> service.insertion(mock(ComponentType.class), selector, "Savings"));

      verify(service.component).select("Savings");
      assertEquals(1, service.creations);
   }

   @Test
   void usesLocatorSelectionAndStateMethods() {
      TestService service = new TestService();
      Selector selector = new Selector("#savings");
      when(service.component.areSelected(selector)).thenReturn(true);

      service.select(Type.ACCOUNTS, selector);
      assertTrue(service.areSelected(Type.ACCOUNTS, selector));
      service.deSelect(Type.ACCOUNTS, selector);

      verify(service.component).select(selector);
      verify(service.component).deSelect(selector);
      assertEquals(1, service.creations);
   }

   @Test
   void selectsNamedCheckboxAndReadsItsState() {
      TestService service = new TestService();
      when(service.component.areSelected("Savings")).thenReturn(true);
      when(service.component.areEnabled("Savings")).thenReturn(true);

      service.select(Type.ACCOUNTS, "Savings");
      assertTrue(service.areSelected(Type.ACCOUNTS, "Savings"));
      assertTrue(service.areEnabled(Type.ACCOUNTS, "Savings"));
      service.deSelect(Type.ACCOUNTS, "Savings");

      verify(service.component).select("Savings");
      verify(service.component).deSelect("Savings");
      assertEquals(1, service.creations);
   }

   @Test
   void readsAvailableAndSelectedCheckboxesBySelector() {
      TestService service = new TestService();
      Selector selector = new Selector("#accounts");
      when(service.component.areEnabled(selector)).thenReturn(true);
      when(service.component.getSelected(selector)).thenReturn(List.of("Savings"));
      when(service.component.getAll(selector)).thenReturn(List.of("Savings", "Current"));

      assertTrue(service.areEnabled(Type.ACCOUNTS, selector));
      assertEquals(List.of("Savings"), service.getSelected(Type.ACCOUNTS, selector));
      assertEquals(List.of("Savings", "Current"), service.getAll(Type.ACCOUNTS, selector));
      assertEquals(1, service.creations);
   }

   private enum Type implements CheckboxComponentType {
      ACCOUNTS;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends CheckboxServiceImplCore<BaseUiElement,
         CheckboxCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final CheckboxCore<BaseUiElement, Selector> component = mock(CheckboxCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected CheckboxCore<BaseUiElement, Selector> createComponent(CheckboxComponentType type) {
         creations++;
         return component;
      }
   }
}
