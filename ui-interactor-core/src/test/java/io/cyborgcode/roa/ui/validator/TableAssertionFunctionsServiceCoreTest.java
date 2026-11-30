package io.cyborgcode.roa.ui.validator;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TableAssertionFunctionsServiceCoreTest {

   private final Functions functions = new Functions();

   @Test
   void checksTablePresenceAndRowCount() {
      assertTrue(functions.validateTableNotEmpty(List.of("row"), true));
      assertTrue(functions.validateTableNotEmpty(List.of(), false));
      assertFalse(functions.validateTableNotEmpty("row", true));
      assertFalse(functions.validateTableNotEmpty(List.of("row"), "true"));
      assertTrue(functions.validateTableRowCount(List.of("one", "two"), 2));
      assertFalse(functions.validateTableRowCount(List.of("one"), 2));
      assertFalse(functions.validateTableRowCount(List.of("one"), "1"));
   }

   @Test
   void checksExpectedValuesInEveryRow() {
      List<List<String>> rows = List.of(List.of("Alice", "Active"), List.of("Bob", "Active"));
      assertTrue(functions.validateEveryRowContainsValues(rows, List.of("Active")));
      assertFalse(functions.validateEveryRowContainsValues(rows, List.of("Savings")));
      assertFalse(functions.validateEveryRowContainsValues(List.of(), List.of("Active")));
      assertFalse(functions.validateEveryRowContainsValues(rows, List.of()));
   }

   @Test
   void rejectsAForbiddenRowAndMalformedRows() {
      List<List<String>> rows = List.of(List.of("Alice", "Savings"), List.of("Bob", "Current"));
      assertTrue(functions.validateTableDoesNotContainRow(rows, List.of("Cara", "Current")));
      assertFalse(functions.validateTableDoesNotContainRow(rows, List.of("Bob", "Current")));
      assertFalse(functions.validateTableDoesNotContainRow(List.of("not a row"), List.of("Bob")));
   }

   @Test
   void comparesRowUniquenessWithExpectedState() {
      List<List<String>> unique = List.of(List.of("Alice"), List.of("Bob"));
      List<List<String>> repeated = List.of(List.of("Alice"), List.of("Alice"));
      assertTrue(functions.validateAllRowsAreUnique(unique, true));
      assertTrue(functions.validateAllRowsAreUnique(repeated, false));
      assertFalse(functions.validateAllRowsAreUnique(repeated, true));
      assertFalse(functions.validateAllRowsAreUnique(List.of(), true));
   }

   @Test
   void detectsBlankCellsAndRows() {
      assertTrue(functions.validateNoEmptyCells(List.of(List.of("Alice", "Savings")), true));
      assertTrue(functions.validateNoEmptyCells(List.of(List.of("Alice", " ")), false));
      assertFalse(functions.validateNoEmptyCells(List.of(List.of("Alice", " ")), true));
      assertFalse(functions.validateNoEmptyCells(List.of(), true));
      assertTrue(functions.validateRowNotEmpty(List.of("Alice"), true));
      assertTrue(functions.validateRowNotEmpty(List.of(" "), false));
      assertFalse(functions.validateRowNotEmpty(List.of(" "), true));
   }

   @Test
   void checksOneBasedColumnUniqueness() {
      List<List<String>> rows = List.of(List.of("Alice", "Savings"), List.of("Bob", "Savings"));
      assertTrue(functions.validateColumnValuesAreUnique(rows, 1));
      assertFalse(functions.validateColumnValuesAreUnique(rows, 2));
      assertFalse(functions.validateColumnValuesAreUnique(rows, 0));
      assertFalse(functions.validateColumnValuesAreUnique(rows, 3));
   }

   @Test
   void matchesTableDataExactly() {
      List<List<String>> rows = List.of(List.of("Alice"), List.of("Bob"));
      assertTrue(functions.validateTableDataMatchesExpected(rows, rows));
      assertFalse(functions.validateTableDataMatchesExpected(rows, List.of(List.of("Bob"), List.of("Alice"))));
      assertFalse(functions.validateTableDataMatchesExpected(List.of(), rows));
      assertFalse(functions.validateTableDataMatchesExpected(rows, List.of("not a row")));
   }

   @Test
   void matchesRowValuesIgnoringCaseAndWhitespace() {
      assertTrue(functions.validateRowContainsValues(List.of("Alice", " Savings "), List.of("alice", "savings")));
      assertFalse(functions.validateRowContainsValues(List.of("Alice"), List.of("Bob")));
      assertFalse(functions.validateRowContainsValues(List.of(), List.of("Alice")));
   }

   @Test
   void checksCellEnabledAndClickableStates() {
      Cell ready = new Cell(true, true);
      Cell disabled = new Cell(true, false);
      assertTrue(functions.validateAllCellsEnabled(List.of(List.of(ready)), true));
      assertTrue(functions.validateAllCellsEnabled(List.of(List.of(disabled)), false));
      assertTrue(functions.validateAllCellsClickable(List.of(List.of(ready)), true));
      assertTrue(functions.validateAllCellsClickable(List.of(List.of(disabled)), false));
      assertFalse(functions.validateAllCellsClickable(List.of(List.of("not a cell")), true));
   }

   private record Cell(boolean visible, boolean enabled) implements BaseUiElement { }

   private static class Functions extends TableAssertionFunctionsServiceCore<Cell> {
      private Functions() { super(Cell.class); }
      @Override protected boolean cellIsVisible(Cell cell) { return cell.visible(); }
      @Override protected boolean cellIsEnabled(Cell cell) { return cell.enabled(); }
   }
}
