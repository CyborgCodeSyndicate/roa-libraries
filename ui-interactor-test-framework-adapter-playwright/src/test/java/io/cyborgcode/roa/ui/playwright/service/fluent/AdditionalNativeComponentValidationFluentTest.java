package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import io.cyborgcode.roa.framework.assertion.CustomSoftAssertion;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.elements.UiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.components.toggle.ToggleComponentType;
import io.cyborgcode.roa.ui.playwright.components.toggle.Toggle;
import io.cyborgcode.roa.ui.playwright.components.toggle.ToggleServiceImpl;
import io.cyborgcode.roa.ui.playwright.elements.ToggleUiElement;
import io.cyborgcode.roa.ui.components.tab.TabComponentType;
import io.cyborgcode.roa.ui.playwright.components.tab.Tab;
import io.cyborgcode.roa.ui.playwright.components.tab.TabServiceImpl;
import io.cyborgcode.roa.ui.playwright.elements.TabUiElement;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.playwright.components.radio.Radio;
import io.cyborgcode.roa.ui.playwright.components.radio.RadioServiceImpl;
import io.cyborgcode.roa.ui.playwright.elements.RadioUiElement;
import io.cyborgcode.roa.ui.components.alert.AlertComponentType;
import io.cyborgcode.roa.ui.playwright.components.alert.Alert;
import io.cyborgcode.roa.ui.playwright.components.alert.AlertServiceImpl;
import io.cyborgcode.roa.ui.playwright.elements.AlertUiElement;
import io.cyborgcode.roa.ui.components.modal.ModalComponentType;
import io.cyborgcode.roa.ui.playwright.components.modal.Modal;
import io.cyborgcode.roa.ui.playwright.components.modal.ModalServiceImpl;
import io.cyborgcode.roa.ui.playwright.elements.ModalUiElement;
import java.util.function.Consumer;
import java.util.function.Function;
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

class AdditionalNativeComponentValidationFluentTest {

   private static final String TEXT = "  A title\nwith spaces  ";
   private final UiServiceFluent<?> owner = mock(UiServiceFluent.class);
   private final Page page = mock(Page.class);
   private final Storage storage = new Storage();
   private final UiConfig config = mock(UiConfig.class);
   private final CustomSoftAssertion softly = new CustomSoftAssertion();
   private final PwBy selector = PwBy.css("#container");
   private final Locator target = mock(Locator.class);
   private final LocatorAssertions assertions = mock(LocatorAssertions.class);
   private int before;
   private int after;
   private MockedStatic<UiConfigHolder> configuration;
   private MockedStatic<PlaywrightAssertions> nativeAssertions;

   private final Toggle toggle = mock(Toggle.class, CALLS_REAL_METHODS);
   private final ToggleUiElement toggleElement = mock(ToggleUiElement.class);
   private final ToggleServiceFluent<UiServiceFluent<?>> toggles = new ToggleServiceFluent<>(owner, storage,
         new ToggleServiceImpl(page) {
            @Override
            protected Toggle createComponent(ToggleComponentType type) {
               return toggle;
            }
         }, page);

   private final Tab tab = mock(Tab.class, CALLS_REAL_METHODS);
   private final TabUiElement tabElement = mock(TabUiElement.class);
   private final TabServiceFluent<UiServiceFluent<?>> tabs = new TabServiceFluent<>(owner, storage,
         new TabServiceImpl(page) {
            @Override
            protected Tab createComponent(TabComponentType type) {
               return tab;
            }
         }, page);

   private final Radio radio = mock(Radio.class, CALLS_REAL_METHODS);
   private final RadioUiElement radioElement = mock(RadioUiElement.class);
   private final RadioServiceFluent<UiServiceFluent<?>> radios = new RadioServiceFluent<>(owner, storage,
         new RadioServiceImpl(page) {
            @Override
            protected Radio createComponent(RadioComponentType type) {
               return radio;
            }
         }, page);

   private final Alert alert = mock(Alert.class, CALLS_REAL_METHODS);
   private final AlertUiElement alertElement = mock(AlertUiElement.class);
   private final AlertServiceFluent<UiServiceFluent<?>> alerts = new AlertServiceFluent<>(owner, storage,
         new AlertServiceImpl(page) {
            @Override
            protected Alert createComponent(AlertComponentType type) {
               return alert;
            }
         }, page);

   private final Modal modal = mock(Modal.class, CALLS_REAL_METHODS);
   private final ModalUiElement modalElement = mock(ModalUiElement.class);
   private final ModalServiceFluent<UiServiceFluent<?>> modals = new ModalServiceFluent<>(owner, storage,
         new ModalServiceImpl(page) {
            @Override
            protected Modal createComponent(ModalComponentType type) {
               return modal;
            }
         }, page);

