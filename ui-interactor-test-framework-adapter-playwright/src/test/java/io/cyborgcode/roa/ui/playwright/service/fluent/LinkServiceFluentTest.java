package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.cyborgcode.roa.framework.assertion.CustomSoftAssertion;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.link.LinkComponentType;
import io.cyborgcode.roa.ui.components.link.LinkServiceCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.link.Link;
import io.cyborgcode.roa.ui.playwright.components.link.LinkService;
import io.cyborgcode.roa.ui.playwright.components.link.LinkServiceImpl;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.playwright.elements.LinkUiElement;
import io.cyborgcode.roa.ui.service.fluent.LinkServiceFluentCore;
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

import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class LinkServiceFluentTest {

   private final UiServiceFluent<?> owner = mock(UiServiceFluent.class);
   private final Page page = mock(Page.class);
   private final Link component = mock(Link.class, CALLS_REAL_METHODS);
   private final LinkService service = spy(new LinkServiceImpl(page) {
      @Override
      protected Link createComponent(LinkComponentType type) {
         return component;
      }
   });
   private final LinkUiElement element = mock(LinkUiElement.class);
   private final PwBy selector = PwBy.css("#container");
   private final Locator target = mock(Locator.class);
   private final LocatorAssertions nativeCheck = mock(LocatorAssertions.class);
   private final Storage storage = new Storage();
   private final CustomSoftAssertion softly = new CustomSoftAssertion();
   private final AtomicInteger before = new AtomicInteger();
   private final AtomicInteger after = new AtomicInteger();
   private final UiConfig config = mock(UiConfig.class);
   // Deliberately use the parent's type, as UiServiceFluent.getLinkField() does.
   private final LinkServiceFluentCore<UiServiceFluent<?>, PwBy, Page, PwElement> links =
         new LinkServiceFluent<>(owner, storage, service, page);
   private MockedStatic<UiConfigHolder> configuration;
   private MockedStatic<PlaywrightAssertions> assertions;

   @BeforeEach
   void setUp() {
      configuration = mockStatic(UiConfigHolder.class);
      configuration.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
      when(config.validationRetryEnabled()).thenReturn(true);
      when(config.validationTimeout()).thenReturn(240L);
      assertions = mockStatic(PlaywrightAssertions.class);
      assertions.when(() -> PlaywrightAssertions.assertThat(target)).thenReturn(nativeCheck);
      when(target.count()).thenReturn(1);
      when(element.locator()).thenReturn(selector);
      doReturn(Key.CHECKOUT).when(element).componentType();
      doReturn(Key.CHECKOUT).when(element).enumImpl();
      when(element.before()).thenReturn(ignored -> before.incrementAndGet());
      when(element.after()).thenReturn(ignored -> after.incrementAndGet());
      doReturn(PwElement.of(PwElement.of(target))).when(component).validationTarget(selector);
      doAnswer(call -> {
         call.getArgument(0, Runnable.class).run();
         return owner;
      }).when(owner).validate(any(Runnable.class));
      doAnswer(call -> {
         Consumer<SoftAssertions> check = call.getArgument(0);
         check.accept(softly);
         return owner;
      }).when(owner).validate(org.mockito.ArgumentMatchers.<Consumer<SoftAssertions>>any());
   }

   @AfterEach
   void closeMocks() {
      assertions.close();
      configuration.close();
   }

   @Test
   void allExistingOverloadsDispatchToNativeChecksThroughTheComponentAndStoreFinalStates() {
      storage.sub(UI).remove(Key.CHECKOUT);
      assertNull(storedState());
      assertSame(owner, links.validateIsVisible(element));
      assertEquals(true, storedState());
      storage.sub(UI).remove(Key.CHECKOUT);
      assertNull(storedState());
      assertSame(owner, links.validateIsVisible(element, true));
      assertEquals(true, storedState());
      storage.sub(UI).remove(Key.CHECKOUT);
      assertNull(storedState());
      assertSame(owner, links.validateIsHidden(element));
      assertEquals(false, storedState());
      storage.sub(UI).remove(Key.CHECKOUT);
      assertNull(storedState());
      assertSame(owner, links.validateIsHidden(element, true));
      assertEquals(false, storedState());
      storage.sub(UI).remove(Key.CHECKOUT);
      assertNull(storedState());
      assertSame(owner, links.validateIsEnabled(element));
      assertEquals(true, storedState());
      storage.sub(UI).remove(Key.CHECKOUT);
      assertNull(storedState());
      assertSame(owner, links.validateIsEnabled(element, true));
      assertEquals(true, storedState());
      storage.sub(UI).remove(Key.CHECKOUT);
      assertNull(storedState());
      assertSame(owner, links.validateIsDisabled(element));
      assertEquals(false, storedState());
      storage.sub(UI).remove(Key.CHECKOUT);
      assertNull(storedState());
      assertSame(owner, links.validateIsDisabled(element, true));
      assertEquals(false, storedState());

      verify(nativeCheck, times(2)).isVisible(argThat(options -> options.timeout == 240));
      verify(nativeCheck, times(2)).isHidden(argThat(options -> options.timeout == 240));
      verify(nativeCheck, times(2)).isEnabled(argThat(options -> options.timeout == 240));
      verify(nativeCheck, times(2)).isDisabled(argThat(options -> options.timeout == 240));
      assertEquals(8, before.get());
      assertEquals(8, after.get());
      verify(element, times(8)).locator();
      verify(component, times(8)).validationTarget(selector);
      verify(service, times(2)).prepareVisibilityValidation(eq(Key.CHECKOUT), eq(selector), eq(true), any());
      verify(service, times(2)).prepareVisibilityValidation(eq(Key.CHECKOUT), eq(selector), eq(false), any());
      verify(service, times(2)).prepareEnabledValidation(eq(Key.CHECKOUT), eq(selector), eq(true), any());
      verify(service, times(2)).prepareEnabledValidation(eq(Key.CHECKOUT), eq(selector), eq(false), any());
      verify(target, times(8)).count();
      verify(service, never()).isVisible(Key.CHECKOUT, selector);
      verify(service, never()).isEnabled(Key.CHECKOUT, selector);
      verifyNoMoreInteractions(target);
      verifyNoInteractions(page);
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void locatorIsResolvedOnceAfterTheBeforeHook(State state) {
      when(element.locator()).thenAnswer(invocation -> {
         assertEquals(1, before.get());
         return selector;
      });

      assertSame(owner, validate(state, true));

      verify(element).locator();
      verify(component).validationTarget(selector);
      assertEquals(1, before.get());
      assertEquals(1, after.get());
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void locatorRetrievalFailurePropagatesAndClearsPreviouslyStoredState(boolean soft) {
      storage.sub(UI).put(Key.CHECKOUT, true);
      storage.sub(UI).put(Key.CHECKOUT, false);
      storage.sub(UI).put(Key.OTHER, true);
      IllegalStateException failure = new IllegalStateException("locator unavailable");
      when(element.locator()).thenThrow(failure);

      assertSame(failure, assertThrows(IllegalStateException.class,
            () -> links.validateIsVisible(element, soft)));

      verify(element).locator();
      verify(component, never()).validationTarget(any());
      verifyNoInteractions(owner, target);
      assertions.verifyNoInteractions();
      assertEquals(1, before.get());
      assertEquals(1, after.get());
      assertNull(storedState());
      assertTrue(storage.sub(UI).getAllByClass(Key.CHECKOUT, Boolean.class).isEmpty());
      assertEquals(true, storage.sub(UI).get(Key.OTHER, Boolean.class));
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void nullLocatorFailsAfterBeforeHookAndClearsPreviouslyStoredState(boolean soft) {
      storage.sub(UI).put(Key.CHECKOUT, true);
      when(element.locator()).thenReturn(null);

      NullPointerException failure = assertThrows(NullPointerException.class,
            () -> links.validateIsEnabled(element, soft));

      assertEquals("element.locator", failure.getMessage());
      verify(element).locator();
      verifyNoInteractions(owner, target);
      assertions.verifyNoInteractions();
      assertEquals(1, before.get());
      assertEquals(1, after.get());
      assertNull(storedState());
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @Test
   void hooksUseTheSelectedPageForEachNativeValidation() {
      Page secondPage = mock(Page.class);
      AtomicReference<Page> selectedPage = new AtomicReference<>(page);
      Consumer<Page> beforeHook = mock(Consumer.class);
      Consumer<Page> afterHook = mock(Consumer.class);
      when(element.before()).thenReturn(beforeHook);
      when(element.after()).thenReturn(afterHook);
      var activeLinks = new LinkServiceFluent<>(owner, storage, service, selectedPage::get);

      activeLinks.validateIsVisible(element);
      selectedPage.set(secondPage);
      activeLinks.validateIsHidden(element);

      var ordered = inOrder(beforeHook, nativeCheck, afterHook);
      ordered.verify(beforeHook).accept(page);
      ordered.verify(nativeCheck).isVisible(any(LocatorAssertions.IsVisibleOptions.class));
      ordered.verify(afterHook).accept(page);
      ordered.verify(beforeHook).accept(secondPage);
      ordered.verify(nativeCheck).isHidden(any(LocatorAssertions.IsHiddenOptions.class));
      ordered.verify(afterHook).accept(secondPage);
   }

   @Test
   void hardMismatchPreservesTheNativeFailureAndAppendsObservedState() {
      storage.sub(UI).put(Key.CHECKOUT, true);
      storage.sub(UI).put(Key.CHECKOUT, false);
      AssertionError failure = new AssertionError("Expected visible; actual hidden; Call log");
      doThrow(failure).when(nativeCheck).isVisible(any(LocatorAssertions.IsVisibleOptions.class));

      doReturn(false).when(service).isVisible(Key.CHECKOUT, selector);

      assertSame(failure, assertThrows(AssertionError.class, () -> links.validateIsVisible(element)));

      assertEquals(false, storedState());
      assertEquals(java.util.List.of(true, false, false), storage.sub(UI).getAllByClass(Key.CHECKOUT, Boolean.class));
      var ordered = inOrder(nativeCheck, service, element);
      ordered.verify(nativeCheck).isVisible(any());
      ordered.verify(service).isVisible(Key.CHECKOUT, selector);
      ordered.verify(element).after();
      verify(element).locator();
      verify(target).count();
      verifyNoMoreInteractions(target);
      assertEquals(1, before.get());
      assertEquals(1, after.get());
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @Test
   void softMismatchUsesTheExistingCollectorAndErrorHandlerOnce() {
      storage.sub(UI).put(Key.CHECKOUT, true);
      storage.sub(UI).put(Key.OTHER, false);
      AssertionError failure = new AssertionError("Expected enabled; actual disabled; Call log");
      AtomicInteger screenshots = new AtomicInteger();
      softly.registerObjectForPostErrorHandling(ErrorMarker.class, new ErrorMarker());
      CustomSoftAssertion.registerCustomAssertion(ErrorMarker.class, (error, marker) -> {
         assertSame(failure, error);
         screenshots.incrementAndGet();
      }, stack -> true);
      doThrow(failure).when(nativeCheck).isEnabled(any(LocatorAssertions.IsEnabledOptions.class));

      doReturn(false).when(service).isEnabled(Key.CHECKOUT, selector);

      assertSame(owner, links.validateIsEnabled(element, true));
      assertEquals(false, storedState());
      verify(service).isEnabled(Key.CHECKOUT, selector);
      assertEquals(false, storage.sub(UI).get(Key.OTHER, Boolean.class));
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertTrue(softly.assertionErrorsCollected().get(0).getMessage().contains("Call log"));
      assertEquals(1, screenshots.get());
      assertEquals(1, after.get());
      verify(target).count();
      verifyNoMoreInteractions(target);
      assertThrows(AssertionError.class, softly::assertAll);
   }

   @Test
   void invalidLocatorFailsBeforeEnteringSoftAssertionHandling() {
      storage.sub(UI).put(Key.CHECKOUT, true);
      PlaywrightException failure = new PlaywrightException("invalid selector");
      when(target.count()).thenThrow(failure);

      assertSame(failure, assertThrows(PlaywrightException.class, () -> links.validateIsVisible(element, true)));
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      verify(owner, never()).validate(org.mockito.ArgumentMatchers.<Consumer<SoftAssertions>>any());
      assertions.verifyNoInteractions();
      verify(target).count();
      verifyNoMoreInteractions(target);
      assertNull(storedState());
      assertEquals(1, after.get());
      verify(service, never()).isVisible(Key.CHECKOUT, selector);
      verify(service, never()).isEnabled(Key.CHECKOUT, selector);
   }

   @Test
   void countAssertionErrorAlsoPropagatesBeforeSoftHandling() {
      AssertionError failure = new AssertionError("count failed");
      when(target.count()).thenThrow(failure);

      assertSame(failure, assertThrows(AssertionError.class, () -> links.validateIsHidden(element, true)));
      verify(owner, never()).validate(org.mockito.ArgumentMatchers.<Consumer<SoftAssertions>>any());
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      assertions.verifyNoInteractions();
      verify(service, never()).isVisible(Key.CHECKOUT, selector);
      verify(service, never()).isEnabled(Key.CHECKOUT, selector);
   }

   @Test
   void zeroMatchesStillRunNativeHiddenValidation() {
      when(target.count()).thenReturn(0);

      assertSame(owner, links.validateIsHidden(element));
      var ordered = inOrder(target, owner, nativeCheck);
      ordered.verify(target).count();
      ordered.verify(owner).validate(any(Runnable.class));
      ordered.verify(nativeCheck).isHidden(argThat(options -> options.timeout == 240));
      verifyNoMoreInteractions(target);
      assertEquals(false, storedState());
   }

   @Test
   void visibleLinkFailsNativeHiddenValidationInBothAssertionModes() {
      storage.sub(UI).put(Key.CHECKOUT, true);
      AssertionError failure = new AssertionError("Expected hidden; actual visible");
      doThrow(failure).when(nativeCheck).isHidden(argThat(options -> options.timeout == 240));

      doReturn(true).when(service).isVisible(Key.CHECKOUT, selector);

      assertSame(failure, assertThrows(AssertionError.class, () -> links.validateIsHidden(element)));
      assertEquals(true, storedState());
      assertSame(owner, links.validateIsHidden(element, true));
      assertEquals(true, storedState());
      verify(service, times(2)).isVisible(Key.CHECKOUT, selector);
      assertEquals(1, softly.assertionErrorsCollected().size());
      verify(target, times(2)).count();
      verifyNoMoreInteractions(target);
   }

   @Test
   void disabledValidationFailureStoresObservedEnabledState() {
      AssertionError failure = new AssertionError("expected disabled");
      doThrow(failure).when(nativeCheck).isDisabled(any());
      doReturn(true).when(service).isEnabled(Key.CHECKOUT, selector);

      assertSame(failure, assertThrows(AssertionError.class, () -> links.validateIsDisabled(element)));
      assertEquals(true, storedState());
      assertSame(owner, links.validateIsDisabled(element, true));
      assertEquals(true, storedState());
      verify(service, times(2)).isEnabled(Key.CHECKOUT, selector);
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertEquals(2, before.get());
      assertEquals(2, after.get());
   }

   @ParameterizedTest
   @EnumSource(value = State.class, names = {"VISIBLE", "ENABLED", "DISABLED"})
   void zeroMatchesAllowNativeAssertionToHandleTimeout(State state) {
      when(target.count()).thenReturn(0);
      AssertionError failure = new AssertionError("Timed out after 240 ms; Call log");
      switch (state) {
         case VISIBLE -> doThrow(failure).when(nativeCheck).isVisible(argThat(options -> options.timeout == 240));
         case ENABLED -> doThrow(failure).when(nativeCheck).isEnabled(argThat(options -> options.timeout == 240));
         case DISABLED -> doThrow(failure).when(nativeCheck).isDisabled(argThat(options -> options.timeout == 240));
      }
      PlaywrightException retrievalFailure = new PlaywrightException("getter timed out waiting for element");
      if (state == State.VISIBLE) {
         doThrow(retrievalFailure).when(service).isVisible(Key.CHECKOUT, selector);
      } else {
         doThrow(retrievalFailure).when(service).isEnabled(Key.CHECKOUT, selector);
      }
      storage.sub(UI).put(Key.CHECKOUT, true);

      assertSame(failure, assertThrows(AssertionError.class, () -> validate(state, false)));
      assertNull(storedState());
      assertArrayEquals(new Throwable[]{retrievalFailure}, failure.getSuppressed());
      storage.sub(UI).put(Key.CHECKOUT, false);
      assertSame(owner, validate(state, true));
      assertNull(storedState());
      assertTrue(storage.sub(UI).getAllByClass(Key.CHECKOUT, Boolean.class).isEmpty());
      if (state == State.VISIBLE) {
         verify(service, times(2)).isVisible(Key.CHECKOUT, selector);
      } else {
         verify(service, times(2)).isEnabled(Key.CHECKOUT, selector);
      }
      assertEquals(2, before.get());
      assertEquals(2, after.get());
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertTrue(softly.assertionErrorsCollected().get(0).getMessage().contains("Call log"));
      verify(target, times(2)).count();
      verifyNoMoreInteractions(target);
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void regularModeChecksOnceAndStoresObservedStateEvenOnAssertionFailure(State state) {
      when(config.validationRetryEnabled()).thenReturn(false);
      when(config.validationTimeout()).thenReturn(0L);
      boolean expected = state == State.VISIBLE || state == State.ENABLED;
      if (state == State.VISIBLE || state == State.HIDDEN) {
         doReturn(expected, expected, !expected, !expected).when(service).isVisible(Key.CHECKOUT, selector);
      } else {
         doReturn(expected, expected, !expected, !expected).when(service).isEnabled(Key.CHECKOUT, selector);
      }

      assertSame(owner, validate(state, false));
      assertEquals(expected, storedState());
      assertSame(owner, validate(state, true));
      assertEquals(expected, storedState());
      assertThrows(AssertionError.class, () -> validate(state, false));
      assertEquals(!expected, storedState());
      assertSame(owner, validate(state, true));
      assertEquals(!expected, storedState());
      assertEquals(1, softly.assertionErrorsCollected().size());
      if (state == State.VISIBLE || state == State.HIDDEN) {
         verify(service, times(4)).isVisible(Key.CHECKOUT, selector);
      } else {
         verify(service, times(4)).isEnabled(Key.CHECKOUT, selector);
      }
      verify(component, never()).validationTarget(any());
      verify(config, never()).validationTimeout();
      assertions.verifyNoInteractions();
      verifyNoInteractions(target);
      assertEquals(4, before.get());
      assertEquals(4, after.get());
   }

   @Test
   void browserExecutionErrorsAreNotSoftened() {
      PlaywrightException failure = new PlaywrightException("page closed");
      doThrow(failure).when(nativeCheck).isVisible(any(LocatorAssertions.IsVisibleOptions.class));

      assertSame(failure, assertThrows(PlaywrightException.class, () -> links.validateIsVisible(element, true)));
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      assertEquals(1, after.get());
      verify(target).count();
      verifyNoMoreInteractions(target);
      verify(service, never()).isVisible(Key.CHECKOUT, selector);
      verify(service, never()).isEnabled(Key.CHECKOUT, selector);
   }

   @Test
   void invalidConfigurationAndUnmigratedComponentsFailWithoutSoftening() {
      when(config.validationTimeout()).thenReturn(0L);
      assertThrows(IllegalArgumentException.class, () -> links.validateIsVisible(element, true));
      assertEquals(0, before.get());
      when(config.validationTimeout()).thenReturn(240L);
      doThrow(new UnsupportedOperationException("implement target")).when(component).validationTarget(selector);
      assertThrows(UnsupportedOperationException.class, () -> links.validateIsVisible(element, true));
      assertEquals(1, after.get());
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      assertions.verifyNoInteractions();
   }

   @Test
   void beforeHookErrorsAreNotSoftenedAndAfterHookCannotMaskNativeFailure() {
      AssertionError beforeFailure = new AssertionError("before failed");
      when(element.before()).thenReturn(ignored -> { throw beforeFailure; });
      assertSame(beforeFailure, assertThrows(AssertionError.class, () -> links.validateIsVisible(element, true)));
      assertEquals(0, after.get());
      verify(element, never()).locator();
      when(element.before()).thenReturn(ignored -> before.incrementAndGet());
      AssertionError nativeFailure = new AssertionError("native mismatch");
      IllegalStateException afterFailure = new IllegalStateException("after failed");
      doThrow(nativeFailure).when(nativeCheck).isVisible(any(LocatorAssertions.IsVisibleOptions.class));
      doReturn(false).when(service).isVisible(Key.CHECKOUT, selector);
      when(element.after()).thenReturn(ignored -> { throw afterFailure; });

      assertSame(nativeFailure, assertThrows(AssertionError.class, () -> links.validateIsVisible(element)));
      assertArrayEquals(new Throwable[]{afterFailure}, nativeFailure.getSuppressed());
      assertEquals(false, storedState());
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @Test
   void existingActionsAndObservationsKeepTheirComponentBehavior() {
      doReturn(true).when(service).isVisible(Key.CHECKOUT, selector);
      assertSame(owner, links.click(element));
      assertSame(owner, links.doubleClick(element));
      assertSame(owner, links.isVisible(element));

      verify(service).click(Key.CHECKOUT, selector);
      verify(service).doubleClick(Key.CHECKOUT, selector);
      verify(service).isVisible(Key.CHECKOUT, selector);
      verify(component, never()).validationTarget(any());
      verify(service, never()).prepareVisibilityValidation(any(), any(), anyBoolean(), any());
      verify(service, never()).prepareEnabledValidation(any(), any(), anyBoolean(), any());
      assertEquals(true, storedState());
      assertions.verifyNoInteractions();
   }

   @Test
   void aCustomCoreOnlyServiceKeepsActionsButMustSupplyTheNativeCapabilityForValidation() {
      LinkServiceCore<PwElement, PwBy> coreOnly = mock(LinkServiceCore.class);
      var custom = new LinkServiceFluent<>(owner, storage, coreOnly, page);
      assertSame(owner, custom.click(element));
      assertThrows(IllegalStateException.class, () -> custom.validateIsVisible(element, true));
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      when(config.validationRetryEnabled()).thenReturn(false);
      when(coreOnly.isVisible(Key.CHECKOUT, selector)).thenReturn(true);
      assertSame(owner, custom.validateIsVisible(element));
      assertEquals(true, storedState());
   }

   private UiServiceFluent<?> validate(State state, boolean soft) {
      return switch (state) {
         case VISIBLE -> links.validateIsVisible(element, soft);
         case HIDDEN -> links.validateIsHidden(element, soft);
         case ENABLED -> links.validateIsEnabled(element, soft);
         case DISABLED -> links.validateIsDisabled(element, soft);
      };
   }

   private enum State {
      VISIBLE, HIDDEN, ENABLED, DISABLED
   }

   private Boolean storedState() {
      return storage.sub(UI).get(Key.CHECKOUT, Boolean.class);
   }

   private enum Key implements LinkComponentType {
      CHECKOUT, OTHER;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private static final class ErrorMarker {
   }
}
