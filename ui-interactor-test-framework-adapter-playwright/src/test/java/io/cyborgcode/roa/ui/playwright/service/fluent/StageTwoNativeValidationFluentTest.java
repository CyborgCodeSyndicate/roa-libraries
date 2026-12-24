package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.elements.UiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.components.select.SelectComponentType;
import io.cyborgcode.roa.ui.playwright.components.select.Select;
import io.cyborgcode.roa.ui.playwright.components.select.SelectServiceImpl;
import io.cyborgcode.roa.ui.playwright.elements.SelectUiElement;
import io.cyborgcode.roa.ui.components.list.ItemListComponentType;
import io.cyborgcode.roa.ui.playwright.components.list.ItemList;
import io.cyborgcode.roa.ui.playwright.components.list.ItemListServiceImpl;
import io.cyborgcode.roa.ui.playwright.elements.ListUiElement;
import io.cyborgcode.roa.ui.components.accordion.AccordionComponentType;
import io.cyborgcode.roa.ui.playwright.components.accordion.Accordion;
import io.cyborgcode.roa.ui.playwright.components.accordion.AccordionServiceImpl;
import io.cyborgcode.roa.ui.playwright.elements.AccordionUiElement;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.playwright.components.radio.Radio;
import io.cyborgcode.roa.ui.playwright.components.radio.RadioServiceImpl;
import io.cyborgcode.roa.ui.playwright.elements.RadioUiElement;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.MockedStatic;
import org.mockito.stubbing.Stubber;
import org.mockito.verification.VerificationMode;

