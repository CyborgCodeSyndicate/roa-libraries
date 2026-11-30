package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.list.ItemListComponentType;
import io.cyborgcode.roa.ui.components.list.ItemListServiceCore;
import io.cyborgcode.roa.ui.elements.ListUiElementCore;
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
class ListServiceFluentCoreTest {

   private enum Key implements ItemListComponentType {
      LIST;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore uiService;
   private ItemListServiceCore service;
   private ListUiElementCore element;
   private Storage storage;
   private ListServiceFluentCore fluent;
   private List<String> calls;

   @BeforeEach
   void setUp() {
      uiService = mock(UiServiceFluentCore.class);
      service = mock(ItemListServiceCore.class);
      element = mock(ListUiElementCore.class);
      storage = new Storage();
      calls = new ArrayList<>();
      when(element.locator()).thenReturn("#list");
      doReturn(Key.LIST).when(element).enumImpl();
      doReturn(Key.LIST).when(element).componentType();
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
      fluent = new ListServiceFluentCore(uiService, storage, service, new Object());
   }

   @Test
   void selectsAndDeselectsUsingElementHooks() {
      assertSame(uiService, fluent.select(element, "A", "B"));
      verify(service).select((ItemListComponentType) eq(Key.LIST), eq("#list"), eq(new String[] {"A", "B"}));
      assertEquals(List.of("before", "after"), calls);

      calls.clear();
      assertSame(uiService, fluent.deSelect(element, "A"));
      verify(service).deSelect((ItemListComponentType) eq(Key.LIST), eq("#list"), eq(new String[] {"A"}));
      assertEquals(List.of("before", "after"), calls);
   }

   @Test
   void recordsSelectionEnabledAndVisibilityResults() {
      when(service.areSelected((ItemListComponentType) eq(Key.LIST), eq("#list"), any(String[].class))).thenReturn(true);
      when(service.areEnabled((ItemListComponentType) eq(Key.LIST), eq("#list"), any(String[].class))).thenReturn(false);
      when(service.areVisible((ItemListComponentType) eq(Key.LIST), eq("#list"), any(String[].class))).thenReturn(true);

      assertSame(uiService, fluent.areSelected(element, "A"));
      assertEquals(true, storage.sub(UI).get(Key.LIST, Object.class));
      assertSame(uiService, fluent.areEnabled(element, "A"));
      assertEquals(false, storage.sub(UI).get(Key.LIST, Object.class));
      assertSame(uiService, fluent.areVisible(element, "A"));
      assertEquals(true, storage.sub(UI).get(Key.LIST, Object.class));
      assertEquals(6, calls.size());
   }

   @Test
   void validatesSelectedAndNotSelectedValuesWithHardAndSoftAssertions() {
      when(service.areSelected((ItemListComponentType) eq(Key.LIST), eq("#list"), any(String[].class))).thenReturn(true, false);

      assertSame(uiService, fluent.validateAreSelected(element, "A"));
      assertSame(uiService, fluent.validateAreNotSelected(element, true, "B"));
      verify(uiService).validate(any(Runnable.class));
      verify(uiService).validate(any(Consumer.class));
   }

   @Test
   void failedSelectionValidationRaisesAnAssertion() {
      when(service.areSelected((ItemListComponentType) eq(Key.LIST), eq("#list"), any(String[].class))).thenReturn(false);

      assertThrows(AssertionError.class, () -> fluent.validateAreSelected(element, "A"));
      assertEquals(false, storage.sub(UI).get(Key.LIST, Object.class));
   }

   @Test
   void validatesSelectedItemsAndStoresTheObservedList() {
      when(service.getSelected((ItemListComponentType) eq(Key.LIST), eq("#list"))).thenReturn(List.of("A", "B"));

      assertSame(uiService, fluent.getSelected(element));
      assertEquals(List.of("A", "B"), storage.sub(UI).get(Key.LIST, Object.class));
      assertSame(uiService, fluent.validateSelectedItems(element, "A"));
      assertSame(uiService, fluent.validateNotSelectedItems(element, true, "C"));
      assertThrows(AssertionError.class, () -> fluent.validateNotSelectedItems(element, "A"));
   }

   @Test
   void validatesAllItemsAndReportsMissingValues() {
      when(service.getAll((ItemListComponentType) eq(Key.LIST), eq("#list"))).thenReturn(List.of("A", "B"));

      assertSame(uiService, fluent.getAll(element));
      assertEquals(List.of("A", "B"), storage.sub(UI).get(Key.LIST, Object.class));
      assertSame(uiService, fluent.validateAllItems(element, true, "A"));
      assertThrows(AssertionError.class, () -> fluent.validateAllItems(element, "C"));
   }

