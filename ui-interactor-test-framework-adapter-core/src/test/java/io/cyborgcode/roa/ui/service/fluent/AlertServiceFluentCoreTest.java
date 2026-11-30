package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.alert.AlertComponentType;
import io.cyborgcode.roa.ui.components.alert.AlertServiceCore;
import io.cyborgcode.roa.ui.elements.AlertUiElementCore;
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
class AlertServiceFluentCoreTest {

   private enum Key implements AlertComponentType {
      ALERT;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore ui;
   private AlertUiElementCore<Object, Object> element;
   private Storage storage;
   private Map<String, Object> results;
   private List<String> calls;
   private AlertServiceCore<BaseUiElement, Object> service;
   private AlertServiceFluentCore fluent;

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
      element = mock(AlertUiElementCore.class);
      when(element.locator()).thenReturn("#element");
      doReturn(Key.ALERT).when(element).enumImpl();
      doReturn(Key.ALERT).when(element).componentType();
      when(element.before()).thenReturn((Consumer<Object>) ignored -> {});
      when(element.after()).thenReturn((Consumer<Object>) ignored -> {});
      storage = new Storage();
      results = new HashMap<>();
      calls = new ArrayList<>();
      service = mock(AlertServiceCore.class, invocation -> {
         String method = invocation.getMethod().getName();
         calls.add(method);
         return results.containsKey(method) ? results.get(method) : RETURNS_DEFAULTS.answer(invocation);
      });
      fluent = new AlertServiceFluentCore(ui, storage, service, new Object());
   }

   @Test
   void readsAndValidatesAlertText() {
      results.put("getValue", "saved");
      assertSame(ui, fluent.getValue(element));
      assertEquals("saved", storage.sub(UI).get(Key.ALERT, Object.class));
      assertSame(ui, fluent.validateValue(element, "saved", true));
      assertThrows(AssertionError.class, () -> fluent.validateValue(element, "failed"));
   }

   @Test
   void validatesVisibleAndHiddenAlertStates() {
      results.put("isVisible", true);
      assertSame(ui, fluent.isVisible(element));
      assertEquals(true, storage.sub(UI).get(Key.ALERT, Object.class));
      assertSame(ui, fluent.validateIsVisible(element));
      results.put("isVisible", false);
      assertSame(ui, fluent.validateIsHidden(element, true));
      assertEquals(false, storage.sub(UI).get(Key.ALERT, Object.class));
   }
}
