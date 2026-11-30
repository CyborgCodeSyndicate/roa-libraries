package io.cyborgcode.roa.ui.playwright.components;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.components.list.ItemListComponentType;
import io.cyborgcode.roa.ui.components.select.SelectComponentType;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.components.input.InputServiceImpl;
import io.cyborgcode.roa.ui.playwright.components.list.ItemListServiceImpl;
import io.cyborgcode.roa.ui.playwright.components.select.SelectServiceImpl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InsertionAdaptersTest {

   enum InputType implements InputComponentType { DEFAULT; public Enum<?> getType() { return this; } }
   enum SelectType implements SelectComponentType { DEFAULT; public Enum<?> getType() { return this; } }
   enum ListType implements ItemListComponentType { DEFAULT; public Enum<?> getType() { return this; } }

   @Test
   void inputInsertionUsesTheFirstStringValue() {
      InputServiceImpl service = spy(new InputServiceImpl(mock(Page.class)));
      PwBy locator = PwBy.css("#account");
      doNothing().when(service).insert(InputType.DEFAULT, locator, "savings");

      service.insertion(InputType.DEFAULT, locator, "savings", "ignored");

      verify(service).insert(InputType.DEFAULT, locator, "savings");
      assertThrows(IllegalArgumentException.class,
            () -> service.insertion(SelectType.DEFAULT, locator, "savings"));
   }

   @Test
   void selectInsertionConvertsValuesToStrings() {
      SelectServiceImpl service = spy(new SelectServiceImpl(mock(Page.class)));
      PwBy locator = PwBy.css("#currency");
      doNothing().when(service).selectOptions(SelectType.DEFAULT, locator, "2", "true");

      service.insertion(SelectType.DEFAULT, locator, 2, true);

      verify(service).selectOptions(SelectType.DEFAULT, locator, "2", "true");
      assertThrows(IllegalArgumentException.class,
            () -> service.insertion(InputType.DEFAULT, locator, "USD"));
   }

   @Test
   void listInsertionConvertsValuesToStrings() {
      ItemListServiceImpl service = spy(new ItemListServiceImpl(mock(Page.class)));
      PwBy locator = PwBy.css("#countries");
      doNothing().when(service).select(ListType.DEFAULT, locator, "1", "North");

      service.insertion(ListType.DEFAULT, locator, 1, "North");

      verify(service).select(ListType.DEFAULT, locator, "1", "North");
      assertThrows(IllegalArgumentException.class,
            () -> service.insertion(InputType.DEFAULT, locator, "North"));
   }
}
