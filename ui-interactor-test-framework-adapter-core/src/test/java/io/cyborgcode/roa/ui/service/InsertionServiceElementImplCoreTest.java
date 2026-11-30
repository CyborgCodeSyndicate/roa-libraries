package io.cyborgcode.roa.ui.service;

import io.cyborgcode.roa.ui.annotations.InsertionElement;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.elements.UiElementCore;
import io.cyborgcode.roa.ui.insertion.Insertion;
import io.cyborgcode.roa.ui.insertion.InsertionServiceRegistry;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InsertionServiceElementImplCoreTest {

   @Test
   void resolvesTheAnnotatedElementAndRunsHooksAroundInsertion() {
      List<String> calls = new ArrayList<>();
      Fields.calls = calls;
      InsertionServiceRegistry<String> registry = new InsertionServiceRegistry<>();
      @SuppressWarnings("unchecked") Insertion<String> insertion = mock(Insertion.class);
      doAnswer(call -> { calls.add("insert"); return null; }).when(insertion)
            .insertion(InputType.TEXT, "#name", "Alice");
      registry.registerService(InputComponentType.class, insertion);
      TestService service = new TestService(registry, new Object());

      service.insertData(new Data());

      assertEquals(List.of("before", "insert", "after"), calls);
      verify(insertion).insertion(InputType.TEXT, "#name", "Alice");
   }

   @Test
   void rejectsAnUnknownElementEnumName() {
      TestService service = new TestService(new InsertionServiceRegistry<>(), new Object());

      UnknownElementData data = new UnknownElementData();
      assertThrows(IllegalArgumentException.class, () -> service.insertData(data));
   }

   private enum InputType implements InputComponentType {
      TEXT;
      @Override public Enum<?> getType() { return this; }
   }

   private enum Fields implements UiElementCore<String, Object> {
      NAME;
      private static List<String> calls;
      @Override public String locator() { return "#name"; }
      @Override @SuppressWarnings("unchecked") public <C extends ComponentType> C componentType() {
         return (C) InputType.TEXT;
      }
      @Override public Enum<?> enumImpl() { return this; }
      @Override public Consumer<Object> before() { return driver -> calls.add("before"); }
      @Override public Consumer<Object> after() { return driver -> calls.add("after"); }
   }

   private static class Data {
      @InsertionElement(locatorClass = Fields.class, elementEnum = "NAME", order = 1)
      private final String name = "Alice";
   }

   private static class UnknownElementData {
      @InsertionElement(locatorClass = Fields.class, elementEnum = "MISSING", order = 1)
      private final String name = "Alice";
   }

   private static class TestService extends InsertionServiceElementImplCore<Object, String> {
      private TestService(InsertionServiceRegistry<String> registry, Object driver) { super(registry, driver); }
   }
}
