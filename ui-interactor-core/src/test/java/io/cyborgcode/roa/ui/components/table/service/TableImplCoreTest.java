package io.cyborgcode.roa.ui.components.table.service;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.table.annotations.CustomCellFilter;
import io.cyborgcode.roa.ui.components.table.annotations.CustomCellInsertion;
import io.cyborgcode.roa.ui.components.table.annotations.CellFilter;
import io.cyborgcode.roa.ui.components.table.annotations.CellInsertion;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.components.table.exceptions.TableException;
import io.cyborgcode.roa.ui.components.table.filters.CellFilterFunction;
import io.cyborgcode.roa.ui.components.table.filters.FilterStrategy;
import io.cyborgcode.roa.ui.components.table.insertion.CellInsertionFunction;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import io.cyborgcode.roa.ui.components.table.model.TableCellLocatorInfo;
import io.cyborgcode.roa.ui.components.table.model.TableLocators;
import io.cyborgcode.roa.ui.components.table.sort.SortingStrategy;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.components.table.registry.TableServiceRegistry;
import io.cyborgcode.roa.ui.components.table.insertion.TableInsertion;
import io.cyborgcode.roa.ui.components.table.filters.TableFilter;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.utilities.reflections.ReflectionUtil;
import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TableImplCoreTest {

   private final FakeTable table = new FakeTable();
   private static final TableField<AccountRow> NAME = (row, value) -> row.setName((TableCell) value);

   @Test
   void readsAnnotatedCellValuesFromEveryRow() {
      List<AccountRow> rows = table.readTable(AccountRow.class);

      assertEquals(List.of("Alice", "Bob"), rows.stream().map(row -> row.name.getText()).toList());
   }

   @Test
   void readsACollectionOfCellsInEachRow() {
      List<ListRow> rows = table.readTable(ListRow.class);

      assertEquals(List.of("Alice-A", "Alice-B"), rows.get(0).tags.stream().map(TableCell::getText).toList());
      assertEquals(List.of("Bob-A", "Bob-B"), rows.get(1).tags.stream().map(TableCell::getText).toList());
   }

   @Test
   void mergesFieldsFromTwoTableSections() {
      List<SplitRow> rows = table.readTable(SplitRow.class);

      assertEquals("Alice", rows.get(0).name.getText());
      assertEquals("East", rows.get(0).region.getText());
      assertEquals("Bob", rows.get(1).name.getText());
      assertEquals("West", rows.get(1).region.getText());
   }

   @Test
   void readsOnlyFieldsSelectedByTheCaller() {
      TableField<SplitRow> name = (row, value) -> row.setName((TableCell) value);

      List<SplitRow> rows = table.readTable(SplitRow.class, name);

      assertEquals("Alice", rows.get(0).name.getText());
      assertNull(rows.get(0).region);
   }

   @Test
   void readsAnInclusiveOneBasedRowRange() {
      List<AccountRow> rows = table.readTable(2, 2, AccountRow.class);

      assertEquals(1, rows.size());
      assertEquals("Bob", rows.get(0).name.getText());
      assertTrue(table.readTable(3, 2, AccountRow.class).isEmpty());
   }

   @Test
   void limitsARowRangeToTheRequestedFields() {
      List<SplitRow> rows = table.readTable(2, 2, SplitRow.class,
            (row, value) -> row.setRegion((TableCell) value));

      assertEquals(1, rows.size());
      assertEquals("West", rows.get(0).region.getText());
      assertNull(rows.get(0).name);
   }

   @Test
   void readsRowByNumberAndSearchCriteria() {
      assertEquals("Alice", table.readRow(1, AccountRow.class).name.getText());
      assertEquals("Bob", table.readRow(List.of("Bob"), AccountRow.class).name.getText());
   }

   @Test
   void limitsRowsFoundByNumberAndTextToTheRequestedField() {
      TableField<SplitRow> region = (row, value) -> row.setRegion((TableCell) value);

      SplitRow numbered = table.readRow(2, SplitRow.class, region);
      SplitRow searched = table.readRow(List.of("West"), SplitRow.class, region);

      assertEquals("West", numbered.region.getText());
      assertEquals("West", searched.region.getText());
      assertNull(numbered.name);
      assertNull(searched.name);
   }

   @Test
   void reportsMissingRows() {
      assertThrows(IndexOutOfBoundsException.class, () -> table.readRow(3, AccountRow.class));
      List<String> missingRow = List.of("Cara");
      assertThrows(RuntimeException.class, () -> table.readRow(missingRow, AccountRow.class));
   }

   @Test
   void rejectsARowModelWithoutANoArgConstructor() {
      assertThrows(IllegalStateException.class, () -> table.readTable(NoDefaultConstructorRow.class));
   }

   @Test
   void rejectsASelectedFieldMissingItsCellAnnotation() {
      TableField<UnannotatedRow> name = (row, value) -> row.setName((TableCell) value);

      assertThrows(IllegalArgumentException.class, () -> table.readTable(UnannotatedRow.class, name));
   }

   @Test
   void rejectsAFieldSetterThatAcceptsNeitherCellShape() {
      TableField<AccountRow> invalid = (row, value) -> { throw new IllegalAccessException("blocked"); };

      assertThrows(IllegalArgumentException.class, () -> table.readTable(AccountRow.class, invalid));
   }

   @Test
   void rejectsAnnotatedFieldsWithUnsupportedTypes() {
      assertThrows(RuntimeException.class, () -> table.readTable(InvalidRow.class));
   }

   @Test
   void insertsIntoTheSelectedRowThroughItsCustomFunction() {
      InsertRecorder.lastCell = null;

      table.insertCellValue(2, AccountRow.class, NAME, 1, "updated");

      assertEquals("Bob", InsertRecorder.lastCell.text());
      assertArrayEquals(new String[] {"updated"}, InsertRecorder.lastValues);
   }

   @Test
   void insertsIntoARowFoundByTextCriteria() {
      InsertRecorder.lastCell = null;

      table.insertCellValue(List.of("Bob"), AccountRow.class, NAME, 1, "updated");

      assertEquals("Bob", InsertRecorder.lastCell.text());
      List<String> missingRow = List.of("Cara");
      assertThrows(RuntimeException.class,
            () -> table.insertCellValue(missingRow, AccountRow.class, NAME, 1, "updated"));
   }

   @Test
   void extractsTextFromADataRowBeforeCustomInsertion() {
      AccountRow data = new AccountRow();
      data.setName(new TableCell<>("updated"));
      InsertRecorder.lastCell = null;

      table.insertCellValue(1, AccountRow.class, data);

      assertEquals("Alice", InsertRecorder.lastCell.text());
      assertArrayEquals(new String[] {"updated"}, InsertRecorder.lastValues);
   }

   @Test
   void insertsDataIntoTheRowFoundByTextCriteria() {
      AccountRow data = new AccountRow();
      data.setName(new TableCell<>("updated"));
      InsertRecorder.lastCell = null;

      table.insertCellValue(List.of("Bob"), AccountRow.class, data);

      assertEquals("Bob", InsertRecorder.lastCell.text());
      assertArrayEquals(new String[] {"updated"}, InsertRecorder.lastValues);
   }

   @Test
   void insertsEachValueIntoItsMatchingCellInACollection() {
      ListRow data = new ListRow();
      data.setTags(List.of(new TableCell<>("first"), new TableCell<>("second")));
      InsertRecorder.calls.clear();

      table.insertCellValue(1, ListRow.class, data);

      List<String> actualCalls = InsertRecorder.calls;
      assertEquals(List.of("Alice-A:first", "Alice-B:second"), actualCalls);
   }

   @Test
   @SuppressWarnings("unchecked")
   void acceptsACollectionFieldInvokerAfterTryingTheSingleCellShape() {
      TableField<ListRow> tags = (row, value) -> row.setTags((List<TableCell>) value);
      InsertRecorder.calls.clear();

      table.insertCellValue(1, ListRow.class, tags, 2, "updated");

      List<String> actualCalls = InsertRecorder.calls;
      assertEquals(List.of("Alice-B:updated"), actualCalls);
   }

   @Test
   @SuppressWarnings("unchecked")
   void retriesACollectionFieldAfterSetterRejectsTheSingleCellShape() {
      TableField<ListRow> tags = (row, value) -> {
         if (value instanceof TableCell) {
            throw new IllegalArgumentException("expected a collection");
         }
         row.setTags((List<TableCell>) value);
      };
      InsertRecorder.calls.clear();

      table.insertCellValue(1, ListRow.class, tags, 1, "updated");

      List<String> actualCalls = InsertRecorder.calls;
      assertEquals(List.of("Alice-A:updated"), actualCalls);
   }

   @Test
   void rejectsAnInvalidCellIndexBeforeInsertion() {
      assertThrows(TableException.class,
            () -> table.insertCellValue(1, AccountRow.class, NAME, 2, "updated"));
   }

   @Test
   void rejectsInsertionWithoutAnInsertionStrategy() {
      TableField<PlainRow> field = (row, value) -> row.setName((TableCell) value);

      assertThrows(TableException.class,
            () -> table.insertCellValue(1, PlainRow.class, field, 1, "updated"));
   }

   @Test
   void reportsMissingRegistryForComponentInsertion() {
      TableField<ComponentRow> field = (row, value) -> row.setName((TableCell) value);

      assertThrows(IllegalStateException.class,
            () -> table.insertCellValue(1, ComponentRow.class, field, 1, "updated"));
   }

   @Test
   void usesTheRegisteredComponentForCellInsertion() {
      TableServiceRegistry<ElementValue> registry = new TableServiceRegistry<>();
      @SuppressWarnings("unchecked") TableInsertion<ElementValue> insertion = mock(TableInsertion.class);
      registry.registerService(InputComponentType.class, insertion);
      FakeTable registeredTable = new FakeTable(registry);
      TableField<ComponentRow> field = (row, value) -> row.setName((TableCell) value);
      String[] packages = {"app.components"};
      UiConfigCore config = mock(UiConfigCore.class);
      when(config.projectPackages()).thenReturn(packages);
      try (var holder = mockStatic(UiConfigHolderCore.class);
           var reflection = mockStatic(ReflectionUtil.class)) {
         holder.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         reflection.when(() -> ReflectionUtil.findEnumImplementationsOfInterface(InputComponentType.class,
               "TEXT", packages)).thenReturn(InputType.TEXT);

         registeredTable.insertCellValue(1, ComponentRow.class, field, 1, "updated");

         verify(insertion).tableInsertion(new ElementValue("Alice"), InputType.TEXT, "updated");
      }
   }

   @Test
   void wrapsAConstructionFailureFromCustomInsertion() {
      TableField<BrokenFunctionRow> field = (row, value) -> row.setName((TableCell) value);

      assertThrows(TableException.class,
            () -> table.insertCellValue(1, BrokenFunctionRow.class, field, 1, "updated"));
   }

   @Test
   void filtersTheHeaderCellThroughItsCustomFunction() {
      FilterRecorder.lastCell = null;

      table.filterTable(AccountRow.class, NAME, FilterStrategy.SELECT_ONLY, "Savings");

      assertEquals("header", FilterRecorder.lastCell.text());
      assertEquals(FilterStrategy.SELECT_ONLY, FilterRecorder.lastStrategy);
      assertArrayEquals(new String[] {"Savings"}, FilterRecorder.lastValues);
   }

   @Test
   void rejectsFilteringWithoutAFilterStrategy() {
      TableField<PlainRow> field = (row, value) -> row.setName((TableCell) value);

      assertThrows(TableException.class,
            () -> table.filterTable(PlainRow.class, field, FilterStrategy.SELECT_ONLY, "Active"));
   }

   @Test
   void reportsMissingRegistryForComponentFiltering() {
      TableField<ComponentRow> field = (row, value) -> row.setName((TableCell) value);

      assertThrows(IllegalStateException.class,
            () -> table.filterTable(ComponentRow.class, field, FilterStrategy.SELECT_ONLY, "Active"));
   }

   @Test
   void usesTheRegisteredComponentForHeaderFiltering() {
      TableServiceRegistry<ElementValue> registry = new TableServiceRegistry<>();
      @SuppressWarnings("unchecked") TableFilter<ElementValue> filter = mock(TableFilter.class);
      registry.registerService(InputComponentType.class, filter);
      FakeTable registeredTable = new FakeTable(registry);
      TableField<ComponentRow> field = (row, value) -> row.setName((TableCell) value);
      String[] packages = {"app.components"};
      UiConfigCore config = mock(UiConfigCore.class);
      when(config.projectPackages()).thenReturn(packages);
      try (var holder = mockStatic(UiConfigHolderCore.class);
           var reflection = mockStatic(ReflectionUtil.class)) {
         holder.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         reflection.when(() -> ReflectionUtil.findEnumImplementationsOfInterface(InputComponentType.class,
               "TEXT", packages)).thenReturn(InputType.TEXT);

         registeredTable.filterTable(ComponentRow.class, field, FilterStrategy.SELECT_ONLY, "Active");

         verify(filter).tableFilter(new ElementValue("header"), InputType.TEXT,
               FilterStrategy.SELECT_ONLY, "Active");
      }
   }

   @Test
   void sortsTheLocatedHeaderCell() {
      table.sortTable(AccountRow.class, NAME, SortingStrategy.DESC);

      assertEquals("header", table.sortedCell.text());
      assertEquals(SortingStrategy.DESC, table.sortingStrategy);
   }

   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   private @interface Cell {
      String selector();
      String section() default "body";
   }

   public static class AccountRow {
      @Cell(selector = "name")
      @CustomCellInsertion(insertionFunction = InsertRecorder.class)
      @CustomCellFilter(cellFilterFunction = FilterRecorder.class)
      private TableCell<ElementValue> name;

      public void setName(TableCell value) { name = value; }
   }

   public static class InvalidRow {
      @Cell(selector = "name")
      private String name;
   }

   public static class NoDefaultConstructorRow {
      @Cell(selector = "name")
      private TableCell<ElementValue> name;
      public NoDefaultConstructorRow(String value) { }
   }

   public static class UnannotatedRow {
      @SuppressWarnings("java:S1068") // Missing @Cell is the input to the reflection-validation test.
      private TableCell<ElementValue> name;
      public void setName(TableCell value) { name = value; }
   }

   public static class ListRow {
      @Cell(selector = "tags")
      @CustomCellInsertion(insertionFunction = InsertRecorder.class)
      private List<TableCell> tags;
      public void setTags(List<TableCell> tags) { this.tags = tags; }
   }

   public static class SplitRow {
      @Cell(selector = "name")
      private TableCell<ElementValue> name;
      @Cell(selector = "region", section = "secondary")
      private TableCell<ElementValue> region;
      public void setName(TableCell value) { name = value; }
      public void setRegion(TableCell value) { region = value; }
   }

   public static class PlainRow {
      @Cell(selector = "name")
      private TableCell<ElementValue> name;
      public void setName(TableCell value) { name = value; }
   }

   public static class ComponentRow {
      @Cell(selector = "name")
      @CellInsertion(type = InputComponentType.class, componentType = "TEXT")
      @CellFilter(type = InputComponentType.class, componentType = "TEXT")
      private TableCell<ElementValue> name;
      public void setName(TableCell value) { name = value; }
   }

   public static class BrokenFunctionRow {
      @Cell(selector = "name")
      @CustomCellInsertion(insertionFunction = BrokenInsertion.class)
      private TableCell<ElementValue> name;
      public void setName(TableCell value) { name = value; }
   }

   public static class BrokenInsertion implements CellInsertionFunction<ElementValue> {
      // The non-default constructor is intentional: reflection must reject this insertion fixture.
      @SuppressWarnings({"java:S1144", "java:S1172"})
      private BrokenInsertion(String value) {
         // No state is needed; the test exercises constructor discovery failure.
      }
      @Override public void cellInsertionFunction(ElementValue cell, String... values) {
         // No insertion is performed by this invalid-constructor fixture.
      }
   }

   private enum InputType implements InputComponentType {
      TEXT;
      @Override public Enum<?> getType() { return this; }
   }

   private record ElementValue(String text) implements BaseUiElement { }

   public static class InsertRecorder implements CellInsertionFunction<ElementValue> {
      private static ElementValue lastCell;
      private static String[] lastValues;
      private static final List<String> calls = new ArrayList<>();
      @Override public void cellInsertionFunction(ElementValue cell, String... values) {
         lastCell = cell;
         lastValues = values;
         calls.add(cell.text() + ":" + String.join(",", values));
      }
   }

   public static class FilterRecorder implements CellFilterFunction<ElementValue> {
      private static ElementValue lastCell;
      private static FilterStrategy lastStrategy;
      private static String[] lastValues;
      @Override public void cellFilterFunction(ElementValue cell, FilterStrategy strategy, String... values) {
         lastCell = cell;
         lastStrategy = strategy;
         lastValues = values;
      }
   }

   private static class FakeTable extends TableImplCore<ElementValue, String, Object> {
      private final List<ElementValue> rows = List.of(new ElementValue("Alice"), new ElementValue("Bob"));
      private ElementValue sortedCell;
      private SortingStrategy sortingStrategy;

      private FakeTable() { super(new Object()); }
      private FakeTable(TableServiceRegistry<ElementValue> registry) { super(new Object(), registry); }

      @Override protected ElementValue getTableContainer(String selector) { return new ElementValue("table"); }
      @Override protected String getTextFromElement(ElementValue element) { return element.text(); }
      @Override protected List<ElementValue> locateElements(ElementValue element, String locator) {
         if ("tags".equals(locator)) {
            return List.of(new ElementValue(element.text() + "-A"), new ElementValue(element.text() + "-B"));
         }
         return List.of(element);
      }
      @Override protected List<ElementValue> getRows(ElementValue table, String selector, String section) {
         if ("secondary".equals(section)) {
            return List.of(new ElementValue("East"), new ElementValue("West"));
         }
         return rows;
      }
      @Override protected ElementValue getHeaderRow(ElementValue table, String selector, String section) {
         return new ElementValue("header");
      }
      @Override protected TableCell<ElementValue> buildTableCell(ElementValue container, String selector,
                                                                  String textSelector) {
         return new TableCell<>(container, container.text());
      }
      @Override protected TableLocators<String> getTableLocators(Class<?> clazz) {
         return new TableLocators<>("table", "rows", "header");
      }
      @Override protected Class<? extends Annotation> tableCellLocatorAnnotation() { return Cell.class; }
      @Override protected TableCellLocatorInfo<String> populateInfoFromAnnotation(Annotation annotation) {
         Cell cell = (Cell) annotation;
         return new TableCellLocatorInfo<>(cell.selector(), cell.section(), null, null);
      }
      @Override protected void sortTable(ElementValue headerCell, SortingStrategy strategy) {
         sortedCell = headerCell;
         sortingStrategy = strategy;
      }
   }
}
