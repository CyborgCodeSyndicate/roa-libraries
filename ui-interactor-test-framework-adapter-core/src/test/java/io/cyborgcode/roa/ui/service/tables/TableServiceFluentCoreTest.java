package io.cyborgcode.roa.ui.service.tables;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.table.service.TableService;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.components.table.filters.FilterStrategy;
import io.cyborgcode.roa.ui.components.table.sort.SortingStrategy;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluentCore;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.core.AssertionResult;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import java.lang.reflect.Field;

import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TableServiceFluentCoreTest {

   public static class Row {
      @SuppressWarnings("java:S1068") // Inspected reflectively as part of this test fixture.
      private String value;

      public Row() {
         // Required by reflective row construction; the setter supplies the data.
      }

      public void setValue(String value) {
         this.value = value;
      }
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   private TableElementCore rowElement(List<String> hooks) {
      TableElementCore element = mock(TableElementCore.class);
      when(element.enumImpl()).thenReturn(DefaultTableTypes.DEFAULT);
      when(element.tableType()).thenReturn(DefaultTableTypes.DEFAULT);
      when(element.rowsRepresentationClass()).thenReturn(Row.class);
      when(element.before()).thenReturn((Consumer<Object>) ignored -> hooks.add("before"));
      when(element.after()).thenReturn((Consumer<Object>) ignored -> hooks.add("after"));
      return element;
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void readsRangesAndRowsWithAndWithoutFields() {
      UiServiceFluentCore ui = mock(UiServiceFluentCore.class);
      Storage storage = new Storage();
      List<String> hooks = new ArrayList<>();
      TableElementCore element = rowElement(hooks);
      Row row = new Row();
      TableService service = mock(TableService.class, invocation -> {
         if (invocation.getMethod().getName().equals("readTable")) {
            return List.of(row);
         }
         if (invocation.getMethod().getName().equals("readRow")) {
            return row;
         }
         return RETURNS_DEFAULTS.answer(invocation);
      });
      TableField<Row> field = TableField.of(Row::setValue);
      TableServiceFluentCore fluent = new TableServiceFluentCore(ui, storage, service, new Object());

      assertSame(ui, fluent.readTable(element, field));
      assertEquals(List.of(row), storage.sub(UI).get(DefaultTableTypes.DEFAULT, Object.class));
      assertSame(ui, fluent.readTable(element, 1, 3));
      assertSame(ui, fluent.readTable(element, 1, 3, field));
      assertSame(ui, fluent.readRow(element, 1));
      assertSame(row, storage.sub(UI).get(DefaultTableTypes.DEFAULT, Object.class));
      assertSame(ui, fluent.readRow(element, List.of("A")));
      assertSame(ui, fluent.readRow(element, 1, field));
      assertSame(ui, fluent.readRow(element, List.of("A"), field));
      assertEquals(14, hooks.size());
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void insertsRowDataAndRejectsWrongTypeBeforeCallingBackend() {
      UiServiceFluentCore ui = mock(UiServiceFluentCore.class);
      List<String> hooks = new ArrayList<>();
      TableElementCore element = rowElement(hooks);
      TableService service = mock(TableService.class);
      TableServiceFluentCore fluent = new TableServiceFluentCore(ui, new Storage(), service, new Object());
      Row data = new Row();

      assertThrows(IllegalArgumentException.class, () -> fluent.insertCellValueAsData(element, 1, "wrong"));
      verifyNoInteractions(service);
      assertSame(ui, fluent.insertCellValueAsData(element, 1, data));
      assertSame(ui, fluent.insertCellValueAsData(element, List.of("A"), data));
      assertEquals(4, hooks.size());
      verify(service).insertCellValue(DefaultTableTypes.DEFAULT, 1, Row.class, data);
      verify(service).insertCellValue(DefaultTableTypes.DEFAULT, List.of("A"), Row.class, data);
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void insertsFiltersSortsAndClicksCellsUsingAValidRowField() {
      UiServiceFluentCore ui = mock(UiServiceFluentCore.class);
      TableElementCore element = rowElement(new ArrayList<>());
      TableService service = mock(TableService.class);
      TableField<Row> field = TableField.of(Row::setValue);
      TableServiceFluentCore fluent = new TableServiceFluentCore(ui, new Storage(), service, new Object());
      FilterStrategy filter = mock(FilterStrategy.class);
      SortingStrategy sort = mock(SortingStrategy.class);

      assertSame(ui, fluent.insertCellValue(element, 1, field, "A"));
      assertSame(ui, fluent.insertCellValue(element, 1, field, 2, "B"));
      assertSame(ui, fluent.insertCellValue(element, List.of("A"), field, "C"));
      assertSame(ui, fluent.insertCellValue(element, List.of("A"), field, 2, "D"));
      assertSame(ui, fluent.filterTable(element, field, filter, "A"));
      assertSame(ui, fluent.sortTable(element, field, sort));
      assertSame(ui, fluent.clickElementInCell(element, 1, field));
      assertSame(ui, fluent.clickElementInCell(element, List.of("A"), field, 2));
      verify(service).filterTable(DefaultTableTypes.DEFAULT, Row.class, field, filter, "A");
      verify(service).sortTable(DefaultTableTypes.DEFAULT, Row.class, field, sort);
   }

   @BeforeAll
   static void initializeDefaultTableType() throws Exception {
      Field configField = UiConfigHolderCore.class.getDeclaredField("config");
      configField.setAccessible(true);
      Object originalConfig = configField.get(null);
      UiConfigCore tableConfig = mock(UiConfigCore.class);
      when(tableConfig.tableDefaultType()).thenReturn("DEFAULT");
      when(tableConfig.projectPackages()).thenReturn(new String[] {"io.cyborgcode.roa"});
      try {
         configField.set(null, tableConfig);
         assertSame(DefaultTableTypes.DEFAULT,
               io.cyborgcode.roa.ui.components.table.service.TableService.DEFAULT_TYPE);
      } finally {
         configField.set(null, originalConfig);
      }
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void readsTableBetweenBeforeAndAfterHooksAndStoresRows() {
      UiServiceFluentCore uiService = mock(UiServiceFluentCore.class);
      TableService tableService = mock(TableService.class);
      TableElementCore tableElement = mock(TableElementCore.class);
      Storage storage = new Storage();
      Object driver = new Object();
      List<String> calls = new ArrayList<>();
      List<String> rows = List.of("first", "second");
      when(tableElement.enumImpl()).thenReturn(DefaultTableTypes.DEFAULT);
      when(tableElement.tableType()).thenReturn(DefaultTableTypes.DEFAULT);
      when(tableElement.rowsRepresentationClass()).thenReturn(String.class);
      when(tableElement.before()).thenReturn(ignored -> calls.add("before"));
      when(tableElement.after()).thenReturn(ignored -> calls.add("after"));
      when(tableService.readTable(DefaultTableTypes.DEFAULT, String.class)).thenAnswer(invocation -> {
         calls.add("read");
         return rows;
      });
      TableServiceFluentCore fluent = new TableServiceFluentCore(uiService, storage, tableService, driver);

      assertSame(uiService, fluent.readTable(tableElement));
      assertEquals(List.of("before", "read", "after"), calls);
      assertSame(rows, storage.sub(UI).get(DefaultTableTypes.DEFAULT, Object.class));
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void rejectsValidationWhenTheTableHasNotBeenRead() {
      UiServiceFluentCore uiService = mock(UiServiceFluentCore.class);
      TableService tableService = mock(TableService.class);
      TableElementCore tableElement = mock(TableElementCore.class);
      when(tableElement.enumImpl()).thenReturn(DefaultTableTypes.DEFAULT);
      TableServiceFluentCore fluent = new TableServiceFluentCore(uiService, new Storage(), tableService,
            new Object());

      IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
            () -> fluent.validate(tableElement));
      assertTrue(exception.getMessage().contains("No table data found"));
      verifyNoInteractions(tableService);
   }

   static {
      System.setProperty("project.packages", "io.cyborgcode.roa");
      System.setProperty("ui.config.file", "ui-config");
      System.setProperty("table.default.type", "DEFAULT");
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void passesTableAssertionResultsToTheUiService() {
      UiServiceFluentCore uiService = mock(UiServiceFluentCore.class);
      TableService tableService = mock(TableService.class);
      TableElementCore tableElement = mock(TableElementCore.class);
      Storage storage = new Storage();
      Object tableData = List.of("row");
      List<AssertionResult<Object>> results = List.of(new AssertionResult<>(true, "table is not empty", true,
            tableData, false));
      Assertion assertion = mock(Assertion.class);
      when(tableElement.enumImpl()).thenReturn(DefaultTableTypes.DEFAULT);
      storage.sub(UI).put(DefaultTableTypes.DEFAULT, tableData);
      doReturn(results).when(tableService).validate(eq(tableData), any(Assertion[].class));
      TableServiceFluentCore fluent = new TableServiceFluentCore(uiService, storage, tableService, new Object());

      assertSame(uiService, fluent.validate(tableElement, assertion));
      verify(uiService).validation(results);
   }
}
