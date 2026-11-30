package io.cyborgcode.roa.ui.playwright.components.table.service;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.Locator;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import io.cyborgcode.roa.ui.components.table.model.TableCellLocatorInfo;
import io.cyborgcode.roa.ui.components.table.model.TableLocators;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.table.annotations.TableCellLocator;
import io.cyborgcode.roa.ui.playwright.components.table.annotations.TableInfo;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TableImplTest {

   private final TableImpl table = new TableImpl(mock(Page.class)) { };

   @Test
   void absentTextSelectorReadsTheCellItself() throws NoSuchFieldException {
      TableCellLocatorInfo<PwBy> info = locatorInfo("plainCell");
      PwElement row = mock(PwElement.class);
      PwElement cell = mock(PwElement.class);
      when(row.locator("td")).thenReturn(cell);
      when(cell.textContent()).thenReturn("42.00");

      TableCell<PwElement> result = table.buildTableCell(row, info.getCellSelector(), info.getCellTextSelector());

      assertNull(info.getCellTextSelector());
      assertSame(cell, result.getElement());
      assertEquals("42.00", result.getText());
      verify(cell, never()).locator("");
   }

   @Test
   void explicitTextSelectorReadsTheNestedElement() throws NoSuchFieldException {
      TableCellLocatorInfo<PwBy> info = locatorInfo("nestedText");
      PwElement row = mock(PwElement.class);
      PwElement cell = mock(PwElement.class);
      PwElement label = mock(PwElement.class);
      when(row.locator("td")).thenReturn(cell);
      when(cell.locator("span")).thenReturn(label);
      when(label.textContent()).thenReturn("Savings");

      TableCell<PwElement> result = table.buildTableCell(row, info.getCellSelector(), info.getCellTextSelector());

      assertEquals("Savings", result.getText());
      assertSame(cell, result.getElement());
   }

   @Test
   void tableMetadataSuppliesContainerRowsAndHeaderSelectors() {
      TableLocators<PwBy> locators = table.getTableLocators(AnnotatedRows.class);

      assertEquals("#accounts", locators.getTableContainerLocator().selector());
      assertEquals("tbody tr", locators.getTableRowsLocator().selector());
      assertEquals("thead tr", locators.getHeaderRowLocator().selector());
      assertThrows(IllegalArgumentException.class, () -> table.getTableLocators(Row.class));
   }

   @Test
   void waitsForFirstRowBeforeReturningAllRows() {
      PwElement container = mock(PwElement.class);
      PwElement rows = mock(PwElement.class);
      PwElement first = mock(PwElement.class);
      List<PwElement> found = List.of(first);
      when(container.locator("tbody tr")).thenReturn(rows);
      when(rows.first()).thenReturn(first);
      when(rows.allElements()).thenReturn(found);

      assertSame(found, table.getRows(container, PwBy.css("tbody tr"), "body"));
      var order = inOrder(first, rows);
      order.verify(first).waitFor();
      order.verify(rows).allElements();
   }

   @Test
   void missingCellSelectorUsesContainerText() {
      PwElement container = mock(PwElement.class);
      when(container.textContent()).thenReturn("Current balance");

      TableCell<PwElement> cell = table.buildTableCell(container, null, null);

      assertSame(container, cell.getElement());
      assertEquals("Current balance", cell.getText());
   }

   @Test
   void tableContainerWrapsThePageLocator() {
      Page page = mock(Page.class);
      Locator locator = mock(Locator.class);
      when(page.locator("#accounts")).thenReturn(locator);
      TableImpl localTable = new TableImpl(page) { };

      assertSame(locator, localTable.getTableContainer(PwBy.css("#accounts")).unwrap());
   }

   @Test
   void nestedCellAndHeaderSelectorsStayWithinTheirContainer() {
      PwElement container = mock(PwElement.class);
      PwElement cells = mock(PwElement.class);
      PwElement header = mock(PwElement.class);
      when(container.locator("td")).thenReturn(cells);
      when(container.locator("thead tr")).thenReturn(header);
      when(cells.allElements()).thenReturn(List.of(cells));

      assertEquals(List.of(cells), table.locateElements(container, PwBy.css("td")));
      assertSame(header, table.getHeaderRow(container, PwBy.css("thead tr"), "header"));
   }

   private TableCellLocatorInfo<PwBy> locatorInfo(String fieldName) throws NoSuchFieldException {
      TableCellLocator annotation = Row.class.getDeclaredField(fieldName).getAnnotation(TableCellLocator.class);
      return table.populateInfoFromAnnotation(annotation);
   }

   private static class Row {
      @TableCellLocator(cellSelector = "td", headerCellSelector = "th")
      private String plainCell;

      @TableCellLocator(cellSelector = "td", cellTextSelector = "span", headerCellSelector = "th")
      private String nestedText;
   }

   @TableInfo(tableContainerSelector = "#accounts", rowsSelector = "tbody tr", headerRowSelector = "thead tr")
   private static class AnnotatedRows { }
}
