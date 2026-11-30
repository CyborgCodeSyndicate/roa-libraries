package io.cyborgcode.roa.ui.components.radio;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RadioServiceImplCoreTest {

   @Test
   void selectsWithinAContainerAndReadsTheResultingState() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.isSelected(container, "Dollars")).thenReturn(true);
      when(service.component.getSelected(container)).thenReturn("Dollars");
      when(service.component.getAll(container)).thenReturn(List.of("Dollars", "Euros"));

      service.select(Type.CURRENCY, container, Strategy.FIRST);
      assertTrue(service.isSelected(Type.CURRENCY, container, "Dollars"));
      assertEquals("Dollars", service.getSelected(Type.CURRENCY, container));
      assertEquals(List.of("Dollars", "Euros"), service.getAll(Type.CURRENCY, container));

      verify(service.component).select(container, Strategy.FIRST);
      assertEquals(1, service.creations);
   }

   @Test
   void selectsByLocatorAndChecksAvailability() {
      TestService service = new TestService();
      Selector selector = new Selector("#dollars");
      when(service.component.isEnabled(selector)).thenReturn(true);
      when(service.component.isVisible(selector)).thenReturn(true);

      service.select(Type.CURRENCY, selector);
      assertTrue(service.isEnabled(Type.CURRENCY, selector));
      assertTrue(service.isVisible(Type.CURRENCY, selector));

      verify(service.component).select(selector);
      assertEquals(1, service.creations);
   }

   @Test
   void selectsNamedRadioAndChecksEnabledSelectedAndVisibleStates() {
      TestService service = new TestService();
      when(service.component.isEnabled("Euros")).thenReturn(true);
      when(service.component.isSelected("Euros")).thenReturn(true);
      when(service.component.isVisible("Euros")).thenReturn(true);

      service.select(Type.CURRENCY, "Euros");
      assertTrue(service.isEnabled(Type.CURRENCY, "Euros"));
      assertTrue(service.isSelected(Type.CURRENCY, "Euros"));
      assertTrue(service.isVisible(Type.CURRENCY, "Euros"));

      verify(service.component).select("Euros");
      assertEquals(1, service.creations);
   }

   @Test
   void readsSelectedRadioAndAllChoicesBySelector() {
      TestService service = new TestService();
      Selector selector = new Selector("#currency");
      when(service.component.isSelected(selector)).thenReturn(true);
      when(service.component.getSelected(selector)).thenReturn("Euros");
      when(service.component.getAll(selector)).thenReturn(List.of("Dollars", "Euros"));

      assertTrue(service.isSelected(Type.CURRENCY, selector));
      assertEquals("Euros", service.getSelected(Type.CURRENCY, selector));
      assertEquals(List.of("Dollars", "Euros"), service.getAll(Type.CURRENCY, selector));
      assertEquals(1, service.creations);
   }

   private enum Type implements RadioComponentType {
      CURRENCY;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends RadioServiceImplCore<BaseUiElement,
         RadioCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final RadioCore<BaseUiElement, Selector> component = mock(RadioCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected RadioCore<BaseUiElement, Selector> createComponent(RadioComponentType type) {
         creations++;
         return component;
      }
      @Override public void insertion(ComponentType type, Selector selector, Object... values) {
         throw new UnsupportedOperationException();
      }
   }
}
