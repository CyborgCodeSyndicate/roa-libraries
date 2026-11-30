package io.cyborgcode.roa.ui.playwright.components.radio;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RadioServiceImplTest {

   @Test
   void modelInsertionSelectsTheAnnotatedRadio() {
      Page page = mock(Page.class);
      RadioComponentType type = mock(RadioComponentType.class);
      Radio radio = mock(Radio.class);
      PwBy selector = PwBy.css("#inDollars_true");
      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getRadioComponent(type, page)).thenReturn(radio);

         new RadioServiceImpl(page).insertion(type, selector, true);

         verify(radio).select(selector);
      }
   }

   @Test
   void modelInsertionRejectsNonRadioComponentType() {
      RadioServiceImpl service = new RadioServiceImpl(mock(Page.class));

      ComponentType unsupportedType = mock(ComponentType.class);
      PwBy selector = PwBy.css("#radio");
      assertThrows(IllegalArgumentException.class,
            () -> service.insertion(unsupportedType, selector, true));
   }
}
