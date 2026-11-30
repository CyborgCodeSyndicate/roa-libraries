package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.loader.LoaderComponentType;
import io.cyborgcode.roa.ui.components.loader.LoaderServiceCore;
import io.cyborgcode.roa.ui.elements.LoaderUiElementCore;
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
class LoaderServiceFluentCoreTest {

   private enum Key implements LoaderComponentType {
      LOADER;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore ui;
   private LoaderUiElementCore<Object, Object> element;
   private Storage storage;
   private Map<String, Object> results;
   private List<String> calls;
   private LoaderServiceCore<BaseUiElement, Object> service;
   private LoaderServiceFluentCore fluent;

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
      element = mock(LoaderUiElementCore.class);
      when(element.locator()).thenReturn("#element");
      doReturn(Key.LOADER).when(element).enumImpl();
      doReturn(Key.LOADER).when(element).componentType();
      when(element.before()).thenReturn((Consumer<Object>) ignored -> {});
      when(element.after()).thenReturn((Consumer<Object>) ignored -> {});
      storage = new Storage();
      results = new HashMap<>();
      calls = new ArrayList<>();
      service = mock(LoaderServiceCore.class, invocation -> {
         String method = invocation.getMethod().getName();
         calls.add(method);
         return results.containsKey(method) ? results.get(method) : RETURNS_DEFAULTS.answer(invocation);
      });
      fluent = new LoaderServiceFluentCore(ui, storage, service, new Object());
   }

   @Test
   void validatesVisibleAndHiddenLoaderStates() {
      results.put("isVisible", true);
      assertSame(ui, fluent.isVisible(element));
      assertEquals(true, storage.sub(UI).get(Key.LOADER, Object.class));
      assertSame(ui, fluent.validateIsVisible(element, true));
      results.put("isVisible", false);
      assertSame(ui, fluent.validateIsHidden(element));
      assertThrows(AssertionError.class, () -> fluent.validateIsVisible(element));
   }

   @Test
   void delegatesWaitOperationsWithTheirTimeouts() {
      assertSame(ui, fluent.waitToBeShown(element, 2));
      assertSame(ui, fluent.waitToBeRemoved(element, 3));
      assertSame(ui, fluent.waitToBeShownAndRemoved(element, 2, 3));
      assertTrue(calls.containsAll(List.of("waitToBeShown", "waitToBeRemoved", "waitToBeShownAndRemoved")));
   }
}
