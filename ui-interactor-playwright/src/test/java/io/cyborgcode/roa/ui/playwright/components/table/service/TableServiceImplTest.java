package io.cyborgcode.roa.ui.playwright.components.table.service;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.table.base.TableComponentType;
import io.cyborgcode.roa.ui.components.table.registry.TableServiceRegistry;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import io.cyborgcode.roa.ui.validator.UiTableValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TableServiceImplTest {

   enum TableType implements TableComponentType { TABLE_TEST; public Enum<?> getType() { return this; } }

   @Test
   void injectsServiceRegistryIntoCreatedTable() {
      Page page = mock(Page.class);
      TableServiceRegistry<PwElement> registry = new TableServiceRegistry<>();
      TableImpl table = mock(TableImpl.class);
      UiConfigCore config = mock(UiConfigCore.class);
      when(config.tableDefaultType()).thenReturn("TABLE_TEST");
      when(config.projectPackages()).thenReturn(new String[] {"io.cyborgcode.roa"});
      try (var factory = mockStatic(ComponentFactory.class);
           var holder = mockStatic(UiConfigHolderCore.class)) {
         holder.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         factory.when(() -> ComponentFactory.getTableComponent(TableType.TABLE_TEST, page)).thenReturn(table);

         TableServiceImpl service = new TableServiceImpl(page, registry, mock(UiTableValidator.class));
         assertSame(table, service.createComponent(TableType.TABLE_TEST));

         verify(table).setServiceRegistry(registry);
      }
   }
}