import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class StageTwoNativeValidationFluentTest {

   private static final String[] VALUES = {"A", "B", "A"};
   private static final List<String> OBSERVED = List.of("B", "C", "A", "C");
   private final Page firstPage = mock(Page.class);
   private final Page page = mock(Page.class);
   private final PwBy selector = PwBy.css("#container");
   private final UiServiceFluent<?> owner = mock(UiServiceFluent.class);
   private final UiConfig config = mock(UiConfig.class);
   private final Storage storage = new Storage();
   private final SoftAssertions softly = new SoftAssertions();
   private final Locator target = mock(Locator.class);
   private final LocatorAssertions assertions = mock(LocatorAssertions.class);
   private final List<String> hooks = new ArrayList<>();
   private MockedStatic<UiConfigHolder> configuration;
   private MockedStatic<ComponentFactory> factory;
   private MockedStatic<PlaywrightAssertions> nativeAssertions;
   private final Select select = mock(Select.class, CALLS_REAL_METHODS);
   private final SelectUiElement selectElement = mock(SelectUiElement.class);
   private SelectServiceFluent<UiServiceFluent<?>> selects;
   private final ItemList list = mock(ItemList.class, CALLS_REAL_METHODS);
   private final ListUiElement listElement = mock(ListUiElement.class);
   private ListServiceFluent<UiServiceFluent<?>> lists;
   private final Accordion accordion = mock(Accordion.class, CALLS_REAL_METHODS);
   private final AccordionUiElement accordionElement = mock(AccordionUiElement.class);
   private AccordionServiceFluent<UiServiceFluent<?>> accordions;
   private final Radio radio = mock(Radio.class, CALLS_REAL_METHODS);
   private final RadioUiElement radioElement = mock(RadioUiElement.class);
   private RadioServiceFluent<UiServiceFluent<?>> radios;

   @BeforeEach
   void setUp() {
      configuration = mockStatic(UiConfigHolder.class);
      configuration.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
      when(config.validationRetryEnabled()).thenReturn(true);
      when(config.validationTimeout()).thenReturn(240L);
      factory = mockStatic(ComponentFactory.class);
      nativeAssertions = mockStatic(PlaywrightAssertions.class);
      nativeAssertions.when(() -> PlaywrightAssertions.assertThat(target)).thenReturn(assertions);
      factory.when(() -> ComponentFactory.getSelectComponent(Key.SELECT, page)).thenReturn(select);
      SelectServiceImpl selectService = new SelectServiceImpl(firstPage);
      selectService.useDriver(() -> page);
      selects = new SelectServiceFluent<>(owner, storage, selectService, () -> page);
      configureElement(selectElement, Key.SELECT);
      factory.when(() -> ComponentFactory.getListComponent(Key.LIST, page)).thenReturn(list);
      ItemListServiceImpl listService = new ItemListServiceImpl(firstPage);
      listService.useDriver(() -> page);
      lists = new ListServiceFluent<>(owner, storage, listService, () -> page);
      configureElement(listElement, Key.LIST);
      factory.when(() -> ComponentFactory.getAccordionComponent(Key.ACCORDION, page)).thenReturn(accordion);
      AccordionServiceImpl accordionService = new AccordionServiceImpl(firstPage);
      accordionService.useDriver(() -> page);
      accordions = new AccordionServiceFluent<>(owner, storage, accordionService, () -> page);
      configureElement(accordionElement, Key.ACCORDION);
      factory.when(() -> ComponentFactory.getRadioComponent(Key.RADIO, page)).thenReturn(radio);
      RadioServiceImpl radioService = new RadioServiceImpl(firstPage);
      radioService.useDriver(() -> page);
      radios = new RadioServiceFluent<>(owner, storage, radioService, () -> page);
      configureElement(radioElement, Key.RADIO);
      doAnswer(invocation -> {
         invocation.getArgument(0, Runnable.class).run();
         return owner;
      }).when(owner).validate(any(Runnable.class));
      doAnswer(invocation -> {
         Consumer<SoftAssertions> check = invocation.getArgument(0);
         check.accept(softly);
         return owner;
      }).when(owner).validate(org.mockito.ArgumentMatchers.<Consumer<SoftAssertions>>any());
   }

   @AfterEach
   void closeMocks() {
      nativeAssertions.close();
      factory.close();
      configuration.close();
   }

   @ParameterizedTest
   @EnumSource(Operation.class)
   void nativeSuccessUsesOneAssertionAndStoresTheCorrectValue(Operation operation) {
      configureTarget(operation);
      stubGetter(operation, doAnswer(invocation -> {
         assertEquals(List.of("before", "locator", "assertion"), hooks);
         hooks.add("read");
         return operation.observed;
      }));
      doAnswer(invocation -> {
         hooks.add("assertion");
         return null;
      }).when(assertions).hasCount(anyInt(), any(LocatorAssertions.HasCountOptions.class));

      assertSame(owner, validate(operation, false, OBSERVED.size()));
      assertEquals(operation.observed, stored(operation));
      assertEquals(operation.collection ? List.of("before", "locator", "assertion", "read", "after")
            : List.of("before", "locator", "assertion", "after"), hooks);
      hooks.clear();
      assertSame(owner, validate(operation, true, OBSERVED.size()));
      assertEquals(operation.observed, stored(operation));
      assertEquals(operation.collection ? List.of("before", "locator", "assertion", "read", "after")
            : List.of("before", "locator", "assertion", "after"), hooks);
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      verifyGetter(operation, operation.collection ? times(2) : never());
      verify(target, times(2)).count();
      verify(assertions, times(2)).hasCount(eq(operation == Operation.SELECT_COUNT ? OBSERVED.size() : 1),
            argThat(options -> options.timeout == 240));
      verifyNoMoreInteractions(target, assertions);
   }

   @ParameterizedTest
   @EnumSource(Operation.class)
   void ordinaryFailureKeepsAssertionOutcomeAndStoresTheLaterObservation(Operation operation) {
      configureTarget(operation);
      stubGetter(operation, doReturn(operation.observed));
      AssertionError mismatch = new AssertionError("native mismatch");
      doThrow(mismatch).when(assertions).hasCount(anyInt(), any(LocatorAssertions.HasCountOptions.class));

      assertSame(mismatch, assertThrows(AssertionError.class, () -> validate(operation, false, 4)));
      assertEquals(operation.observed, stored(operation));
      assertSame(owner, validate(operation, true, 4));
      assertEquals(operation.observed, stored(operation));
      assertEquals(1, softly.assertionErrorsCollected().size());
      verifyGetter(operation, times(2));
      verify(assertions, times(2)).hasCount(eq(operation == Operation.SELECT_COUNT ? 4 : 1),
            argThat(options -> options.timeout == 240));
      assertEquals(List.of("before", "locator", "after", "before", "locator", "after"), hooks);
   }

   @ParameterizedTest
   @EnumSource(value = Operation.class, names = {
         "SELECT_AVAILABLE", "SELECT_COUNT", "SELECT_SELECTED", "LIST_SELECTED_ITEMS", "LIST_ALL",
         "ACCORDION_EXPANDED", "ACCORDION_COLLAPSED", "ACCORDION_ALL", "RADIO_ALL"
   })
   void nativeCollectionValidationsAppendObservationsToQuestHistory(Operation operation) {
      configureTarget(operation);
      List<String> previous = List.of("previous", "previous");
      List<String> second = List.of("A", "B", "B", "A");
      List<String> hardMismatchValues = List.of("A", "A");
      List<String> softMismatchValues = List.of("C", "B", "C");
      Storage uiStorage = storage.sub(UI);
      uiStorage.put(operation.key, previous);
      stubGetter(operation, doReturn(OBSERVED, second, hardMismatchValues, softMismatchValues));

      assertSame(owner, validate(operation, false, 4));
      assertSame(owner, validate(operation, true, 4));
      assertEquals(List.of(previous, OBSERVED, second), uiStorage.getData().get(operation.key));

      AssertionError hardMismatch = new AssertionError("hard native mismatch");
      AssertionError softMismatch = new AssertionError("soft native mismatch");
      doThrow(hardMismatch, softMismatch).when(assertions).hasCount(anyInt(), any(LocatorAssertions.HasCountOptions.class));

      assertSame(hardMismatch, assertThrows(AssertionError.class, () -> validate(operation, false, 4)));
      assertEquals(List.of(previous, OBSERVED, second, hardMismatchValues), uiStorage.getData().get(operation.key));

      assertSame(owner, validate(operation, true, 4));
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertEquals(List.of(previous, OBSERVED, second, hardMismatchValues, softMismatchValues),
            uiStorage.getData().get(operation.key));
      verifyGetter(operation, times(4));
   }

   @ParameterizedTest
   @EnumSource(Operation.class)
   void disabledRetriesUseOriginalComparisonAndGetter(Operation operation) {
      when(config.validationRetryEnabled()).thenReturn(false);
      stubGetter(operation, doReturn(operation.observed));
      assertSame(owner, validate(operation, false, 4));
      assertSame(owner, validate(operation, true, 4));
      assertEquals(operation.observed, stored(operation));
      verifyGetter(operation, times(2));
      verifyNoInteractions(target, assertions);
      verify(config, never()).validationTimeout();
   }

   @ParameterizedTest
   @EnumSource(Operation.class)
   void disabledRetriesRetainExactComparisonAndStoreMismatch(Operation operation) {
      when(config.validationRetryEnabled()).thenReturn(false);
      Object actual = operation.collection ? List.of("AA", "B") : operation == Operation.RADIO_SELECTED ? "AA" : false;
      stubGetter(operation, doReturn(actual));
      assertThrows(AssertionError.class, () -> validate(operation, false, 4));
      assertSame(owner, validate(operation, true, 4));
      assertEquals(actual, stored(operation));
      assertEquals(1, softly.assertionErrorsCollected().size());
      verifyGetter(operation, times(2));
      verifyNoInteractions(target, assertions);
   }

   @ParameterizedTest
   @EnumSource(Operation.class)
   void unsupportedNativeCapabilityFailsBeforeSoftAssertion(Operation operation) {
      storage.sub(UI).put(operation.key, "stale");
      assertThrows(UnsupportedOperationException.class, () -> validate(operation, true, 4));
      assertFalse(storage.sub(UI).getData().containsKey(operation.key));
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      verifyGetter(operation, never());
      verifyNoInteractions(assertions);
      assertEquals(List.of("before", "locator", "after"), hooks);
   }

   @Test
   void zeroCountUsesNativeCountAndStoresEmptyCollection() {
      configureTarget(Operation.SELECT_COUNT);
      doReturn(List.of()).when(select).getAvailableOptions(selector);
      assertSame(owner, validate(Operation.SELECT_COUNT, true, 0));
      verify(assertions).hasCount(eq(0), argThat(options -> options.timeout == 240));
      assertEquals(List.of(), stored(Operation.SELECT_COUNT));
   }

   @Test
   void zeroCountCanRequirePresentEmptyContainerUsingCustomPreparation() {
      Runnable presenceAndEmpty = mock(Runnable.class);
      doReturn(presenceAndEmpty).when(select).prepareAvailableOptionsCountValidation(selector, 0,
            Duration.ofMillis(240));
      doReturn(List.of()).when(select).getAvailableOptions(selector);

      assertSame(owner, validate(Operation.SELECT_COUNT, false, 0));
      verify(presenceAndEmpty).run();
      verify(select, never()).availableOptionsCountValidationTarget(selector);
      verifyNoInteractions(target, assertions);
      assertEquals(List.of(), stored(Operation.SELECT_COUNT));
   }

   @Test
   void laterCollectionObservationIsStoredEvenWhenItNoLongerMatches() {
      configureTarget(Operation.SELECT_AVAILABLE);
      List<String> changed = List.of("C", "C");
      doReturn(changed).when(select).getAvailableOptions(selector);

      assertSame(owner, validate(Operation.SELECT_AVAILABLE, false, 4));
      assertEquals(changed, stored(Operation.SELECT_AVAILABLE));
      verify(select).getAvailableOptions(selector);
   }

   @Test
   void countExecutionDiagnosticClearsStorageWithoutReadingActual() {
      configureTarget(Operation.SELECT_AVAILABLE);
      storage.sub(UI).put(Key.SELECT, OBSERVED);
      var error = PlaywrightAssertionFailureFixture.failure("Locator expected to have count\n"
            + "Error: invalid selector", 1, null);
      // Preserve the simulated Playwright stack; Mockito doThrow rewrites it.
      doAnswer(invocation -> { throw error; }).when(assertions)
            .hasCount(anyInt(), any(LocatorAssertions.HasCountOptions.class));

      assertSame(error, assertThrows(AssertionError.class,
            () -> validate(Operation.SELECT_AVAILABLE, false, 4)));
      verify(select, never()).getAvailableOptions(selector);
      assertFalse(storage.sub(UI).getData().containsKey(Key.SELECT));
   }

   @Test
   void getterFailureAfterSuccessfulNativeAssertionPropagatesEvenInSoftMode() {
      configureTarget(Operation.SELECT_AVAILABLE);
      AssertionError retrieval = new AssertionError("cannot read options");
      doThrow(retrieval).when(select).getAvailableOptions(selector);
      storage.sub(UI).put(Key.SELECT, OBSERVED);
      assertSame(retrieval, assertThrows(AssertionError.class,
            () -> validate(Operation.SELECT_AVAILABLE, true, 4)));
      assertFalse(storage.sub(UI).getData().containsKey(Key.SELECT));
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      assertEquals(List.of("before", "locator", "after"), hooks);
   }

   @Test
   void retrievalFailureAfterMismatchPreservesOriginalAssertion() {
      configureTarget(Operation.SELECT_AVAILABLE);
      IllegalStateException retrieval = new IllegalStateException("cannot read options");
      doThrow(retrieval).when(select).getAvailableOptions(selector);
      AssertionError mismatch = new AssertionError("native mismatch");
      doThrow(mismatch).when(assertions).hasCount(anyInt(), any(LocatorAssertions.HasCountOptions.class));
      storage.sub(UI).put(Key.SELECT, OBSERVED);
      assertSame(mismatch, assertThrows(AssertionError.class,
            () -> validate(Operation.SELECT_AVAILABLE, false, 4)));
      assertArrayEquals(new Throwable[]{retrieval}, mismatch.getSuppressed());
      assertFalse(storage.sub(UI).getData().containsKey(Key.SELECT));
   }

   @Test
   void accordionDisabledRemainsRegularWhenRetriesAreEnabled() {
      doReturn(false).when(accordion).areEnabled(selector);
      assertSame(owner, accordions.validateAreDisabled(accordionElement));
      assertSame(owner, accordions.validateAreDisabled(accordionElement, true));
      assertEquals(false, storage.sub(UI).get(Key.ACCORDION, Boolean.class));
      verify(accordion, times(2)).areEnabled(selector);
      verifyNoInteractions(target, assertions);
      verify(config, never()).validationTimeout();
   }

   @Test
   void emptyStringIsAnExactNativeMembershipValue() {
      doReturn(PwElement.of(target)).when(select).availableOptionsValidationTarget(selector, "");
      doReturn(List.of("", "A")).when(select).getAvailableOptions(selector);

      assertSame(owner, selects.validateAvailableOptions(selectElement, ""));
      verify(assertions).hasCount(eq(1), argThat(options -> options.timeout == 240));
      assertEquals(List.of("", "A"), stored(Operation.SELECT_AVAILABLE));
   }

   @Test
   void missingRadioSelectionRetainsTheNativeMismatchAndStoresNull() {
      configureTarget(Operation.RADIO_SELECTED);
      doReturn(null).when(radio).getSelected(selector);
      AssertionError mismatch = new AssertionError("no selected radio");
      doThrow(mismatch).when(assertions).hasCount(anyInt(), any(LocatorAssertions.HasCountOptions.class));

      assertSame(mismatch, assertThrows(AssertionError.class, () -> radios.validateSelected(radioElement, "A")));
      assertTrue(storage.sub(UI).getData().containsKey(Key.RADIO));
      assertNull(stored(Operation.RADIO_SELECTED));
      verify(radio).getSelected(selector);
   }

   @Test
   void inputEdgeCasesUseRegularValidation() {
      doReturn(List.of("A")).when(select).getAvailableOptions(selector);
      doReturn(null).when(radio).getSelected(selector);
      assertSame(owner, selects.validateAvailableOptions(selectElement));
      assertThrows(AssertionError.class, () -> selects.validateAvailableOptions(selectElement, -1));
      assertThrows(AssertionError.class, () -> selects.validateAvailableOptions(selectElement, (String) null));
      assertThrows(NullPointerException.class, () -> selects.validateAvailableOptions(selectElement, (String[]) null));
      assertSame(owner, radios.validateSelected(radioElement, null));
      verifyNoInteractions(target, assertions);
      verify(config, never()).validationTimeout();
   }

   private void configureElement(UiElementCore<PwBy, Page> element, Key key) {
      doReturn(key).when(element).componentType();
      doReturn(key).when(element).enumImpl();
      when(element.before()).thenReturn(actual -> {
         assertSame(page, actual);
         hooks.add("before");
      });
      when(element.locator()).thenAnswer(ignored -> {
         hooks.add("locator");
         return selector;
      });
      when(element.after()).thenReturn(actual -> {
         assertSame(page, actual);
         hooks.add("after");
      });
   }

   private Object stored(Operation operation) {
      return storage.sub(UI).get(operation.key, Object.class);
   }

   private void configureTarget(Operation operation) {
      switch (operation) {
         case SELECT_AVAILABLE -> doReturn(PwElement.of(target)).when(select).availableOptionsValidationTarget(selector, VALUES);
         case SELECT_COUNT -> doReturn(PwElement.of(target)).when(select).availableOptionsCountValidationTarget(selector);
         case SELECT_SELECTED -> doReturn(PwElement.of(target)).when(select).selectedOptionsValidationTarget(selector, VALUES);
         case LIST_SELECTED_ITEMS -> doReturn(PwElement.of(target)).when(list).selectedItemsValidationTarget(selector, VALUES);
         case LIST_ALL -> doReturn(PwElement.of(target)).when(list).allItemsValidationTarget(selector, VALUES);
         case LIST_SELECTED -> doReturn(PwElement.of(target)).when(list).allSelectedValidationTarget(selector, VALUES);
         case LIST_ENABLED -> doReturn(PwElement.of(target)).when(list).allEnabledValidationTarget(selector, VALUES);
         case LIST_VISIBLE -> doReturn(PwElement.of(target)).when(list).allVisibleValidationTarget(selector, VALUES);
         case ACCORDION_EXPANDED -> doReturn(PwElement.of(target)).when(accordion).expandedItemsValidationTarget(selector, VALUES);
         case ACCORDION_COLLAPSED -> doReturn(PwElement.of(target)).when(accordion).collapsedItemsValidationTarget(selector, VALUES);
         case ACCORDION_ALL -> doReturn(PwElement.of(target)).when(accordion).allItemsValidationTarget(selector, VALUES);
         case ACCORDION_ENABLED -> doReturn(PwElement.of(target)).when(accordion).allEnabledValidationTarget(selector);
         case RADIO_ALL -> doReturn(PwElement.of(target)).when(radio).allRadioInputsValidationTarget(selector, VALUES);
         case RADIO_SELECTED -> doReturn(PwElement.of(target)).when(radio).selectedValueValidationTarget(selector, "A");
      }
   }

   private void stubGetter(Operation operation, Stubber answer) {
      switch (operation) {
         case SELECT_AVAILABLE -> answer.when(select).getAvailableOptions(selector);
         case SELECT_COUNT -> answer.when(select).getAvailableOptions(selector);
         case SELECT_SELECTED -> answer.when(select).getSelectedOptions(selector);
         case LIST_SELECTED_ITEMS -> answer.when(list).getSelected(selector);
         case LIST_ALL -> answer.when(list).getAll(selector);
         case LIST_SELECTED -> answer.when(list).areSelected(selector, VALUES);
         case LIST_ENABLED -> answer.when(list).areEnabled(selector, VALUES);
         case LIST_VISIBLE -> answer.when(list).areVisible(selector, VALUES);
         case ACCORDION_EXPANDED -> answer.when(accordion).getExpanded(selector);
         case ACCORDION_COLLAPSED -> answer.when(accordion).getCollapsed(selector);
         case ACCORDION_ALL -> answer.when(accordion).getAll(selector);
         case ACCORDION_ENABLED -> answer.when(accordion).areEnabled(selector);
         case RADIO_ALL -> answer.when(radio).getAll(selector);
         case RADIO_SELECTED -> answer.when(radio).getSelected(selector);
      }
   }

   private void verifyGetter(Operation operation, VerificationMode mode) {
      switch (operation) {
         case SELECT_AVAILABLE -> verify(select, mode).getAvailableOptions(selector);
         case SELECT_COUNT -> verify(select, mode).getAvailableOptions(selector);
         case SELECT_SELECTED -> verify(select, mode).getSelectedOptions(selector);
         case LIST_SELECTED_ITEMS -> verify(list, mode).getSelected(selector);
         case LIST_ALL -> verify(list, mode).getAll(selector);
         case LIST_SELECTED -> verify(list, mode).areSelected(selector, VALUES);
         case LIST_ENABLED -> verify(list, mode).areEnabled(selector, VALUES);
         case LIST_VISIBLE -> verify(list, mode).areVisible(selector, VALUES);
         case ACCORDION_EXPANDED -> verify(accordion, mode).getExpanded(selector);
         case ACCORDION_COLLAPSED -> verify(accordion, mode).getCollapsed(selector);
         case ACCORDION_ALL -> verify(accordion, mode).getAll(selector);
         case ACCORDION_ENABLED -> verify(accordion, mode).areEnabled(selector);
         case RADIO_ALL -> verify(radio, mode).getAll(selector);
         case RADIO_SELECTED -> verify(radio, mode).getSelected(selector);
      }
   }

   private UiServiceFluent<?> validate(Operation operation, boolean soft, int count) {
      return switch (operation) {
         case SELECT_AVAILABLE -> soft ? selects.validateAvailableOptions(selectElement, soft, VALUES)
               : selects.validateAvailableOptions(selectElement, VALUES);
         case SELECT_COUNT -> soft ? selects.validateAvailableOptions(selectElement, soft, count)
               : selects.validateAvailableOptions(selectElement, count);
         case SELECT_SELECTED -> soft ? selects.validateSelectedOptions(selectElement, soft, VALUES)
               : selects.validateSelectedOptions(selectElement, VALUES);
         case LIST_SELECTED_ITEMS -> soft ? lists.validateSelectedItems(listElement, soft, VALUES)
               : lists.validateSelectedItems(listElement, VALUES);
         case LIST_ALL -> soft ? lists.validateAllItems(listElement, soft, VALUES)
               : lists.validateAllItems(listElement, VALUES);
         case LIST_SELECTED -> soft ? lists.validateAreSelected(listElement, soft, VALUES)
               : lists.validateAreSelected(listElement, VALUES);
         case LIST_ENABLED -> soft ? lists.validateAreEnabled(listElement, soft, VALUES)
               : lists.validateAreEnabled(listElement, VALUES);
         case LIST_VISIBLE -> soft ? lists.validateAreVisible(listElement, soft, VALUES)
               : lists.validateAreVisible(listElement, VALUES);
         case ACCORDION_EXPANDED -> soft ? accordions.validateExpandedItems(accordionElement, soft, VALUES)
               : accordions.validateExpandedItems(accordionElement, VALUES);
         case ACCORDION_COLLAPSED -> soft ? accordions.validateCollapsedItems(accordionElement, soft, VALUES)
               : accordions.validateCollapsedItems(accordionElement, VALUES);
         case ACCORDION_ALL -> soft ? accordions.validateAllItems(accordionElement, soft, VALUES)
               : accordions.validateAllItems(accordionElement, VALUES);
         case ACCORDION_ENABLED -> soft ? accordions.validateAreEnabled(accordionElement, soft)
               : accordions.validateAreEnabled(accordionElement);
         case RADIO_ALL -> soft ? radios.validateAllRadioInputs(radioElement, soft, VALUES)
               : radios.validateAllRadioInputs(radioElement, VALUES);
         case RADIO_SELECTED -> soft ? radios.validateSelected(radioElement, "A", soft)
               : radios.validateSelected(radioElement, "A");
      };
   }

   private enum Key implements SelectComponentType, ItemListComponentType, AccordionComponentType, RadioComponentType {
      SELECT, LIST, ACCORDION, RADIO;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private enum Operation {
      SELECT_AVAILABLE(Key.SELECT, OBSERVED, true),
      SELECT_COUNT(Key.SELECT, OBSERVED, true),
      SELECT_SELECTED(Key.SELECT, OBSERVED, true),
      LIST_SELECTED_ITEMS(Key.LIST, OBSERVED, true),
      LIST_ALL(Key.LIST, OBSERVED, true),
      LIST_SELECTED(Key.LIST, true, false),
      LIST_ENABLED(Key.LIST, true, false),
      LIST_VISIBLE(Key.LIST, true, false),
      ACCORDION_EXPANDED(Key.ACCORDION, OBSERVED, true),
      ACCORDION_COLLAPSED(Key.ACCORDION, OBSERVED, true),
      ACCORDION_ALL(Key.ACCORDION, OBSERVED, true),
      ACCORDION_ENABLED(Key.ACCORDION, true, false),
      RADIO_ALL(Key.RADIO, OBSERVED, true),
      RADIO_SELECTED(Key.RADIO, "A", false);

      private final Key key;
      private final Object observed;
      private final boolean collection;

      Operation(Key key, Object observed, boolean collection) {
         this.key = key;
         this.observed = observed;
         this.collection = collection;
      }
   }
}
