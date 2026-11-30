package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxServiceCore;
import io.cyborgcode.roa.ui.elements.CheckboxUiElementCore;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import org.junit.jupiter.api.BeforeEach;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SuppressWarnings({"rawtypes", "unchecked"})
class CheckboxServiceFluentCoreTest {

   private enum Key implements CheckboxComponentType {
      CHECKBOX;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore ui;
   private CheckboxUiElementCore<Object, Object> element;
   private Storage storage;
   private Map<String, Object> results;
   private List<String> calls;
   private CheckboxServiceCore<BaseUiElement, Object> service;
   private CheckboxServiceFluentCore fluent;

   @BeforeEach
   void setUp() {
      ui = mock(UiServiceFluentCore.class);
      doAnswer(invocation -> {
         ((Runnable) invocation.getArgument(0)).run();
         return ui;
      }).when(ui).validate(any(Runnable.class));
      doAnswer(invocation -> {
         SoftAssertions softly = new SoftAssertions();
         ((Consumer<SoftAssertions>) invocation.getArgument(0)).accept(softly);
         softly.assertAll();
         return ui;
      }).when(ui).validate(any(Consumer.class));
      element = mock(CheckboxUiElementCore.class);
      when(element.locator()).thenReturn("#element");
      doReturn(Key.CHECKBOX).when(element).enumImpl();
      doReturn(Key.CHECKBOX).when(element).componentType();
      when(element.before()).thenReturn((Consumer<Object>) ignored -> {});
      when(element.after()).thenReturn((Consumer<Object>) ignored -> {});
      storage = new Storage();
      results = new HashMap<>();
      calls = new ArrayList<>();
      service = mock(CheckboxServiceCore.class, invocation -> {
         String method = invocation.getMethod().getName();
         calls.add(method);
         return results.containsKey(method) ? results.get(method) : RETURNS_DEFAULTS.answer(invocation);
      });
      fluent = new CheckboxServiceFluentCore(ui, storage, service, new Object());
   }

   @Test
   void selectsAndDeselectsTheCheckbox() {
      assertSame(ui, fluent.select(element));
      assertSame(ui, fluent.deSelect(element));
      assertEquals(List.of("select", "deSelect"), calls);
   }

   @Test
   void observesAndValidatesSelectionState() {
      results.put("areSelected", true);
      assertSame(ui, fluent.isSelected(element));
      assertEquals(true, storage.sub(UI).get(Key.CHECKBOX, Object.class));
      assertSame(ui, fluent.validateIsSelected(element, true));
      results.put("areSelected", false);
      assertThrows(AssertionError.class, () -> fluent.validateIsSelected(element));
   }

   @Test
   void readsSelectedAndAllCheckboxValues() {
      results.put("areEnabled", true);
      assertSame(ui, fluent.validateIsEnabled(element));
      results.put("getSelected", List.of("A"));
      results.put("getAll", List.of("A", "B"));
      assertSame(ui, fluent.getSelected(element));
      assertEquals(List.of("A"), storage.sub(UI).get(Key.CHECKBOX, Object.class));
      assertSame(ui, fluent.getAll(element));
      assertEquals(List.of("A", "B"), storage.sub(UI).get(Key.CHECKBOX, Object.class));
   }

   @Test
   void checkboxObservesGroupStatesAndUsesHardEnabledValidation() {
      results.put("areSelected", true);
      assertSame(ui, fluent.areSelected(element));
      assertEquals(true, storage.sub(UI).get(Key.CHECKBOX, Object.class));
      assertSame(ui, fluent.validateIsSelected(element));
      results.put("areEnabled", true);
      assertSame(ui, fluent.isEnabled(element));
      assertSame(ui, fluent.areEnabled(element));
      assertSame(ui, fluent.validateIsEnabled(element, true));
      results.put("areEnabled", false);
      assertThrows(AssertionError.class, () -> fluent.validateIsEnabled(element));
   }
}
