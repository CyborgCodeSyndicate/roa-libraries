package io.cyborgcode.roa.ui.components.toggle;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ToggleServiceImplCoreTest {

   @Test
   void activatesAndDeactivatesWithinAContainer() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.isActivated(container, "Alerts")).thenReturn(true);
      when(service.component.isEnabled(container, "Alerts")).thenReturn(true);

      service.activate(Type.SETTING, container, "Alerts");
      assertTrue(service.isActivated(Type.SETTING, container, "Alerts"));
      assertTrue(service.isEnabled(Type.SETTING, container, "Alerts"));
      service.deactivate(Type.SETTING, container, "Alerts");

      verify(service.component).activate(container, "Alerts");
      verify(service.component).deactivate(container, "Alerts");
      assertEquals(1, service.creations);
   }

   @Test
   void usesTheSelectorForToggleStateChanges() {
      TestService service = new TestService();
      Selector selector = new Selector("#alerts");
      when(service.component.isActivated(selector)).thenReturn(true);

      service.activate(Type.SETTING, selector);
      assertTrue(service.isActivated(Type.SETTING, selector));
      service.deactivate(Type.SETTING, selector);

      verify(service.component).activate(selector);
      verify(service.component).deactivate(selector);
      assertEquals(1, service.creations);
   }

   @Test
   void togglesNamedSettingAndChecksBothStates() {
      TestService service = new TestService();
      when(service.component.isEnabled("Alerts")).thenReturn(true);
      when(service.component.isActivated("Alerts")).thenReturn(true);

      service.activate(Type.SETTING, "Alerts");
      assertTrue(service.isEnabled(Type.SETTING, "Alerts"));
      assertTrue(service.isActivated(Type.SETTING, "Alerts"));
      service.deactivate(Type.SETTING, "Alerts");

      verify(service.component).activate("Alerts");
      verify(service.component).deactivate("Alerts");
      assertEquals(1, service.creations);
   }

   @Test
   void checksWhetherSelectorToggleIsEnabled() {
      TestService service = new TestService();
      Selector selector = new Selector("#alerts");
      when(service.component.isEnabled(selector)).thenReturn(true);

      assertTrue(service.isEnabled(Type.SETTING, selector));
      assertEquals(1, service.creations);
   }

   private enum Type implements ToggleComponentType {
      SETTING;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends ToggleServiceImplCore<BaseUiElement,
         ToggleCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final ToggleCore<BaseUiElement, Selector> component = mock(ToggleCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected ToggleCore<BaseUiElement, Selector> createComponent(ToggleComponentType type) {
         creations++;
         return component;
      }
   }
}
