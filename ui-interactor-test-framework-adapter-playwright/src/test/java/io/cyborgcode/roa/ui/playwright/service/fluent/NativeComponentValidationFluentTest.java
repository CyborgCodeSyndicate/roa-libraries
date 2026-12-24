package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.cyborgcode.roa.framework.assertion.CustomSoftAssertion;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.components.loader.LoaderComponentType;
import io.cyborgcode.roa.ui.elements.UiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.checkbox.Checkbox;
import io.cyborgcode.roa.ui.playwright.components.checkbox.CheckboxServiceImpl;
import io.cyborgcode.roa.ui.playwright.components.input.Input;
import io.cyborgcode.roa.ui.playwright.components.input.InputServiceImpl;
import io.cyborgcode.roa.ui.playwright.components.loader.Loader;
import io.cyborgcode.roa.ui.playwright.components.loader.LoaderServiceImpl;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.playwright.elements.CheckboxUiElement;
import io.cyborgcode.roa.ui.playwright.elements.InputUiElement;
import io.cyborgcode.roa.ui.playwright.elements.LoaderUiElement;
import io.cyborgcode.roa.ui.service.fluent.CheckboxServiceFluentCore;
import io.cyborgcode.roa.ui.service.fluent.InputServiceFluentCore;
import io.cyborgcode.roa.ui.service.fluent.LoaderServiceFluentCore;
import io.qameta.allure.Allure;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.mockito.stubbing.Answer;
import org.opentest4j.AssertionFailedError;

