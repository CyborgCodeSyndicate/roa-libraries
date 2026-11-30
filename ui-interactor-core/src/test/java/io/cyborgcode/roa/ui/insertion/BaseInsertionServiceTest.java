package io.cyborgcode.roa.ui.insertion;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BaseInsertionServiceTest {

   @Test
   void insertsAnnotatedValuesInOrderAndSkipsNullFields() {
      InsertionServiceRegistry<String> registry = new InsertionServiceRegistry<>();
      @SuppressWarnings("unchecked") Insertion<String> insertion = mock(Insertion.class);
      registry.registerService(InputComponentType.class, insertion);
      TestInsertionService service = new TestInsertionService(registry);

      service.insertData(new Data());

      var order = inOrder(insertion);
      order.verify(insertion).insertion(InputType.TEXT, "#first", "alpha");
      order.verify(insertion).insertion(InputType.TEXT, "#second", "beta");
      verifyNoMoreInteractions(insertion);
      assertEquals(List.of("before:#first", "after:#first", "before:#second", "after:#second"), service.hooks);
   }

   @Test
   void reportsMissingServiceForTheResolvedComponentInterface() {
      TestInsertionService service = new TestInsertionService(new InsertionServiceRegistry<>());

      Data data = new Data();
      IllegalStateException failure = assertThrows(IllegalStateException.class,
            () -> service.insertData(data));

      assertTrue(failure.getMessage().contains("InputComponentType"));
   }

   @Target(ElementType.FIELD)
   @Retention(RetentionPolicy.RUNTIME)
   private @interface TestField {
      int order();
      String selector();
   }

   private enum InputType implements InputComponentType {
      TEXT;
      @Override
      public Enum<?> getType() { return this; }
   }

   private static class Data {
      @TestField(order = 2, selector = "#second")
      private final String second = "beta";
      @SuppressWarnings("java:S1068") // Inspected reflectively as part of this test fixture.
      private final String ignored = "ignored";
      @TestField(order = 1, selector = "#first")
      private final String first = "alpha";
      @TestField(order = 3, selector = "#empty")
      private final String empty = null;
   }

   private static class TestInsertionService extends BaseInsertionService<TestField, String> {
      private final List<String> hooks = new ArrayList<>();

      private TestInsertionService(InsertionServiceRegistry<String> registry) {
         super(registry);
      }

      @Override protected Class<TestField> getAnnotationClass() { return TestField.class; }
      @Override protected int getOrder(TestField annotation) { return annotation.order(); }
      @Override protected Class<? extends ComponentType> getComponentTypeEnumClass(TestField annotation) {
         return InputType.class;
      }
      @Override protected String buildLocator(TestField annotation) { return annotation.selector(); }
      @Override protected ComponentType getType(TestField annotation) { return InputType.TEXT; }
      @Override protected void beforeInsertion(TestField annotation) { hooks.add("before:" + annotation.selector()); }
      @Override protected void afterInsertion(TestField annotation) { hooks.add("after:" + annotation.selector()); }
   }
}
