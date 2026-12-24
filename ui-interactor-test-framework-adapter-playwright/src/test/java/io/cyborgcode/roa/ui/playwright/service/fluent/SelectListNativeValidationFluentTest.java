package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.cyborgcode.roa.framework.assertion.CustomSoftAssertion;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.list.ItemListComponentType;
import io.cyborgcode.roa.ui.components.list.ItemListServiceCore;
import io.cyborgcode.roa.ui.components.select.SelectComponentType;
import io.cyborgcode.roa.ui.components.select.SelectServiceCore;
import io.cyborgcode.roa.ui.elements.UiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.base.NativeValidation;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import io.cyborgcode.roa.ui.playwright.components.list.ItemList;
import io.cyborgcode.roa.ui.playwright.components.list.ItemListServiceImpl;
import io.cyborgcode.roa.ui.playwright.components.select.Select;
import io.cyborgcode.roa.ui.playwright.components.select.SelectServiceImpl;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.playwright.elements.ListUiElement;
import io.cyborgcode.roa.ui.playwright.elements.SelectUiElement;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.MockedStatic;
import org.mockito.verification.VerificationMode;
import org.mockito.stubbing.Answer;

import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class SelectListNativeValidationFluentTest {

   private static final String VALUE = "A";
   private static final Duration TIMEOUT = Duration.ofMillis(240);
   private final UiServiceFluent<?> owner = mock(UiServiceFluent.class);
   private final Page firstPage = mock(Page.class);
   private final Page secondPage = mock(Page.class);
   private final AtomicReference<Page> activePage = new AtomicReference<>(firstPage);
   private final Storage storage = new Storage();
   private final UiConfig config = mock(UiConfig.class);
   private final CustomSoftAssertion softly = new CustomSoftAssertion();
   private final PwBy selector = PwBy.css("#container");
   private final Locator target = mock(Locator.class);
   private final PwElement wrappedTarget = PwElement.of(PwElement.of(target));
   private final LocatorAssertions assertions = mock(LocatorAssertions.class);
   private final Select select = mock(Select.class, CALLS_REAL_METHODS);
   private final ItemList list = mock(ItemList.class, CALLS_REAL_METHODS);
   private final SelectUiElement selectElement = mock(SelectUiElement.class);
   private final ListUiElement listElement = mock(ListUiElement.class);
   private final List<String> calls = new ArrayList<>();
   private MockedStatic<UiConfigHolder> configuration;
   private MockedStatic<PlaywrightAssertions> nativeAssertions;
   private MockedStatic<ComponentFactory> factory;
   private SelectServiceFluent<UiServiceFluent<?>> selects;
   private ListServiceFluent<UiServiceFluent<?>> lists;

   @BeforeEach
   void setUp() {
      configuration = mockStatic(UiConfigHolder.class);
      configuration.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
      when(config.validationRetryEnabled()).thenReturn(true);
      when(config.validationTimeout()).thenReturn(TIMEOUT.toMillis());
      nativeAssertions = mockStatic(PlaywrightAssertions.class);
      nativeAssertions.when(() -> PlaywrightAssertions.assertThat(target)).thenReturn(assertions);
      doAnswer(ignored -> resolveTarget()).when(select).validationTarget(selector, VALUE);
      doAnswer(ignored -> resolveTarget()).when(list).validationTarget(selector, VALUE);
      factory = mockStatic(ComponentFactory.class);
      factory.when(() -> ComponentFactory.getSelectComponent(Key.SELECT, firstPage)).thenReturn(select);
      factory.when(() -> ComponentFactory.getListComponent(Key.LIST, firstPage)).thenReturn(list);
      SelectServiceImpl selectService = new SelectServiceImpl(firstPage);
      ItemListServiceImpl listService = new ItemListServiceImpl(firstPage);
      selectService.useDriver(activePage::get);
      listService.useDriver(activePage::get);
      selects = new SelectServiceFluent<>(owner, storage, selectService, activePage::get);
      lists = new ListServiceFluent<>(owner, storage, listService, activePage::get);
      configureElement(selectElement, Key.SELECT);
      configureElement(listElement, Key.LIST);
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
      factory.close();
      nativeAssertions.close();
      configuration.close();
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void nativeIndividualOverloadsUseTheResolvedTargetAndStoreConfirmedState(State state) {
      if (state == State.LIST_SELECTED || state == State.LIST_NOT_SELECTED) {
         configureSelectionAssertion(state.expected);
      }
      storage.sub(UI).put(state.key, !state.expected);
      assertSame(owner, validateIndividual(state, false));
      assertEquals(state.expected, stored(state.key));
      storage.sub(UI).put(state.key, !state.expected);
      assertSame(owner, validateIndividual(state, true));
      assertEquals(state.expected, stored(state.key));
      var validationOrder = inOrder(owner);
      validationOrder.verify(owner).validate(any(Runnable.class));
      validationOrder.verify(owner).validate(org.mockito.ArgumentMatchers.<Consumer<SoftAssertions>>any());
      verifyAssertion(state, times(2));
      verify(target, times(2)).count();
      verifyNoMoreInteractions(target, assertions);
      verifyRegularGetter(state, never(), VALUE);
      assertEquals(List.of("before", "locator", "target", "after", "before", "locator", "target", "after"), calls);
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @ParameterizedTest
   @EnumSource(value = State.class, names = "^LIST_.*", mode = EnumSource.Mode.MATCH_ANY)
   void pluralWithOneItemUsesTheSameNativeAssertion(State state) {
      if (state == State.LIST_SELECTED || state == State.LIST_NOT_SELECTED) {
         configureSelectionAssertion(state.expected);
      }
      storage.sub(UI).put(Key.LIST, !state.expected);
      assertSame(owner, validatePlural(state, false, VALUE));
      assertEquals(state.expected, stored(Key.LIST));
      storage.sub(UI).put(Key.LIST, !state.expected);
      assertSame(owner, validatePlural(state, true, VALUE));
      assertEquals(state.expected, stored(Key.LIST));
      var validationOrder = inOrder(owner);
      validationOrder.verify(owner).validate(any(Runnable.class));
      validationOrder.verify(owner).validate(org.mockito.ArgumentMatchers.<Consumer<SoftAssertions>>any());
      verifyAssertion(state, times(2));
      verifyRegularGetter(state, never(), VALUE);
      verify(target, times(2)).count();
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void regularModeUsesTheOriginalGetterAndStoresObservedStateEvenOnFailure(State state) {
      when(config.validationRetryEnabled()).thenReturn(false);
      when(config.validationTimeout()).thenReturn(0L);
      stubRegularGetter(state, !state.expected, VALUE);

      assertThrows(AssertionError.class, () -> validateIndividual(state, false));
      assertEquals(!state.expected, stored(state.key));
      assertSame(owner, validateIndividual(state, true));
      assertEquals(!state.expected, stored(state.key));
      verifyRegularGetter(state, times(2), VALUE);
      verify(config, never()).validationTimeout();
      verifyNoInteractions(target, assertions);
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertEquals(List.of("before", "locator", "after", "before", "locator", "after"), calls);
   }

   @ParameterizedTest
   @EnumSource(value = State.class, names = "^LIST_.*", mode = EnumSource.Mode.MATCH_ANY)
   void ineligiblePluralInputsUseRegularAggregateGetter(State state) {
      when(config.validationTimeout()).thenReturn(0L);
      String[][] inputs = state.expected
            ? new String[][]{{}, {null}, null}
            : new String[][]{{"A", "B"}, {"A", "A"}, {}, {null}, null};
      for (String[] values : inputs) {
         clearInvocations(list);
         stubRegularGetter(state, state.expected, values);
         assertSame(owner, validatePlural(state, false, values));
         assertEquals(state.expected, stored(Key.LIST));
         assertSame(owner, validatePlural(state, true, values));
         verifyRegularGetter(state, times(2), values);
         var invocations = mockingDetails(list).getInvocations();
         assertEquals(2, invocations.size());
         invocations.forEach(invocation -> assertArrayEquals(values, (String[]) invocation.getRawArguments()[1]));
      }
      verify(config, never()).validationTimeout();
      verifyNoInteractions(target, assertions);
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @Test
   void oneItemPluralUsesRegularGetterWhenRetriesAreDisabled() {
      when(config.validationRetryEnabled()).thenReturn(false);
      doReturn(false).when(list).areSelected(selector, VALUE);
      assertSame(owner, lists.validateAreNotSelected(listElement, VALUE));
      assertSame(owner, lists.validateAreNotSelected(listElement, true, VALUE));
      assertEquals(false, stored(Key.LIST));
      verify(list, times(2)).areSelected(selector, VALUE);
      verifyNoInteractions(target, assertions);
   }

   @Test
   void scalarNullInputsUseTheExistingGetters() {
      doReturn(true).when(select).isOptionVisible(selector, null);
      doReturn(false).when(list).areEnabled(selector, (String) null);
      assertSame(owner, selects.validateIsOptionVisible(selectElement, null));
      assertSame(owner, lists.validateIsDisabled(listElement, (String) null));
      assertEquals(true, stored(Key.SELECT));
      assertEquals(false, stored(Key.LIST));
      verify(select).isOptionVisible(selector, null);
      verify(list).areEnabled(selector, (String) null);
      verify(config, never()).validationTimeout();
      verifyNoInteractions(target, assertions);
   }

   @Test
   void collectionValidationsKeepTheirComparisonsAndStoreCompleteObservedValues() {
      when(config.validationRetryEnabled()).thenReturn(false);
      List<String> available = List.of("B", "C", "A", "C");
      List<String> selected = List.of("B", "A", "B");
      doReturn(available).when(select).getAvailableOptions(selector);
      doReturn(selected).when(select).getSelectedOptions(selector);
      doReturn(selected).when(list).getSelected(selector);
      doReturn(available).when(list).getAll(selector);

      assertSame(owner, selects.validateAvailableOptions(selectElement, "A", "B", "A"));
      assertEquals(available, stored(Key.SELECT));
      assertSame(owner, selects.validateAvailableOptions(selectElement, true, 4));
      assertEquals(available, stored(Key.SELECT));
      assertThrows(AssertionError.class, () -> selects.validateAvailableOptions(selectElement, 2));
      assertEquals(available, stored(Key.SELECT));
      assertSame(owner, selects.validateSelectedOptions(selectElement, "A"));
      assertEquals(selected, stored(Key.SELECT));
      assertSame(owner, lists.validateSelectedItems(listElement, "A", "A"));
      assertEquals(selected, stored(Key.LIST));
      assertSame(owner, lists.validateNotSelectedItems(listElement, true, "C", "D"));
      assertEquals(selected, stored(Key.LIST));
      assertThrows(AssertionError.class, () -> lists.validateNotSelectedItems(listElement, "A"));
      assertEquals(selected, stored(Key.LIST));
      assertThrows(IllegalArgumentException.class, () -> lists.validateNotSelectedItems(listElement));
      assertEquals(selected, stored(Key.LIST));
      assertSame(owner, lists.validateAllItems(listElement, true, "A", "B"));
      assertEquals(available, stored(Key.LIST));
      assertSame(owner, lists.validateAllItems(listElement));
      assertEquals(available, stored(Key.LIST));
      verify(config, never()).validationTimeout();
      verifyNoInteractions(target, assertions);
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void individualNativeAssertionFailuresRespectAssertionModeAndStoreObservedValue(State state) {
      assertNativeFailureStoresObservedValue(state, () -> validateIndividual(state, false),
            () -> validateIndividual(state, true));
   }

   @ParameterizedTest
   @EnumSource(value = State.class, names = "^LIST_.*", mode = EnumSource.Mode.MATCH_ANY)
   void singleItemPluralNativeAssertionFailuresRespectAssertionModeAndStoreObservedValue(State state) {
      assertNativeFailureStoresObservedValue(state, () -> validatePlural(state, false, VALUE),
            () -> validatePlural(state, true, VALUE));
   }

   @Test
   void nativeSelectorErrorsSkipOptionAndSingleItemListGetters() {
      var optionError = PlaywrightAssertionFailureFixture.failure("Locator expected to be enabled\n"
            + "Error: strict mode violation: option resolved to 2 elements:\nExpected: true\nReceived: null", true, null);
      stubNativeAssertionFailure(State.SELECT_ENABLED, optionError);
      stubRegularGetter(State.SELECT_ENABLED, false, VALUE);
      stubRegularGetter(State.LIST_ENABLED, false, VALUE);
      storage.sub(UI).put(Key.SELECT, true);
      storage.sub(UI).put(Key.LIST, true);

      assertSame(optionError, assertThrows(AssertionError.class, () -> validateIndividual(State.SELECT_ENABLED, false)));
      assertNull(stored(Key.SELECT));
      assertEquals(true, stored(Key.LIST));

      var listError = PlaywrightAssertionFailureFixture.failure("Locator expected to be enabled\n"
            + "Error: strict mode violation: item resolved to 2 elements:\nExpected: true\nReceived: null", true, null);
      stubNativeAssertionFailure(State.LIST_ENABLED, listError);
      assertSame(owner, validatePlural(State.LIST_ENABLED, true, VALUE));
      assertNull(stored(Key.LIST));
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertTrue(softly.assertionErrorsCollected().get(0).getMessage().contains(listError.getMessage()));
      verifyRegularGetter(State.SELECT_ENABLED, never(), VALUE);
      verifyRegularGetter(State.LIST_ENABLED, never(), VALUE);
      verifyAssertion(State.SELECT_ENABLED, times(2));
      verify(target, times(2)).count();
      assertEquals(List.of("before", "locator", "target", "after", "before", "locator", "target", "after"), calls);
   }

   @Test
   void optionAndItemGetterErrorsClearOnlyTheirOwnResults() {
      AssertionError failure = new AssertionError("native assertion timed out");
      IllegalStateException optionFailure = new IllegalStateException("option disappeared");
      IllegalStateException itemFailure = new IllegalStateException("item disappeared");
      stubNativeAssertionFailure(State.SELECT_ENABLED, failure);
      doThrow(optionFailure).when(select).isOptionEnabled(selector, VALUE);
      doThrow(itemFailure).when(list).areEnabled(selector, VALUE);
      storage.sub(UI).put(Key.SELECT, true);
      storage.sub(UI).put(Key.LIST, true);

      assertSame(failure, assertThrows(AssertionError.class, () -> validateIndividual(State.SELECT_ENABLED, false)));
      assertArrayEquals(new Throwable[]{optionFailure}, failure.getSuppressed());
      assertNull(stored(Key.SELECT));
      assertEquals(true, stored(Key.LIST));

      AssertionError listFailure = new AssertionError("list assertion timed out");
      stubNativeAssertionFailure(State.LIST_ENABLED, listFailure);
      assertSame(owner, validatePlural(State.LIST_ENABLED, true, VALUE));
      assertNull(stored(Key.LIST));
      assertArrayEquals(new Throwable[]{itemFailure}, listFailure.getSuppressed());
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertTrue(softly.assertionErrorsCollected().get(0).getMessage().contains(listFailure.getMessage()));
      verifyRegularGetter(State.SELECT_ENABLED, times(1), VALUE);
      verifyRegularGetter(State.LIST_ENABLED, times(1), VALUE);
      verifyAssertion(State.SELECT_ENABLED, times(2));
      assertEquals(List.of("before", "locator", "target", "after", "before", "locator", "target", "after"), calls);
   }

   @Test
   void preflightAndUnsupportedSelectionFailuresPropagateInSoftModeAndClearStorage() {
      storage.sub(UI).put(Key.SELECT, true);
      storage.sub(UI).put(Key.LIST, true);
      doThrow(new IllegalArgumentException("invalid selector")).when(target).count();
      assertThrows(IllegalArgumentException.class, () -> selects.validateIsOptionHidden(selectElement, VALUE, true));
      assertNull(stored(Key.SELECT));
      assertThrows(UnsupportedOperationException.class, () -> lists.validateIsSelected(listElement, true, VALUE));
      assertNull(stored(Key.LIST));
      verifyNoInteractions(assertions);
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      assertEquals(List.of("before", "locator", "target", "after", "before", "locator", "after"), calls);
   }

   @Test
   void invalidTimeoutAndIncompatibleCoreServicesFailBeforeHooksAndRetainStorage() {
      storage.sub(UI).put(Key.SELECT, "previous select");
      storage.sub(UI).put(Key.LIST, "previous list");
      when(config.validationTimeout()).thenReturn(0L);
      assertThrows(IllegalArgumentException.class, () -> selects.validateIsOptionVisible(selectElement, VALUE));
      assertThrows(IllegalArgumentException.class, () -> lists.validateAreEnabled(listElement, VALUE));
      when(config.validationTimeout()).thenReturn(TIMEOUT.toMillis());
      SelectServiceCore<PwElement, PwBy> coreSelect = mock(SelectServiceCore.class);
      ItemListServiceCore<PwElement, PwBy> coreList = mock(ItemListServiceCore.class);
      var unsupportedSelect = new SelectServiceFluent<>(owner, storage, coreSelect, firstPage);
      var unsupportedList = new ListServiceFluent<>(owner, storage, coreList, firstPage);
      assertThrows(IllegalStateException.class, () -> unsupportedSelect.validateIsOptionEnabled(selectElement, VALUE));
      assertThrows(IllegalStateException.class, () -> unsupportedList.validateIsVisible(listElement, VALUE));
      assertEquals("previous select", stored(Key.SELECT));
      assertEquals("previous list", stored(Key.LIST));
      assertTrue(calls.isEmpty());
      verifyNoInteractions(target, assertions);
   }

   @Test
   void visibilityCanUseIndependentTargetsAndServicesFollowActivePage() {
      Locator secondTarget = mock(Locator.class);
      LocatorAssertions secondAssertions = mock(LocatorAssertions.class);
      Select secondSelect = mock(Select.class, CALLS_REAL_METHODS);
      ItemList secondList = mock(ItemList.class, CALLS_REAL_METHODS);
      nativeAssertions.when(() -> PlaywrightAssertions.assertThat(secondTarget)).thenReturn(secondAssertions);
      doReturn(PwElement.of(secondTarget)).when(secondSelect).visibilityValidationTarget(selector, VALUE);
      doReturn(PwElement.of(secondTarget)).when(secondList).visibilityValidationTarget(selector, VALUE);
      factory.when(() -> ComponentFactory.getSelectComponent(Key.SELECT, secondPage)).thenReturn(secondSelect);
      factory.when(() -> ComponentFactory.getListComponent(Key.LIST, secondPage)).thenReturn(secondList);
      assertSame(owner, selects.validateIsOptionEnabled(selectElement, VALUE));
      assertSame(owner, lists.validateIsEnabled(listElement, VALUE));
      activePage.set(secondPage);
      assertSame(owner, selects.validateIsOptionHidden(selectElement, VALUE));
      assertSame(owner, lists.validateIsHidden(listElement, VALUE));
      verify(secondAssertions, times(2)).isHidden(argThat(options -> options.timeout == 240));
      verify(secondTarget, times(2)).count();
      verify(secondSelect, never()).validationTarget(selector, VALUE);
      verify(secondList, never()).validationTarget(selector, VALUE);
      verify(assertions, times(2)).isEnabled(argThat(options -> options.timeout == 240));
      factory.verify(() -> ComponentFactory.getSelectComponent(Key.SELECT, secondPage), times(1));
      factory.verify(() -> ComponentFactory.getListComponent(Key.LIST, secondPage), times(1));
   }

   private void configureElement(UiElementCore<PwBy, Page> element, Key key) {
      doReturn(key).when(element).componentType();
      doReturn(key).when(element).enumImpl();
      when(element.before()).thenReturn(page -> {
         assertSame(activePage.get(), page);
         calls.add("before");
      });
      when(element.locator()).thenAnswer(ignored -> {
         assertEquals("before", calls.get(calls.size() - 1));
         calls.add("locator");
         return selector;
      });
      when(element.after()).thenReturn(page -> {
         assertSame(activePage.get(), page);
         calls.add("after");
      });
   }

   private PwElement resolveTarget() {
      assertEquals("locator", calls.get(calls.size() - 1));
      calls.add("target");
      return wrappedTarget;
   }

   private void configureSelectionAssertion(boolean expected) {
      doAnswer(invocation -> NativeValidation.prepare(selector, TIMEOUT, ignored -> list.validationTarget(selector, VALUE),
            "selection target", (locator, milliseconds) -> PlaywrightAssertions.assertThat(locator)
                  .hasAttribute("aria-selected", Boolean.toString(expected),
                        new LocatorAssertions.HasAttributeOptions().setTimeout(milliseconds))))
            .when(list).prepareSelectedValidation(selector, VALUE, expected, TIMEOUT);
   }

   private void assertNativeFailureStoresObservedValue(State state, Supplier<UiServiceFluent<?>> hardValidation,
                                                      Supplier<UiServiceFluent<?>> softValidation) {
      AssertionError failure = new AssertionError("native assertion timed out");
      stubNativeAssertionFailure(state, failure);
      stubRegularGetter(state, !state.expected, VALUE);
      Key otherKey = state.key == Key.SELECT ? Key.LIST : Key.SELECT;
      storage.sub(UI).put(otherKey, "unrelated result");

      storage.sub(UI).put(state.key, state.expected);
      storage.sub(UI).put(state.key, !state.expected);
      assertSame(failure, assertThrows(AssertionError.class, hardValidation::get));
      assertEquals(!state.expected, stored(state.key));
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      assertEquals("unrelated result", stored(otherKey));

      storage.sub(UI).put(state.key, state.expected);
      storage.sub(UI).put(state.key, !state.expected);
      assertSame(owner, softValidation.get());
      assertEquals(!state.expected, stored(state.key));
      assertEquals("unrelated result", stored(otherKey));
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertTrue(softly.assertionErrorsCollected().get(0).getMessage().contains(failure.getMessage()));

      assertEquals(List.of(state.expected, !state.expected, !state.expected,
            state.expected, !state.expected, !state.expected), storage.sub(UI).getData().get(state.key));
      verifyAssertion(state, times(2));
      verify(target, times(2)).count();
      verifyRegularGetter(state, times(2), VALUE);
      assertEquals(List.of("before", "locator", "target", "after", "before", "locator", "target", "after"), calls);
   }

   private void stubNativeAssertionFailure(State state, AssertionError failure) {
      // Mockito doThrow rewrites the exception stack trace. Preserve the supplied native origin.
      Answer<Void> throwOriginal = invocation -> { throw failure; };
      switch (state) {
         case SELECT_VISIBLE, LIST_VISIBLE -> doAnswer(throwOriginal).when(assertions).isVisible(any());
         case SELECT_HIDDEN, LIST_HIDDEN -> doAnswer(throwOriginal).when(assertions).isHidden(any());
         case SELECT_ENABLED, LIST_ENABLED -> doAnswer(throwOriginal).when(assertions).isEnabled(any());
         case SELECT_DISABLED, LIST_DISABLED -> doAnswer(throwOriginal).when(assertions).isDisabled(any());
         case LIST_SELECTED, LIST_NOT_SELECTED -> {
            configureSelectionAssertion(state.expected);
            doAnswer(throwOriginal).when(assertions).hasAttribute(eq("aria-selected"), eq(Boolean.toString(state.expected)), any());
         }
      }
   }

   private Object stored(Key key) {
      return storage.sub(UI).get(key, Object.class);
   }

   private UiServiceFluent<?> validateIndividual(State state, boolean soft) {
      return switch (state) {
         case SELECT_VISIBLE -> soft ? selects.validateIsOptionVisible(selectElement, VALUE, true)
               : selects.validateIsOptionVisible(selectElement, VALUE);
         case SELECT_HIDDEN -> soft ? selects.validateIsOptionHidden(selectElement, VALUE, true)
               : selects.validateIsOptionHidden(selectElement, VALUE);
         case SELECT_ENABLED -> soft ? selects.validateIsOptionEnabled(selectElement, VALUE, true)
               : selects.validateIsOptionEnabled(selectElement, VALUE);
         case SELECT_DISABLED -> soft ? selects.validateIsOptionDisabled(selectElement, VALUE, true)
               : selects.validateIsOptionDisabled(selectElement, VALUE);
         case LIST_SELECTED -> soft ? lists.validateIsSelected(listElement, true, VALUE)
               : lists.validateIsSelected(listElement, VALUE);
         case LIST_NOT_SELECTED -> soft ? lists.validateIsNotSelected(listElement, true, VALUE)
               : lists.validateIsNotSelected(listElement, VALUE);
         case LIST_ENABLED -> soft ? lists.validateIsEnabled(listElement, true, VALUE)
               : lists.validateIsEnabled(listElement, VALUE);
         case LIST_DISABLED -> soft ? lists.validateIsDisabled(listElement, true, VALUE)
               : lists.validateIsDisabled(listElement, VALUE);
         case LIST_VISIBLE -> soft ? lists.validateIsVisible(listElement, true, VALUE)
               : lists.validateIsVisible(listElement, VALUE);
         case LIST_HIDDEN -> soft ? lists.validateIsHidden(listElement, true, VALUE)
               : lists.validateIsHidden(listElement, VALUE);
      };
   }

   private UiServiceFluent<?> validatePlural(State state, boolean soft, String... values) {
      return switch (state) {
         case LIST_SELECTED -> soft ? lists.validateAreSelected(listElement, true, values)
               : lists.validateAreSelected(listElement, values);
         case LIST_NOT_SELECTED -> soft ? lists.validateAreNotSelected(listElement, true, values)
               : lists.validateAreNotSelected(listElement, values);
         case LIST_ENABLED -> soft ? lists.validateAreEnabled(listElement, true, values)
               : lists.validateAreEnabled(listElement, values);
         case LIST_DISABLED -> soft ? lists.validateAreDisabled(listElement, true, values)
               : lists.validateAreDisabled(listElement, values);
         case LIST_VISIBLE -> soft ? lists.validateAreVisible(listElement, true, values)
               : lists.validateAreVisible(listElement, values);
         case LIST_HIDDEN -> soft ? lists.validateAreHidden(listElement, true, values)
               : lists.validateAreHidden(listElement, values);
         default -> throw new IllegalArgumentException("Not a List state: " + state);
      };
   }

   private void verifyAssertion(State state, VerificationMode mode) {
      switch (state) {
         case SELECT_VISIBLE, LIST_VISIBLE -> verify(assertions, mode).isVisible(argThat(options -> options.timeout == 240));
         case SELECT_HIDDEN, LIST_HIDDEN -> verify(assertions, mode).isHidden(argThat(options -> options.timeout == 240));
         case SELECT_ENABLED, LIST_ENABLED -> verify(assertions, mode).isEnabled(argThat(options -> options.timeout == 240));
         case SELECT_DISABLED, LIST_DISABLED -> verify(assertions, mode).isDisabled(argThat(options -> options.timeout == 240));
         case LIST_SELECTED, LIST_NOT_SELECTED -> verify(assertions, mode).hasAttribute(eq("aria-selected"),
               eq(Boolean.toString(state.expected)), argThat(options -> options.timeout == 240));
      }
   }

   private void stubRegularGetter(State state, boolean observed, String... values) {
      switch (state) {
         case SELECT_VISIBLE, SELECT_HIDDEN -> doReturn(observed).when(select).isOptionVisible(selector, values[0]);
         case SELECT_ENABLED, SELECT_DISABLED -> doReturn(observed).when(select).isOptionEnabled(selector, values[0]);
         case LIST_SELECTED, LIST_NOT_SELECTED -> doReturn(observed).when(list).areSelected(selector, values);
         case LIST_ENABLED, LIST_DISABLED -> doReturn(observed).when(list).areEnabled(selector, values);
         case LIST_VISIBLE, LIST_HIDDEN -> doReturn(observed).when(list).areVisible(selector, values);
      }
   }

   private void verifyRegularGetter(State state, VerificationMode mode, String... values) {
      switch (state) {
         case SELECT_VISIBLE, SELECT_HIDDEN -> verify(select, mode).isOptionVisible(selector, values[0]);
         case SELECT_ENABLED, SELECT_DISABLED -> verify(select, mode).isOptionEnabled(selector, values[0]);
         case LIST_SELECTED, LIST_NOT_SELECTED -> verify(list, mode).areSelected(selector, values);
         case LIST_ENABLED, LIST_DISABLED -> verify(list, mode).areEnabled(selector, values);
         case LIST_VISIBLE, LIST_HIDDEN -> verify(list, mode).areVisible(selector, values);
      }
   }

   private enum Key implements SelectComponentType, ItemListComponentType {
      SELECT, LIST;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private enum State {
      SELECT_VISIBLE(Key.SELECT, true), SELECT_HIDDEN(Key.SELECT, false),
      SELECT_ENABLED(Key.SELECT, true), SELECT_DISABLED(Key.SELECT, false),
      LIST_SELECTED(Key.LIST, true), LIST_NOT_SELECTED(Key.LIST, false),
      LIST_ENABLED(Key.LIST, true), LIST_DISABLED(Key.LIST, false),
      LIST_VISIBLE(Key.LIST, true), LIST_HIDDEN(Key.LIST, false);

      private final Key key;
      private final boolean expected;

      State(Key key, boolean expected) {
         this.key = key;
         this.expected = expected;
      }
   }
}
