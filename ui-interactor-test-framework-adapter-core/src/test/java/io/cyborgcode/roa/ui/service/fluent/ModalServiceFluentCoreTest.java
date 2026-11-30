package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.modal.ModalComponentType;
import io.cyborgcode.roa.ui.components.modal.ModalServiceCore;
import io.cyborgcode.roa.ui.elements.ModalUiElementCore;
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
class ModalServiceFluentCoreTest {

   private enum Key implements ModalComponentType {
      MODAL;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore uiService;
   private ModalUiElementCore<Object, Object> element;
   private Storage storage;
   private Map<String, Object> results;
   private List<String> calls;
   private ModalServiceCore<BaseUiElement, Object> service;
   private ModalServiceFluentCore fluent;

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
      element = mock(ModalUiElementCore.class);
      when(element.locator()).thenReturn("#element");
      doReturn(Key.MODAL).when(element).enumImpl();
      doReturn(Key.MODAL).when(element).componentType();
      when(element.before()).thenReturn((Consumer<Object>) ignored -> {});
      when(element.after()).thenReturn((Consumer<Object>) ignored -> {});
      storage = new Storage();
      results = new HashMap<>();
      calls = new ArrayList<>();
      service = mock(ModalServiceCore.class, invocation -> {
         String method = invocation.getMethod().getName();
         calls.add(method);
         return results.containsKey(method) ? results.get(method) : RETURNS_DEFAULTS.answer(invocation);
      });
      fluent = new ModalServiceFluentCore(uiService, storage, service, new Object());
   }

   @Test
   void validatesOpenedAndClosedStates() {
      results.put("isOpened", true);
      assertSame(uiService, fluent.isOpened(element));
      assertEquals(true, storage.sub(UI).get(Key.MODAL, Object.class));
      assertSame(uiService, fluent.validateIsOpened(element, true));
      results.put("isOpened", false);
      assertSame(uiService, fluent.validateIsClosed(element));
      assertThrows(AssertionError.class, () -> fluent.validateIsOpened(element));
   }

   @Test
   void readsAndValidatesModalText() {
      results.put("getTitle", "Title");
      results.put("getContentTitle", "Content");
      results.put("getBodyText", "Body");
      assertSame(uiService, fluent.getTitle(element));
      assertSame(uiService, fluent.validateTitle(element, "Title"));
      assertSame(uiService, fluent.getContentTitle(element));
      assertSame(uiService, fluent.validateContentTitle(element, true, "Content"));
      assertSame(uiService, fluent.getBodyText(element));
      assertSame(uiService, fluent.validateBodyText(element, "Body"));
      assertThrows(AssertionError.class, () -> fluent.validateBodyText(element, true, "Wrong"));
   }

   @Test
   void clicksAndClosesTheModal() {
      assertSame(uiService, fluent.click(element));
      assertSame(uiService, fluent.close(element));
      assertTrue(calls.containsAll(List.of("clickButton", "close")));
   }
}
