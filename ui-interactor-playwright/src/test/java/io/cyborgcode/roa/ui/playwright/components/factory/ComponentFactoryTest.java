package io.cyborgcode.roa.ui.playwright.components.factory;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;
import io.cyborgcode.roa.ui.components.factory.ComponentFactoryCore;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.components.link.LinkComponentType;
import io.cyborgcode.roa.ui.components.list.ItemListComponentType;
import io.cyborgcode.roa.ui.components.modal.ModalComponentType;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.components.select.SelectComponentType;
import io.cyborgcode.roa.ui.components.table.base.TableComponentType;
import io.cyborgcode.roa.ui.components.table.service.Table;
import io.cyborgcode.roa.ui.components.toggle.ToggleComponentType;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.playwright.components.button.Button;
import io.cyborgcode.roa.ui.playwright.components.checkbox.Checkbox;
import io.cyborgcode.roa.ui.playwright.components.input.Input;
import io.cyborgcode.roa.ui.playwright.components.link.Link;
import io.cyborgcode.roa.ui.playwright.components.list.ItemList;
import io.cyborgcode.roa.ui.playwright.components.modal.Modal;
import io.cyborgcode.roa.ui.playwright.components.radio.Radio;
import io.cyborgcode.roa.ui.playwright.components.select.Select;
import io.cyborgcode.roa.ui.playwright.components.toggle.Toggle;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComponentFactoryTest {

   @Test
   void resolvesFormComponentsWithTheirPlaywrightInterfaces() {
      Page page = mock(Page.class);
      String[] packages = {"app.components"};
      UiConfigCore config = mock(UiConfigCore.class);
      when(config.projectPackages()).thenReturn(packages);
      InputComponentType inputType = mock(InputComponentType.class);
      ButtonComponentType buttonType = mock(ButtonComponentType.class);
      RadioComponentType radioType = mock(RadioComponentType.class);
      CheckboxComponentType checkboxType = mock(CheckboxComponentType.class);
      SelectComponentType selectType = mock(SelectComponentType.class);
      Input input = mock(Input.class);
      Button button = mock(Button.class);
      Radio radio = mock(Radio.class);
      Checkbox checkbox = mock(Checkbox.class);
      Select select = mock(Select.class);
      try (var holder = mockStatic(UiConfigHolderCore.class);
           var core = mockStatic(ComponentFactoryCore.class)) {
         holder.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         core.when(() -> ComponentFactoryCore.getComponent(Input.class, inputType, packages, page)).thenReturn(input);
         core.when(() -> ComponentFactoryCore.getComponent(Button.class, buttonType, packages, page)).thenReturn(button);
         core.when(() -> ComponentFactoryCore.getComponent(Radio.class, radioType, packages, page)).thenReturn(radio);
         core.when(() -> ComponentFactoryCore.getComponent(Checkbox.class, checkboxType, packages, page))
               .thenReturn(checkbox);
         core.when(() -> ComponentFactoryCore.getComponent(Select.class, selectType, packages, page)).thenReturn(select);

         assertSame(input, ComponentFactory.getInputComponent(inputType, page));
         assertSame(button, ComponentFactory.getButtonComponent(buttonType, page));
         assertSame(radio, ComponentFactory.getRadioComponent(radioType, page));
         assertSame(checkbox, ComponentFactory.getCheckBoxComponent(checkboxType, page));
         assertSame(select, ComponentFactory.getSelectComponent(selectType, page));
      }
   }

   @Test
   void resolvesListLinkToggleModalAndTableInterfaces() {
      Page page = mock(Page.class);
      String[] packages = {"app.components"};
      UiConfigCore config = mock(UiConfigCore.class);
      when(config.projectPackages()).thenReturn(packages);
      ItemListComponentType listType = mock(ItemListComponentType.class);
      LinkComponentType linkType = mock(LinkComponentType.class);
      ToggleComponentType toggleType = mock(ToggleComponentType.class);
      ModalComponentType modalType = mock(ModalComponentType.class);
      TableComponentType tableType = mock(TableComponentType.class);
      ItemList list = mock(ItemList.class);
      Link link = mock(Link.class);
      Toggle toggle = mock(Toggle.class);
      Modal modal = mock(Modal.class);
      Table table = mock(Table.class);
      try (var holder = mockStatic(UiConfigHolderCore.class);
           var core = mockStatic(ComponentFactoryCore.class)) {
         holder.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         core.when(() -> ComponentFactoryCore.getComponent(ItemList.class, listType, packages, page)).thenReturn(list);
         core.when(() -> ComponentFactoryCore.getComponent(Link.class, linkType, packages, page)).thenReturn(link);
         core.when(() -> ComponentFactoryCore.getComponent(Toggle.class, toggleType, packages, page)).thenReturn(toggle);
         core.when(() -> ComponentFactoryCore.getComponent(Modal.class, modalType, packages, page)).thenReturn(modal);
         core.when(() -> ComponentFactoryCore.getComponent(Table.class, tableType, packages, page)).thenReturn(table);

         assertSame(list, ComponentFactory.getListComponent(listType, page));
         assertSame(link, ComponentFactory.getLinkComponent(linkType, page));
         assertSame(toggle, ComponentFactory.getToggleComponent(toggleType, page));
         assertSame(modal, ComponentFactory.getModalComponent(modalType, page));
         assertSame(table, ComponentFactory.getTableComponent(tableType, page));
      }
   }
}
