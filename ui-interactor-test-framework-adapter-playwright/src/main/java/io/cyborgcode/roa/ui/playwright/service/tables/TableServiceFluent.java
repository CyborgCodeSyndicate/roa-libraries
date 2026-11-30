package io.cyborgcode.roa.ui.playwright.service.tables;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.components.table.filters.FilterStrategy;
import io.cyborgcode.roa.ui.components.table.service.TableService;
import io.cyborgcode.roa.ui.components.table.sort.SortingStrategy;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.ui.service.tables.TableServiceFluentCore;
import io.cyborgcode.roa.validator.core.Assertion;
import java.util.List;

public class TableServiceFluent<T extends UiServiceFluent<?>> extends TableServiceFluentCore<T, PwBy, Page, PwElement> {
   /**
    * Constructs a new {@code TableServiceFluent} instance.
    *
    * @param uiServiceFluent The UI service instance for fluent chaining.
    * @param storage         The storage instance for persisting table data.
    * @param tableService    The table service handling table interactions.
    * @param driver          The smart WebDriver instance.
    */
   public TableServiceFluent(T uiServiceFluent, Storage storage, TableService tableService, Page driver) {
      super(uiServiceFluent, storage, tableService, driver);
   }

   public final T readTable(TableElement<?> tableElement) {
      return super.readTable(tableElement);
   }

   @SafeVarargs
   public final <K> T readTable(TableElement<?> tableElement, TableField<K>... fields) {
      return super.readTable(tableElement, fields);
   }

   public final T readTable(TableElement<?> tableElement, int start, int end) {
      return super.readTable(tableElement, start, end);
   }

   @SafeVarargs
   public final <K> T readTable(TableElement<?> tableElement, int start, int end, TableField<K>... fields) {
      return super.readTable(tableElement, start, end, fields);
   }

   public final T readRow(TableElement<?> tableElement, int row) {
      return super.readRow(tableElement, row);
   }

   public final T readRow(TableElement<?> tableElement, List<String> searchCriteria) {
      return super.readRow(tableElement, searchCriteria);
   }

   @SafeVarargs
   public final <K> T readRow(TableElement<?> tableElement, int row, TableField<K>... fields) {
      return super.readRow(tableElement, row, fields);
   }

   @SafeVarargs
   public final <K> T readRow(TableElement<?> tableElement, List<String> searchCriteria, TableField<K>... fields) {
      return super.readRow(tableElement, searchCriteria, fields);
   }

   public final <K> T insertCellValue(TableElement<?> tableElement, int row, TableField<K> field, String... values) {
      return super.insertCellValue(tableElement, row, field, values);
   }

   public final <K> T insertCellValue(TableElement<?> tableElement, int row, TableField<K> field, int index,
                                      String... values) {
      return super.insertCellValue(tableElement, row, field, index, values);
   }

   public final <K> T insertCellValue(TableElement<?> tableElement, List<String> searchCriteria, TableField<K> field,
                                      String... values) {
      return super.insertCellValue(tableElement, searchCriteria, field, values);
   }

   public final <K> T insertCellValue(TableElement<?> tableElement, List<String> searchCriteria, TableField<K> field,
                                      int index, String... values) {
      return super.insertCellValue(tableElement, searchCriteria, field, index, values);
   }

   public final <K> T insertCellValueAsData(TableElement<?> tableElement, int row, K data) {
      return super.insertCellValueAsData(tableElement, row, data);
   }

   public final <K> T insertCellValueAsData(TableElement<?> tableElement, List<String> searchCriteria, K data) {
      return super.insertCellValueAsData(tableElement, searchCriteria, data);
   }

   public final <K> T filterTable(TableElement<?> tableElement, TableField<K> column,
                                  FilterStrategy filterStrategy, String... values) {
      return super.filterTable(tableElement, column, filterStrategy, values);
   }

   public final <K> T sortTable(TableElement<?> tableElement, TableField<K> column,
                                SortingStrategy sortingStrategy) {
      return super.sortTable(tableElement, column, sortingStrategy);
   }

   public final <K> T clickElementInCell(TableElement<?> tableElement, int row, TableField<K> field) {
      return super.clickElementInCell(tableElement, row, field);
   }

   public final <K> T clickElementInCell(TableElement<?> tableElement, int row, TableField<K> field, int index) {
      return super.clickElementInCell(tableElement, row, field, index);
   }

   public final <K> T clickElementInCell(TableElement<?> tableElement, List<String> searchCriteria,
                                         TableField<K> field) {
      return super.clickElementInCell(tableElement, searchCriteria, field);
   }

   public final <K> T clickElementInCell(TableElement<?> tableElement, List<String> searchCriteria,
                                         TableField<K> field, int index) {
      return super.clickElementInCell(tableElement, searchCriteria, field, index);
   }

   public final <K> T clickElementInCell(TableElement<?> tableElement, int row, K data) {
      return super.clickElementInCell(tableElement, row, data);
   }

   public final <K> T clickElementInCell(TableElement<?> tableElement, List<String> searchCriteria, K data) {
      return super.clickElementInCell(tableElement, searchCriteria, data);
   }

   public final T validate(TableElement<?> tableElement, Assertion... assertions) {
      return super.validate(tableElement, assertions);
   }
}
