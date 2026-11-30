package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.select.SelectComponentType;
import io.cyborgcode.roa.ui.components.select.SelectServiceCore;
import io.cyborgcode.roa.ui.elements.SelectUiElementCore;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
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
class SelectServiceFluentCoreTest {

   private enum Key implements SelectComponentType {
      SELECT;

      @Override
      public Enum<?> getType() {
         return this;
      }
   }

   private UiServiceFluentCore uiService;
   private SelectServiceCore service;
   private SelectUiElementCore element;
   private Storage storage;
   private SelectServiceFluentCore fluent;

   @BeforeEach
   void setUp() {
      uiService = mock(UiServiceFluentCore.class);
      service = mock(SelectServiceCore.class);
      element = mock(SelectUiElementCore.class);
      storage = new Storage();
      when(element.locator()).thenReturn("#select");
      doReturn(Key.SELECT).when(element).enumImpl();
      doReturn(Key.SELECT).when(element).componentType();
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
      fluent = new SelectServiceFluentCore(uiService, storage, service, new Object());
   }

   @Test
   void validatesOptionEnabledUsingEnabledStateEvenWhenOptionIsHidden() {
      when(service.isOptionEnabled((SelectComponentType) eq(Key.SELECT), eq("#select"), eq("A"))).thenReturn(true);
      when(service.isOptionVisible((SelectComponentType) eq(Key.SELECT), eq("#select"), eq("A"))).thenReturn(false);

      assertSame(uiService, fluent.validateIsOptionEnabled(element, "A"));
      verify(service).isOptionEnabled((SelectComponentType) eq(Key.SELECT), eq("#select"), eq("A"));
      assertEquals(true, storage.sub(UI).get(Key.SELECT, Object.class));
   }

   @Test
   void validatesAvailableAndSelectedOptionsIncludingCountAndFailure() {
      when(service.getAvailableOptions((SelectComponentType) eq(Key.SELECT), eq("#select"))).thenReturn(List.of("A", "B"));
      when(service.getSelectedOptions((SelectComponentType) eq(Key.SELECT), eq("#select"))).thenReturn(List.of("B"));

      assertSame(uiService, fluent.getAvailableOptions(element));
      assertEquals(List.of("A", "B"), storage.sub(UI).get(Key.SELECT, Object.class));
      assertSame(uiService, fluent.validateAvailableOptions(element, true, 2));
      assertSame(uiService, fluent.validateAvailableOptions(element, "A"));
      assertSame(uiService, fluent.validateAvailableOptions(element, 2));
      assertThrows(AssertionError.class, () -> fluent.validateAvailableOptions(element, 3));
      assertSame(uiService, fluent.getSelectedOptions(element));
      assertSame(uiService, fluent.validateSelectedOptions(element, true, "B"));
      assertSame(uiService, fluent.validateSelectedOptions(element, "B"));
      assertThrows(AssertionError.class, () -> fluent.validateSelectedOptions(element, "A"));
   }

   @Test
   void selectsByValueAndStrategy() {
      Strategy strategy = mock(Strategy.class);

      assertSame(uiService, fluent.selectOptions(element, "A", "B"));
      assertSame(uiService, fluent.selectOption(element, "A"));
      assertSame(uiService, fluent.selectOptions(element, strategy));
      assertEquals(3, mockingDetails(service).getInvocations().stream()
            .filter(invocation -> invocation.getMethod().getName().equals("selectOptions")).count());
   }

   @Test
   void validatesVisibleHiddenEnabledAndDisabledOptionsIndependently() {
      when(service.isOptionVisible((SelectComponentType) eq(Key.SELECT), eq("#select"), anyString()))
            .thenReturn(true, false, true, false);
      when(service.isOptionEnabled((SelectComponentType) eq(Key.SELECT), eq("#select"), anyString()))
            .thenReturn(true, false, true, false);

      assertSame(uiService, fluent.isOptionVisible(element, "A"));
      assertSame(uiService, fluent.validateIsOptionHidden(element, "B", true));
      assertSame(uiService, fluent.validateIsOptionVisible(element, "C"));
      assertSame(uiService, fluent.validateIsOptionHidden(element, "D"));

      assertSame(uiService, fluent.isOptionEnabled(element, "A"));
      assertSame(uiService, fluent.validateIsOptionDisabled(element, "B", true));
      assertSame(uiService, fluent.validateIsOptionEnabled(element, "C"));
      assertSame(uiService, fluent.validateIsOptionDisabled(element, "D"));
      assertEquals(false, storage.sub(UI).get(Key.SELECT, Object.class));
   }
}
