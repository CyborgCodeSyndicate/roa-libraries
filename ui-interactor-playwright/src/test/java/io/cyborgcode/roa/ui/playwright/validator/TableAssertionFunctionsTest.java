package io.cyborgcode.roa.ui.playwright.validator;

import com.microsoft.playwright.Locator;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TableAssertionFunctionsTest {

   @Test
   void checksTableSizeAndRowCount() {
      assertTrue(TableAssertionFunctions.validateTableNotEmpty(List.of("row"), true));
      assertFalse(TableAssertionFunctions.validateTableNotEmpty(List.of(), true));
      assertTrue(TableAssertionFunctions.validateTableRowCount(List.of("one", "two"), 2));
      assertFalse(TableAssertionFunctions.validateTableRowCount(List.of("one"), 2));
   }

   @Test
   void checksEveryRowContainsExpectedValues() {
      assertTrue(TableAssertionFunctions.validateEveryRowContainsValues(
            List.of(List.of("Alice", "Active"), List.of("Bob", "Active")), List.of("Active")));
   }

   @Test
   void rejectsRowsThatArePresent() {
      List<List<String>> rows = List.of(List.of("Alice", "Savings"), List.of("Bob", "Current"));
      assertTrue(TableAssertionFunctions.validateTableDoesNotContainRow(rows, List.of("Cara", "Current")));
      assertFalse(TableAssertionFunctions.validateTableDoesNotContainRow(rows, List.of("Bob", "Current")));
   }

   @Test
   void checksRowAndColumnUniqueness() {
      List<List<String>> rows = List.of(List.of("Alice", "Savings"), List.of("Bob", "Current"));
      assertTrue(TableAssertionFunctions.validateAllRowsAreUnique(rows, true));
      assertTrue(TableAssertionFunctions.validateColumnValuesAreUnique(rows, 1));
      assertFalse(TableAssertionFunctions.validateColumnValuesAreUnique(rows, 3));
   }

   @Test
   void matchesExpectedTableData() {
      List<List<String>> rows = List.of(List.of("Alice", "Savings"), List.of("Bob", "Current"));
      assertTrue(TableAssertionFunctions.validateTableDataMatchesExpected(rows, rows));
   }

   @Test
   void checksEmptyCellsAndRows() {
      List<List<String>> rows = List.of(List.of("Alice", "Savings"));
      assertTrue(TableAssertionFunctions.validateNoEmptyCells(rows, true));
      assertTrue(TableAssertionFunctions.validateNoEmptyCells(List.of(List.of(" ")), false));
      assertTrue(TableAssertionFunctions.validateRowNotEmpty(List.of("Alice"), true));
   }

   @Test
   void matchesRowTextIgnoringCaseAndWhitespace() {
      assertTrue(TableAssertionFunctions.validateRowContainsValues(List.of("Alice", " Savings "),
            List.of("alice", "savings")));
      assertFalse(TableAssertionFunctions.validateRowContainsValues(List.of("Alice"), List.of("Bob")));
   }

   @Test
   void checksPlaywrightCellEnabledAndClickableState() {
      Locator locator = mock(Locator.class);
      when(locator.isVisible()).thenReturn(true);
      when(locator.isEnabled()).thenReturn(true);
      PwElement cell = PwElement.of(locator);
      List<List<PwElement>> rows = List.of(List.of(cell));

      assertTrue(TableAssertionFunctions.validateAllCellsEnabled(rows, true));
      assertTrue(TableAssertionFunctions.validateAllCellsClickable(rows, true));
      verify(locator).isVisible();
      verify(locator, atLeastOnce()).isEnabled();
   }
}
