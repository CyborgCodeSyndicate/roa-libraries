package io.cyborgcode.roa.ui.playwright.service.tables;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.table.service.TableService;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.components.table.filters.FilterStrategy;
import io.cyborgcode.roa.ui.components.table.sort.SortingStrategy;
import io.cyborgcode.roa.ui.playwright.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.ui.validator.TableAssertionTypes;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.core.AssertionResult;
import java.util.List;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TableServiceFluentTest {

   private enum Tables { ACCOUNT }

   public static class Row {
      public Row() {
         // Required only to satisfy the reflected table-row constructor contract.
      }
      public void setName(String name) {
         // This fixture tests setter discovery; it does not retain row data.
      }
   }

   static {
      System.setProperty("project.packages", "io.cyborgcode.roa");
      System.setProperty("ui.config.file", "ui-config");
      System.setProperty("table.default.type", "DEFAULT");
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void validationUsesThePlaywrightTableElementAndReturnsTheUiService() {
      UiServiceFluent uiService = mock(UiServiceFluent.class);
      TableService tableService = mock(TableService.class);
      TableElement tableElement = mock(TableElement.class);
      Storage storage = new Storage();
      List<String> tableData = List.of("row");
      List<AssertionResult<Object>> results = List.of(new AssertionResult<>(true, "row exists", true,
            tableData, false));
      Assertion assertion = mock(Assertion.class);
      when(tableElement.enumImpl()).thenReturn(TableAssertionTypes.TABLE_NOT_EMPTY);
      storage.sub(UI).put(TableAssertionTypes.TABLE_NOT_EMPTY, tableData);
      doReturn(results).when(tableService).validate(eq(tableData), any(Assertion[].class));
      TableServiceFluent fluent = new TableServiceFluent(uiService, storage, tableService, mock(Page.class));

      assertSame(uiService, fluent.validate(tableElement, assertion));
      verify(uiService).validation(results);
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void readsWholeAndRangedTablesIntoStorage() {
      UiServiceFluent ui = mock(UiServiceFluent.class);
      TableService service = mock(TableService.class);
      Storage storage = new Storage();
      TableElement table = table();
      TableField<Row> name = (row, value) -> row.setName((String) value);
      TableServiceFluent fluent = new TableServiceFluent(ui, storage, service, mock(Page.class));
      List<Row> rows = List.of(new Row());
      when(service.readTable(any(), eq(Row.class))).thenReturn(rows);
      when(service.readTable(any(), eq(Row.class), any(TableField[].class))).thenReturn(rows);
      when(service.readTable(any(), eq(2), eq(4), eq(Row.class))).thenReturn(rows);
      when(service.readTable(any(), eq(2), eq(4), eq(Row.class), any(TableField[].class))).thenReturn(rows);

      assertSame(ui, fluent.readTable(table));
      assertSame(rows, storage.sub(UI).get(Tables.ACCOUNT, List.class));
      assertSame(ui, fluent.readTable(table, name));
      assertSame(ui, fluent.readTable(table, 2, 4));
      assertSame(ui, fluent.readTable(table, 2, 4, name));
      verify(service).readTable(any(), eq(2), eq(4), eq(Row.class), any(TableField[].class));
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void readsRowsByIndexOrSearchCriteria() {
      UiServiceFluent ui = mock(UiServiceFluent.class);
      TableService service = mock(TableService.class);
      TableElement table = table();
      TableField<Row> name = (row, value) -> row.setName((String) value);
      Storage storage = new Storage();
      TableServiceFluent fluent = new TableServiceFluent(ui, storage, service, mock(Page.class));
      List<String> criteria = List.of("owner");
      Row row = new Row();
      when(service.readRow(any(), eq(2), eq(Row.class))).thenReturn(row);
      when(service.readRow(any(), eq(criteria), eq(Row.class))).thenReturn(row);
      when(service.readRow(any(), eq(2), eq(Row.class), any(TableField[].class))).thenReturn(row);
      when(service.readRow(any(), eq(criteria), eq(Row.class), any(TableField[].class))).thenReturn(row);

      assertSame(ui, fluent.readRow(table, 2));
      assertSame(row, storage.sub(UI).get(Tables.ACCOUNT, Row.class));
      assertSame(ui, fluent.readRow(table, criteria));
      assertSame(ui, fluent.readRow(table, 2, name));
      assertSame(ui, fluent.readRow(table, criteria, name));
      verify(service).readRow(any(), eq(criteria), eq(Row.class), any(TableField[].class));
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void insertsFieldValuesByIndexOrSearchCriteria() {
      UiServiceFluent ui = mock(UiServiceFluent.class);
      TableService service = mock(TableService.class);
      TableElement table = table();
      TableServiceFluent fluent = new TableServiceFluent(ui, new Storage(), service, mock(Page.class));
      TableField<Row> name = (row, value) -> row.setName((String) value);
      List<String> criteria = List.of("owner");

      assertSame(ui, fluent.insertCellValue(table, 2, name, "new"));
      assertSame(ui, fluent.insertCellValue(table, 2, name, 3, "new"));
      assertSame(ui, fluent.insertCellValue(table, criteria, name, "new"));
      assertSame(ui, fluent.insertCellValue(table, criteria, name, 3, "new"));
      verify(service).insertCellValue(any(), eq(2), eq(Row.class), same(name), eq(1), any(String[].class));
      verify(service).insertCellValue(any(), eq(criteria), eq(Row.class), same(name), eq(3), any(String[].class));
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void insertsModelDataAndClicksModelCells() {
      UiServiceFluent ui = mock(UiServiceFluent.class);
      TableService service = mock(TableService.class);
      TableElement table = table();
      TableServiceFluent fluent = new TableServiceFluent(ui, new Storage(), service, mock(Page.class));
      Row row = new Row();
      List<String> criteria = List.of("owner");

      assertSame(ui, fluent.insertCellValueAsData(table, 2, row));
      assertSame(ui, fluent.insertCellValueAsData(table, criteria, row));
      assertSame(ui, fluent.clickElementInCell(table, 2, row));
      assertSame(ui, fluent.clickElementInCell(table, criteria, row));
      verify(service, times(2)).insertCellValue(any(), eq(2), eq(Row.class), same(row));
      verify(service, times(2)).insertCellValue(any(), eq(criteria), eq(Row.class), same(row));
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void filtersSortsAndClicksFieldsAtSelectedRows() {
      UiServiceFluent ui = mock(UiServiceFluent.class);
      TableService service = mock(TableService.class);
      TableElement table = table();
      TableServiceFluent fluent = new TableServiceFluent(ui, new Storage(), service, mock(Page.class));
      TableField<Row> name = (row, value) -> row.setName((String) value);
      List<String> criteria = List.of("owner");

      assertSame(ui, fluent.filterTable(table, name, FilterStrategy.SELECT_ONLY, "owner"));
      assertSame(ui, fluent.sortTable(table, name, SortingStrategy.DESC));
      assertSame(ui, fluent.clickElementInCell(table, 2, name));
      assertSame(ui, fluent.clickElementInCell(table, 2, name, 3));
      assertSame(ui, fluent.clickElementInCell(table, criteria, name));
      assertSame(ui, fluent.clickElementInCell(table, criteria, name, 3));

      verify(service).filterTable(any(), eq(Row.class), same(name), eq(FilterStrategy.SELECT_ONLY), any(String[].class));
      verify(service).sortTable(any(), eq(Row.class), same(name), eq(SortingStrategy.DESC));
      verify(service).insertCellValue(any(), eq(2), eq(Row.class), same(name), eq(3), any(String[].class));
      verify(service).insertCellValue(any(), eq(criteria), eq(Row.class), same(name), eq(1), any(String[].class));
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void rejectsWrongModelBeforeTableMutation() {
      TableService service = mock(TableService.class);
      TableServiceFluent fluent = new TableServiceFluent(mock(UiServiceFluent.class), new Storage(), service,
            mock(Page.class));
      TableElement<?> tableElement = table();
      assertThrows(IllegalArgumentException.class, () -> fluent.insertCellValueAsData(tableElement, 2, "wrong model"));
      verifyNoInteractions(service);
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private static TableElement table() {
      TableElement table = mock(TableElement.class, CALLS_REAL_METHODS);
      when(table.rowsRepresentationClass()).thenReturn(Row.class);
      when(table.enumImpl()).thenReturn(Tables.ACCOUNT);
      return table;
   }
}
