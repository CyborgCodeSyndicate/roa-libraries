package io.cyborgcode.roa.ui.components.table.service;

import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.components.table.filters.FilterStrategy;
import io.cyborgcode.roa.ui.components.table.sort.SortingStrategy;
import io.cyborgcode.roa.ui.components.table.base.TableComponentType;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.utilities.reflections.ReflectionUtil;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class TableServiceTest {

   @BeforeAll
   static void initializeDefaultType() throws ClassNotFoundException {
      UiConfigCore config = mock(UiConfigCore.class);
      String[] packages = {"app.components"};
      when(config.tableDefaultType()).thenReturn("ACCOUNTS");
      when(config.projectPackages()).thenReturn(packages);
      try (var holder = mockStatic(UiConfigHolderCore.class);
           var reflection = mockStatic(ReflectionUtil.class)) {
         holder.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         reflection.when(() -> ReflectionUtil.findEnumImplementationsOfInterface(
               TableComponentType.class, "ACCOUNTS", packages)).thenReturn(Type.ACCOUNTS);
         Class.forName(TableService.class.getName(), true, TableService.class.getClassLoader());
      }
   }

   private enum Type implements TableComponentType {
      ACCOUNTS;
      @Override public Enum<?> getType() { return this; }
   }

   @Test
   @SuppressWarnings("unchecked")
   void defaultReadsPassTheConfiguredTypeAndRowSelection() {
      TableService service = mock(TableService.class, CALLS_REAL_METHODS);
      TableField<String> field = mock(TableField.class);
      var type = TableService.DEFAULT_TYPE;
      List<String> criteria = List.of("Alice");

      service.readTable(String.class);
      service.readTable(String.class, field);
      service.readTable(1, 2, String.class);
      service.readTable(1, 2, String.class, field);
      service.readRow(2, String.class);
      service.readRow(criteria, String.class);
      service.readRow(2, String.class, field);
      service.readRow(criteria, String.class, field);

      verify(service).readTable(type, String.class);
      verify(service).readTable(type, String.class, field);
      verify(service).readTable(type, 1, 2, String.class);
      verify(service).readTable(type, 1, 2, String.class, field);
      verify(service).readRow(type, 2, String.class);
      verify(service).readRow(type, criteria, String.class);
      verify(service).readRow(type, 2, String.class, field);
      verify(service).readRow(type, criteria, String.class, field);
   }

   @Test
   @SuppressWarnings("unchecked")
   void defaultInsertionsKeepTheRowCellIndexAndValues() {
      TableService service = mock(TableService.class, CALLS_REAL_METHODS);
      TableField<String> field = mock(TableField.class);
      var type = TableService.DEFAULT_TYPE;
      List<String> criteria = List.of("Alice");

      service.insertCellValue(2, String.class, "updated");
      service.insertCellValue(2, String.class, field, "updated");
      service.insertCellValue(2, String.class, field, 3, "updated");
      service.insertCellValue(criteria, String.class, field, "updated");
      service.insertCellValue(criteria, String.class, field, 3, "updated");
      service.insertCellValue(criteria, String.class, "updated");
      service.insertCellValue(type, 2, String.class, field, "updated");
      service.insertCellValue(type, criteria, String.class, field, "updated");

      verify(service).insertCellValue(type, 2, String.class, "updated");
      verify(service, times(2)).insertCellValue(type, 2, String.class, field, 1, "updated");
      verify(service).insertCellValue(type, 2, String.class, field, 3, "updated");
      verify(service, times(2)).insertCellValue(type, criteria, String.class, field, 1, "updated");
      verify(service).insertCellValue(type, criteria, String.class, field, 3, "updated");
      verify(service).insertCellValue(type, criteria, String.class, "updated");
   }

   @Test
   @SuppressWarnings("unchecked")
   void defaultFilterAndSortKeepTheChosenStrategy() {
      TableService service = mock(TableService.class, CALLS_REAL_METHODS);
      TableField<String> field = mock(TableField.class);
      var type = TableService.DEFAULT_TYPE;

      service.filterTable(String.class, field, FilterStrategy.SELECT_ONLY, "Active");
      service.sortTable(String.class, field, SortingStrategy.DESC);

      verify(service).filterTable(type, String.class, field, FilterStrategy.SELECT_ONLY, "Active");
      verify(service).sortTable(type, String.class, field, SortingStrategy.DESC);
   }
}
