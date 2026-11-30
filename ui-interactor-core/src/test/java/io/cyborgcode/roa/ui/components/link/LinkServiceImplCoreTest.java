package io.cyborgcode.roa.ui.components.link;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LinkServiceImplCoreTest {

   @Test
   void clicksAndDoubleClicksTheSameResolvedLink() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.isVisible(container, "Details")).thenReturn(true);

      service.click(Type.NAVIGATION, container, "Details");
      assertTrue(service.isVisible(Type.NAVIGATION, container, "Details"));
      service.doubleClick(Type.NAVIGATION, container, "Details");

      verify(service.component).click(container, "Details");
      verify(service.component).doubleClick(container, "Details");
      assertEquals(1, service.creations);
   }

   @Test
   void usesTheSelectorForNavigation() {
      TestService service = new TestService();
      Selector selector = new Selector("#details");
      when(service.component.isEnabled(selector)).thenReturn(true);

      service.click(Type.NAVIGATION, selector);
      assertTrue(service.isEnabled(Type.NAVIGATION, selector));
      service.doubleClick(Type.NAVIGATION, selector);

      verify(service.component).click(selector);
      verify(service.component).doubleClick(selector);
      assertEquals(1, service.creations);
   }

   @Test
   void tableInsertionClicksTheLinkCellAndRejectsAnotherType() {
      TestService service = new TestService();
      BaseUiElement cell = mock(BaseUiElement.class);

      service.tableInsertion(cell, Type.NAVIGATION);
      assertThrows(IllegalArgumentException.class,
            () -> service.tableInsertion(cell, mock(ComponentType.class)));

      verify(service.component).clickElementInCell(cell);
      assertEquals(1, service.creations);
   }

   @Test
   void clicksAndDoubleClicksTheContainerWithoutLinkText() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.isEnabled(container)).thenReturn(true);
      when(service.component.isVisible(container)).thenReturn(true);

      service.click(Type.NAVIGATION, container);
      service.doubleClick(Type.NAVIGATION, container);
      assertTrue(service.isEnabled(Type.NAVIGATION, container));
      assertTrue(service.isVisible(Type.NAVIGATION, container));

      verify(service.component).click(container);
      verify(service.component).doubleClick(container);
      assertEquals(1, service.creations);
   }

   @Test
   void clicksAndDoubleClicksNamedLink() {
      TestService service = new TestService();
      when(service.component.isEnabled("Details")).thenReturn(true);
      when(service.component.isVisible("Details")).thenReturn(true);

      service.click(Type.NAVIGATION, "Details");
      service.doubleClick(Type.NAVIGATION, "Details");
      assertTrue(service.isEnabled(Type.NAVIGATION, "Details"));
      assertTrue(service.isVisible(Type.NAVIGATION, "Details"));

      verify(service.component).click("Details");
      verify(service.component).doubleClick("Details");
      assertEquals(1, service.creations);
   }

   private enum Type implements LinkComponentType {
      NAVIGATION;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends LinkServiceImplCore<BaseUiElement,
         LinkCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final LinkCore<BaseUiElement, Selector> component = mock(LinkCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected LinkCore<BaseUiElement, Selector> createComponent(LinkComponentType type) {
         creations++;
         return component;
      }
   }
}
