package io.cyborgcode.roa.ui.components.accordion;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AccordionServiceImplCoreTest {

   @Test
   void expandsAndCollapsesWithinAContainerThenReadsSections() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.getExpanded(container)).thenReturn(List.of("Accounts"));
      when(service.component.getCollapsed(container)).thenReturn(List.of("Settings"));

      service.expand(Type.PANEL, container, Strategy.FIRST);
      assertEquals(List.of("Accounts"), service.getExpanded(Type.PANEL, container));
      assertEquals(List.of("Settings"), service.getCollapsed(Type.PANEL, container));
      service.collapse(Type.PANEL, container, "Accounts");

      verify(service.component).expand(container, Strategy.FIRST);
      verify(service.component).collapse(container, "Accounts");
      assertEquals(1, service.creations);
   }

   @Test
   void usesLocatorExpansionAndReadsThePanelContent() {
      TestService service = new TestService();
      Selector selector = new Selector("#accounts");
      when(service.component.getTitle(selector)).thenReturn("Accounts");
      when(service.component.getText(selector)).thenReturn("Balance");

      service.expand(Type.PANEL, selector);
      assertEquals("Accounts", service.getTitle(Type.PANEL, selector));
      assertEquals("Balance", service.getText(Type.PANEL, selector));
      service.collapse(Type.PANEL, selector);

      verify(service.component).expand(selector);
      verify(service.component).collapse(selector);
      assertEquals(1, service.creations);
   }

   @Test
   void expandsNamedSectionWithoutAContainerAndChecksItsState() {
      TestService service = new TestService();
      when(service.component.areEnabled("Accounts")).thenReturn(true);

      service.expand(Type.PANEL, "Accounts");
      assertTrue(service.areEnabled(Type.PANEL, "Accounts"));
      service.collapse(Type.PANEL, "Accounts");

      verify(service.component).expand("Accounts");
      verify(service.component).collapse("Accounts");
      assertEquals(1, service.creations);
   }

   @Test
   void readsAllSectionsByContainerAndSelector() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      Selector selector = new Selector("#panels");
      when(service.component.getAll(container)).thenReturn(List.of("Accounts", "Settings"));
      when(service.component.getAll(selector)).thenReturn(List.of("Accounts", "Settings"));
      when(service.component.areEnabled(selector)).thenReturn(true);

      assertEquals(List.of("Accounts", "Settings"), service.getAll(Type.PANEL, container));
      assertEquals(List.of("Accounts", "Settings"), service.getAll(Type.PANEL, selector));
      assertTrue(service.areEnabled(Type.PANEL, selector));
      assertEquals(1, service.creations);
   }

   private enum Type implements AccordionComponentType {
      PANEL;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends AccordionServiceImplCore<BaseUiElement,
         AccordionCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final AccordionCore<BaseUiElement, Selector> component = mock(AccordionCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected AccordionCore<BaseUiElement, Selector> createComponent(AccordionComponentType type) {
         creations++;
         return component;
      }
   }
}
