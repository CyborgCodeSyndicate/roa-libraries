package io.cyborgcode.roa.ui.components.loader;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoaderServiceImplCoreTest {

   @Test
   void waitsForLoaderToAppearAndDisappearWithinAContainer() {
      TestService service = new TestService();
      BaseUiElement container = mock(BaseUiElement.class);
      when(service.component.isVisible(container)).thenReturn(true);

      service.waitToBeShown(Type.SPINNER, container, 2);
      assertTrue(service.isVisible(Type.SPINNER, container));
      service.waitToBeRemoved(Type.SPINNER, container, 5);

      verify(service.component).waitToBeShown(container, 2);
      verify(service.component).waitToBeRemoved(container, 5);
      assertEquals(1, service.creations);
   }

   @Test
   void passesTheSelectorAndTimeoutsToTheLoaderComponent() {
      TestService service = new TestService();
      Selector selector = new Selector("#spinner");
      when(service.component.isVisible(selector)).thenReturn(true);

      service.waitToBeShown(Type.SPINNER, selector, 3);
      assertTrue(service.isVisible(Type.SPINNER, selector));
      service.waitToBeRemoved(Type.SPINNER, selector, 7);

      verify(service.component).waitToBeShown(selector, 3);
      verify(service.component).waitToBeRemoved(selector, 7);
      assertEquals(1, service.creations);
   }

   @Test
   void waitsForLoaderWithoutAContainer() {
      TestService service = new TestService();

      service.waitToBeShown(Type.SPINNER, 2);
      service.waitToBeRemoved(Type.SPINNER, 5);

      verify(service.component).waitToBeShown(2);
      verify(service.component).waitToBeRemoved(5);
      assertEquals(1, service.creations);
   }

   private enum Type implements LoaderComponentType {
      SPINNER;
      @Override public Enum<?> getType() { return this; }
   }

   private record Selector(String value) { }

   private static class TestService extends LoaderServiceImplCore<BaseUiElement,
         LoaderCore<BaseUiElement, Selector>, Object, Selector> {
      @SuppressWarnings("unchecked")
      private final LoaderCore<BaseUiElement, Selector> component = mock(LoaderCore.class);
      private int creations;

      private TestService() { super(new Object()); }
      @Override protected LoaderCore<BaseUiElement, Selector> createComponent(LoaderComponentType type) {
         creations++;
         return component;
      }
   }
}
