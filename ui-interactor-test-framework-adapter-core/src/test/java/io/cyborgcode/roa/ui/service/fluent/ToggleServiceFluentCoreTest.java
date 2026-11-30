package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.toggle.ToggleComponentType;
import io.cyborgcode.roa.ui.components.toggle.ToggleServiceCore;
import io.cyborgcode.roa.ui.elements.ToggleUiElementCore;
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
class ToggleServiceFluentCoreTest {

   private enum Key implements ToggleComponentType {
      TOGGLE;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore ui;
   private ToggleUiElementCore<Object, Object> element;
   private Storage storage;
   private Map<String, Object> results;
   private List<String> calls;
   private ToggleServiceCore<BaseUiElement, Object> service;
   private ToggleServiceFluentCore fluent;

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
      element = mock(ToggleUiElementCore.class);
      when(element.locator()).thenReturn("#element");
      doReturn(Key.TOGGLE).when(element).enumImpl();
      doReturn(Key.TOGGLE).when(element).componentType();
      when(element.before()).thenReturn((Consumer<Object>) ignored -> {});
      when(element.after()).thenReturn((Consumer<Object>) ignored -> {});
      storage = new Storage();
      results = new HashMap<>();
      calls = new ArrayList<>();
      service = mock(ToggleServiceCore.class, invocation -> {
         String method = invocation.getMethod().getName();
         calls.add(method);
         return results.containsKey(method) ? results.get(method) : RETURNS_DEFAULTS.answer(invocation);
      });
      fluent = new ToggleServiceFluentCore(ui, storage, service, new Object());
   }

   @Test
   void activatesAndDeactivatesTheToggle() {
      assertSame(ui, fluent.activate(element));
      assertSame(ui, fluent.deactivate(element));
      assertEquals(List.of("activate", "deactivate"), calls);
      verify(service).activate(Key.TOGGLE, (Object) "#element");
      verify(service).deactivate(Key.TOGGLE, (Object) "#element");
   }

   @Test
   void observesAndValidatesEnabledState() {
      results.put("isEnabled", true);
      assertSame(ui, fluent.isEnabled(element));
      assertEquals(true, storage.sub(UI).get(Key.TOGGLE, Object.class));
      assertSame(ui, fluent.validateIsEnabled(element));
      results.put("isEnabled", false);
      assertSame(ui, fluent.validateIsDisabled(element, true));
   }

   @Test
   void observesAndValidatesActivationState() {
      results.put("isActivated", true);
      assertSame(ui, fluent.isActivated(element));
      assertEquals(true, storage.sub(UI).get(Key.TOGGLE, Object.class));
      assertSame(ui, fluent.validateIsActivated(element));
      results.put("isActivated", false);
      assertSame(ui, fluent.validateIsDeactivated(element, true));
   }
}
