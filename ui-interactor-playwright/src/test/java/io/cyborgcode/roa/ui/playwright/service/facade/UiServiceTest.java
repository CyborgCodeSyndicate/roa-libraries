package io.cyborgcode.roa.ui.playwright.service.facade;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.components.link.LinkComponentType;
import io.cyborgcode.roa.ui.components.list.ItemListComponentType;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.components.select.SelectComponentType;
import io.cyborgcode.roa.ui.components.table.base.TableComponentType;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UiServiceTest {

   public enum DefaultTableType implements TableComponentType {
      DEFAULT;
      @Override
      public Enum<?> getType() { return this; }
   }

   @Test
   void wiresComponentServicesAndRegistriesToTheSessionPage() {
      UiSession session = mock(UiSession.class);
      Page page = mock(Page.class);
      when(session.getPage()).thenReturn(page);
      UiConfigCore config = mock(UiConfigCore.class);
      when(config.tableDefaultType()).thenReturn("DEFAULT");
      when(config.projectPackages()).thenReturn(new String[] {"io.cyborgcode.roa"});

      UiService service;
      try (var holder = mockStatic(UiConfigHolderCore.class)) {
         holder.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         service = new UiService(session);
      }

      assertSame(session, service.getSession());
      assertSame(page, service.getPage());
      assertSame(service.getInputField(), service.getServiceRegistry().getService(InputComponentType.class));
      assertSame(service.getRadioField(), service.getServiceRegistry().getService(RadioComponentType.class));
      assertSame(service.getCheckboxField(), service.getServiceRegistry().getService(CheckboxComponentType.class));
      assertSame(service.getSelectField(), service.getServiceRegistry().getService(SelectComponentType.class));
      assertSame(service.getListField(), service.getServiceRegistry().getService(ItemListComponentType.class));
      assertSame(service.getButtonField(), service.getTableServiceRegistry().getTableService(ButtonComponentType.class));
      assertSame(service.getLinkField(), service.getTableServiceRegistry().getTableService(LinkComponentType.class));
      assertSame(service.getInputField(), service.getTableServiceRegistry().getFilterService(InputComponentType.class));
      assertSame(service.getInputField(), service.getTableServiceRegistry().getTableService(InputComponentType.class));
      assertNotNull(service.getInsertionService());
      assertNotNull(service.getTableService());
      assertNotNull(service.getUiTableValidator());
   }
}