   @BeforeEach
   void setUp() {
      configuration = mockStatic(UiConfigHolder.class);
      configuration.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);
      when(config.validationRetryEnabled()).thenReturn(true);
      when(config.validationTimeout()).thenReturn(240L);
      nativeAssertions = mockStatic(PlaywrightAssertions.class);
      nativeAssertions.when(() -> PlaywrightAssertions.assertThat(target)).thenReturn(assertions);
      PwElement wrapped = PwElement.of(PwElement.of(target));
      doReturn(wrapped).when(toggle).validationTarget(selector);
      doReturn(wrapped).when(toggle).activationValidationTarget(selector);
      doReturn(wrapped).when(tab).validationTarget(selector);
      doReturn(wrapped).when(tab).visibilityValidationTarget(selector);
      doReturn(wrapped).when(tab).selectionValidationTarget(selector);
      doReturn(wrapped).when(radio).validationTarget(selector);
      doReturn(wrapped).when(radio).selectionValidationTarget(selector);
      doReturn(wrapped).when(radio).visibilityValidationTarget(selector);
      doReturn(wrapped).when(alert).validationTarget(selector);
      doReturn(wrapped).when(alert).valueValidationTarget(selector);
      doReturn(wrapped).when(modal).validationTarget();
      doReturn(wrapped).when(modal).titleValidationTarget();
      doReturn(wrapped).when(modal).contentTitleValidationTarget();
      doReturn(wrapped).when(modal).bodyTextValidationTarget();
      configureElement(toggleElement);
      configureElement(tabElement);
      configureElement(radioElement);
      configureElement(alertElement);
      configureElement(modalElement);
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
   void nativeOverloadsUseTheActualTargetAndStoreConfirmedValue(State state) {
      assertSame(owner, validate(state, false));
      assertEquals(state.expected, stored(state));
      storage.sub(UI).put(Key.FIELD, "old result");
      assertSame(owner, validate(state, true));
      assertEquals(state.expected, stored(state));
      verifyAssertion(state);
      verify(target, times(2)).count();
      verifyNoMoreInteractions(target, assertions);
      verifyTarget(state);
      verifyStateRead(state, never());
      verify(element(state), state.name().startsWith("MODAL_") ? never() : times(2)).locator();
      assertEquals(2, before);
      assertEquals(2, after);
      assertTrue(softly.assertionErrorsCollected().isEmpty());
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void regularModeUsesTheOriginalGetter(State state) {
      when(config.validationRetryEnabled()).thenReturn(false);
      when(config.validationTimeout()).thenReturn(0L);
      stubRegular(state, state.expected);
      assertSame(owner, validate(state, false));
      assertEquals(state.expected, stored(state));
      assertSame(owner, validate(state, true));
      assertEquals(state.expected, stored(state));
      verifyStateRead(state, times(2));
      verify(config, never()).validationTimeout();
      verifyNoInteractions(target, assertions);
      assertTrue(softly.assertionErrorsCollected().isEmpty());
      assertEquals(2, before);
      assertEquals(2, after);
   }

   @ParameterizedTest
   @EnumSource(value = State.class, names = {"TOGGLE_DISABLED", "TAB_SELECTED", "RADIO_HIDDEN",
         "ALERT_VALUE", "MODAL_TITLE"})
   void regularMismatchStoresObservedValueInHardAndSoftModes(State state) {
      when(config.validationRetryEnabled()).thenReturn(false);
      Object observed = state.expected instanceof Boolean expected ? !expected : "different text";
      stubRegular(state, observed);

      storage.sub(UI).put(Key.FIELD, state.expected);
      assertThrows(AssertionError.class, () -> validate(state, false));
      assertEquals(observed, stored(state));

      storage.sub(UI).put(Key.FIELD, state.expected);
      assertSame(owner, validate(state, true));
      assertEquals(observed, stored(state));
      assertEquals(1, softly.assertionErrorsCollected().size());
      verifyStateRead(state, times(2));
      verifyNoInteractions(target, assertions);
      assertEquals(2, before);
      assertEquals(2, after);
   }

   @ParameterizedTest
   @EnumSource(State.class)
   void nativeModeRejectsInvalidTimeoutBeforeLifecycle(State state) {
      when(config.validationTimeout()).thenReturn(0L);
      storage.sub(UI).put(Key.FIELD, state.expected);
      assertThrows(IllegalArgumentException.class, () -> validate(state, false));
      assertThrows(IllegalArgumentException.class, () -> validate(state, true));
      assertEquals(state.expected, stored(state));
      verifyStateRead(state, never());
      verifyNoInteractions(target, assertions);
      assertEquals(0, before);
      assertEquals(0, after);
   }

   @Test
   void modalPreparationFailureDoesNotReadDescriptorLocatorAndClearsStorage() {
      doThrow(new UnsupportedOperationException("missing target")).when(modal).titleValidationTarget();
      storage.sub(UI).put(Key.FIELD, TEXT);
      storage.sub(UI).put(Key.OTHER, "keep");
      assertThrows(UnsupportedOperationException.class, () -> modals.validateTitle(modalElement, true, TEXT));
      assertNull(storage.sub(UI).get(Key.FIELD, String.class));
      assertEquals("keep", storage.sub(UI).get(Key.OTHER, String.class));
      verify(modalElement, never()).locator();
      assertEquals(1, before);
      assertEquals(1, after);
   }

   @Test
   void modalHardAndSoftFailuresStoreObservedValueWithoutDescriptorLocator() {
      doThrow(new AssertionError("timeout")).when(assertions).hasJSProperty(eq("innerText"), eq(TEXT), any());
      storage.sub(UI).put(Key.FIELD, TEXT);
      doReturn("different title").when(modal).getTitle();
      assertThrows(AssertionError.class, () -> modals.validateTitle(modalElement, TEXT));
      assertEquals("different title", storage.sub(UI).get(Key.FIELD, String.class));
      storage.sub(UI).put(Key.FIELD, TEXT);
      assertSame(owner, modals.validateTitle(modalElement, true, TEXT));
      assertEquals("different title", storage.sub(UI).get(Key.FIELD, String.class));
      assertEquals(1, softly.assertionErrorsCollected().size());
      verify(modal, times(2)).getTitle();
      verify(modalElement, never()).locator();
      assertEquals(2, after);
   }

   @Test
   void modalGetterFailureClearsStorageWithoutReadingDescriptorLocator() {
      AssertionError failure = new AssertionError("native timeout");
      IllegalStateException getterFailure = new IllegalStateException("modal closed");
      stubNativeFailure(State.MODAL_TITLE, failure);
      doThrow(getterFailure).when(modal).getTitle();
      storage.sub(UI).put(Key.FIELD, TEXT);
      storage.sub(UI).put(Key.OTHER, "keep");

      assertSame(failure, assertThrows(AssertionError.class, () -> validate(State.MODAL_TITLE, false)));
      assertArrayEquals(new Throwable[]{getterFailure}, failure.getSuppressed());
      assertFalse(storage.sub(UI).getData().containsKey(Key.FIELD));
      assertEquals("keep", storage.sub(UI).get(Key.OTHER, String.class));
      verify(modal).getTitle();
      verify(modalElement, never()).locator();
      assertEquals(1, before);
      assertEquals(1, after);
   }

   @Test
   void nativeModalSelectorErrorClearsStorageWithoutReadingTitleOrDescriptorLocator() {
      var error = PlaywrightAssertionFailureFixture.failure("Locator expected to have JavaScript property 'innerText'\n"
            + "Error: strict mode violation: title resolved to 2 elements:\nExpected: " + TEXT + "\nReceived: null",
            TEXT, null);
      stubNativeFailure(State.MODAL_TITLE, error);
      stubRegular(State.MODAL_TITLE, "would be read");
      storage.sub(UI).put(Key.FIELD, TEXT);

      assertSame(error, assertThrows(AssertionError.class, () -> validate(State.MODAL_TITLE, false)));
      assertFalse(storage.sub(UI).getData().containsKey(Key.FIELD));
      storage.sub(UI).put(Key.FIELD, TEXT);
      assertSame(owner, validate(State.MODAL_TITLE, true));
      assertFalse(storage.sub(UI).getData().containsKey(Key.FIELD));
      assertEquals(1, softly.assertionErrorsCollected().size());
      assertTrue(softly.assertionErrorsCollected().get(0).getMessage().contains(error.getMessage()));
      verify(modal, never()).getTitle();
      verify(modalElement, never()).locator();
      assertEquals(2, before);
      assertEquals(2, after);
   }

   @Test
   void radioGroupValidationsKeepRegularBehaviorWhenRetriesAreDisabled() {
      when(config.validationRetryEnabled()).thenReturn(false);
      doReturn("A").when(radio).getSelected(selector);
      doReturn(java.util.List.of("A", "B")).when(radio).getAll(selector);
      assertSame(owner, radios.validateSelected(radioElement, "A"));
      assertSame(owner, radios.validateAllRadioInputs(radioElement, "A", "B"));
      assertSame(owner, radios.validateSelected(radioElement, "A", true));
      assertSame(owner, radios.validateAllRadioInputs(radioElement, true, "A", "B"));
      verify(radio, times(2)).getSelected(selector);
      verify(radio, times(2)).getAll(selector);
      verifyNoInteractions(target, assertions);
   }


   @Test
   void customTabPreparationIsUsedWithoutResolvingDefaultTargets() {
      Runnable custom = mock(Runnable.class);
      doReturn(custom).when(tab).prepareSelectedValidation(selector, false, java.time.Duration.ofMillis(240));
      assertSame(owner, tabs.validateIsNotSelected(tabElement));
      verify(custom).run();
      verify(tab, never()).selectionValidationTarget(selector);
      verifyNoInteractions(target, assertions);
      assertEquals(false, storage.sub(UI).get(Key.FIELD, Boolean.class));
   }

   @Test
   void radioVisibilityCanUseAnIndependentTarget() {
      Locator label = mock(Locator.class);
      LocatorAssertions labelAssertions = mock(LocatorAssertions.class);
      doReturn(PwElement.of(label)).when(radio).visibilityValidationTarget(selector);
      nativeAssertions.when(() -> PlaywrightAssertions.assertThat(label)).thenReturn(labelAssertions);

      assertSame(owner, radios.validateIsVisible(radioElement));
      verify(label).count();
      verify(labelAssertions).isVisible(argThat(options -> options.timeout == 240));
      verifyNoInteractions(target, assertions);
   }

   @ParameterizedTest
   @EnumSource(value = State.class, names = {"ALERT_VALUE", "MODAL_TITLE", "MODAL_CONTENT_TITLE", "MODAL_BODY_TEXT"})
   void textValidationAcceptsEmptyStringsAndRejectsNull(State state) {
      Function<String, UiServiceFluent<?>> validation = switch (state) {
         case ALERT_VALUE -> value -> alerts.validateValue(alertElement, value);
         case MODAL_TITLE -> value -> modals.validateTitle(modalElement, value);
         case MODAL_CONTENT_TITLE -> value -> modals.validateContentTitle(modalElement, value);
         case MODAL_BODY_TEXT -> value -> modals.validateBodyText(modalElement, value);
         default -> throw new IllegalArgumentException("Unsupported text validation: " + state);
      };

      assertSame(owner, validation.apply(""));
      assertEquals("", stored(state));
      verify(assertions).hasJSProperty(eq("innerText"), eq(""), any());
      assertThrows(IllegalArgumentException.class, () -> validation.apply(null));
      verifyNoMoreInteractions(assertions);
      if (state != State.ALERT_VALUE) {
         verify(modalElement, never()).locator();
      }
   }

   private void configureElement(UiElementCore<PwBy, Page> element) {
      doReturn(Key.FIELD).when(element).componentType();
      doReturn(Key.FIELD).when(element).enumImpl();
      when(element.locator()).thenAnswer(ignored -> {
         if (config.validationRetryEnabled()) {
            assertTrue(before > 0);
         }
         return selector;
      });
      when(element.before()).thenReturn(ignored -> before++);
      when(element.after()).thenReturn(ignored -> after++);
   }

   private Object stored(State state) {
      return storage.sub(UI).get(Key.FIELD, state.expected.getClass());
   }

   private UiServiceFluent<?> validate(State state, boolean soft) {
      return switch (state) {
         case TOGGLE_ENABLED -> soft ? toggles.validateIsEnabled(toggleElement, true) : toggles.validateIsEnabled(toggleElement);
         case TOGGLE_DISABLED -> soft ? toggles.validateIsDisabled(toggleElement, true) : toggles.validateIsDisabled(toggleElement);
         case TOGGLE_ACTIVATED -> soft ? toggles.validateIsActivated(toggleElement, true) : toggles.validateIsActivated(toggleElement);
         case TOGGLE_DEACTIVATED -> soft ? toggles.validateIsDeactivated(toggleElement, true) : toggles.validateIsDeactivated(toggleElement);
         case TAB_ENABLED -> soft ? tabs.validateIsEnabled(tabElement, true) : tabs.validateIsEnabled(tabElement);
         case TAB_DISABLED -> soft ? tabs.validateIsDisabled(tabElement, true) : tabs.validateIsDisabled(tabElement);
         case TAB_VISIBLE -> soft ? tabs.validateIsVisible(tabElement, true) : tabs.validateIsVisible(tabElement);
         case TAB_HIDDEN -> soft ? tabs.validateIsHidden(tabElement, true) : tabs.validateIsHidden(tabElement);
         case TAB_SELECTED -> soft ? tabs.validateIsSelected(tabElement, true) : tabs.validateIsSelected(tabElement);
         case TAB_NOT_SELECTED -> soft ? tabs.validateIsNotSelected(tabElement, true) : tabs.validateIsNotSelected(tabElement);
         case RADIO_ENABLED -> soft ? radios.validateIsEnabled(radioElement, true) : radios.validateIsEnabled(radioElement);
         case RADIO_DISABLED -> soft ? radios.validateIsDisabled(radioElement, true) : radios.validateIsDisabled(radioElement);
         case RADIO_SELECTED -> soft ? radios.validateIsSelected(radioElement, true) : radios.validateIsSelected(radioElement);
         case RADIO_NOT_SELECTED -> soft ? radios.validateIsNotSelected(radioElement, true) : radios.validateIsNotSelected(radioElement);
         case RADIO_VISIBLE -> soft ? radios.validateIsVisible(radioElement, true) : radios.validateIsVisible(radioElement);
         case RADIO_HIDDEN -> soft ? radios.validateIsHidden(radioElement, true) : radios.validateIsHidden(radioElement);
         case ALERT_VISIBLE -> soft ? alerts.validateIsVisible(alertElement, true) : alerts.validateIsVisible(alertElement);
         case ALERT_HIDDEN -> soft ? alerts.validateIsHidden(alertElement, true) : alerts.validateIsHidden(alertElement);
         case ALERT_VALUE -> soft ? alerts.validateValue(alertElement, TEXT, true) : alerts.validateValue(alertElement, TEXT);
         case MODAL_OPENED -> soft ? modals.validateIsOpened(modalElement, true) : modals.validateIsOpened(modalElement);
         case MODAL_CLOSED -> soft ? modals.validateIsClosed(modalElement, true) : modals.validateIsClosed(modalElement);
         case MODAL_TITLE -> soft ? modals.validateTitle(modalElement, true, TEXT) : modals.validateTitle(modalElement, TEXT);
         case MODAL_CONTENT_TITLE -> soft ? modals.validateContentTitle(modalElement, true, TEXT) : modals.validateContentTitle(modalElement, TEXT);
         case MODAL_BODY_TEXT -> soft ? modals.validateBodyText(modalElement, true, TEXT) : modals.validateBodyText(modalElement, TEXT);
      };
   }

   private UiElementCore<PwBy, Page> element(State state) {
      return switch (state) {
         case TOGGLE_ENABLED, TOGGLE_DISABLED, TOGGLE_ACTIVATED, TOGGLE_DEACTIVATED -> toggleElement;
         case TAB_ENABLED, TAB_DISABLED, TAB_VISIBLE, TAB_HIDDEN, TAB_SELECTED, TAB_NOT_SELECTED -> tabElement;
         case RADIO_ENABLED, RADIO_DISABLED, RADIO_SELECTED, RADIO_NOT_SELECTED, RADIO_VISIBLE, RADIO_HIDDEN -> radioElement;
         case ALERT_VISIBLE, ALERT_HIDDEN, ALERT_VALUE -> alertElement;
         case MODAL_OPENED, MODAL_CLOSED, MODAL_TITLE, MODAL_CONTENT_TITLE, MODAL_BODY_TEXT -> modalElement;
      };
   }

   private void verifyAssertion(State state) {
      switch (state) {
         case TOGGLE_ENABLED -> verify(assertions, times(2)).isEnabled(argThat(options -> options.timeout == 240));
         case TOGGLE_DISABLED -> verify(assertions, times(2)).isDisabled(argThat(options -> options.timeout == 240));
         case TOGGLE_ACTIVATED -> verify(assertions, times(2)).isChecked(argThat(options -> options.timeout == 240 && options.checked == true));
         case TOGGLE_DEACTIVATED -> verify(assertions, times(2)).isChecked(argThat(options -> options.timeout == 240 && options.checked == false));
         case TAB_ENABLED -> verify(assertions, times(2)).isEnabled(argThat(options -> options.timeout == 240));
         case TAB_DISABLED -> verify(assertions, times(2)).isDisabled(argThat(options -> options.timeout == 240));
         case TAB_VISIBLE -> verify(assertions, times(2)).isVisible(argThat(options -> options.timeout == 240));
         case TAB_HIDDEN -> verify(assertions, times(2)).isHidden(argThat(options -> options.timeout == 240));
         case TAB_SELECTED -> verify(assertions, times(2)).hasAttribute(eq("aria-selected"), eq("true"), argThat(options -> options.timeout == 240));
         case TAB_NOT_SELECTED -> verify(assertions, times(2)).hasAttribute(eq("aria-selected"), eq("false"), argThat(options -> options.timeout == 240));
         case RADIO_ENABLED -> verify(assertions, times(2)).isEnabled(argThat(options -> options.timeout == 240));
         case RADIO_DISABLED -> verify(assertions, times(2)).isDisabled(argThat(options -> options.timeout == 240));
         case RADIO_SELECTED -> verify(assertions, times(2)).isChecked(argThat(options -> options.timeout == 240 && options.checked == true));
         case RADIO_NOT_SELECTED -> verify(assertions, times(2)).isChecked(argThat(options -> options.timeout == 240 && options.checked == false));
         case RADIO_VISIBLE -> verify(assertions, times(2)).isVisible(argThat(options -> options.timeout == 240));
         case RADIO_HIDDEN -> verify(assertions, times(2)).isHidden(argThat(options -> options.timeout == 240));
         case ALERT_VISIBLE -> verify(assertions, times(2)).isVisible(argThat(options -> options.timeout == 240));
         case ALERT_HIDDEN -> verify(assertions, times(2)).isHidden(argThat(options -> options.timeout == 240));
         case ALERT_VALUE -> verify(assertions, times(2)).hasJSProperty(eq("innerText"), eq(TEXT), argThat(options -> options.timeout == 240));
         case MODAL_OPENED -> verify(assertions, times(2)).isVisible(argThat(options -> options.timeout == 240));
         case MODAL_CLOSED -> verify(assertions, times(2)).isHidden(argThat(options -> options.timeout == 240));
         case MODAL_TITLE -> verify(assertions, times(2)).hasJSProperty(eq("innerText"), eq(TEXT), argThat(options -> options.timeout == 240));
         case MODAL_CONTENT_TITLE -> verify(assertions, times(2)).hasJSProperty(eq("innerText"), eq(TEXT), argThat(options -> options.timeout == 240));
         case MODAL_BODY_TEXT -> verify(assertions, times(2)).hasJSProperty(eq("innerText"), eq(TEXT), argThat(options -> options.timeout == 240));
      }
   }

   private void verifyTarget(State state) {
      switch (state) {
         case TOGGLE_ENABLED -> verify(toggle, times(2)).validationTarget(selector);
         case TOGGLE_DISABLED -> verify(toggle, times(2)).validationTarget(selector);
         case TOGGLE_ACTIVATED -> verify(toggle, times(2)).activationValidationTarget(selector);
         case TOGGLE_DEACTIVATED -> verify(toggle, times(2)).activationValidationTarget(selector);
         case TAB_ENABLED -> verify(tab, times(2)).validationTarget(selector);
         case TAB_DISABLED -> verify(tab, times(2)).validationTarget(selector);
         case TAB_VISIBLE -> verify(tab, times(2)).visibilityValidationTarget(selector);
         case TAB_HIDDEN -> verify(tab, times(2)).visibilityValidationTarget(selector);
         case TAB_SELECTED -> verify(tab, times(2)).selectionValidationTarget(selector);
         case TAB_NOT_SELECTED -> verify(tab, times(2)).selectionValidationTarget(selector);
         case RADIO_ENABLED -> verify(radio, times(2)).validationTarget(selector);
         case RADIO_DISABLED -> verify(radio, times(2)).validationTarget(selector);
         case RADIO_SELECTED -> verify(radio, times(2)).selectionValidationTarget(selector);
         case RADIO_NOT_SELECTED -> verify(radio, times(2)).selectionValidationTarget(selector);
         case RADIO_VISIBLE -> verify(radio, times(2)).visibilityValidationTarget(selector);
         case RADIO_HIDDEN -> verify(radio, times(2)).visibilityValidationTarget(selector);
         case ALERT_VISIBLE -> verify(alert, times(2)).validationTarget(selector);
         case ALERT_HIDDEN -> verify(alert, times(2)).validationTarget(selector);
         case ALERT_VALUE -> verify(alert, times(2)).valueValidationTarget(selector);
         case MODAL_OPENED -> verify(modal, times(2)).validationTarget();
         case MODAL_CLOSED -> verify(modal, times(2)).validationTarget();
         case MODAL_TITLE -> verify(modal, times(2)).titleValidationTarget();
         case MODAL_CONTENT_TITLE -> verify(modal, times(2)).contentTitleValidationTarget();
         case MODAL_BODY_TEXT -> verify(modal, times(2)).bodyTextValidationTarget();
      }
   }

   private void stubRegular(State state, Object value) {
      switch (state) {
         case TOGGLE_ENABLED -> doReturn(value).when(toggle).isEnabled(selector);
         case TOGGLE_DISABLED -> doReturn(value).when(toggle).isEnabled(selector);
         case TOGGLE_ACTIVATED -> doReturn(value).when(toggle).isActivated(selector);
         case TOGGLE_DEACTIVATED -> doReturn(value).when(toggle).isActivated(selector);
         case TAB_ENABLED -> doReturn(value).when(tab).isEnabled(selector);
         case TAB_DISABLED -> doReturn(value).when(tab).isEnabled(selector);
         case TAB_VISIBLE -> doReturn(value).when(tab).isVisible(selector);
         case TAB_HIDDEN -> doReturn(value).when(tab).isVisible(selector);
         case TAB_SELECTED -> doReturn(value).when(tab).isSelected(selector);
         case TAB_NOT_SELECTED -> doReturn(value).when(tab).isSelected(selector);
         case RADIO_ENABLED -> doReturn(value).when(radio).isEnabled(selector);
         case RADIO_DISABLED -> doReturn(value).when(radio).isEnabled(selector);
         case RADIO_SELECTED -> doReturn(value).when(radio).isSelected(selector);
         case RADIO_NOT_SELECTED -> doReturn(value).when(radio).isSelected(selector);
         case RADIO_VISIBLE -> doReturn(value).when(radio).isVisible(selector);
         case RADIO_HIDDEN -> doReturn(value).when(radio).isVisible(selector);
         case ALERT_VISIBLE -> doReturn(value).when(alert).isVisible(selector);
         case ALERT_HIDDEN -> doReturn(value).when(alert).isVisible(selector);
         case ALERT_VALUE -> doReturn(value).when(alert).getValue(selector);
         case MODAL_OPENED -> doReturn(value).when(modal).isOpened();
         case MODAL_CLOSED -> doReturn(value).when(modal).isOpened();
         case MODAL_TITLE -> doReturn(value).when(modal).getTitle();
         case MODAL_CONTENT_TITLE -> doReturn(value).when(modal).getContentTitle();
         case MODAL_BODY_TEXT -> doReturn(value).when(modal).getBodyText();
      }
   }


   @ParameterizedTest
   @EnumSource(State.class)
   void nativeMismatchStoresObservedResultsAndRunsAfterHook(State state) {
      AssertionError failure = new AssertionError("native timeout");
      stubNativeFailure(state, failure);
      Object observed = state.expected instanceof Boolean expected ? !expected : "different text";
      stubRegular(state, observed);
      storage.sub(UI).put(Key.FIELD, state.expected);
      storage.sub(UI).put(Key.OTHER, "keep");
      assertSame(failure, assertThrows(AssertionError.class, () -> validate(state, false)));
      assertEquals(observed, stored(state));
      storage.sub(UI).put(Key.FIELD, state.expected);
      assertSame(owner, validate(state, true));
      assertEquals(observed, stored(state));
      assertEquals("keep", storage.sub(UI).get(Key.OTHER, String.class));
      assertEquals(1, softly.assertionErrorsCollected().size());
      verifyStateRead(state, times(2));
      assertEquals(2, before);
      assertEquals(2, after);
   }

   private void stubNativeFailure(State state, AssertionError failure) {
      // Mockito doThrow rewrites the exception stack trace. Preserve the supplied native origin.
      Answer<Void> throwOriginal = invocation -> { throw failure; };
      switch (state) {
         case TOGGLE_ENABLED -> doAnswer(throwOriginal).when(assertions).isEnabled(any());
         case TOGGLE_DISABLED -> doAnswer(throwOriginal).when(assertions).isDisabled(any());
         case TOGGLE_ACTIVATED -> doAnswer(throwOriginal).when(assertions).isChecked(any());
         case TOGGLE_DEACTIVATED -> doAnswer(throwOriginal).when(assertions).isChecked(any());
         case TAB_ENABLED -> doAnswer(throwOriginal).when(assertions).isEnabled(any());
         case TAB_DISABLED -> doAnswer(throwOriginal).when(assertions).isDisabled(any());
         case TAB_VISIBLE -> doAnswer(throwOriginal).when(assertions).isVisible(any());
         case TAB_HIDDEN -> doAnswer(throwOriginal).when(assertions).isHidden(any());
         case TAB_SELECTED -> doAnswer(throwOriginal).when(assertions).hasAttribute(eq("aria-selected"), eq("true"), any());
         case TAB_NOT_SELECTED -> doAnswer(throwOriginal).when(assertions).hasAttribute(eq("aria-selected"), eq("false"), any());
         case RADIO_ENABLED -> doAnswer(throwOriginal).when(assertions).isEnabled(any());
         case RADIO_DISABLED -> doAnswer(throwOriginal).when(assertions).isDisabled(any());
         case RADIO_SELECTED -> doAnswer(throwOriginal).when(assertions).isChecked(any());
         case RADIO_NOT_SELECTED -> doAnswer(throwOriginal).when(assertions).isChecked(any());
         case RADIO_VISIBLE -> doAnswer(throwOriginal).when(assertions).isVisible(any());
         case RADIO_HIDDEN -> doAnswer(throwOriginal).when(assertions).isHidden(any());
         case ALERT_VISIBLE -> doAnswer(throwOriginal).when(assertions).isVisible(any());
         case ALERT_HIDDEN -> doAnswer(throwOriginal).when(assertions).isHidden(any());
         case ALERT_VALUE -> doAnswer(throwOriginal).when(assertions).hasJSProperty(eq("innerText"), eq(TEXT), any());
         case MODAL_OPENED -> doAnswer(throwOriginal).when(assertions).isVisible(any());
         case MODAL_CLOSED -> doAnswer(throwOriginal).when(assertions).isHidden(any());
         case MODAL_TITLE -> doAnswer(throwOriginal).when(assertions).hasJSProperty(eq("innerText"), eq(TEXT), any());
         case MODAL_CONTENT_TITLE -> doAnswer(throwOriginal).when(assertions).hasJSProperty(eq("innerText"), eq(TEXT), any());
         case MODAL_BODY_TEXT -> doAnswer(throwOriginal).when(assertions).hasJSProperty(eq("innerText"), eq(TEXT), any());
      }
   }

   private void verifyStateRead(State state, VerificationMode mode) {
      switch (state) {
         case TOGGLE_ENABLED -> verify(toggle, mode).isEnabled(selector);
         case TOGGLE_DISABLED -> verify(toggle, mode).isEnabled(selector);
         case TOGGLE_ACTIVATED -> verify(toggle, mode).isActivated(selector);
         case TOGGLE_DEACTIVATED -> verify(toggle, mode).isActivated(selector);
         case TAB_ENABLED -> verify(tab, mode).isEnabled(selector);
         case TAB_DISABLED -> verify(tab, mode).isEnabled(selector);
         case TAB_VISIBLE -> verify(tab, mode).isVisible(selector);
         case TAB_HIDDEN -> verify(tab, mode).isVisible(selector);
         case TAB_SELECTED -> verify(tab, mode).isSelected(selector);
         case TAB_NOT_SELECTED -> verify(tab, mode).isSelected(selector);
         case RADIO_ENABLED -> verify(radio, mode).isEnabled(selector);
         case RADIO_DISABLED -> verify(radio, mode).isEnabled(selector);
         case RADIO_SELECTED -> verify(radio, mode).isSelected(selector);
         case RADIO_NOT_SELECTED -> verify(radio, mode).isSelected(selector);
         case RADIO_VISIBLE -> verify(radio, mode).isVisible(selector);
         case RADIO_HIDDEN -> verify(radio, mode).isVisible(selector);
         case ALERT_VISIBLE -> verify(alert, mode).isVisible(selector);
         case ALERT_HIDDEN -> verify(alert, mode).isVisible(selector);
         case ALERT_VALUE -> verify(alert, mode).getValue(selector);
         case MODAL_OPENED -> verify(modal, mode).isOpened();
         case MODAL_CLOSED -> verify(modal, mode).isOpened();
         case MODAL_TITLE -> verify(modal, mode).getTitle();
         case MODAL_CONTENT_TITLE -> verify(modal, mode).getContentTitle();
         case MODAL_BODY_TEXT -> verify(modal, mode).getBodyText();
      }
   }

   private enum State {
      TOGGLE_ENABLED(true),
      TOGGLE_DISABLED(false),
      TOGGLE_ACTIVATED(true),
      TOGGLE_DEACTIVATED(false),
      TAB_ENABLED(true),
      TAB_DISABLED(false),
      TAB_VISIBLE(true),
      TAB_HIDDEN(false),
      TAB_SELECTED(true),
      TAB_NOT_SELECTED(false),
      RADIO_ENABLED(true),
      RADIO_DISABLED(false),
      RADIO_SELECTED(true),
      RADIO_NOT_SELECTED(false),
      RADIO_VISIBLE(true),
      RADIO_HIDDEN(false),
      ALERT_VISIBLE(true),
      ALERT_HIDDEN(false),
      ALERT_VALUE(TEXT),
      MODAL_OPENED(true),
      MODAL_CLOSED(false),
      MODAL_TITLE(TEXT),
      MODAL_CONTENT_TITLE(TEXT),
      MODAL_BODY_TEXT(TEXT);

      private final Object expected;

      State(Object expected) {
         this.expected = expected;
      }
   }

   private enum Key implements ToggleComponentType, TabComponentType, RadioComponentType,
         AlertComponentType, ModalComponentType {
      FIELD, OTHER;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }
}
