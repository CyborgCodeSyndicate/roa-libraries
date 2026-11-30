package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.TimeoutError;
import java.util.function.Consumer;
import javax.swing.text.html.HTML;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ValidationServiceFluentTest {

   private final UiServiceFluent<?> service = mock(UiServiceFluent.class);
   private final Page page = mock(Page.class);
   private final Locator locator = mock(Locator.class);
   private final SoftAssertions softAssertions = new SoftAssertions();
   private final ValidationServiceFluent<UiServiceFluent<?>> validation = new ValidationServiceFluent<>(service, page);

   @BeforeEach
   void setUp() {
      when(page.locator("i")).thenReturn(locator);
      when(locator.filter(any(Locator.FilterOptions.class))).thenReturn(locator);
      when(locator.first()).thenReturn(locator);
      doAnswer(invocation -> {
         invocation.getArgument(0, Runnable.class).run();
         return service;
      }).when(service).validate(any(Runnable.class));
      doAnswer(invocation -> {
         Consumer<SoftAssertions> assertion = invocation.getArgument(0);
         assertion.accept(softAssertions);
         return service;
      }).when(service).validate(org.mockito.ArgumentMatchers.<Consumer<SoftAssertions>>any());
   }

   @Test
   void visibleTextPreservesFluentChain() {
      assertSame(service, validation.validateTextInField(HTML.Tag.I, "Payee details"));
      verify(locator).waitFor(any(Locator.WaitForOptions.class));
   }

   @Test
   void missingTextFailsHardAssertionImmediately() {
      doThrow(new TimeoutError("not visible")).when(locator).waitFor(any(Locator.WaitForOptions.class));
      AssertionError failure = assertThrows(AssertionError.class,
            () -> validation.validateTextInField(HTML.Tag.I, "Payee details"));
      assertTrue(failure.getMessage().contains("Missing text: Payee details"));
   }

   @Test
   void missingTextIsCollectedForSoftAssertion() {
      doThrow(new TimeoutError("not visible")).when(locator).waitFor(any(Locator.WaitForOptions.class));
      assertSame(service, validation.validateTextInField(HTML.Tag.I, "Payee details", true));
      assertThrows(AssertionError.class, softAssertions::assertAll);
   }

   @Test
   void browserErrorsAreNotReportedAsMissingText() {
      PlaywrightException failure = new PlaywrightException("page closed");
      doThrow(failure).when(locator).waitFor(any(Locator.WaitForOptions.class));
      assertSame(failure, assertThrows(PlaywrightException.class,
            () -> validation.validateTextInField(HTML.Tag.I, "Payee details", true)));
   }
}
