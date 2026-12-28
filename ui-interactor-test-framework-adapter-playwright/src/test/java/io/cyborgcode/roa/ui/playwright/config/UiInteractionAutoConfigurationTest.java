package io.cyborgcode.roa.ui.playwright.config;

import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import io.cyborgcode.roa.ui.playwright.session.config.SessionConfig;
import io.cyborgcode.roa.ui.playwright.session.factory.UiSessionFactory;
import io.cyborgcode.roa.ui.playwright.validator.UiTableValidatorImpl;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UiInteractionAutoConfigurationTest {

   @Test
   void buildsRemoteSessionWithFailureTracingAndConfiguredOptions() {
      UiConfigCore core = mock(UiConfigCore.class);
      UiConfig playwright = mock(UiConfig.class);
      UiSession session = mock(UiSession.class);
      when(core.browserType()).thenReturn("CHROMIUM");
      when(core.baseUrl()).thenReturn("https://app.test");
      when(core.headless()).thenReturn(true);
      when(core.remoteBrowserUrl()).thenReturn("ws://browser.test");
      when(playwright.browserChannel()).thenReturn("chrome");
      when(playwright.tracesOnFailedTest()).thenReturn(true);
      when(playwright.traceDir()).thenReturn("trace-output");
      when(playwright.recordVideo()).thenReturn(true);
      when(playwright.videoDir()).thenReturn("video-output");
      when(playwright.viewportWidth()).thenReturn(1280);
      when(playwright.viewportHeight()).thenReturn(720);
      when(playwright.slowMo()).thenReturn(25.0);
      when(playwright.ignoreHttpsErrors()).thenReturn(true);
      when(playwright.defaultTimeout()).thenReturn(1500.0);
      when(playwright.navigationTimeout()).thenReturn(2500.0);

      try (var coreHolder = mockStatic(UiConfigHolderCore.class);
           var playwrightHolder = mockStatic(UiConfigHolder.class);
           var factory = mockStatic(UiSessionFactory.class)) {
         coreHolder.when(UiConfigHolderCore::getUiConfig).thenReturn(core);
         playwrightHolder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(playwright);
         factory.when(() -> UiSessionFactory.createSession(eq("CHROMIUM"), any(SessionConfig.class)))
               .thenReturn(session);

         UiInteractionAutoConfiguration configuration = new UiInteractionAutoConfiguration();
         assertSame(session, configuration.uiSession());
         assertInstanceOf(UiTableValidatorImpl.class, configuration.uiTableValidator());

         ArgumentCaptor<SessionConfig> options = ArgumentCaptor.forClass(SessionConfig.class);
         factory.verify(() -> UiSessionFactory.createSession(eq("CHROMIUM"), options.capture()));
         SessionConfig actual = options.getValue();
         assertEquals("https://app.test", actual.getBaseUrl());
         assertTrue(actual.isHeadless());
         assertTrue(actual.isRemote());
         assertEquals("ws://browser.test", actual.getRemoteBrowserUrl());
         assertEquals("chrome", actual.getBrowserChannel());
         assertTrue(actual.isEnableTracing());
         assertEquals("trace-output", actual.getTraceDir());
         assertTrue(actual.isRecordVideo());
         assertEquals("video-output", actual.getVideoDir());
         assertEquals(1280, actual.getViewportWidth());
         assertEquals(720, actual.getViewportHeight());
         assertEquals(25, actual.getSlowMo());
         assertTrue(actual.isIgnoreHttpsErrors());
         assertEquals(1500, actual.getDefaultTimeout());
         assertEquals(2500, actual.getNavigationTimeout());
      }
   }

   @Test
   void emptyRemoteUrlKeepsSessionLocalAndExplicitTracingWorks() {
      UiConfigCore core = mock(UiConfigCore.class);
      UiConfig playwright = mock(UiConfig.class);
      when(core.browserType()).thenReturn("FIREFOX");
      when(core.remoteBrowserUrl()).thenReturn("");
      when(playwright.enableTracing()).thenReturn(true);
      try (var coreHolder = mockStatic(UiConfigHolderCore.class);
           var playwrightHolder = mockStatic(UiConfigHolder.class);
           var factory = mockStatic(UiSessionFactory.class)) {
         coreHolder.when(UiConfigHolderCore::getUiConfig).thenReturn(core);
         playwrightHolder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(playwright);
         new UiInteractionAutoConfiguration().uiSession();

         ArgumentCaptor<SessionConfig> options = ArgumentCaptor.forClass(SessionConfig.class);
         factory.verify(() -> UiSessionFactory.createSession(eq("FIREFOX"), options.capture()));
         assertFalse(options.getValue().isRemote());
         assertTrue(options.getValue().isEnableTracing());
      }
   }
}
