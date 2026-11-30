package io.cyborgcode.roa.ui.components.modal;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ModalServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesIsOpenedThroughTheConfiguredComponentType() {
      ModalServiceCore<BaseUiElement, Selector> service =
            mock(ModalServiceCore.class, CALLS_REAL_METHODS);
      var type = ModalServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isOpened(type);
      assertTrue(service.isOpened());
      verify(service).isOpened(type);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesClickButtonThroughTheConfiguredComponentType() {
      ModalServiceCore<BaseUiElement, Selector> service =
            mock(ModalServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = ModalServiceCore.DEFAULT_TYPE;

      service.clickButton(container, "Text");
      verify(service).clickButton(type, container, "Text");

      service.clickButton("Text");
      verify(service).clickButton(type, "Text");

      service.clickButton(locator);
      verify(service).clickButton(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetTitleThroughTheConfiguredComponentType() {
      ModalServiceCore<BaseUiElement, Selector> service =
            mock(ModalServiceCore.class, CALLS_REAL_METHODS);
      var type = ModalServiceCore.DEFAULT_TYPE;

      doReturn("result").when(service).getTitle(type);
      assertEquals("result", service.getTitle());
      verify(service).getTitle(type);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetBodyTextThroughTheConfiguredComponentType() {
      ModalServiceCore<BaseUiElement, Selector> service =
            mock(ModalServiceCore.class, CALLS_REAL_METHODS);
      var type = ModalServiceCore.DEFAULT_TYPE;

      doReturn("result").when(service).getBodyText(type);
      assertEquals("result", service.getBodyText());
      verify(service).getBodyText(type);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesGetContentTitleThroughTheConfiguredComponentType() {
      ModalServiceCore<BaseUiElement, Selector> service =
            mock(ModalServiceCore.class, CALLS_REAL_METHODS);
      var type = ModalServiceCore.DEFAULT_TYPE;

      doReturn("result").when(service).getContentTitle(type);
      assertEquals("result", service.getContentTitle());
      verify(service).getContentTitle(type);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesCloseThroughTheConfiguredComponentType() {
      ModalServiceCore<BaseUiElement, Selector> service =
            mock(ModalServiceCore.class, CALLS_REAL_METHODS);
      var type = ModalServiceCore.DEFAULT_TYPE;

      service.close();
      verify(service).close(type);

   }

   private record Selector(String value) { }
}
