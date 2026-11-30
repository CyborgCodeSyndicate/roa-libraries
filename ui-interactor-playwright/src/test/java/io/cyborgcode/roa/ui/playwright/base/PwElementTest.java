package io.cyborgcode.roa.ui.playwright.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.options.AriaRole;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PwElementTest {

   @Test
   void descendantAndPositionMethodsReturnWrappedLocators() {
      Locator locator = mock(Locator.class);
      Locator child = mock(Locator.class);
      Locator.LocatorOptions options = new Locator.LocatorOptions();
      when(locator.locator(".row")).thenReturn(child);
      when(locator.locator(".row", options)).thenReturn(child);
      when(locator.first()).thenReturn(child);
      when(locator.last()).thenReturn(child);
      when(locator.nth(2)).thenReturn(child);
      PwElement element = PwElement.of(locator);

      assertSame(child, element.locator(".row").unwrap());
      assertSame(child, element.locator(".row", options).unwrap());
      assertSame(child, element.first().unwrap());
      assertSame(child, element.last().unwrap());
      assertSame(child, element.nth(2).unwrap());
   }

   @Test
   void filteredAndSemanticMethodsReturnWrappedLocators() {
      Locator locator = mock(Locator.class);
      Locator child = mock(Locator.class);
      Locator.FilterOptions filter = new Locator.FilterOptions().setHasText("ready");
      Locator.GetByTextOptions textOptions = new Locator.GetByTextOptions().setExact(true);
      Locator.GetByRoleOptions roleOptions = new Locator.GetByRoleOptions().setName("Submit");
      when(locator.filter(filter)).thenReturn(child);
      when(locator.getByText("Submit")).thenReturn(child);
      when(locator.getByText("Submit", textOptions)).thenReturn(child);
      when(locator.getByRole(AriaRole.BUTTON)).thenReturn(child);
      when(locator.getByRole(AriaRole.BUTTON, roleOptions)).thenReturn(child);
      when(locator.getByTestId("submit")).thenReturn(child);
      PwElement element = PwElement.of(locator);

      assertSame(child, element.filter(filter).unwrap());
      assertSame(child, element.getByText("Submit").unwrap());
      assertSame(child, element.getByText("Submit", textOptions).unwrap());
      assertSame(child, element.getByRole(AriaRole.BUTTON).unwrap());
      assertSame(child, element.getByRole(AriaRole.BUTTON, roleOptions).unwrap());
      assertSame(child, element.getByTestId("submit").unwrap());
   }

   @Test
   void allElementsPreservesOrderAndElementIdentity() {
      Locator locator = mock(Locator.class);
      Locator first = mock(Locator.class);
      Locator second = mock(Locator.class);
      when(locator.all()).thenReturn(List.of(first, second));

      List<PwElement> elements = PwElement.of(locator).allElements();

      assertEquals(2, elements.size());
      assertSame(first, elements.get(0).unwrap());
      assertSame(second, elements.get(1).unwrap());
   }
}
