package io.cyborgcode.roa.ui.playwright.util.strategy;

import com.microsoft.playwright.Locator;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StrategyGeneratorTest {

   @Test
   void selectsFirstAndLastElements() {
      PwElement first = PwElement.of(mock(Locator.class));
      PwElement last = PwElement.of(mock(Locator.class));
      List<PwElement> elements = List.of(first, last);

      assertSame(first, StrategyGenerator.getFirstElementFromElements(elements));
      assertSame(last, StrategyGenerator.getLastElementFromElements(elements));
   }

   @Test
   void randomSelectionReturnsAnElementFromTheList() {
      PwElement first = PwElement.of(mock(Locator.class));
      PwElement last = PwElement.of(mock(Locator.class));
      assertTrue(List.of(first, last).contains(
            StrategyGenerator.getRandomElementFromElements(List.of(first, last))));
   }
}
