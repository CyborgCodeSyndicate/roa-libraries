package io.cyborgcode.roa.ui.validator;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TableAssertionTypesTest {

   @Test
   void everyTableAssertionAcceptsListDataAndIdentifiesItself() {
      for (TableAssertionTypes type : TableAssertionTypes.values()) {
         assertSame(type, type.type());
         assertSame(List.class, type.getSupportedType());
      }
   }
}
