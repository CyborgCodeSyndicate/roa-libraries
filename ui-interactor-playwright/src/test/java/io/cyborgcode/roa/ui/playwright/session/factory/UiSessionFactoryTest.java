package io.cyborgcode.roa.ui.playwright.session.factory;

import io.cyborgcode.roa.ui.exceptions.UiInteractionException;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import io.cyborgcode.roa.ui.playwright.session.config.SessionConfig;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UiSessionFactoryTest {

   @Test
   void acceptsNormalizedBrowserTypeAndDelegatesSessionCreation() {
      SessionConfig config = SessionConfig.builder().headless(true).build();
      UiSession session = mock(UiSession.class);
      try (MockedConstruction<UiSessionCreator> creators = mockConstruction(UiSessionCreator.class,
            (creator, context) -> when(creator.createSession(eq(config), any())).thenReturn(session))) {
         assertSame(session, UiSessionFactory.createSession(" chromium ", config));
         assertEquals(1, creators.constructed().size());
         verify(creators.constructed().get(0)).createSession(eq(config),
               argThat(provider -> provider.getBrowserType().equals("CHROMIUM")));
      }
   }

   @Test
   void rejectsUnsupportedBrowserTypeBeforeCreatingSession() {
      SessionConfig config = SessionConfig.builder().build();
      assertThrows(IllegalArgumentException.class,
            () -> UiSessionFactory.createSession("unsupported", config));
   }

   @Test
   void reportsProviderCreationFailureWithBrowserType() {
      try (MockedConstruction<UiSessionCreator> creators = mockConstruction(UiSessionCreator.class,
            (creator, context) -> when(creator.createSession(any(), any()))
                  .thenThrow(new IllegalStateException("launch unavailable")))) {
         UiInteractionException failure = assertThrows(UiInteractionException.class,
               () -> UiSessionFactory.createSession("FIREFOX"));
         assertTrue(failure.getMessage().contains("FIREFOX"));
         assertInstanceOf(IllegalStateException.class, failure.getCause());
      }
   }
}
