package io.cyborgcode.roa.ui.components.loader;

import io.cyborgcode.roa.ui.components.base.BaseUiElement;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoaderServiceCoreTest {

   @Test
   @SuppressWarnings("unchecked")
   void routesIsVisibleThroughTheConfiguredComponentType() {
      LoaderServiceCore<BaseUiElement, Selector> service =
            mock(LoaderServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = LoaderServiceCore.DEFAULT_TYPE;

      doReturn(true).when(service).isVisible(type, container);
      assertTrue(service.isVisible(container));
      verify(service).isVisible(type, container);

      doReturn(true).when(service).isVisible(type, locator);
      assertTrue(service.isVisible(locator));
      verify(service).isVisible(type, locator);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesWaitToBeShownThroughTheConfiguredComponentType() {
      LoaderServiceCore<BaseUiElement, Selector> service =
            mock(LoaderServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = LoaderServiceCore.DEFAULT_TYPE;

      service.waitToBeShown(container, 2);
      verify(service).waitToBeShown(type, container, 2);

      service.waitToBeShown(2);
      verify(service).waitToBeShown(type, 2);

      service.waitToBeShown(locator, 2);
      verify(service).waitToBeShown(type, locator, 2);

   }

   @Test
   @SuppressWarnings("unchecked")
   void routesWaitToBeRemovedThroughTheConfiguredComponentType() {
      LoaderServiceCore<BaseUiElement, Selector> service =
            mock(LoaderServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#element");
      var type = LoaderServiceCore.DEFAULT_TYPE;

      service.waitToBeRemoved(container, 2);
      verify(service).waitToBeRemoved(type, container, 2);

      service.waitToBeRemoved(2);
      verify(service).waitToBeRemoved(type, 2);

      service.waitToBeRemoved(locator, 2);
      verify(service).waitToBeRemoved(type, locator, 2);

   }

   @Test
   @SuppressWarnings("unchecked")
   void waitsForAppearanceBeforeRemovalAcrossAllTargetForms() {
      LoaderServiceCore<BaseUiElement, Selector> service =
            mock(LoaderServiceCore.class, CALLS_REAL_METHODS);
      BaseUiElement container = mock(BaseUiElement.class);
      Selector locator = new Selector("#loader");
      var type = LoaderServiceCore.DEFAULT_TYPE;

      service.waitToBeShownAndRemoved(type, container, 2, 5);
      service.waitToBeShownAndRemoved(type, 2, 5);
      service.waitToBeShownAndRemoved(type, locator, 2, 5);

      verify(service).waitToBeShown(type, container, 2);
      verify(service).waitToBeRemoved(type, container, 5);
      verify(service).waitToBeShown(type, 2);
      verify(service).waitToBeRemoved(type, 5);
      verify(service).waitToBeShown(type, locator, 2);
      verify(service).waitToBeRemoved(type, locator, 5);
   }

   private record Selector(String value) { }
}
