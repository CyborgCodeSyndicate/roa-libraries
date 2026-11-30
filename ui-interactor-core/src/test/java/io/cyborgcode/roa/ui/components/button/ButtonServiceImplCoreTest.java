package io.cyborgcode.roa.ui.components.button;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ButtonServiceImplCoreTest {

   @Test
   void clicksWithinAContainerAndReusesTheComponentForStateChecks() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.isEnabled(container, "Save")).thenReturn(true);
      when(service.component.isVisible(container, "Save")).thenReturn(true);

      service.click(Type.ACTION, container, "Save");
      assertTrue(service.isEnabled(Type.ACTION, container, "Save"));
      assertTrue(service.isVisible(Type.ACTION, container, "Save"));

      verify(service.component).click(container, "Save");
      assertEquals(1, service.creations);
   }

   @Test
   void usesTheSelectorPathForAButton() {
      TestService service = new TestService();
      Selector selector = new Selector("#save");
      when(service.component.isEnabled(selector)).thenReturn(true);

      service.click(Type.ACTION, selector);
      assertTrue(service.isEnabled(Type.ACTION, selector));
      verify(service.component).click(selector);
      assertEquals(1, service.creations);
   }

   @Test
   void tableInsertionClicksTheCellAndRejectsWrongComponentTypes() {
      TestService service = new TestService();
      BaseUiElement cell = mock(BaseUiElement.class);

      service.tableInsertion(cell, Type.ACTION, "ignored");
      assertThrows(IllegalArgumentException.class,
            () -> service.tableInsertion(cell, mock(ComponentType.class), "ignored"));

      verify(service.component).clickElementInCell(cell);
      assertEquals(1, service.creations);
   }

   @Test
   void clicksContainerAndChecksItsStateWithoutButtonText() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.isEnabled(container)).thenReturn(true);
      when(service.component.isVisible(container)).thenReturn(true);

      service.click(Type.ACTION, container);
      assertTrue(service.isEnabled(Type.ACTION, container));
      assertTrue(service.isVisible(Type.ACTION, container));

      verify(service.component).click(container);
      assertEquals(1, service.creations);
   }

   @Test
   void clicksNamedButtonAndChecksVisibilityByNameAndSelector() {
      TestService service = new TestService();
      Selector selector = new Selector("#save");
      when(service.component.isEnabled("Save")).thenReturn(true);
      when(service.component.isVisible("Save")).thenReturn(true);
      when(service.component.isVisible(selector)).thenReturn(true);

      service.click(Type.ACTION, "Save");
      assertTrue(service.isEnabled(Type.ACTION, "Save"));
      assertTrue(service.isVisible(Type.ACTION, "Save"));
      assertTrue(service.isVisible(Type.ACTION, selector));

      verify(service.component).click("Save");
      assertEquals(1, service.creations);
   }

   private enum Type implements ButtonComponentType {
      ACTION;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends ButtonServiceImplCore<BaseUiElement,
         ButtonCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final ButtonCore<BaseUiElement, Selector> component = mock(ButtonCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected ButtonCore<BaseUiElement, Selector> createComponent(ButtonComponentType type) {
         creations++;
         return component;
      }
   }
}
