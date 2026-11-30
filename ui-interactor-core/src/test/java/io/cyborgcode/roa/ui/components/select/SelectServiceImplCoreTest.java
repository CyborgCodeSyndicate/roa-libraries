package io.cyborgcode.roa.ui.components.select;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SelectServiceImplCoreTest {

   @Test
   void returnsOptionsChosenByStrategyInAContainer() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.selectOptions(container, Strategy.FIRST)).thenReturn(List.of("Savings"));
      when(service.component.getSelectedOptions(container)).thenReturn(List.of("Savings"));

      assertEquals(List.of("Savings"), service.selectOptions(Type.ACCOUNTS, container, Strategy.FIRST));
      assertEquals(List.of("Savings"), service.getSelectedOptions(Type.ACCOUNTS, container));
      assertEquals(1, service.creations);
   }

   @Test
   void returnsOptionsChosenByStrategyThroughASelector() {
      TestService service = new TestService();
      Selector selector = new Selector("#account");
      when(service.component.selectOptions(selector, Strategy.LAST)).thenReturn(List.of("Current"));
      when(service.component.isOptionEnabled(selector, "Current")).thenReturn(true);

      assertEquals(List.of("Current"), service.selectOptions(Type.ACCOUNTS, selector, Strategy.LAST));
      assertTrue(service.isOptionEnabled(Type.ACCOUNTS, selector, "Current"));
      assertEquals(1, service.creations);
   }

   @Test
   void selectsNamedOptionsAndReadsAvailableEnabledAndVisibleOptions() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.getAvailableOptions(container)).thenReturn(List.of("Savings", "Current"));
      when(service.component.isOptionEnabled(container, "Savings")).thenReturn(true);
      when(service.component.isOptionVisible(container, "Savings")).thenReturn(true);

      service.selectOptions(Type.ACCOUNTS, container, "Savings");
      assertEquals(List.of("Savings", "Current"), service.getAvailableOptions(Type.ACCOUNTS, container));
      assertTrue(service.isOptionEnabled(Type.ACCOUNTS, container, "Savings"));
      assertTrue(service.isOptionVisible(Type.ACCOUNTS, container, "Savings"));

      verify(service.component).selectOptions(container, "Savings");
      assertEquals(1, service.creations);
   }

   @Test
   void readsSelectedAndVisibleOptionsBySelector() {
      TestService service = new TestService();
      Selector selector = new Selector("#account");
      when(service.component.getAvailableOptions(selector)).thenReturn(List.of("Savings", "Current"));
      when(service.component.getSelectedOptions(selector)).thenReturn(List.of("Current"));
      when(service.component.isOptionVisible(selector, "Current")).thenReturn(true);

      service.selectOptions(Type.ACCOUNTS, selector, "Current");
      assertEquals(List.of("Savings", "Current"), service.getAvailableOptions(Type.ACCOUNTS, selector));
      assertEquals(List.of("Current"), service.getSelectedOptions(Type.ACCOUNTS, selector));
      assertTrue(service.isOptionVisible(Type.ACCOUNTS, selector, "Current"));

      verify(service.component).selectOptions(selector, "Current");
      assertEquals(1, service.creations);
   }

   private enum Type implements SelectComponentType {
      ACCOUNTS;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends SelectServiceImplCore<BaseUiElement,
         SelectCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final SelectCore<BaseUiElement, Selector> component = mock(SelectCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected SelectCore<BaseUiElement, Selector> createComponent(SelectComponentType type) {
         creations++;
         return component;
      }
      @Override public void insertion(ComponentType type, Selector selector, Object... values) {
         throw new UnsupportedOperationException();
      }
   }
}
