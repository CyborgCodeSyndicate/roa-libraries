package io.cyborgcode.roa.ui.playwright.components.button;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import java.time.Duration;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ButtonServiceImplTest {

   @Test
   void delegatesValidationToTheSelectedComponentAndKeepsExistingActionsOnIt() {
      Page page = mock(Page.class);
      ButtonComponentType type = mock(ButtonComponentType.class);
      Button component = mock(Button.class);
      PwBy selector = PwBy.css("#container");
      Duration timeout = Duration.ofMillis(240);
      Runnable visible = mock(Runnable.class);
      Runnable hidden = mock(Runnable.class);
      Runnable enabled = mock(Runnable.class);
      Runnable disabled = mock(Runnable.class);
      when(component.prepareVisibilityValidation(selector, true, timeout)).thenReturn(visible);
      when(component.prepareVisibilityValidation(selector, false, timeout)).thenReturn(hidden);
      when(component.prepareEnabledValidation(selector, true, timeout)).thenReturn(enabled);
      when(component.prepareEnabledValidation(selector, false, timeout)).thenReturn(disabled);
      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getButtonComponent(type, page)).thenReturn(component);
         ButtonServiceImpl service = new ButtonServiceImpl(page);

         assertSame(visible, service.prepareVisibilityValidation(type, selector, true, timeout));
         assertSame(hidden, service.prepareVisibilityValidation(type, selector, false, timeout));
         assertSame(enabled, service.prepareEnabledValidation(type, selector, true, timeout));
         assertSame(disabled, service.prepareEnabledValidation(type, selector, false, timeout));
         service.click(type, selector);

         factory.verify(() -> ComponentFactory.getButtonComponent(type, page), times(1));
         verify(component).prepareVisibilityValidation(selector, true, timeout);
         verify(component).prepareVisibilityValidation(selector, false, timeout);
         verify(component).prepareEnabledValidation(selector, true, timeout);
         verify(component).prepareEnabledValidation(selector, false, timeout);
         verify(component, never()).validationTarget(selector);
         verify(component).click(selector);
         verify(component, never()).isVisible(selector);
      }
   }

   @Test
   void anUnmigratedComponentFailsClearlyRatherThanAssumingItsContainerIsTheButton() {
      Button oldComponent = mock(Button.class, CALLS_REAL_METHODS);

      UnsupportedOperationException failure = assertThrows(UnsupportedOperationException.class,
            () -> oldComponent.prepareVisibilityValidation(PwBy.css("#container"), true, Duration.ofSeconds(1)));

      assertTrue(failure.getMessage().contains("Button.validationTarget"));
   }

   @Test
   void componentRejectsInvalidTimeoutsBeforeResolvingTheButton() {
      Button component = mock(Button.class, CALLS_REAL_METHODS);
      PwBy selector = PwBy.css("#container");

      assertThrows(IllegalArgumentException.class,
            () -> component.prepareEnabledValidation(selector, true, Duration.ZERO));
      verify(component, never()).validationTarget(selector);
   }
}
