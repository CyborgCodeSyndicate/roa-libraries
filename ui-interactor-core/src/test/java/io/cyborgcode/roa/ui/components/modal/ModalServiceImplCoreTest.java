package io.cyborgcode.roa.ui.components.modal;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ModalServiceImplCoreTest {

   @Test
   void reportsOpenStateAndContentFromTheSameComponent() {
      TestService service = new TestService();
      when(service.component.isOpened()).thenReturn(true);
      when(service.component.getTitle()).thenReturn("Confirm");
      when(service.component.getBodyText()).thenReturn("Delete item?");
      when(service.component.getContentTitle()).thenReturn("Item");

      assertTrue(service.isOpened(Type.CONFIRMATION));
      assertEquals("Confirm", service.getTitle(Type.CONFIRMATION));
      assertEquals("Delete item?", service.getBodyText(Type.CONFIRMATION));
      assertEquals("Item", service.getContentTitle(Type.CONFIRMATION));
      assertEquals(1, service.creations);
   }

   @Test
   void clicksButtonInContainerAndClosesModal() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);

      service.clickButton(Type.CONFIRMATION, container, "Cancel");
      service.close(Type.CONFIRMATION);

      verify(service.component).clickButton(container, "Cancel");
      verify(service.component).close();
      assertEquals(1, service.creations);
   }

   @Test
   void clicksButtonBySelector() {
      TestService service = new TestService();
      Selector selector = new Selector("#confirm");

      service.clickButton(Type.CONFIRMATION, selector);

      verify(service.component).clickButton(selector);
   }

   private enum Type implements ModalComponentType {
      CONFIRMATION;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends ModalServiceImplCore<BaseUiElement,
         ModalCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final ModalCore<BaseUiElement, Selector> component = mock(ModalCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected ModalCore<BaseUiElement, Selector> createComponent(ModalComponentType type) {
         creations++;
         return component;
      }
   }
}
