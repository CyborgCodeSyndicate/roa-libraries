package io.cyborgcode.roa.ui.util.strategy;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StrategyGeneratorServiceTest {

   private final StrategyGeneratorService<String> service = new StrategyGeneratorService<>();

   @Test
   void selectsTheFirstAndLastElementsInOrder() {
      List<String> choices = List.of("first", "middle", "last");

      assertEquals("first", service.getFirstElementFromElements(choices));
      assertEquals("last", service.getLastElementFromElements(choices));
   }

   @Test
   void randomSelectionReturnsAnElementFromTheSuppliedList() {
      List<String> choices = List.of("first", "middle", "last");

      assertTrue(choices.contains(service.getRandomElementFromElements(choices)));
      assertEquals("only", service.getRandomElementFromElements(List.of("only")));
   }

   @Test
   void rejectsNullAndEmptyChoicesForEveryStrategy() {
      assertThrows(IllegalArgumentException.class, () -> service.getFirstElementFromElements(null));
      List<String> emptyChoices = List.of();
      assertThrows(IllegalArgumentException.class, () -> service.getLastElementFromElements(emptyChoices));
      assertThrows(IllegalArgumentException.class, () -> service.getRandomElementFromElements(emptyChoices));
   }
}
