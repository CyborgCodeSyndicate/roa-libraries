package io.cyborgcode.roa.ui.components.alert;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AlertServiceImplCoreTest {

   @Test
   void readsAlertTextAndVisibilityFromAContainer() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.getValue(container)).thenReturn("Saved");
      when(service.component.isVisible(container)).thenReturn(true);

      assertEquals("Saved", service.getValue(Type.MESSAGE, container));
      assertTrue(service.isVisible(Type.MESSAGE, container));
      assertEquals(1, service.creations);
   }

   @Test
   void readsAlertTextAndVisibilityBySelector() {
      TestService service = new TestService();
      Selector selector = new Selector("#message");
      when(service.component.getValue(selector)).thenReturn("Saved");
      when(service.component.isVisible(selector)).thenReturn(true);

      assertEquals("Saved", service.getValue(Type.MESSAGE, selector));
      assertTrue(service.isVisible(Type.MESSAGE, selector));
      assertEquals(1, service.creations);
   }

   private enum Type implements AlertComponentType {
      MESSAGE;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends AlertServiceImplCore<BaseUiElement,
         AlertCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final AlertCore<BaseUiElement, Selector> component = mock(AlertCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected AlertCore<BaseUiElement, Selector> createComponent(AlertComponentType type) {
         creations++;
         return component;
      }
   }
}
