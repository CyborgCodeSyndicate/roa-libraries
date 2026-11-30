package io.cyborgcode.roa.ui.util.table;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TableReflectionUtilTest {

   @Test
   void extractsTextAndElementsFromSingleAndCollectionCells() {
      BaseUiElement first = mock(BaseUiElement.class);
      BaseUiElement second = mock(BaseUiElement.class);
      Row row = new Row(new TableCell<>(first, "Alice"), List.of(new TableCell<>(second, "Savings")));

      assertEquals(List.of("Alice", "Savings"), TableReflectionUtil.extractTextsFromRow(row));
      assertEquals(List.of(first, second), TableReflectionUtil.<BaseUiElement>extractElementsFromRow(row));
   }

   @Test
   void recognizesOnlyListsDeclaredForTableCells() throws NoSuchFieldException {
      assertTrue(TableReflectionUtil.isListOfTableCell(Row.class.getDeclaredField("cells")));
      assertFalse(TableReflectionUtil.isListOfTableCell(Row.class.getDeclaredField("ignored")));
      assertFalse(TableReflectionUtil.isListOfTableCell(Row.class.getDeclaredField("single")));
   }

   @Test
   void normalizesCellTextWithoutChangingTheInput() {
      List<String> input = List.of(" Alice ", "SAVINGS");

      assertEquals(List.of("alice", "savings"), TableReflectionUtil.lowerCaseAndTrim(input));
      assertEquals(List.of(" Alice ", "SAVINGS"), input);
   }

   private static class Row {
      @SuppressWarnings("java:S1068") // Inspected reflectively as part of this test fixture.
      private final TableCell<BaseUiElement> single;
      @SuppressWarnings("java:S1068") // Inspected reflectively as part of this test fixture.
      private final List<TableCell> cells;
      @SuppressWarnings("java:S1068") // Inspected reflectively as part of this test fixture.
      private final List<String> ignored = List.of("not a cell");

      private Row(TableCell<BaseUiElement> single, List<TableCell> cells) {
         this.single = single;
         this.cells = cells;
      }
   }
}
