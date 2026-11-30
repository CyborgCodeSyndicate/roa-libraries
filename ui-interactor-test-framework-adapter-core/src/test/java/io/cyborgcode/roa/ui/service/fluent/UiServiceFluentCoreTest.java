package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.accordion.AccordionServiceImplCore;
import io.cyborgcode.roa.ui.components.alert.AlertServiceImplCore;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.button.ButtonServiceImplCore;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxServiceImplCore;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.components.input.InputServiceImplCore;
import io.cyborgcode.roa.ui.components.link.LinkComponentType;
import io.cyborgcode.roa.ui.components.link.LinkServiceImplCore;
import io.cyborgcode.roa.ui.components.list.ItemListComponentType;
import io.cyborgcode.roa.ui.components.list.ItemListServiceImplCore;
import io.cyborgcode.roa.ui.components.loader.LoaderServiceImplCore;
import io.cyborgcode.roa.ui.components.modal.ModalServiceImplCore;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.components.radio.RadioServiceImplCore;
import io.cyborgcode.roa.ui.components.select.SelectComponentType;
import io.cyborgcode.roa.ui.components.select.SelectServiceImplCore;
import io.cyborgcode.roa.ui.components.tab.TabServiceImplCore;
import io.cyborgcode.roa.ui.components.table.service.TableServiceImplCore;
import io.cyborgcode.roa.ui.components.toggle.ToggleServiceImplCore;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.service.InsertionServiceElementImplCore;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SuppressWarnings({"rawtypes", "unchecked"})
class UiServiceFluentCoreTest {

   @Test
   void initializesFluentServicesAndRegistersComponentImplementations() throws Exception {
      Field configField = UiConfigHolderCore.class.getDeclaredField("config");
      configField.setAccessible(true);
      Object originalConfig = configField.get(null);
      UiConfigCore config = mock(UiConfigCore.class);
      when(config.tableDefaultType()).thenReturn("DEFAULT");
      when(config.projectPackages()).thenReturn(new String[] {"io.cyborgcode.roa"});
      try {
         configField.set(null, config);
         Object driver = new Object();
         UiServiceFluentCore ui = mock(UiServiceFluentCore.class,
               withSettings().useConstructor(driver).defaultAnswer(CALLS_REAL_METHODS));
         InputServiceImplCore input = mock(InputServiceImplCore.class);
         ButtonServiceImplCore button = mock(ButtonServiceImplCore.class);
         LinkServiceImplCore link = mock(LinkServiceImplCore.class);
         RadioServiceImplCore radio = mock(RadioServiceImplCore.class);
         CheckboxServiceImplCore checkbox = mock(CheckboxServiceImplCore.class);
         SelectServiceImplCore select = mock(SelectServiceImplCore.class);
         ItemListServiceImplCore list = mock(ItemListServiceImplCore.class);
         doReturn(input).when(ui).inputService();
         doReturn(button).when(ui).buttonService();
         doReturn(link).when(ui).linkService();
         doReturn(radio).when(ui).radioService();
         doReturn(checkbox).when(ui).checkboxService();
         doReturn(select).when(ui).selectService();
         doReturn(list).when(ui).listService();
         doReturn(mock(LoaderServiceImplCore.class)).when(ui).loaderService();
         doReturn(mock(AlertServiceImplCore.class)).when(ui).alertService();
         doReturn(mock(TabServiceImplCore.class)).when(ui).tabService();
         doReturn(mock(ToggleServiceImplCore.class)).when(ui).toggleService();
         doReturn(mock(ModalServiceImplCore.class)).when(ui).modalService();
         doReturn(mock(AccordionServiceImplCore.class)).when(ui).accordionService();
         doReturn(mock(TableServiceImplCore.class)).when(ui).tableServiceImpl(any(), any());
         doReturn(mock(InsertionServiceElementImplCore.class)).when(ui).insertionServiceElement(any());
         SuperQuest quest = mock(SuperQuest.class);
         when(quest.getStorage()).thenReturn(new Storage());

         ui.setQuest(quest);
         ui.postQuestSetupInitialization();

         assertSame(driver, ui.getDriver());
         assertNotNull(ui.getInputField());
         assertNotNull(ui.getButtonField());
         assertNotNull(ui.getRadioField());
         assertNotNull(ui.getCheckboxField());
         assertNotNull(ui.getSelectField());
         assertNotNull(ui.getListField());
         assertNotNull(ui.getTable());
         assertNotNull(ui.getInsertionService());
         assertNotNull(ui.getInterceptor());
         assertSame(input, ui.getServiceRegistry().getService(InputComponentType.class));
         assertSame(radio, ui.getServiceRegistry().getService(RadioComponentType.class));
         assertSame(checkbox, ui.getServiceRegistry().getService(CheckboxComponentType.class));
         assertSame(select, ui.getServiceRegistry().getService(SelectComponentType.class));
         assertSame(list, ui.getServiceRegistry().getService(ItemListComponentType.class));
         assertSame(input, ui.getTableServiceRegistry().getFilterService(InputComponentType.class));
         assertSame(input, ui.getTableServiceRegistry().getTableService(InputComponentType.class));
         assertSame(button, ui.getTableServiceRegistry().getTableService(ButtonComponentType.class));
         assertSame(link, ui.getTableServiceRegistry().getTableService(LinkComponentType.class));
      } finally {
         configField.set(null, originalConfig);
      }
   }
}
