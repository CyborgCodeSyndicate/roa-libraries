package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.button.ButtonServiceCore;
import io.cyborgcode.roa.ui.elements.ButtonUiElementCore;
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
class ButtonServiceFluentCoreTest {

   private enum Key implements ButtonComponentType {
      BUTTON;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore ui;
   private ButtonUiElementCore<Object, Object> element;
   private Storage storage;
   private Map<String, Object> results;
   private List<String> calls;
   private ButtonServiceCore<BaseUiElement, Object> service;
   private ButtonServiceFluentCore fluent;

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
      element = mock(ButtonUiElementCore.class);
      when(element.locator()).thenReturn("#element");
      doReturn(Key.BUTTON).when(element).enumImpl();
      doReturn(Key.BUTTON).when(element).componentType();
      when(element.before()).thenReturn((Consumer<Object>) ignored -> {});
      when(element.after()).thenReturn((Consumer<Object>) ignored -> {});
      storage = new Storage();
      results = new HashMap<>();
      calls = new ArrayList<>();
      service = mock(ButtonServiceCore.class, invocation -> {
         String method = invocation.getMethod().getName();
         calls.add(method);
         return results.containsKey(method) ? results.get(method) : RETURNS_DEFAULTS.answer(invocation);
      });
      fluent = new ButtonServiceFluentCore(ui, storage, service, new Object());
   }

   @Test
   void clicksTheButtonWithItsComponentTypeAndLocator() {
      assertSame(ui, fluent.click(element));
      assertEquals("click", calls.get(0));
      verify(service).click(Key.BUTTON, (Object) "#element");
   }

   @Test
   void validatesEnabledAndDisabledButtonStates() {
      results.put("isEnabled", true);
      assertSame(ui, fluent.isEnabled(element));
      assertEquals(true, storage.sub(UI).get(Key.BUTTON, Object.class));
      assertSame(ui, fluent.validateIsEnabled(element, true));
      results.put("isEnabled", false);
      assertSame(ui, fluent.validateIsDisabled(element));
   }

   @Test
   void validatesVisibleAndHiddenButtonStates() {
      results.put("isVisible", true);
      assertSame(ui, fluent.validateIsVisible(element));
      results.put("isVisible", false);
      assertSame(ui, fluent.validateIsHidden(element, true));
      assertThrows(AssertionError.class, () -> fluent.validateIsVisible(element));
   }

   @Test
   void buttonObservationAndOppositeAssertionModesPreserveStoredState() {
      results.put("isEnabled", true);
      assertSame(ui, fluent.validateIsEnabled(element));
      results.put("isEnabled", false);
      assertSame(ui, fluent.validateIsDisabled(element, true));
      results.put("isVisible", true);
      assertSame(ui, fluent.isVisible(element));
      assertEquals(true, storage.sub(UI).get(Key.BUTTON, Object.class));
      assertSame(ui, fluent.validateIsVisible(element, true));
      results.put("isVisible", false);
      assertSame(ui, fluent.validateIsHidden(element));
      assertEquals(false, storage.sub(UI).get(Key.BUTTON, Object.class));
   }
}
