package io.cyborgcode.roa.ui.playwright.components;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.toggle.ToggleComponentType;
import io.cyborgcode.roa.ui.playwright.components.toggle.Toggle;
import io.cyborgcode.roa.ui.playwright.components.toggle.ToggleServiceImpl;
import io.cyborgcode.roa.ui.components.tab.TabComponentType;
import io.cyborgcode.roa.ui.playwright.components.tab.Tab;
import io.cyborgcode.roa.ui.playwright.components.tab.TabServiceImpl;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.playwright.components.radio.Radio;
import io.cyborgcode.roa.ui.playwright.components.radio.RadioServiceImpl;
import io.cyborgcode.roa.ui.components.alert.AlertComponentType;
import io.cyborgcode.roa.ui.playwright.components.alert.Alert;
import io.cyborgcode.roa.ui.playwright.components.alert.AlertServiceImpl;
import io.cyborgcode.roa.ui.components.modal.ModalComponentType;
import io.cyborgcode.roa.ui.playwright.components.modal.Modal;
import io.cyborgcode.roa.ui.playwright.components.modal.ModalServiceImpl;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxServiceCore;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.components.loader.LoaderComponentType;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import io.cyborgcode.roa.ui.playwright.components.checkbox.Checkbox;
import io.cyborgcode.roa.ui.playwright.components.checkbox.CheckboxServiceImpl;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import io.cyborgcode.roa.ui.playwright.components.input.Input;
import io.cyborgcode.roa.ui.playwright.components.input.InputServiceImpl;
import io.cyborgcode.roa.ui.playwright.components.loader.Loader;
import io.cyborgcode.roa.ui.playwright.components.loader.LoaderServiceImpl;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NativeComponentServiceTest {

   private final Page firstPage = mock(Page.class);
   private final Page secondPage = mock(Page.class);
   private final AtomicReference<Page> activePage = new AtomicReference<>(firstPage);
   private final PwBy selector = PwBy.css("#container");
   private final Duration timeout = Duration.ofMillis(240);

   @Test
   void loaderDelegatesBothStatesAndFollowsTheActivePage() {
      LoaderComponentType type = mock(LoaderComponentType.class);
      Loader first = mock(Loader.class);
      Loader second = mock(Loader.class);
      Runnable visible = mock(Runnable.class);
      Runnable hidden = mock(Runnable.class);
      Runnable secondVisible = mock(Runnable.class);
      when(first.prepareVisibilityValidation(selector, true, timeout)).thenReturn(visible);
      when(first.prepareVisibilityValidation(selector, false, timeout)).thenReturn(hidden);
      when(second.prepareVisibilityValidation(selector, true, timeout)).thenReturn(secondVisible);

      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getLoaderComponent(type, firstPage)).thenReturn(first);
         factory.when(() -> ComponentFactory.getLoaderComponent(type, secondPage)).thenReturn(second);
         LoaderServiceImpl service = new LoaderServiceImpl(firstPage);
         service.useDriver(activePage::get);

         assertSame(visible, service.prepareVisibilityValidation(type, selector, true, timeout));
         assertSame(hidden, service.prepareVisibilityValidation(type, selector, false, timeout));
         service.waitToBeRemoved(type, selector, 2);
         activePage.set(secondPage);
         assertSame(secondVisible, service.prepareVisibilityValidation(type, selector, true, timeout));
         verify(first).waitToBeRemoved(selector, 2);
         factory.verify(() -> ComponentFactory.getLoaderComponent(type, firstPage), times(1));
         factory.verify(() -> ComponentFactory.getLoaderComponent(type, secondPage), times(1));
      }
   }

   @Test
   void checkboxDelegatesBothAssertionsAndFollowsTheActivePage() {
      CheckboxComponentType type = mock(CheckboxComponentType.class);
      Checkbox first = mock(Checkbox.class);
      Checkbox second = mock(Checkbox.class);
      Runnable selected = mock(Runnable.class);
      Runnable enabled = mock(Runnable.class);
      Runnable secondEnabled = mock(Runnable.class);
      when(first.prepareSelectedValidation(selector, timeout)).thenReturn(selected);
      when(first.prepareEnabledValidation(selector, timeout)).thenReturn(enabled);
      when(second.prepareEnabledValidation(selector, timeout)).thenReturn(secondEnabled);

      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getCheckBoxComponent(type, firstPage)).thenReturn(first);
         factory.when(() -> ComponentFactory.getCheckBoxComponent(type, secondPage)).thenReturn(second);
         CheckboxServiceImpl service = new CheckboxServiceImpl(firstPage);
         service.useDriver(activePage::get);

         assertSame(selected, service.prepareSelectedValidation(type, selector, timeout));
         assertSame(enabled, service.prepareEnabledValidation(type, selector, timeout));
         service.select(type, selector);
         activePage.set(secondPage);
         assertSame(secondEnabled, service.prepareEnabledValidation(type, selector, timeout));
         verify(first).select(selector);
         factory.verify(() -> ComponentFactory.getCheckBoxComponent(type, firstPage), times(1));
         factory.verify(() -> ComponentFactory.getCheckBoxComponent(type, secondPage), times(1));
      }
   }

   @Test
   void genericCheckboxCallsReachTheComponentWithConcreteLocatorArrays() {
      CheckboxComponentType type = mock(CheckboxComponentType.class);
      Checkbox component = mock(Checkbox.class, CALLS_REAL_METHODS);
      PwBy another = PwBy.css("#another");
      doReturn(true).when(component).areSelected(selector, another);
      doReturn(true).when(component).areEnabled(selector, another);

      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getCheckBoxComponent(type, firstPage)).thenReturn(component);
         CheckboxServiceImpl service = new CheckboxServiceImpl(firstPage);
         checkGenericCheckboxDispatch(service, type, selector, another);
         verify(component).select(selector, another);
         verify(component).deSelect(selector, another);
         verify(component).areSelected(selector, another);
         verify(component).areEnabled(selector, another);
         var calls = mockingDetails(component).getInvocations();
         assertEquals(4, calls.size());
         for (var call : calls) {
            Object[] rawArguments = call.getRawArguments();
            assertEquals(1, rawArguments.length);
            assertEquals(PwBy[].class, rawArguments[0].getClass(), call.getMethod().getName());
            assertArrayEquals(new PwBy[]{selector, another}, (PwBy[]) rawArguments[0]);
         }
      }
   }

   private static <L> void checkGenericCheckboxDispatch(CheckboxServiceCore<PwElement, L> service,
                                                        CheckboxComponentType type, L first, L second) {
      service.select(type, first, second);
      service.deSelect(type, first, second);
      assertTrue(service.areSelected(type, first, second));
      assertTrue(service.areEnabled(type, first, second));
   }

   @Test
   void inputDelegatesEveryAssertionAndFollowsTheActivePage() {
      InputComponentType type = mock(InputComponentType.class);
      doReturn(Key.INPUT).when(type).getType();
      Input first = mock(Input.class);
      Input second = mock(Input.class);
      Runnable enabled = mock(Runnable.class);
      Runnable disabled = mock(Runnable.class);
      Runnable value = mock(Runnable.class);
      Runnable message = mock(Runnable.class);
      Runnable secondValue = mock(Runnable.class);
      when(first.prepareEnabledValidation(selector, true, timeout)).thenReturn(enabled);
      when(first.prepareEnabledValidation(selector, false, timeout)).thenReturn(disabled);
      when(first.prepareValueValidation(selector, "value", timeout)).thenReturn(value);
      when(first.prepareErrorMessageValidation(selector, "error", timeout)).thenReturn(message);
      when(second.prepareValueValidation(selector, "value", timeout)).thenReturn(secondValue);

      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getInputComponent(type, firstPage)).thenReturn(first);
         factory.when(() -> ComponentFactory.getInputComponent(type, secondPage)).thenReturn(second);
         InputServiceImpl service = new InputServiceImpl(firstPage);
         service.useDriver(activePage::get);

         assertSame(enabled, service.prepareEnabledValidation(type, selector, true, timeout));
         assertSame(disabled, service.prepareEnabledValidation(type, selector, false, timeout));
         assertSame(value, service.prepareValueValidation(type, selector, "value", timeout));
         assertSame(message, service.prepareErrorMessageValidation(type, selector, "error", timeout));
         service.insert(type, selector, "value");
         activePage.set(secondPage);
         assertSame(secondValue, service.prepareValueValidation(type, selector, "value", timeout));
         verify(first).insert(selector, "value");
         factory.verify(() -> ComponentFactory.getInputComponent(type, firstPage), times(1));
         factory.verify(() -> ComponentFactory.getInputComponent(type, secondPage), times(1));
      }
   }

   @Test
   void unimplementedTargetsFailWithTheirOwnInstructions() {
      Loader loader = mock(Loader.class, CALLS_REAL_METHODS);
      Checkbox checkbox = mock(Checkbox.class, CALLS_REAL_METHODS);
      Input input = mock(Input.class, CALLS_REAL_METHODS);

      assertTrue(assertThrows(UnsupportedOperationException.class,
            () -> loader.prepareVisibilityValidation(selector, true, timeout)).getMessage()
            .contains("Loader.validationTarget(PwBy)"));
      assertTrue(assertThrows(UnsupportedOperationException.class,
            () -> checkbox.prepareSelectedValidation(selector, timeout)).getMessage()
            .contains("Checkbox.validationTarget(PwBy)"));
      assertTrue(assertThrows(UnsupportedOperationException.class,
            () -> input.prepareValueValidation(selector, "value", timeout)).getMessage()
            .contains("Input.validationTarget(PwBy)"));
      assertTrue(assertThrows(UnsupportedOperationException.class,
            () -> input.prepareErrorMessageValidation(selector, "message", timeout)).getMessage()
            .contains("Input.errorMessageValidationTarget(PwBy)"));
   }

   @Test
   void rejectsInvalidTimeoutsAndNullStringExpectationsBeforeResolvingTargets() {
      Loader loader = mock(Loader.class, CALLS_REAL_METHODS);
      Checkbox checkbox = mock(Checkbox.class, CALLS_REAL_METHODS);
      Input input = mock(Input.class, CALLS_REAL_METHODS);

      assertThrows(IllegalArgumentException.class,
            () -> loader.prepareVisibilityValidation(selector, true, Duration.ZERO));
      assertThrows(IllegalArgumentException.class,
            () -> checkbox.prepareEnabledValidation(selector, Duration.ofMillis(-1)));
      assertThrows(IllegalArgumentException.class,
            () -> input.prepareEnabledValidation(selector, true, Duration.ZERO));
      assertThrows(IllegalArgumentException.class,
            () -> input.prepareValueValidation(selector, null, timeout));
      assertThrows(IllegalArgumentException.class,
            () -> input.prepareErrorMessageValidation(selector, null, timeout));
      verify(loader, never()).validationTarget(any());
      verify(checkbox, never()).validationTarget(any());
      verify(input, never()).validationTarget(any());
      verify(input, never()).errorMessageValidationTarget(any());
   }

   private enum Key {
      INPUT
   }

   @Test
   void toggleDelegatesNativePreparationAndFollowsActivePage() {
      ToggleComponentType type = mock(ToggleComponentType.class);
      Toggle first = mock(Toggle.class);
      Toggle second = mock(Toggle.class);
      Runnable firstCheck = mock(Runnable.class);
      Runnable secondCheck = mock(Runnable.class);
      when(first.prepareEnabledValidation(selector, true, timeout)).thenReturn(firstCheck);
      when(first.prepareActivatedValidation(selector, false, timeout)).thenReturn(firstCheck);
      when(second.prepareEnabledValidation(selector, true, timeout)).thenReturn(secondCheck);

      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getToggleComponent(type, firstPage)).thenReturn(first);
         factory.when(() -> ComponentFactory.getToggleComponent(type, secondPage)).thenReturn(second);
         ToggleServiceImpl service = new ToggleServiceImpl(firstPage);
         service.useDriver(activePage::get);
         assertSame(firstCheck, service.prepareEnabledValidation(type, selector, true, timeout));
         assertSame(firstCheck, service.prepareActivatedValidation(type, selector, false, timeout));
         activePage.set(secondPage);
         assertSame(secondCheck, service.prepareEnabledValidation(type, selector, true, timeout));
         factory.verify(() -> ComponentFactory.getToggleComponent(type, firstPage), times(1));
         factory.verify(() -> ComponentFactory.getToggleComponent(type, secondPage), times(1));
      }
   }

   @Test
   void tabDelegatesNativePreparationAndFollowsActivePage() {
      TabComponentType type = mock(TabComponentType.class);
      Tab first = mock(Tab.class);
      Tab second = mock(Tab.class);
      Runnable firstCheck = mock(Runnable.class);
      Runnable secondCheck = mock(Runnable.class);
      when(first.prepareEnabledValidation(selector, false, timeout)).thenReturn(firstCheck);
      when(first.prepareVisibilityValidation(selector, true, timeout)).thenReturn(firstCheck);
      when(first.prepareSelectedValidation(selector, false, timeout)).thenReturn(firstCheck);
      when(second.prepareEnabledValidation(selector, false, timeout)).thenReturn(secondCheck);

      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getTabComponent(type, firstPage)).thenReturn(first);
         factory.when(() -> ComponentFactory.getTabComponent(type, secondPage)).thenReturn(second);
         TabServiceImpl service = new TabServiceImpl(firstPage);
         service.useDriver(activePage::get);
         assertSame(firstCheck, service.prepareEnabledValidation(type, selector, false, timeout));
         assertSame(firstCheck, service.prepareVisibilityValidation(type, selector, true, timeout));
         assertSame(firstCheck, service.prepareSelectedValidation(type, selector, false, timeout));
         activePage.set(secondPage);
         assertSame(secondCheck, service.prepareEnabledValidation(type, selector, false, timeout));
         factory.verify(() -> ComponentFactory.getTabComponent(type, firstPage), times(1));
         factory.verify(() -> ComponentFactory.getTabComponent(type, secondPage), times(1));
      }
   }

   @Test
   void radioDelegatesNativePreparationAndFollowsActivePage() {
      RadioComponentType type = mock(RadioComponentType.class);
      Radio first = mock(Radio.class);
      Radio second = mock(Radio.class);
      Runnable firstCheck = mock(Runnable.class);
      Runnable secondCheck = mock(Runnable.class);
      when(first.prepareEnabledValidation(selector, true, timeout)).thenReturn(firstCheck);
      when(first.prepareVisibilityValidation(selector, false, timeout)).thenReturn(firstCheck);
      when(first.prepareSelectedValidation(selector, true, timeout)).thenReturn(firstCheck);
      when(second.prepareEnabledValidation(selector, true, timeout)).thenReturn(secondCheck);

      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getRadioComponent(type, firstPage)).thenReturn(first);
         factory.when(() -> ComponentFactory.getRadioComponent(type, secondPage)).thenReturn(second);
         RadioServiceImpl service = new RadioServiceImpl(firstPage);
         service.useDriver(activePage::get);
         assertSame(firstCheck, service.prepareEnabledValidation(type, selector, true, timeout));
         assertSame(firstCheck, service.prepareVisibilityValidation(type, selector, false, timeout));
         assertSame(firstCheck, service.prepareSelectedValidation(type, selector, true, timeout));
         activePage.set(secondPage);
         assertSame(secondCheck, service.prepareEnabledValidation(type, selector, true, timeout));
         factory.verify(() -> ComponentFactory.getRadioComponent(type, firstPage), times(1));
         factory.verify(() -> ComponentFactory.getRadioComponent(type, secondPage), times(1));
      }
   }

   @Test
   void alertDelegatesNativePreparationAndFollowsActivePage() {
      AlertComponentType type = mock(AlertComponentType.class);
      Alert first = mock(Alert.class);
      Alert second = mock(Alert.class);
      Runnable firstCheck = mock(Runnable.class);
      Runnable secondCheck = mock(Runnable.class);
      when(first.prepareVisibilityValidation(selector, false, timeout)).thenReturn(firstCheck);
      when(first.prepareValueValidation(selector, "text", timeout)).thenReturn(firstCheck);
      when(second.prepareVisibilityValidation(selector, false, timeout)).thenReturn(secondCheck);

      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getAlertComponent(type, firstPage)).thenReturn(first);
         factory.when(() -> ComponentFactory.getAlertComponent(type, secondPage)).thenReturn(second);
         AlertServiceImpl service = new AlertServiceImpl(firstPage);
         service.useDriver(activePage::get);
         assertSame(firstCheck, service.prepareVisibilityValidation(type, selector, false, timeout));
         assertSame(firstCheck, service.prepareValueValidation(type, selector, "text", timeout));
         activePage.set(secondPage);
         assertSame(secondCheck, service.prepareVisibilityValidation(type, selector, false, timeout));
         factory.verify(() -> ComponentFactory.getAlertComponent(type, firstPage), times(1));
         factory.verify(() -> ComponentFactory.getAlertComponent(type, secondPage), times(1));
      }
   }

   @Test
   void modalDelegatesNativePreparationAndFollowsActivePage() {
      ModalComponentType type = mock(ModalComponentType.class);
      Modal first = mock(Modal.class);
      Modal second = mock(Modal.class);
      Runnable firstCheck = mock(Runnable.class);
      Runnable secondCheck = mock(Runnable.class);
      when(first.prepareOpenedValidation(true, timeout)).thenReturn(firstCheck);
      when(first.prepareTitleValidation("title", timeout)).thenReturn(firstCheck);
      when(first.prepareContentTitleValidation("content", timeout)).thenReturn(firstCheck);
      when(first.prepareBodyTextValidation("body", timeout)).thenReturn(firstCheck);
      when(second.prepareOpenedValidation(true, timeout)).thenReturn(secondCheck);

      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getModalComponent(type, firstPage)).thenReturn(first);
         factory.when(() -> ComponentFactory.getModalComponent(type, secondPage)).thenReturn(second);
         ModalServiceImpl service = new ModalServiceImpl(firstPage);
         service.useDriver(activePage::get);
         assertSame(firstCheck, service.prepareOpenedValidation(type, true, timeout));
         assertSame(firstCheck, service.prepareTitleValidation(type, "title", timeout));
         assertSame(firstCheck, service.prepareContentTitleValidation(type, "content", timeout));
         assertSame(firstCheck, service.prepareBodyTextValidation(type, "body", timeout));
         activePage.set(secondPage);
         assertSame(secondCheck, service.prepareOpenedValidation(type, true, timeout));
         factory.verify(() -> ComponentFactory.getModalComponent(type, firstPage), times(1));
         factory.verify(() -> ComponentFactory.getModalComponent(type, secondPage), times(1));
      }
   }

   @Test
   void additionalComponentsRequireNativeTargets() {
      Toggle toggle = mock(Toggle.class, CALLS_REAL_METHODS);
      Tab tab = mock(Tab.class, CALLS_REAL_METHODS);
      Radio radio = mock(Radio.class, CALLS_REAL_METHODS);
      Alert alert = mock(Alert.class, CALLS_REAL_METHODS);
      Modal modal = mock(Modal.class, CALLS_REAL_METHODS);
      assertThrows(UnsupportedOperationException.class, () -> toggle.prepareActivatedValidation(selector, true, timeout));
      assertThrows(UnsupportedOperationException.class, () -> tab.prepareSelectedValidation(selector, true, timeout));
      assertThrows(UnsupportedOperationException.class, () -> radio.prepareSelectedValidation(selector, false, timeout));
      assertThrows(UnsupportedOperationException.class, () -> alert.prepareValueValidation(selector, "", timeout));
      assertThrows(UnsupportedOperationException.class, () -> modal.prepareTitleValidation("", timeout));
      assertThrows(IllegalArgumentException.class, () -> modal.prepareOpenedValidation(true, Duration.ZERO));
   }

}
