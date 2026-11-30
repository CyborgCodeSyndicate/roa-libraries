package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import io.cyborgcode.roa.ui.components.radio.RadioServiceCore;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.elements.RadioUiElementCore;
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
class RadioServiceFluentCoreTest {

   private enum Key implements RadioComponentType {
      RADIO;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore uiService;
   private RadioServiceCore<BaseUiElement, Object> service;
   private RadioUiElementCore element;
   private Storage storage;
   private RadioServiceFluentCore fluent;

   @BeforeEach
   void setUp() {
      uiService = mock(UiServiceFluentCore.class);
      service = mock(RadioServiceCore.class);
      element = mock(RadioUiElementCore.class);
      storage = new Storage();
      when(element.locator()).thenReturn("#radio");
      doReturn(Key.RADIO).when(element).enumImpl();
      doReturn(Key.RADIO).when(element).componentType();
      when(element.before()).thenReturn((Consumer<Object>) ignored -> {});
      when(element.after()).thenReturn((Consumer<Object>) ignored -> {});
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
      fluent = new RadioServiceFluentCore(uiService, storage, service, new Object());
   }

   @Test
   void selectsAndStoresObservedStates() {
      when(service.isEnabled((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio"))).thenReturn(true);
      when(service.isSelected((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio"))).thenReturn(false);
      when(service.isVisible((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio"))).thenReturn(true);

      assertSame(uiService, fluent.select(element));
      verify(service).select((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio"));
      assertSame(uiService, fluent.isEnabled(element));
      assertEquals(true, storage.sub(UI).get(Key.RADIO, Object.class));
      assertSame(uiService, fluent.isSelected(element));
      assertEquals(false, storage.sub(UI).get(Key.RADIO, Object.class));
      assertSame(uiService, fluent.isVisible(element));
      assertEquals(true, storage.sub(UI).get(Key.RADIO, Object.class));
   }

   @Test
   void validatesPositiveAndNegativeBooleanStates() {
      when(service.isEnabled((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio"))).thenReturn(true, false);
      when(service.isSelected((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio"))).thenReturn(true, false);
      when(service.isVisible((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio"))).thenReturn(true, false);

      assertSame(uiService, fluent.validateIsEnabled(element));
      assertSame(uiService, fluent.validateIsDisabled(element, true));
      assertSame(uiService, fluent.validateIsSelected(element, true));
      assertSame(uiService, fluent.validateIsNotSelected(element));
      assertSame(uiService, fluent.validateIsVisible(element));
      assertSame(uiService, fluent.validateIsHidden(element, true));
   }

   @Test
   void validatesSelectedValueAndAvailableInputs() {
      when(service.getSelected((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio"))).thenReturn("A");
      when(service.getAll((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio"))).thenReturn(List.of("A", "B"));

      assertSame(uiService, fluent.getSelected(element));
      assertEquals("A", storage.sub(UI).get(Key.RADIO, Object.class));
      assertSame(uiService, fluent.validateSelected(element, "A"));
      assertSame(uiService, fluent.getAll(element));
      assertSame(uiService, fluent.validateAllRadioInputs(element, true, "A", "B"));
      assertThrows(AssertionError.class, () -> fluent.validateSelected(element, "B"));
   }

   @Test
   void validatesOppositeAssertionModesForEnabledSelectedAndVisibleStates() {
      when(service.isEnabled((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio")))
            .thenReturn(true, false);
      when(service.isSelected((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio")))
            .thenReturn(true, false);
      when(service.isVisible((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio")))
            .thenReturn(true, false);

      assertSame(uiService, fluent.validateIsEnabled(element, true));
      assertSame(uiService, fluent.validateIsDisabled(element));
      assertSame(uiService, fluent.validateIsSelected(element));
      assertSame(uiService, fluent.validateIsNotSelected(element, true));
      assertSame(uiService, fluent.validateIsVisible(element, true));
      assertSame(uiService, fluent.validateIsHidden(element));
   }

   @Test
   void validatesSelectedTextAndAllInputsInBothAssertionModes() {
      when(service.getSelected((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio"))).thenReturn("A");
      when(service.getAll((RadioComponentType) eq(Key.RADIO), (Object) eq("#radio"))).thenReturn(List.of("A", "B"));

      assertSame(uiService, fluent.validateSelected(element, "A", true));
      assertSame(uiService, fluent.validateAllRadioInputs(element, "A", "B"));
      assertThrows(AssertionError.class, () -> fluent.validateAllRadioInputs(element, true, "C"));
   }
}