   @Test
   void validatesEnabledAndDisabledItemsWithBothAssertionModes() {
      when(service.areEnabled((ItemListComponentType) eq(Key.LIST), eq("#list"), any(String[].class)))
            .thenReturn(true, false, true, false, true);

      assertSame(uiService, fluent.validateAreEnabled(element, "A"));
      assertSame(uiService, fluent.validateAreDisabled(element, true, "B"));
      assertSame(uiService, fluent.validateIsEnabled(element, true, "C"));
      assertSame(uiService, fluent.validateIsDisabled(element, "D"));
      assertSame(uiService, fluent.isEnabled(element, "E"));
      assertEquals(true, storage.sub(UI).get(Key.LIST, Object.class));
      assertThrows(AssertionError.class, () -> fluent.validateIsDisabled(element, true, "E"));
   }

   @Test
   void validatesVisibleAndHiddenItemsWithBothAssertionModes() {
      when(service.areVisible((ItemListComponentType) eq(Key.LIST), eq("#list"), any(String[].class)))
            .thenReturn(true, false, true, false, true);

      assertSame(uiService, fluent.validateAreVisible(element, true, "A"));
      assertSame(uiService, fluent.validateAreHidden(element, "B"));
      assertSame(uiService, fluent.validateIsVisible(element, "C"));
      assertSame(uiService, fluent.validateIsHidden(element, true, "D"));
      assertSame(uiService, fluent.isVisible(element, "E"));
      assertEquals(true, storage.sub(UI).get(Key.LIST, Object.class));
      assertThrows(AssertionError.class, () -> fluent.validateAreHidden(element, true, "E"));
   }

   @Test
   void singleItemSelectionValidationsUseTheSameSelectedState() {
      when(service.areSelected((ItemListComponentType) eq(Key.LIST), eq("#list"), any(String[].class)))
            .thenReturn(true, true, false, false);

      assertSame(uiService, fluent.isSelected(element, "A"));
      assertEquals(true, storage.sub(UI).get(Key.LIST, Object.class));
      assertSame(uiService, fluent.validateIsSelected(element, true, "A"));
      assertSame(uiService, fluent.validateIsNotSelected(element, "B"));
      assertSame(uiService, fluent.validateIsNotSelected(element, true, "B"));
   }

   @Test
   void defaultSelectedValidationEntryPointsPreserveMeaning() {
      when(service.areSelected((ItemListComponentType) eq(Key.LIST), eq("#list"), any(String[].class)))
            .thenAnswer(invocation -> invocation.getArgument(2).equals("A"));
      when(service.getSelected((ItemListComponentType) eq(Key.LIST), eq("#list"))).thenReturn(List.of("A"));
      when(service.getAll((ItemListComponentType) eq(Key.LIST), eq("#list"))).thenReturn(List.of("A", "B"));

      assertSame(uiService, fluent.validateAreSelected(element, "A"));
      assertSame(uiService, fluent.validateAreNotSelected(element, "B"));
      assertSame(uiService, fluent.validateIsSelected(element, "A"));
      assertSame(uiService, fluent.validateIsNotSelected(element, "B"));
      assertSame(uiService, fluent.validateSelectedItems(element, true, "A"));
      assertSame(uiService, fluent.validateNotSelectedItems(element, "B"));
      assertSame(uiService, fluent.validateAllItems(element, "A", "B"));
   }

   @Test
   void defaultEnabledValidationEntryPointsPreserveMeaning() {
      when(service.areEnabled((ItemListComponentType) eq(Key.LIST), eq("#list"), any(String[].class)))
            .thenAnswer(invocation -> invocation.getArgument(2).equals("A"));

      assertSame(uiService, fluent.validateAreEnabled(element, "A"));
      assertSame(uiService, fluent.validateAreDisabled(element, "B"));
      assertSame(uiService, fluent.validateIsEnabled(element, "A"));
      assertSame(uiService, fluent.validateIsDisabled(element, "B"));
   }

   @Test
   void defaultVisibleValidationEntryPointsPreserveMeaning() {
      when(service.areVisible((ItemListComponentType) eq(Key.LIST), eq("#list"), any(String[].class)))
            .thenAnswer(invocation -> invocation.getArgument(2).equals("A"));

      assertSame(uiService, fluent.validateAreVisible(element, "A"));
      assertSame(uiService, fluent.validateAreHidden(element, "B"));
      assertSame(uiService, fluent.validateIsVisible(element, "A"));
      assertSame(uiService, fluent.validateIsHidden(element, "B"));
   }
}
