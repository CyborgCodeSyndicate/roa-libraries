package io.cyborgcode.roa.ui.playwright.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PwByTest {

   @Test
   void wrapsPageLocatorAsPwElement() {
      Page page = mock(Page.class);
      Locator locator = mock(Locator.class);
      when(page.locator("#account")).thenReturn(locator);
      when(locator.textContent()).thenReturn("Savings");

      PwElement element = PwBy.css("#account").on(page);

      assertEquals("Savings", element.textContent());
      verify(page).locator("#account");
   }
}