import static io.cyborgcode.roa.ui.playwright.service.fluent.PlaywrightAssertionFailureFixture.failure;
import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NativeComponentValidationFluentTest {

   private static final String VALUE = "  Ada  ";
   private static final String MESSAGE = "Required\n field";
   private final UiServiceFluent<?> owner = mock(UiServiceFluent.class);
   private final Page page = mock(Page.class);
   private final AtomicReference<Page> activePage = new AtomicReference<>(page);
   private final Storage storage = new Storage();
   private final CustomSoftAssertion softly = new CustomSoftAssertion();
   private final UiConfig config = mock(UiConfig.class);
   private final PwBy selector = PwBy.css("#container");
   private final Locator target = mock(Locator.class);
   private final Locator messageTarget = mock(Locator.class);
   private final LocatorAssertions assertions = mock(LocatorAssertions.class);
   private final LocatorAssertions messageAssertions = mock(LocatorAssertions.class);
   private final AtomicInteger before = new AtomicInteger();
   private final AtomicInteger after = new AtomicInteger();

   private final Loader loader = mock(Loader.class, CALLS_REAL_METHODS);
   private final Checkbox checkbox = mock(Checkbox.class, CALLS_REAL_METHODS);
   private final Input input = mock(Input.class, CALLS_REAL_METHODS);
   private final LoaderUiElement loaderElement = mock(LoaderUiElement.class);
   private final CheckboxUiElement checkboxElement = mock(CheckboxUiElement.class);
   private final InputUiElement inputElement = mock(InputUiElement.class);
   private final LoaderServiceImpl loaderService = new LoaderServiceImpl(page) {
      @Override
      protected Loader createComponent(LoaderComponentType type) {
         return loader;
      }
   };
   private final CheckboxServiceImpl checkboxService = new CheckboxServiceImpl(page) {
      @Override
      protected Checkbox createComponent(CheckboxComponentType type) {
         return checkbox;
      }
   };
   private final InputServiceImpl inputService = new InputServiceImpl(page) {
      @Override
      protected Input createComponent(InputComponentType type) {
         return input;
      }
   };
   // The normal facade exposes these shared-core types for Loader and Checkbox.
   private final LoaderServiceFluentCore<UiServiceFluent<?>, PwBy, Page, PwElement> loaders =
         new LoaderServiceFluent<>(owner, storage, loaderService, activePage::get);
   private final CheckboxServiceFluentCore<UiServiceFluent<?>, PwBy, Page, PwElement> checkboxes =
         new CheckboxServiceFluent<>(owner, storage, checkboxService, activePage::get);
   private final InputServiceFluentCore<UiServiceFluent<?>, PwBy, Page, PwElement> inputs =
         new InputServiceFluent<>(owner, storage, inputService, activePage::get);

   private MockedStatic<UiConfigHolder> configuration;
   private MockedStatic<PlaywrightAssertions> nativeAssertions;

   @BeforeEach
   void setUp() {
      configuration = mockStatic(UiConfigHolder.class);
      configuration.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
      when(config.validationRetryEnabled()).thenReturn(true);
      when(config.validationTimeout()).thenReturn(240L);
      nativeAssertions = mockStatic(PlaywrightAssertions.class);
      nativeAssertions.when(() -> PlaywrightAssertions.assertThat(target)).thenReturn(assertions);
      nativeAssertions.when(() -> PlaywrightAssertions.assertThat(messageTarget)).thenReturn(messageAssertions);
      when(target.count()).thenReturn(1);
      when(messageTarget.count()).thenReturn(1);
      // Nested wrappers must be unwrapped for Playwright's native assertions.
      PwElement wrapped = PwElement.of(PwElement.of(target));
      doReturn(wrapped).when(loader).validationTarget(selector);
      doReturn(wrapped).when(checkbox).validationTarget(selector);
      doReturn(wrapped).when(input).validationTarget(selector);
      doReturn(PwElement.of(messageTarget)).when(input).errorMessageValidationTarget(selector);
      configureElement(loaderElement);
      configureElement(checkboxElement);
      configureElement(inputElement);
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
      configuration.close();
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void bothOverloadsPrepareTheCorrectNativeAssertionAndStoreConfirmedResults(State state) {
      assertNull(stored(state));
      assertSame(owner, validate(state, false));
      assertEquals(state.expected, stored(state));
      storage.sub(UI).put(Key.FIELD, state.opposite);
      assertSame(owner, validate(state, true));
      assertEquals(state.expected, stored(state));
      verifyNativeAssertion(state, 2);
      verify(nativeTarget(state), times(2)).count();
      verifyNoMoreInteractions(target, messageTarget, assertions, messageAssertions);
      verify(element(state), times(2)).locator();
      verifyTargetResolution(state, 2);
      verifyNoStateRead(state);
      assertEquals(2, before.get());
      assertEquals(2, after.get());
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void hardAndSoftNativeMismatchesStoreObservedResults(State state) {
      AssertionError failure = new AssertionError("native timeout");
      stubAssertionFailure(state, failure);
      stubRegularResult(state, state.opposite);
      storage.sub(UI).put(Key.OTHER, true);
      storage.sub(UI).put(Key.FIELD, state.opposite);
      assertSame(failure, assertThrows(AssertionError.class, () -> validate(state, false)));
      assertEquals(state.opposite, stored(state));
      storage.sub(UI).put(Key.FIELD, state.expected);
      assertSame(owner, validate(state, true));
      assertEquals(state.opposite, stored(state));
      assertEquals(java.util.List.of(state.opposite, state.opposite, state.expected, state.opposite),
            storage.sub(UI).getAllByClass(Key.FIELD, state.expected.getClass()));
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertEquals(true, storage.sub(UI).get(Key.OTHER, Boolean.class));
      assertEquals(2, after.get());
      verifyStateRead(state, 2);
      verify(element(state), times(2)).locator();
      assertEquals(2, before.get());
      verifyNativeAssertion(state, 2);
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void lateMatchingGetterValueDoesNotChangeFailedAssertion(State state) {
      AssertionError failure = new AssertionError("native timeout");
      stubAssertionFailure(state, failure);
      stubRegularResult(state, state.expected);

      assertSame(failure, assertThrows(AssertionError.class, () -> validate(state, false)));
      assertEquals(state.expected, stored(state));
      assertSame(owner, validate(state, true));
      assertEquals(state.expected, stored(state));
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertTrue(softly.assertionErrorsCollected().get(0).getMessage().contains(failure.getMessage()));
      verifyStateRead(state, 2);
      verifyNativeAssertion(state, 2);
      assertEquals(2, before.get());
      assertEquals(2, after.get());
   }

   @ParameterizedTest
   @ValueSource(ints = {1, 2})
   void nativeStrictnessErrorClearsStorageEvenIfTheGetterCouldReturnAValue(int preflightCount) {
      when(target.count()).thenReturn(preflightCount);
      AssertionFailedError error = failure("Locator expected to be visible\n"
            + "Error: strict mode violation: locator('#container') resolved to 2 elements:\n"
            + "    1) <div>First</div>\n    2) <div>Second</div>\n\n"
            + "Expected: true\nReceived: null\n\nCall log:\nwaiting for locator('#container')", true, null);
      stubAssertionFailure(State.LOADER_VISIBLE, error);
      stubRegularResult(State.LOADER_VISIBLE, true);
      storage.sub(UI).put(Key.FIELD, false);
      storage.sub(UI).put(Key.FIELD, true);
      storage.sub(UI).put(Key.OTHER, "keep");
      AtomicReference<AssertionError> collected = new AtomicReference<>();
      softly.addAfterAssertionErrorCollected(collected::set);

      assertSame(error, assertThrows(AssertionError.class, () -> validate(State.LOADER_VISIBLE, false)));
      assertFalse(storage.sub(UI).getData().containsKey(Key.FIELD));
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      storage.sub(UI).put(Key.FIELD, false);
      assertSame(owner, validate(State.LOADER_VISIBLE, true));
      assertFalse(storage.sub(UI).getData().containsKey(Key.FIELD));
      assertSame(error, collected.get());
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertTrue(softly.assertionErrorsCollected().get(0).getMessage().contains(error.getMessage()));
      assertEquals("keep", storage.sub(UI).get(Key.OTHER, String.class));
      assertEquals(0, error.getSuppressed().length);
      verifyNoStateRead(State.LOADER_VISIBLE);
      verifyNativeAssertion(State.LOADER_VISIBLE, 2);
      verify(target, times(2)).count();
      assertEquals(2, before.get());
      assertEquals(2, after.get());
   }

   @ParameterizedTest
   @ValueSource(strings = {"Unknown engine \"invalid\" while parsing selector #container",
         "frameLocator() matched elements in multiple frames.",
         "Target page, context or browser has been closed", "Not an input element",
         "element(s) not found in the requested frame"})
   void nativeExecutionDiagnosticsClearStorageAndPreserveAssertionMode(String diagnostic) {
      AssertionFailedError error = failure("Locator expected to have value\nError: " + diagnostic
            + "\nExpected: " + VALUE + "\nReceived: null", VALUE, null);
      stubAssertionFailure(State.INPUT_VALUE, error);
      stubRegularResult(State.INPUT_VALUE, "would be read");
      storage.sub(UI).put(Key.FIELD, VALUE);

      assertSame(error, assertThrows(AssertionError.class, () -> validate(State.INPUT_VALUE, false)));
      assertFalse(storage.sub(UI).getData().containsKey(Key.FIELD));
      storage.sub(UI).put(Key.FIELD, VALUE);
      assertSame(owner, validate(State.INPUT_VALUE, true));
      assertFalse(storage.sub(UI).getData().containsKey(Key.FIELD));
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertTrue(softly.assertionErrorsCollected().get(0).getMessage().contains(diagnostic));
      verifyNoStateRead(State.INPUT_VALUE);
      verifyNativeAssertion(State.INPUT_VALUE, 2);
      verify(target, times(2)).count();
      assertEquals(2, before.get());
      assertEquals(2, after.get());
   }

   @ParameterizedTest
   @ValueSource(strings = {"Expected: true\nReceived: false",
         "Expected: true\nReceived: false\n\nCall log:\nError: strict mode violation: diagnostic-like log text"})
   void ordinaryNativeFailuresStillReadActualValue(String details) {
      AssertionFailedError error = failure("Locator expected to be visible\n" + details, true, false);
      stubAssertionFailure(State.LOADER_VISIBLE, error);
      stubRegularResult(State.LOADER_VISIBLE, false);

      assertSame(error, assertThrows(AssertionError.class, () -> validate(State.LOADER_VISIBLE, false)));
      assertEquals(false, stored(State.LOADER_VISIBLE));
      assertSame(owner, validate(State.LOADER_VISIBLE, true));
      assertEquals(false, stored(State.LOADER_VISIBLE));
      assertEquals(1, softly.assertionErrorsCollected().size());
      verifyStateRead(State.LOADER_VISIBLE, 2);
      verifyNativeAssertion(State.LOADER_VISIBLE, 2);
   }

   @Test
   void missingElementDiagnosticStillReadsActualValueAfterZeroMatches() {
      when(target.count()).thenReturn(0);
      AssertionFailedError error = failure("Locator expected to be visible\nError: element(s) not found\n"
            + "Expected: true\nReceived: null", true, null);
      stubAssertionFailure(State.LOADER_VISIBLE, error);
      stubRegularResult(State.LOADER_VISIBLE, false);

      assertSame(error, assertThrows(AssertionError.class, () -> validate(State.LOADER_VISIBLE, false)));
      assertEquals(false, stored(State.LOADER_VISIBLE));
      assertSame(owner, validate(State.LOADER_VISIBLE, true));
      assertEquals(false, stored(State.LOADER_VISIBLE));
      assertEquals(1, softly.assertionErrorsCollected().size());
      verifyStateRead(State.LOADER_VISIBLE, 2);
      verifyNativeAssertion(State.LOADER_VISIBLE, 2);
      verify(target, times(2)).count();
   }

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void selectorErrorTextInsideExpectedOrObservedValueIsStillAMismatch(boolean textInExpected) {
      String diagnosticLikeValue = "first line\nError: strict mode violation: literal value";
      String expected = textInExpected ? diagnosticLikeValue : VALUE;
      String actual = textInExpected ? "observed" : diagnosticLikeValue;
      AssertionFailedError error = failure("Locator expected to have value\nExpected: " + expected
            + "\nReceived: " + actual, expected, actual);
      doAnswer(invocation -> { throw error; }).when(assertions)
            .hasValue(eq(expected), any(LocatorAssertions.HasValueOptions.class));
      doReturn(actual).when(input).getValue(selector);

      assertSame(error, assertThrows(AssertionError.class, () -> inputs.validateValue(inputElement, expected)));
      assertEquals(actual, stored(State.INPUT_VALUE));
      assertSame(owner, inputs.validateValue(inputElement, expected, true));
      assertEquals(actual, stored(State.INPUT_VALUE));
      assertEquals(1, softly.assertionErrorsCollected().size());
      verifyStateRead(State.INPUT_VALUE, 2);
   }

   @ParameterizedTest
   @ValueSource(strings = {"Locator expected to have JavaScript property 'status",
         "Locator expected not to have JavaScript property 'custom's status",
         "Locator expected to have attribute 'data-status",
         "Locator expected to have CSS property 'status"})
   void diagnosticLikeTextInAnIncompleteNamedHeadingStillReadsActualValue(String incompleteHeading) {
      AssertionFailedError error = failure(incompleteHeading + "\nError: strict mode violation: literal name'\n"
            + "Expected: " + MESSAGE + "\nReceived: actual", MESSAGE, "actual");
      doReturn((Runnable) () -> { throw error; }).when(input)
            .prepareErrorMessageValidation(selector, MESSAGE, Duration.ofMillis(240));
      stubRegularResult(State.INPUT_MESSAGE, "actual");

      assertSame(error, assertThrows(AssertionError.class, () -> validate(State.INPUT_MESSAGE, false)));
      assertEquals("actual", stored(State.INPUT_MESSAGE));
      assertSame(owner, validate(State.INPUT_MESSAGE, true));
      assertEquals("actual", stored(State.INPUT_MESSAGE));
      assertEquals(1, softly.assertionErrorsCollected().size());
      verifyStateRead(State.INPUT_MESSAGE, 2);
      assertEquals(2, before.get());
      assertEquals(2, after.get());
   }

   @ParameterizedTest
   @ValueSource(strings = {"Locator expected to have JavaScript property 'innerText'",
         "Locator expected not to have JavaScript property 'custom's status'",
         "Locator expected to have attribute 'aria-selected' matching regex",
         "Locator expected to have CSS property 'color' matching regex"})
   void executionDiagnosticAfterACompleteNamedHeadingStillClearsStorage(String completeHeading) {
      AssertionFailedError error = failure(completeHeading + "\nError: strict mode violation: multiple elements\n"
            + "Expected: " + MESSAGE + "\nReceived: null", MESSAGE, null);
      doReturn((Runnable) () -> { throw error; }).when(input)
            .prepareErrorMessageValidation(selector, MESSAGE, Duration.ofMillis(240));
      stubRegularResult(State.INPUT_MESSAGE, "would be read");
      storage.sub(UI).put(Key.FIELD, MESSAGE);

      assertSame(error, assertThrows(AssertionError.class, () -> validate(State.INPUT_MESSAGE, false)));
      assertFalse(storage.sub(UI).getData().containsKey(Key.FIELD));
      storage.sub(UI).put(Key.FIELD, MESSAGE);
      assertSame(owner, validate(State.INPUT_MESSAGE, true));
      assertFalse(storage.sub(UI).getData().containsKey(Key.FIELD));
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertTrue(softly.assertionErrorsCollected().get(0).getMessage().contains(error.getMessage()));
      verifyNoStateRead(State.INPUT_MESSAGE);
      assertEquals(2, before.get());
      assertEquals(2, after.get());
   }

   @Test
   void customAssertionWithDiagnosticLikeMessageStillReadsActualValue() {
      AssertionFailedError error = new AssertionFailedError("Locator expected to be visible\n"
            + "Error: strict mode violation: custom assertion text", true, false);
      stubAssertionFailure(State.LOADER_VISIBLE, error);
      stubRegularResult(State.LOADER_VISIBLE, false);

      assertSame(error, assertThrows(AssertionError.class, () -> validate(State.LOADER_VISIBLE, false)));
      assertEquals(false, stored(State.LOADER_VISIBLE));
      assertSame(owner, validate(State.LOADER_VISIBLE, true));
      assertEquals(false, stored(State.LOADER_VISIBLE));
      verifyStateRead(State.LOADER_VISIBLE, 2);
      assertEquals(1, softly.assertionErrorsCollected().size());
   }

   @Test
   void unrecognizedNativeMessageFormatRetainsExistingRecovery() {
      AssertionFailedError error = failure("Unrecognized assertion header\nError: strict mode violation: sample",
            true, false);
      stubAssertionFailure(State.LOADER_VISIBLE, error);
      stubRegularResult(State.LOADER_VISIBLE, false);

      assertSame(error, assertThrows(AssertionError.class, () -> validate(State.LOADER_VISIBLE, false)));
      assertEquals(false, stored(State.LOADER_VISIBLE));
      verifyStateRead(State.LOADER_VISIBLE, 1);
   }

   @Test
   void getterAssertionErrorClearsStorageAndPreservesOriginalFailure() {
      AssertionError failure = new AssertionError("native timeout");
      AssertionError retrievalFailure = new AssertionError("getter assertion failed");
      stubAssertionFailure(State.INPUT_VALUE, failure);
      doThrow(retrievalFailure).when(input).getValue(selector);
      storage.sub(UI).put(Key.FIELD, VALUE);
      storage.sub(UI).put(Key.OTHER, "keep");

      assertSame(failure, assertThrows(AssertionError.class, () -> validate(State.INPUT_VALUE, false)));
      assertArrayEquals(new Throwable[]{retrievalFailure}, failure.getSuppressed());
      assertFalse(storage.sub(UI).getData().containsKey(Key.FIELD));
      storage.sub(UI).put(Key.FIELD, VALUE);
      assertSame(owner, validate(State.INPUT_VALUE, true));
      assertFalse(storage.sub(UI).getData().containsKey(Key.FIELD));
      assertEquals("keep", storage.sub(UI).get(Key.OTHER, String.class));
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertTrue(softly.assertionErrorsCollected().get(0).getMessage().contains(failure.getMessage()));
      verifyStateRead(State.INPUT_VALUE, 2);
      assertEquals(2, before.get());
      assertEquals(2, after.get());
   }

   @Test
   void nullObservedValueIsAppendedLikeRegularValidation() {
      AssertionError failure = new AssertionError("native timeout");
      stubAssertionFailure(State.INPUT_VALUE, failure);
      stubRegularResult(State.INPUT_VALUE, null);
      storage.sub(UI).put(Key.FIELD, VALUE);

      assertSame(failure, assertThrows(AssertionError.class, () -> validate(State.INPUT_VALUE, false)));
      assertNull(stored(State.INPUT_VALUE));
      assertEquals(java.util.Arrays.asList(VALUE, null), storage.sub(UI).getData().get(Key.FIELD));
      verifyStateRead(State.INPUT_VALUE, 1);
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void zeroMatchesProceedToTheNativeAssertion(State state) {
      when(nativeTarget(state).count()).thenReturn(0);
      assertSame(owner, validate(state, true));
      verify(nativeTarget(state)).count();
      verifyNativeAssertion(state, 1);
      assertEquals(state.expected, stored(state));
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void locatorRetrievalFailureIsHardEvenInSoftModeAndClearsStorage(State state) {
      IllegalStateException failure = new IllegalStateException("descriptor locator unavailable");
      doAnswer(ignored -> {
         assertEquals(1, before.get());
         throw failure;
      }).when(element(state)).locator();
      storage.sub(UI).put(Key.FIELD, state.expected);

      assertSame(failure, assertThrows(IllegalStateException.class, () -> validate(state, true)));
      assertEquals(1, after.get());
      verify(element(state)).locator();
      assertNull(stored(state));
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      nativeAssertions.verifyNoInteractions();
      verifyNoInteractions(target, messageTarget, owner);
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void selectorPreparationFailureRemainsHardEvenInSoftMode(State state) {
      PlaywrightException failure = new PlaywrightException("invalid selector");
      when(nativeTarget(state).count()).thenThrow(failure);
      storage.sub(UI).put(Key.FIELD, state.expected);

      assertSame(failure, assertThrows(PlaywrightException.class, () -> validate(state, true)));
      assertNull(stored(state));
      assertEquals(1, after.get());
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      nativeAssertions.verifyNoInteractions();
      verifyNoInteractions(owner);
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void unimplementedTargetFailsClearlyWithoutFallingBack(State state) {
      doCallRealMethod().when(loader).validationTarget(selector);
      doCallRealMethod().when(checkbox).validationTarget(selector);
      doCallRealMethod().when(input).validationTarget(selector);
      doCallRealMethod().when(input).errorMessageValidationTarget(selector);
      storage.sub(UI).put(Key.FIELD, state.expected);

      UnsupportedOperationException failure = assertThrows(UnsupportedOperationException.class,
            () -> validate(state, true));
      assertTrue(failure.getMessage().contains(state == State.INPUT_MESSAGE
            ? "Input.errorMessageValidationTarget(PwBy)" : ".validationTarget(PwBy)"));
      assertNull(stored(state));
      assertEquals(1, after.get());
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      verifyNoStateRead(state);
      nativeAssertions.verifyNoInteractions();
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void disabledRetriesUseRegularChecksAndStoreObservedResultsEvenWhenTheyFail(State state) {
      when(config.validationRetryEnabled()).thenReturn(false);
      when(config.validationTimeout()).thenReturn(0L);
      stubRegularResult(state, state.expected);
      assertSame(owner, validate(state, false));
      assertEquals(state.expected, stored(state));
      stubRegularResult(state, state.opposite);
      assertThrows(AssertionError.class, () -> validate(state, false));
      assertEquals(state.opposite, stored(state));
      assertSame(owner, validate(state, true));
      assertEquals(state.opposite, stored(state));
      assertEquals(1, softly.assertionErrorsCollected().size());
      verifyTargetResolution(state, 0);
      verify(config, never()).validationTimeout();
      nativeAssertions.verifyNoInteractions();
      verifyNoInteractions(target, messageTarget);
      assertEquals(3, before.get());
      assertEquals(3, after.get());
   }

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void regularLoaderOverloadsRetainTheirOriginalAllureSteps(boolean visible) {
      when(config.validationRetryEnabled()).thenReturn(false);
      doReturn(visible).when(loader).isVisible(selector);
      String description = "[UI - Loader] Validate that the loader UI element is "
            + (visible ? "visible" : "hidden");

      try (var allure = mockStatic(Allure.class)) {
         assertSame(owner, visible ? loaders.validateIsVisible(loaderElement)
               : loaders.validateIsHidden(loaderElement));
         allure.verify(() -> Allure.step(description));
         allure.verifyNoMoreInteractions();

         allure.clearInvocations();
         assertSame(owner, visible ? loaders.validateIsVisible(loaderElement, false)
               : loaders.validateIsHidden(loaderElement, false));
         assertSame(owner, visible ? loaders.validateIsVisible(loaderElement, true)
               : loaders.validateIsHidden(loaderElement, true));
         allure.verify(() -> Allure.step(description + " with soft validation option"), times(2));
         allure.verifyNoMoreInteractions();
      }

      verify(loader, times(3)).isVisible(selector);
      assertEquals(visible, storage.sub(UI).get(Key.FIELD, Boolean.class));
      assertEquals(3, before.get());
      assertEquals(3, after.get());
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void inputRejectsNullNativeExpectationsButAcceptsEmptyStrings(boolean errorMessage) {
      storage.sub(UI).put(Key.FIELD, "previous");
      IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> validateInputString(errorMessage, null));
      assertTrue(error.getMessage().contains("must not be null"));
      assertNull(storage.sub(UI).get(Key.FIELD, String.class));
      verify(input, never()).validationTarget(any());
      verify(input, never()).errorMessageValidationTarget(any());
      verifyNoInteractions(target, messageTarget, owner);
      assertSame(owner, validateInputString(errorMessage, ""));
      assertEquals("", storage.sub(UI).get(Key.FIELD, String.class));
      if (errorMessage) {
         verify(messageAssertions).hasJSProperty(eq("innerText"), eq(""), argThat(options -> options.timeout == 240));
         verify(input, never()).validationTarget(any());
      } else {
         verify(assertions).hasValue(eq(""), argThat(options -> options.timeout == 240));
         verify(input, never()).errorMessageValidationTarget(any());
      }
      assertEquals(2, after.get());
   }

   @Test
   void inputTargetsAreOptionalIndependentlyForNativeValidation() {
      doCallRealMethod().when(input).errorMessageValidationTarget(selector);
      assertSame(owner, inputs.validateValue(inputElement, VALUE));
      assertEquals(VALUE, stored(State.INPUT_VALUE));
      assertThrows(UnsupportedOperationException.class, () -> inputs.validateErrorMessage(inputElement, MESSAGE));
      assertNull(stored(State.INPUT_VALUE));

      doCallRealMethod().when(input).validationTarget(selector);
      doReturn(PwElement.of(messageTarget)).when(input).errorMessageValidationTarget(selector);
      assertSame(owner, inputs.validateErrorMessage(inputElement, MESSAGE));
      assertEquals(MESSAGE, stored(State.INPUT_MESSAGE));
      assertThrows(UnsupportedOperationException.class, () -> inputs.validateValue(inputElement, VALUE));
      assertNull(stored(State.INPUT_MESSAGE));
   }

   @Test
   void regularInputValidationStillSupportsNullExpectations() {
      when(config.validationRetryEnabled()).thenReturn(false);
      doReturn(null).when(input).getValue(selector);
      doReturn(null).when(input).getErrorMessage(selector);
      assertSame(owner, inputs.validateValue(inputElement, null));
      assertSame(owner, inputs.validateErrorMessage(inputElement, null));
      verify(input, never()).validationTarget(any());
      verify(input, never()).errorMessageValidationTarget(any());
      nativeAssertions.verifyNoInteractions();
   }

   @Test
   void invalidConfigurationAndBeforeHookFailurePreserveStoredResults() {
      storage.sub(UI).put(Key.FIELD, "previous");
      when(config.validationTimeout()).thenReturn(0L);
      assertThrows(IllegalArgumentException.class, () -> inputs.validateValue(inputElement, VALUE, true));
      when(config.validationTimeout()).thenReturn(240L);
      IllegalStateException beforeFailure = new IllegalStateException("before");
      when(inputElement.before()).thenReturn(ignored -> { throw beforeFailure; });
      assertSame(beforeFailure, assertThrows(IllegalStateException.class,
            () -> inputs.validateValue(inputElement, VALUE, true)));
      verify(inputElement, never()).locator();
      assertEquals(0, after.get());
      assertEquals("previous", storage.sub(UI).get(Key.FIELD, String.class));
      verifyNoInteractions(owner, target, messageTarget);
   }

   @Test
   void afterHookFailureCannotReplaceNativeFailureAndBrowserErrorsAreNotSoftened() {
      PlaywrightException nativeFailure = new PlaywrightException("page closed");
      IllegalStateException afterFailure = new IllegalStateException("after failed");
      stubAssertionFailure(State.INPUT_VALUE, nativeFailure);
      when(inputElement.after()).thenReturn(ignored -> { throw afterFailure; });
      storage.sub(UI).put(Key.FIELD, VALUE);

      assertSame(nativeFailure, assertThrows(PlaywrightException.class, () -> validate(State.INPUT_VALUE, true)));
      assertArrayEquals(new Throwable[]{afterFailure}, nativeFailure.getSuppressed());
      assertNull(stored(State.INPUT_VALUE));
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @Test
   void nativeHooksUseTheActivePageAndSuccessfulResultSurvivesAfterHookFailure() {
      Page secondPage = mock(Page.class);
      activePage.set(secondPage);
      when(inputElement.before()).thenReturn(actual -> {
         assertSame(secondPage, actual);
         before.incrementAndGet();
      });
      IllegalStateException afterFailure = new IllegalStateException("after failed");
      when(inputElement.after()).thenReturn(actual -> {
         assertSame(secondPage, actual);
         throw afterFailure;
      });
      assertSame(afterFailure, assertThrows(IllegalStateException.class,
            () -> validate(State.INPUT_MESSAGE, false)));
      assertEquals(MESSAGE, stored(State.INPUT_MESSAGE));
   }

   private void configureElement(UiElementCore<PwBy, Page> element) {
      doReturn(Key.FIELD).when(element).componentType();
      doReturn(Key.FIELD).when(element).enumImpl();
      when(element.locator()).thenAnswer(ignored -> {
         assertTrue(before.get() > 0);
         return selector;
      });
      when(element.before()).thenReturn(ignored -> before.incrementAndGet());
      when(element.after()).thenReturn(ignored -> after.incrementAndGet());
   }

   private UiServiceFluent<?> validate(State state, boolean soft) {
      return switch (state) {
         case LOADER_VISIBLE -> soft ? loaders.validateIsVisible(loaderElement, true)
               : loaders.validateIsVisible(loaderElement);
         case LOADER_HIDDEN -> soft ? loaders.validateIsHidden(loaderElement, true)
               : loaders.validateIsHidden(loaderElement);
         case CHECKBOX_SELECTED -> soft ? checkboxes.validateIsSelected(checkboxElement, true)
               : checkboxes.validateIsSelected(checkboxElement);
         case CHECKBOX_ENABLED -> soft ? checkboxes.validateIsEnabled(checkboxElement, true)
               : checkboxes.validateIsEnabled(checkboxElement);
         case INPUT_ENABLED -> soft ? inputs.validateIsEnabled(inputElement, true)
               : inputs.validateIsEnabled(inputElement);
         case INPUT_DISABLED -> soft ? inputs.validateIsDisabled(inputElement, true)
               : inputs.validateIsDisabled(inputElement);
         case INPUT_VALUE -> soft ? inputs.validateValue(inputElement, VALUE, true)
               : inputs.validateValue(inputElement, VALUE);
         case INPUT_MESSAGE -> soft ? inputs.validateErrorMessage(inputElement, MESSAGE, true)
               : inputs.validateErrorMessage(inputElement, MESSAGE);
      };
   }

   private UiServiceFluent<?> validateInputString(boolean errorMessage, String expected) {
      return errorMessage ? inputs.validateErrorMessage(inputElement, expected, true)
            : inputs.validateValue(inputElement, expected, true);
   }

   private UiElementCore<PwBy, Page> element(State state) {
      return switch (state) {
         case LOADER_VISIBLE, LOADER_HIDDEN -> loaderElement;
         case CHECKBOX_SELECTED, CHECKBOX_ENABLED -> checkboxElement;
         default -> inputElement;
      };
   }

   private Locator nativeTarget(State state) {
      return state == State.INPUT_MESSAGE ? messageTarget : target;
   }

   private Object stored(State state) {
      return storage.sub(UI).get(Key.FIELD, state.expected.getClass());
   }

   private void verifyNativeAssertion(State state, int count) {
      switch (state) {
         case LOADER_VISIBLE -> verify(assertions, times(count)).isVisible(argThat(options -> options.timeout == 240));
         case LOADER_HIDDEN -> verify(assertions, times(count)).isHidden(argThat(options -> options.timeout == 240));
         case CHECKBOX_SELECTED -> verify(assertions, times(count)).isChecked(argThat(options -> options.timeout == 240));
         case CHECKBOX_ENABLED, INPUT_ENABLED -> verify(assertions, times(count))
               .isEnabled(argThat(options -> options.timeout == 240));
         case INPUT_DISABLED -> verify(assertions, times(count)).isDisabled(argThat(options -> options.timeout == 240));
         case INPUT_VALUE -> verify(assertions, times(count)).hasValue(eq(VALUE),
               argThat(options -> options.timeout == 240));
         case INPUT_MESSAGE -> verify(messageAssertions, times(count)).hasJSProperty(eq("innerText"), eq(MESSAGE),
               argThat(options -> options.timeout == 240));
      }
   }

   private void verifyTargetResolution(State state, int count) {
      switch (state) {
         case LOADER_VISIBLE, LOADER_HIDDEN -> verify(loader, times(count)).validationTarget(selector);
         case CHECKBOX_SELECTED, CHECKBOX_ENABLED -> verify(checkbox, times(count)).validationTarget(selector);
         case INPUT_ENABLED, INPUT_DISABLED, INPUT_VALUE -> verify(input, times(count)).validationTarget(selector);
         case INPUT_MESSAGE -> {
            verify(input, times(count)).errorMessageValidationTarget(selector);
            verify(input, never()).validationTarget(any());
         }
      }
   }

   private void verifyNoStateRead(State state) {
      verifyStateRead(state, 0);
   }

   private void verifyStateRead(State state, int count) {
      switch (state) {
         case LOADER_VISIBLE, LOADER_HIDDEN -> verify(loader, times(count)).isVisible(selector);
         case CHECKBOX_SELECTED -> verify(checkbox, times(count)).areSelected(selector);
         case CHECKBOX_ENABLED -> verify(checkbox, times(count)).areEnabled(selector);
         case INPUT_ENABLED, INPUT_DISABLED -> verify(input, times(count)).isEnabled(selector);
         case INPUT_VALUE -> verify(input, times(count)).getValue(selector);
         case INPUT_MESSAGE -> verify(input, times(count)).getErrorMessage(selector);
      }
   }

   private void stubAssertionFailure(State state, Throwable failure) {
      // Mockito doThrow rewrites the exception stack trace. Preserve the supplied native origin.
      Answer<Void> throwOriginal = invocation -> { throw failure; };
      switch (state) {
         case LOADER_VISIBLE -> doAnswer(throwOriginal).when(assertions).isVisible(any(LocatorAssertions.IsVisibleOptions.class));
         case LOADER_HIDDEN -> doAnswer(throwOriginal).when(assertions).isHidden(any(LocatorAssertions.IsHiddenOptions.class));
         case CHECKBOX_SELECTED -> doAnswer(throwOriginal).when(assertions).isChecked(any(LocatorAssertions.IsCheckedOptions.class));
         case CHECKBOX_ENABLED, INPUT_ENABLED -> doAnswer(throwOriginal).when(assertions)
               .isEnabled(any(LocatorAssertions.IsEnabledOptions.class));
         case INPUT_DISABLED -> doAnswer(throwOriginal).when(assertions).isDisabled(any(LocatorAssertions.IsDisabledOptions.class));
         case INPUT_VALUE -> doAnswer(throwOriginal).when(assertions).hasValue(eq(VALUE),
               any(LocatorAssertions.HasValueOptions.class));
         case INPUT_MESSAGE -> doAnswer(throwOriginal).when(messageAssertions).hasJSProperty(eq("innerText"), eq(MESSAGE),
               any(LocatorAssertions.HasJSPropertyOptions.class));
      }
   }

   private void stubRegularResult(State state, Object result) {
      switch (state) {
         case LOADER_VISIBLE, LOADER_HIDDEN -> doReturn(result).when(loader).isVisible(selector);
         case CHECKBOX_SELECTED -> doReturn(result).when(checkbox).areSelected(selector);
         case CHECKBOX_ENABLED -> doReturn(result).when(checkbox).areEnabled(selector);
         case INPUT_ENABLED, INPUT_DISABLED -> doReturn(result).when(input).isEnabled(selector);
         case INPUT_VALUE -> doReturn(result).when(input).getValue(selector);
         case INPUT_MESSAGE -> doReturn(result).when(input).getErrorMessage(selector);
      }
   }

   private enum State {
      LOADER_VISIBLE(true, false), LOADER_HIDDEN(false, true),
      CHECKBOX_SELECTED(true, false), CHECKBOX_ENABLED(true, false),
      INPUT_ENABLED(true, false), INPUT_DISABLED(false, true),
      INPUT_VALUE(VALUE, "different"), INPUT_MESSAGE(MESSAGE, "different");

      private final Object expected;
      private final Object opposite;

      State(Object expected, Object opposite) {
         this.expected = expected;
         this.opposite = opposite;
      }
   }

   private enum Key implements LoaderComponentType, CheckboxComponentType, InputComponentType {
      FIELD, OTHER;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }
}
