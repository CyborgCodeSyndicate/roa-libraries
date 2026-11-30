package io.cyborgcode.roa.ui.components.table.service;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.table.base.TableComponentType;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.components.table.filters.FilterStrategy;
import io.cyborgcode.roa.ui.components.table.registry.TableServiceRegistry;
import io.cyborgcode.roa.ui.components.table.sort.SortingStrategy;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.validator.UiTableValidator;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.core.AssertionResult;
import io.cyborgcode.utilities.reflections.ReflectionUtil;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TableServiceImplCoreTest {

   @Test
   void rejectsMissingTableDataAndAssertionsBeforeValidation() {
      UiTableValidator validator = mock(UiTableValidator.class);
      TestService service = serviceWithDefaultType(validator);
      Assertion assertion = mock(Assertion.class);

      assertThrows(IllegalArgumentException.class, () -> service.validate(null, assertion));
      List<String> rows = List.of("row");
      assertThrows(IllegalArgumentException.class, () -> service.validate(rows));
      assertThrows(IllegalArgumentException.class, () -> service.validate(rows, (Assertion[]) null));
      verifyNoInteractions(validator);
   }

   @Test
   @SuppressWarnings("unchecked")
   void passesValidTableDataAndAssertionsToTheValidator() {
      UiTableValidator validator = mock(UiTableValidator.class);
      TestService service = serviceWithDefaultType(validator);
      List<String> data = List.of("row");
      Assertion assertion = mock(Assertion.class);
      AssertionResult<String> expected = mock(AssertionResult.class);
      doReturn(List.of(expected)).when(validator).validateTable(data, assertion);

      List<AssertionResult<String>> results = service.validate(data, assertion);

      assertEquals(List.of(expected), results);
      verify(validator).validateTable(data, assertion);
   }

   @Test
   void reusesTheResolvedTableAcrossRowAndTableReads() {
      TestService service = serviceWithDefaultType(mock(UiTableValidator.class));
      when(service.table.readTable(String.class)).thenReturn(List.of("Alice"));
      when(service.table.readRow(1, String.class)).thenReturn("Alice");

      assertEquals(List.of("Alice"), service.readTable(Type.ACCOUNTS, String.class));
      assertEquals("Alice", service.readRow(Type.ACCOUNTS, 1, String.class));
      assertEquals(1, service.creations);
   }

   @Test
   @SuppressWarnings("unchecked")
   void readsRangesAndRowsWithSelectedFields() {
      TestService service = serviceWithDefaultType(mock(UiTableValidator.class));
      TableField<String> field = mock(TableField.class);
      List<String> criteria = List.of("Alice");
      when(service.table.readTable(String.class, field)).thenReturn(List.of("Alice"));
      when(service.table.readTable(1, 2, String.class)).thenReturn(List.of("Alice", "Bob"));
      when(service.table.readTable(1, 2, String.class, field)).thenReturn(List.of("Alice"));
      when(service.table.readRow(criteria, String.class)).thenReturn("Alice");
      when(service.table.readRow(1, String.class, field)).thenReturn("Alice");
      when(service.table.readRow(criteria, String.class, field)).thenReturn("Alice");

      assertEquals(List.of("Alice"), service.readTable(Type.ACCOUNTS, String.class, field));
      assertEquals(List.of("Alice", "Bob"), service.readTable(Type.ACCOUNTS, 1, 2, String.class));
      assertEquals(List.of("Alice"), service.readTable(Type.ACCOUNTS, 1, 2, String.class, field));
      assertEquals("Alice", service.readRow(Type.ACCOUNTS, criteria, String.class));
      assertEquals("Alice", service.readRow(Type.ACCOUNTS, 1, String.class, field));
      assertEquals("Alice", service.readRow(Type.ACCOUNTS, criteria, String.class, field));
      assertEquals(1, service.creations);
   }

   @Test
   @SuppressWarnings("unchecked")
   void insertsAndFiltersThroughTheResolvedTable() {
      TestService service = serviceWithDefaultType(mock(UiTableValidator.class));
      TableField<String> field = mock(TableField.class);
      List<String> criteria = List.of("Alice");

      service.insertCellValue(Type.ACCOUNTS, 1, String.class, "updated");
      service.insertCellValue(Type.ACCOUNTS, 1, String.class, field, 2, "updated");
      service.insertCellValue(Type.ACCOUNTS, criteria, String.class, field, 2, "updated");
      service.insertCellValue(Type.ACCOUNTS, criteria, String.class, "updated");
      service.filterTable(Type.ACCOUNTS, String.class, field, FilterStrategy.SELECT_ONLY, "Active");
      service.sortTable(Type.ACCOUNTS, String.class, field, SortingStrategy.ASC);

      verify(service.table).insertCellValue(1, String.class, "updated");
      verify(service.table).insertCellValue(1, String.class, field, 2, "updated");
      verify(service.table).insertCellValue(criteria, String.class, field, 2, "updated");
      verify(service.table).insertCellValue(criteria, String.class, "updated");
      verify(service.table).filterTable(String.class, field, FilterStrategy.SELECT_ONLY, "Active");
      verify(service.table).sortTable(String.class, field, SortingStrategy.ASC);
      assertEquals(1, service.creations);
   }

   private TestService serviceWithDefaultType(UiTableValidator validator) {
      UiConfigCore config = mock(UiConfigCore.class);
      String[] packages = {"app.components"};
      when(config.tableDefaultType()).thenReturn("ACCOUNTS");
      when(config.projectPackages()).thenReturn(packages);
      try (var holder = mockStatic(UiConfigHolderCore.class);
           var reflection = mockStatic(ReflectionUtil.class)) {
         holder.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         reflection.when(() -> ReflectionUtil.findEnumImplementationsOfInterface(
               TableComponentType.class, "ACCOUNTS", packages)).thenReturn(Type.ACCOUNTS);
         return new TestService(validator);
      }
   }

   private enum Type implements TableComponentType {
      ACCOUNTS;
      @Override public Enum<?> getType() { return this; }
   }

   private static class TestService extends TableServiceImplCore<Object, BaseUiElement> {
      private final Table table = mock(Table.class);
      private int creations;

      private TestService(UiTableValidator validator) {
         super(new Object(), new TableServiceRegistry<>(), validator);
      }

      @Override protected Table createComponent(TableComponentType type) {
         creations++;
         return table;
      }
   }
}
