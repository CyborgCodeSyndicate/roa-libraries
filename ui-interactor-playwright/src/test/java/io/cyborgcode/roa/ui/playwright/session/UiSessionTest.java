package io.cyborgcode.roa.ui.playwright.session;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Playwright;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UiSessionTest {

   @Test
   void closesEveryResourceInOrderAndOnlyOnce() {
      BrowserContext context = mock(BrowserContext.class);
      Browser browser = mock(Browser.class);
      Playwright playwright = mock(Playwright.class);
      UiSession session = UiSession.builder().browserContext(context).browser(browser).playwright(playwright).build();

      session.close();
      session.close();

      var order = inOrder(context, browser, playwright);
      order.verify(context).close();
      order.verify(browser).close();
      order.verify(playwright).close();
      verifyNoMoreInteractions(context, browser, playwright);
   }

   @Test
   void closesRemainingResourcesWhenContextAndBrowserCloseFail() {
      BrowserContext context = mock(BrowserContext.class);
      Browser browser = mock(Browser.class);
      Playwright playwright = mock(Playwright.class);
      RuntimeException contextFailure = new RuntimeException("context close failed");
      RuntimeException browserFailure = new RuntimeException("browser close failed");
      doThrow(contextFailure).when(context).close();
      doThrow(browserFailure).when(browser).close();
      UiSession session = UiSession.builder().browserContext(context).browser(browser).playwright(playwright).build();

      assertSame(contextFailure, assertThrows(RuntimeException.class, session::close));
      assertArrayEquals(new Throwable[]{browserFailure}, contextFailure.getSuppressed());
      verify(playwright).close();
   }

   @Test
   void closesPartiallyCreatedSessions() {
      Playwright playwright = mock(Playwright.class);
      UiSession.builder().playwright(playwright).build().close();
      verify(playwright).close();
      assertDoesNotThrow(() -> UiSession.builder().build().close());
   }
}
