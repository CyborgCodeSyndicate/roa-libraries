package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.components.input.InputServiceCore;
import io.cyborgcode.roa.ui.elements.InputUiElementCore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SuppressWarnings({"rawtypes", "unchecked"})
class InputServiceFluentCoreTest {

   private enum Key implements InputComponentType {
      INPUT;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore uiService;
   private InputUiElementCore<Object, Object> element;
   private Storage storage;
   private Map<String, Object> results;
   private List<String> calls;
   private InputServiceCore<BaseUiElement, Object> service;
   private InputServiceFluentCore fluent;

   @BeforeEach
   void setUp() {
      uiService = mock(UiServiceFluentCore.class);
      doAnswer(invocation -> {
         ((Runnable) invocation.getArgument(0)).run();
         return uiService;
      }).when(uiService).validate(any(Runnable.class));
      doAnswer(invocation -> {
         SoftAssertions softly = new SoftAssertions();
         ((Consumer<SoftAssertions>) invocation.getArgument(0)).accept(softly);
         softly.assertAll();
         return uiService;
      }).when(uiService).validate(any(Consumer.class));
      element = mock(InputUiElementCore.class);
      when(element.locator()).thenReturn("#element");
      doReturn(Key.INPUT).when(element).enumImpl();
      doReturn(Key.INPUT).when(element).componentType();
      when(element.before()).thenReturn((Consumer<Object>) ignored -> {});
      when(element.after()).thenReturn((Consumer<Object>) ignored -> {});
      storage = new Storage();
      results = new HashMap<>();
      calls = new ArrayList<>();
      service = mock(InputServiceCore.class, invocation -> {
         String method = invocation.getMethod().getName();
         calls.add(method);
         return results.containsKey(method) ? results.get(method) : RETURNS_DEFAULTS.answer(invocation);
      });
      fluent = new InputServiceFluentCore(uiService, storage, service, new Object());
   }

   @Test
   void insertsAndClearsTheInput() {
      assertSame(uiService, fluent.insert(element, "value"));
      assertSame(uiService, fluent.clear(element));
      assertEquals(List.of("insert", "clear"), calls);
      verify(service).insert(Key.INPUT, (Object) "#element", "value");
      verify(service).clear(Key.INPUT, (Object) "#element");
   }

   @Test
   void readsAndValidatesTheInputValue() {
      results.put("getValue", "value");
      assertSame(uiService, fluent.getValue(element));
      assertEquals("value", storage.sub(UI).get(Key.INPUT, Object.class));
      assertSame(uiService, fluent.validateValue(element, "value"));
      assertThrows(AssertionError.class, () -> fluent.validateValue(element, "wrong", true));
   }

   @Test
   void validatesEnabledAndDisabledStates() {
      results.put("isEnabled", true);
      assertSame(uiService, fluent.isEnabled(element));
      assertEquals(true, storage.sub(UI).get(Key.INPUT, Object.class));
      assertSame(uiService, fluent.validateIsEnabled(element));
      results.put("isEnabled", false);
      assertSame(uiService, fluent.validateIsDisabled(element, true));
      assertEquals(false, storage.sub(UI).get(Key.INPUT, Object.class));
   }

   @Test
   void readsAndValidatesTheErrorMessage() {
      results.put("getErrorMessage", "required");
      assertSame(uiService, fluent.getErrorMessage(element));
      assertSame(uiService, fluent.validateErrorMessage(element, "required", true));
      assertThrows(AssertionError.class, () -> fluent.validateErrorMessage(element, "missing"));
   }
}
