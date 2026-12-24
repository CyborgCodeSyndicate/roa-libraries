package io.cyborgcode.roa.ui.playwright.components.link;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.ui.components.link.LinkComponentType;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.components.factory.ComponentFactory;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LinkServiceImplTest {

   @Test
   void delegatesValidationToTheSelectedComponentAndKeepsExistingActionsOnIt() {
      Page page = mock(Page.class);
      LinkComponentType type = mock(LinkComponentType.class);
      Link component = mock(Link.class);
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
         factory.when(() -> ComponentFactory.getLinkComponent(type, page)).thenReturn(component);
         LinkServiceImpl service = new LinkServiceImpl(page);

         assertSame(visible, service.prepareVisibilityValidation(type, selector, true, timeout));
         assertSame(hidden, service.prepareVisibilityValidation(type, selector, false, timeout));
         assertSame(enabled, service.prepareEnabledValidation(type, selector, true, timeout));
         assertSame(disabled, service.prepareEnabledValidation(type, selector, false, timeout));
         service.click(type, selector);

         factory.verify(() -> ComponentFactory.getLinkComponent(type, page), times(1));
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
   void nativeValidationResolvesTheComponentOnTheCurrentlySelectedPage() {
      Page firstPage = mock(Page.class);
      Page secondPage = mock(Page.class);
      AtomicReference<Page> activePage = new AtomicReference<>(firstPage);
      LinkComponentType type = mock(LinkComponentType.class);
      Link firstLink = mock(Link.class);
      Link secondLink = mock(Link.class);
      PwBy selector = PwBy.css("#container");
      Duration timeout = Duration.ofMillis(240);
      Runnable firstCheck = mock(Runnable.class);
      Runnable secondCheck = mock(Runnable.class);
      when(firstLink.prepareVisibilityValidation(selector, true, timeout)).thenReturn(firstCheck);
      when(secondLink.prepareVisibilityValidation(selector, true, timeout)).thenReturn(secondCheck);

      try (var factory = mockStatic(ComponentFactory.class)) {
         factory.when(() -> ComponentFactory.getLinkComponent(type, firstPage)).thenReturn(firstLink);
         factory.when(() -> ComponentFactory.getLinkComponent(type, secondPage)).thenReturn(secondLink);
         LinkServiceImpl service = new LinkServiceImpl(firstPage);
         service.useDriver(activePage::get);

         assertSame(firstCheck, service.prepareVisibilityValidation(type, selector, true, timeout));
         activePage.set(secondPage);
         assertSame(secondCheck, service.prepareVisibilityValidation(type, selector, true, timeout));
         factory.verify(() -> ComponentFactory.getLinkComponent(type, firstPage));
         factory.verify(() -> ComponentFactory.getLinkComponent(type, secondPage));
      }
   }

   @Test
   void anUnmigratedComponentFailsClearlyRatherThanAssumingItsContainerIsTheLink() {
      Link oldComponent = mock(Link.class, CALLS_REAL_METHODS);

      UnsupportedOperationException failure = assertThrows(UnsupportedOperationException.class,
            () -> oldComponent.prepareVisibilityValidation(PwBy.css("#container"), true, Duration.ofSeconds(1)));

      assertTrue(failure.getMessage().contains("Link.validationTarget"));
   }

   @Test
   void componentRejectsInvalidTimeoutsBeforeResolvingTheLink() {
      Link component = mock(Link.class, CALLS_REAL_METHODS);
      PwBy selector = PwBy.css("#container");

      assertThrows(IllegalArgumentException.class,
            () -> component.prepareEnabledValidation(selector, true, Duration.ZERO));
      verify(component, never()).validationTarget(selector);
   }
}
