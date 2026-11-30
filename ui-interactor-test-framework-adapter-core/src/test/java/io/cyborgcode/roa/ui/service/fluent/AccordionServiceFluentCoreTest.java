package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.accordion.AccordionServiceCore;
import io.cyborgcode.roa.ui.components.accordion.AccordionComponentType;
import io.cyborgcode.roa.ui.elements.AccordionUiElementCore;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@SuppressWarnings({"rawtypes", "unchecked"})
class AccordionServiceFluentCoreTest {

   private enum Key implements AccordionComponentType {
      ACCORDION;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore uiService;
   private AccordionServiceCore service;
   private AccordionUiElementCore element;
   private Storage storage;
   private AccordionServiceFluentCore fluent;
   private List<String> calls;

   @BeforeEach
   void setUp() {
      uiService = mock(UiServiceFluentCore.class);
      service = mock(AccordionServiceCore.class);
      element = mock(AccordionUiElementCore.class);
      storage = new Storage();
      calls = new ArrayList<>();
      when(element.locator()).thenReturn("#accordion");
      doReturn(Key.ACCORDION).when(element).enumImpl();
      doReturn(Key.ACCORDION).when(element).componentType();
      when(element.before()).thenReturn((Consumer<Object>) ignored -> calls.add("before"));
      when(element.after()).thenReturn((Consumer<Object>) ignored -> calls.add("after"));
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
      fluent = new AccordionServiceFluentCore(uiService, storage, service, new Object());
   }

   @Test
   void expandAndCollapseCallTheBackendBetweenHooks() {
      assertSame(uiService, fluent.expand(element));
      verify(service).expand((AccordionComponentType) eq(Key.ACCORDION), eq(new Object[] {"#accordion"}));
      assertEquals(List.of("before", "after"), calls);

      calls.clear();
      assertSame(uiService, fluent.collapse(element));
      verify(service).collapse((AccordionComponentType) eq(Key.ACCORDION), eq(new Object[] {"#accordion"}));
      assertEquals(List.of("before", "after"), calls);
   }

   @Test
   void validatesEnabledAndDisabledStatesAndStoresObservation() {
      when(service.areEnabled((AccordionComponentType) eq(Key.ACCORDION), (Object[]) any()))
            .thenReturn(true, false, true);

      assertSame(uiService, fluent.validateAreEnabled(element));
      assertEquals(true, storage.sub(UI).get(Key.ACCORDION, Object.class));
      assertSame(uiService, fluent.validateAreDisabled(element, true));
      assertEquals(false, storage.sub(UI).get(Key.ACCORDION, Object.class));
      assertThrows(AssertionError.class, () -> fluent.validateAreDisabled(element));
   }

   @Test
   void validatesExpandedCollapsedAndAllItemSets() {
      when(service.getExpanded((AccordionComponentType) eq(Key.ACCORDION), eq("#accordion"))).thenReturn(List.of("A"));
      when(service.getCollapsed((AccordionComponentType) eq(Key.ACCORDION), eq("#accordion"))).thenReturn(List.of("B"));
      when(service.getAll((AccordionComponentType) eq(Key.ACCORDION), eq("#accordion"))).thenReturn(List.of("A", "B"));

      assertSame(uiService, fluent.getExpanded(element));
      assertEquals(List.of("A"), storage.sub(UI).get(Key.ACCORDION, Object.class));
      assertSame(uiService, fluent.validateExpandedItems(element, true, "A"));
      assertSame(uiService, fluent.getCollapsed(element));
      assertSame(uiService, fluent.validateCollapsedItems(element, "B"));
      assertSame(uiService, fluent.getAll(element));
      assertSame(uiService, fluent.validateAllItems(element, true, "A", "B"));
      assertThrows(AssertionError.class, () -> fluent.validateExpandedItems(element, "B"));
   }

   @Test
   void observesEnabledStateAndExercisesOtherValidationModes() {
      when(service.areEnabled((AccordionComponentType) eq(Key.ACCORDION), (Object[]) any()))
            .thenReturn(true, true, false, false);
      when(service.getExpanded((AccordionComponentType) eq(Key.ACCORDION), eq("#accordion"))).thenReturn(List.of("A"));
      when(service.getCollapsed((AccordionComponentType) eq(Key.ACCORDION), eq("#accordion"))).thenReturn(List.of("B"));
      when(service.getAll((AccordionComponentType) eq(Key.ACCORDION), eq("#accordion"))).thenReturn(List.of("A", "B"));

      assertSame(uiService, fluent.areEnabled(element));
      assertEquals(true, storage.sub(UI).get(Key.ACCORDION, Object.class));
      assertSame(uiService, fluent.validateAreEnabled(element, true));
      assertSame(uiService, fluent.validateAreDisabled(element));
      assertSame(uiService, fluent.validateAreDisabled(element, true));
      assertSame(uiService, fluent.validateExpandedItems(element, "A"));
      assertSame(uiService, fluent.validateCollapsedItems(element, true, "B"));
      assertSame(uiService, fluent.validateAllItems(element, "A", "B"));
      assertThrows(AssertionError.class, () -> fluent.validateCollapsedItems(element, "C"));
   }
}
