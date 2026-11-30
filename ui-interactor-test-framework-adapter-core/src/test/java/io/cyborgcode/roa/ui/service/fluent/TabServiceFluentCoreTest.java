package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.tab.TabComponentType;
import io.cyborgcode.roa.ui.components.tab.TabServiceCore;
import io.cyborgcode.roa.ui.elements.TabUiElementCore;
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
class TabServiceFluentCoreTest {

   private enum Key implements TabComponentType {
      TAB;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore uiService;
   private TabUiElementCore<Object, Object> element;
   private Storage storage;
   private Map<String, Object> results;
   private List<String> calls;
   private TabServiceCore<BaseUiElement, Object> service;
   private TabServiceFluentCore fluent;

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
      element = mock(TabUiElementCore.class);
      when(element.locator()).thenReturn("#element");
      doReturn(Key.TAB).when(element).enumImpl();
      doReturn(Key.TAB).when(element).componentType();
      when(element.before()).thenReturn((Consumer<Object>) ignored -> {});
      when(element.after()).thenReturn((Consumer<Object>) ignored -> {});
      storage = new Storage();
      results = new HashMap<>();
      calls = new ArrayList<>();
      service = mock(TabServiceCore.class, invocation -> {
         String method = invocation.getMethod().getName();
         calls.add(method);
         return results.containsKey(method) ? results.get(method) : RETURNS_DEFAULTS.answer(invocation);
      });
      fluent = new TabServiceFluentCore(uiService, storage, service, new Object());
   }

   @Test
   void clicksTheTabAndValidatesEnabledState() {
      assertSame(uiService, fluent.click(element));
      assertEquals("click", calls.get(0));
      results.put("isEnabled", true);
      assertSame(uiService, fluent.validateIsEnabled(element));
      results.put("isEnabled", false);
      assertSame(uiService, fluent.validateIsDisabled(element, true));
   }

   @Test
   void validatesVisibleAndHiddenTabStates() {
      results.put("isVisible", true);
      assertSame(uiService, fluent.isVisible(element));
      assertEquals(true, storage.sub(UI).get(Key.TAB, Object.class));
      assertSame(uiService, fluent.validateIsVisible(element, true));
      results.put("isVisible", false);
      assertSame(uiService, fluent.validateIsHidden(element));
   }

   @Test
   void validatesSelectedAndNotSelectedTabStates() {
      results.put("isSelected", true);
      assertSame(uiService, fluent.validateIsSelected(element));
      results.put("isSelected", false);
      assertSame(uiService, fluent.validateIsNotSelected(element, true));
      assertThrows(AssertionError.class, () -> fluent.validateIsSelected(element));
   }

   @Test
   void tabObservationAndOppositeAssertionModesUseStoredBooleanState() {
      results.put("isEnabled", true);
      assertSame(uiService, fluent.isEnabled(element));
      assertSame(uiService, fluent.validateIsEnabled(element, true));
      results.put("isEnabled", false);
      assertSame(uiService, fluent.validateIsDisabled(element));
      results.put("isVisible", true);
      assertSame(uiService, fluent.validateIsVisible(element));
      results.put("isVisible", false);
      assertSame(uiService, fluent.validateIsHidden(element, true));
      results.put("isSelected", true);
      assertSame(uiService, fluent.isSelected(element));
      assertSame(uiService, fluent.validateIsSelected(element, true));
      results.put("isSelected", false);
      assertSame(uiService, fluent.validateIsNotSelected(element));
      assertEquals(false, storage.sub(UI).get(Key.TAB, Object.class));
   }
}
