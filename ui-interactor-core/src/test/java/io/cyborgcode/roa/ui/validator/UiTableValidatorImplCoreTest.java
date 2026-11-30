package io.cyborgcode.roa.ui.validator;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.util.AssertionUtil;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UiTableValidatorImplCoreTest {

   private final UiTableValidatorImplCore<BaseUiElement> validator = new UiTableValidatorImplCore<>();
   private final BaseUiElement first = mock(BaseUiElement.class);
   private final BaseUiElement second = mock(BaseUiElement.class);

   @Test
   void routesRowTextToTheAssertionEngine() {
      checkTarget(new Row(first, "Alice"), UiTablesAssertionTarget.ROW_VALUES,
            "rowValues", List.of("Alice"));
   }

   @Test
   void routesRowElementsToTheAssertionEngine() {
      checkTarget(new Row(first, "Alice"), UiTablesAssertionTarget.ROW_ELEMENTS,
            "rowElements", List.of(first));
   }

   @Test
   void routesTableTextToTheAssertionEngine() {
      checkTarget(List.of(new Row(first, "Alice"), new Row(second, "Bob")),
            UiTablesAssertionTarget.TABLE_VALUES, "tableValues", List.of(List.of("Alice"), List.of("Bob")));
   }

   @Test
   void routesTableElementsToTheAssertionEngine() {
      checkTarget(List.of(new Row(first, "Alice"), new Row(second, "Bob")),
            UiTablesAssertionTarget.TABLE_ELEMENTS, "tableElements", List.of(List.of(first), List.of(second)));
   }

   private void checkTarget(Object data, UiTablesAssertionTarget target, String key, Object expected) {
      Assertion assertion = mock(Assertion.class);
      when(assertion.getTarget()).thenReturn(target);
      AtomicReference<Map<String, Object>> captured = new AtomicReference<>();
      try (var validation = mockStatic(AssertionUtil.class)) {
         validation.when(() -> AssertionUtil.validate(anyMap(), anyList())).thenAnswer(call -> {
            captured.set(call.getArgument(0));
            return List.of();
         });

         assertTrue(validator.validateTable(data, assertion).isEmpty());

         assertEquals(Map.of(key, expected), captured.get());
         verify(assertion).setKey(key);
      }
   }

   private static class Row {
      @SuppressWarnings("java:S1068") // Inspected reflectively as part of this test fixture.
      private final TableCell<BaseUiElement> cell;
      private Row(BaseUiElement element, String text) { cell = new TableCell<>(element, text); }
   }
}
