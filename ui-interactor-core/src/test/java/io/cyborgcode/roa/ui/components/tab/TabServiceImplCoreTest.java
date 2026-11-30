package io.cyborgcode.roa.ui.components.tab;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TabServiceImplCoreTest {

   @Test
   void selectsTabAndReusesComponentForStateChecks() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.isSelected(container, "Accounts")).thenReturn(true);
      when(service.component.isEnabled(container, "Accounts")).thenReturn(true);

      service.click(Type.ACCOUNTS, container, "Accounts");

      assertTrue(service.isSelected(Type.ACCOUNTS, container, "Accounts"));
      assertTrue(service.isEnabled(Type.ACCOUNTS, container, "Accounts"));
      verify(service.component).click(container, "Accounts");
      assertEquals(1, service.creations);
   }

   @Test
   void selectsTabBySelector() {
      TestService service = new TestService();
      Selector selector = new Selector("#accounts");
      when(service.component.isSelected(selector)).thenReturn(true);

      service.click(Type.ACCOUNTS, selector);

      assertTrue(service.isSelected(Type.ACCOUNTS, selector));
      verify(service.component).click(selector);
      assertEquals(1, service.creations);
   }

   @Test
   void tableInsertionClicksTheCellAndRejectsWrongComponentTypes() {
      TestService service = new TestService();
      BaseUiElement cell = mock(BaseUiElement.class);

      service.tableInsertion(cell, Type.ACCOUNTS, "ignored");
      assertThrows(IllegalArgumentException.class,
            () -> service.tableInsertion(cell, mock(ComponentType.class), "ignored"));

      verify(service.component).clickElementInCell(cell);
      assertEquals(1, service.creations);
   }

   @Test
   void clicksContainerAndChecksItsTabState() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.isEnabled(container)).thenReturn(true);
      when(service.component.isVisible(container)).thenReturn(true);
      when(service.component.isSelected(container)).thenReturn(true);

      service.click(Type.ACCOUNTS, container);
      assertTrue(service.isEnabled(Type.ACCOUNTS, container));
      assertTrue(service.isVisible(Type.ACCOUNTS, container));
      assertTrue(service.isSelected(Type.ACCOUNTS, container));

      verify(service.component).click(container);
      assertEquals(1, service.creations);
   }

   @Test
   void clicksNamedTabAndChecksItsState() {
      TestService service = new TestService();
      when(service.component.isEnabled("Accounts")).thenReturn(true);
      when(service.component.isVisible("Accounts")).thenReturn(true);
      when(service.component.isSelected("Accounts")).thenReturn(true);

      service.click(Type.ACCOUNTS, "Accounts");
      assertTrue(service.isEnabled(Type.ACCOUNTS, "Accounts"));
      assertTrue(service.isVisible(Type.ACCOUNTS, "Accounts"));
      assertTrue(service.isSelected(Type.ACCOUNTS, "Accounts"));

      verify(service.component).click("Accounts");
      assertEquals(1, service.creations);
   }

   @Test
   void checksSelectorVisibilityAndAvailability() {
      TestService service = new TestService();
      Selector selector = new Selector("#accounts");
      when(service.component.isEnabled(selector)).thenReturn(true);
      when(service.component.isVisible(selector)).thenReturn(true);

      assertTrue(service.isEnabled(Type.ACCOUNTS, selector));
      assertTrue(service.isVisible(Type.ACCOUNTS, selector));
      assertEquals(1, service.creations);
   }

   private enum Type implements TabComponentType {
      ACCOUNTS;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends TabServiceImplCore<BaseUiElement,
         TabCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final TabCore<BaseUiElement, Selector> component = mock(TabCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected TabCore<BaseUiElement, Selector> createComponent(TabComponentType type) {
         creations++;
         return component;
      }
   }
}
