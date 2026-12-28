package io.cyborgcode.roa.ui.playwright.extensions;

import com.microsoft.playwright.APIResponse;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.Request;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.Video;
import io.cyborgcode.roa.framework.decorators.DecoratorsFactory;
import io.cyborgcode.roa.framework.assertion.CustomSoftAssertion;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.framework.storage.StoreKeys;
import io.cyborgcode.roa.ui.components.interceptor.ApiResponse;
import io.cyborgcode.roa.ui.authentication.BaseLoginClientCore;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.exceptions.AuthenticationUiException;
import io.cyborgcode.roa.framework.exceptions.ServiceInitializationException;
import io.cyborgcode.roa.ui.playwright.authentication.BaseLoginClient;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.playwright.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.ui.playwright.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.utilities.reflections.ReflectionUtil;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import io.qameta.allure.Allure;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedConstruction;
import org.springframework.context.ApplicationContext;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static io.cyborgcode.roa.ui.storage.StorageKeysUi.RESPONSES;
import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class UiTestExtensionBehaviorTest {

   @Test
   void screenshotUsesSessionPage() {
      Fixture fixture = fixture();
      when(fixture.page.screenshot()).thenReturn(new byte[] {1, 2, 3});
      try (var spring = mockStatic(SpringExtension.class)) {
         spring.when(() -> SpringExtension.getApplicationContext(fixture.context))
               .thenReturn(fixture.applicationContext);
         new UiTestExtension().captureScreenshot(fixture.context, "first screenshot");
         verify(fixture.page).screenshot();
      }
   }

   @Test
   void screenshotFailureDoesNotInterruptTeardown() {
      Fixture fixture = fixture();
      when(fixture.page.screenshot()).thenThrow(new IllegalStateException("capture unavailable"));
      try (var spring = mockStatic(SpringExtension.class)) {
         spring.when(() -> SpringExtension.getApplicationContext(fixture.context))
               .thenReturn(fixture.applicationContext);
         assertDoesNotThrow(() -> new UiTestExtension().captureScreenshot(fixture.context, "failed screenshot"));
         verify(fixture.page).screenshot();
      }
   }

   @Test
   void interceptionStoresMatchingResponseAndFulfillsRequest() {
      SuperQuest quest = mock(SuperQuest.class);
      UiSession session = mock(UiSession.class);
      Page page = mock(Page.class);
      Storage storage = new Storage();
      when(quest.artifact(UiServiceFluent.class, UiSession.class)).thenReturn(session);
      when(session.getPage()).thenReturn(page);
      when(quest.getStorage()).thenReturn(storage);
      UiTestExtension extension = new UiTestExtension();
      extension.setupRequestInterception(quest, new String[] {"/api/"});

      @SuppressWarnings("unchecked")
      ArgumentCaptor<Consumer<Route>> handler = ArgumentCaptor.forClass(Consumer.class);
      verify(page).route(eq("**/*"), handler.capture());
      Route route = mock(Route.class);
      APIResponse response = mock(APIResponse.class);
      Request request = mock(Request.class);
      when(route.fetch()).thenReturn(response);
      when(route.request()).thenReturn(request);
      when(response.url()).thenReturn("https://example.test/api/accounts");
      when(response.status()).thenReturn(201);
      when(response.text()).thenReturn("{\"id\":1}");
      when(request.method()).thenReturn("POST");
      handler.getValue().accept(route);

      List<ApiResponse> responses = storage.sub(UI).get(RESPONSES, new ParameterizedTypeReference<>() { });
      assertEquals(1, responses.size());
      assertEquals("https://example.test/api/accounts", responses.get(0).getUrl());
      assertEquals("POST", responses.get(0).getMethod());
      assertEquals(201, responses.get(0).getStatus());
      assertEquals("{\"id\":1}", responses.get(0).getBody());
      verify(route).fulfill(any(Route.FulfillOptions.class));
   }

   @Test
   void failedTestStopsTraceAttachesRecordingAndClosesSession(@TempDir Path tempDir) throws Exception {
      Fixture fixture = fixture();
      UiConfig config = mock(UiConfig.class);
      Tracing tracing = mock(Tracing.class);
      Video video = mock(Video.class);
      Path videoPath = Files.write(tempDir.resolve("run.webm"), new byte[] {1, 2});
      when(fixture.context.getExecutionException()).thenReturn(Optional.of(new AssertionError("failed")));
      when(config.tracesOnFailedTest()).thenReturn(true);
      when(config.recordVideo()).thenReturn(true);
      when(fixture.browserContext.tracing()).thenReturn(tracing);
      when(fixture.page.video()).thenReturn(video);
      when(video.path()).thenReturn(videoPath);
      try (var spring = mockStatic(SpringExtension.class);
           var configuration = mockStatic(UiConfigHolder.class)) {
         spring.when(() -> SpringExtension.getApplicationContext(fixture.context))
               .thenReturn(fixture.applicationContext);
         configuration.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);

         new UiTestExtension().closeDriverIfNotKept(fixture.context);

         verify(tracing).stop(any(Tracing.StopOptions.class));
         verify(fixture.session).close();
         assertFalse(Files.exists(videoPath));
      }
   }

   @Test
   void failedTestAttachesTraceWhenVideoPathLookupFails() throws Exception {
      Fixture fixture = fixture();
      UiConfig config = mock(UiConfig.class);
      Tracing tracing = mock(Tracing.class);
      Video video = mock(Video.class);
      when(fixture.context.getExecutionException()).thenReturn(Optional.of(new AssertionError("failed")));
      when(config.tracesOnFailedTest()).thenReturn(true);
      when(fixture.browserContext.tracing()).thenReturn(tracing);
      when(fixture.page.video()).thenReturn(video);
      when(video.path()).thenThrow(new PlaywrightException("Video path is unavailable for remote browsers"));

      try (var spring = mockStatic(SpringExtension.class);
           var configuration = mockStatic(UiConfigHolder.class);
           var allure = mockStatic(Allure.class)) {
         spring.when(() -> SpringExtension.getApplicationContext(fixture.context))
               .thenReturn(fixture.applicationContext);
         configuration.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);

         new UiTestExtension().closeDriverIfNotKept(fixture.context);

         var stopOptions = ArgumentCaptor.forClass(Tracing.StopOptions.class);
         verify(tracing).stop(stopOptions.capture());
         Path tracePath = stopOptions.getValue().path;
         try {
            verify(video).path();
            verify(fixture.session).close();
            allure.verify(() -> Allure.addAttachment(eq("Trace - example: failed/test"),
                  eq("application/zip"), any(InputStream.class), eq(".zip")));
            assertFalse(Files.exists(tracePath));
         } finally {
            Files.deleteIfExists(tracePath);
         }
      }
   }

   @Test
   void keptLoginPageLeavesItsSessionOpen() {
      Fixture fixture = fixture();
      BaseLoginClientCore.getKeptDrivers().add(fixture.page);
      try (var spring = mockStatic(SpringExtension.class)) {
         spring.when(() -> SpringExtension.getApplicationContext(fixture.context))
               .thenReturn(fixture.applicationContext);

         new UiTestExtension().closeDriverIfNotKept(fixture.context);

         verify(fixture.session, never()).close();
         verify(fixture.page, never()).context();
      } finally {
         BaseLoginClientCore.getKeptDrivers().remove(fixture.page);
      }
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void loginCreationPassesDecoratedPlaywrightServiceAndCredentials() {
      SuperQuest quest = mock(SuperQuest.class);
      DecoratorsFactory decorators = mock(DecoratorsFactory.class);
      UiServiceFluent ui = mock(UiServiceFluent.class);
      SuperUiServiceFluent decorated = mock(SuperUiServiceFluent.class);
      Storage storage = new Storage();
      when(quest.getStorage()).thenReturn(storage);
      when(quest.use(UiServiceFluent.class)).thenReturn(ui);
      when(decorators.decorate(ui, SuperUiServiceFluent.class)).thenReturn(decorated);
      try (MockedConstruction<LoginClient> construction = mockConstruction(LoginClient.class)) {
         new UiTestExtension().postQuestCreationLogin(quest, decorators, "alice", "secret", LoginClient.class, true);
         assertEquals("alice", storage.sub(UI).get(io.cyborgcode.roa.ui.storage.StorageKeysUi.USERNAME, String.class));
         assertEquals("secret", storage.sub(UI).get(io.cyborgcode.roa.ui.storage.StorageKeysUi.PASSWORD, String.class));
         assertEquals(1, construction.constructed().size());
         verify(construction.constructed().get(0)).login(decorated, "alice", "secret", true);
      }
   }

   @Test
   void loginConstructionFailureIsReportedAsAuthenticationError() {
      SuperQuest quest = mock(SuperQuest.class);
      DecoratorsFactory decorators = mock(DecoratorsFactory.class);
      when(quest.getStorage()).thenReturn(new Storage());
      when(quest.use(UiServiceFluent.class)).thenReturn(mock(UiServiceFluent.class));
      UiTestExtension extension = new UiTestExtension();
      assertThrows(AuthenticationUiException.class, () -> extension.postQuestCreationLogin(
            quest, decorators, "alice", "secret", NoDefaultConstructorLoginClient.class, false));
   }

   @Test
   void softAssertionScreenshotRunsOnlyForPlaywrightStackFrames() throws Exception {
      SuperQuest quest = mock(SuperQuest.class);
      UiSession session = mock(UiSession.class);
      Page page = mock(Page.class);
      CustomSoftAssertion assertions = new CustomSoftAssertion();
      when(quest.artifact(UiServiceFluent.class, UiSession.class)).thenReturn(session);
      when(session.getPage()).thenReturn(page);
      when(quest.getSoftAssertions()).thenReturn(assertions);
      when(page.screenshot()).thenReturn(new byte[] {1});
      Map<Class<?>, Object> handlers = assertionRegistry("postErrorHandlers");
      Map<Class<?>, Object> checkers = assertionRegistry("errorCheckers");
      Object priorHandler = handlers.get(Page.class);
      Object priorChecker = checkers.get(Page.class);
      try {
         new UiTestExtension().postQuestCreationAssertion(quest, "account");

         assertSame(page, assertions.getObjectFromType(Page.class).orElseThrow());
         AssertionError unrelated = new AssertionError("unrelated");
         unrelated.setStackTrace(new StackTraceElement[] {
               new StackTraceElement("example.OtherTest", "check", "OtherTest.java", 1)});
         assertions.collectAssertionError(unrelated);
         verify(page, never()).screenshot();

         AssertionError playwrightError = new AssertionError("page failed");
         playwrightError.setStackTrace(new StackTraceElement[] {
               new StackTraceElement("com.microsoft.playwright.Page", "click", "Page.java", 1)});
         assertions.collectAssertionError(playwrightError);
         verify(page).screenshot();
      } finally {
         restore(handlers, priorHandler);
         restore(checkers, priorChecker);
      }
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void rejectsAmbiguousCustomServices() {
      SuperQuest quest = mock(SuperQuest.class);
      UiConfigCore config = mock(UiConfigCore.class);
      String[] packages = {"example.services"};
      when(config.projectPackages()).thenReturn(packages);
      try (var holder = mockStatic(UiConfigHolderCore.class);
           var reflection = mockStatic(ReflectionUtil.class)) {
         holder.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         reflection.when(() -> ReflectionUtil.findImplementationsOfInterface(UiServiceFluent.class, packages))
               .thenReturn((List) List.of(ValidUiService.class, MissingCtorUiService.class));
         UiTestExtension extension = new UiTestExtension();
         assertThrows(IllegalStateException.class,
               () -> extension.postQuestCreationRegisterCustomServices(quest));
      }
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void reportsCustomServiceWithoutRequiredConstructor() {
      SuperQuest quest = mock(SuperQuest.class);
      UiConfigCore config = mock(UiConfigCore.class);
      String[] packages = {"example.services"};
      when(config.projectPackages()).thenReturn(packages);
      try (var holder = mockStatic(UiConfigHolderCore.class);
           var reflection = mockStatic(ReflectionUtil.class)) {
         holder.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         reflection.when(() -> ReflectionUtil.findImplementationsOfInterface(UiServiceFluent.class, packages))
               .thenReturn((List) List.of(MissingCtorUiService.class));
         UiTestExtension extension = new UiTestExtension();
         assertThrows(ServiceInitializationException.class,
               () -> extension.postQuestCreationRegisterCustomServices(quest));
      }
   }

   private static Fixture fixture() {
      ExtensionContext context = mock(ExtensionContext.class);
      ExtensionContext.Store store = mock(ExtensionContext.Store.class);
      ApplicationContext applicationContext = mock(ApplicationContext.class);
      DecoratorsFactory factory = mock(DecoratorsFactory.class);
      Quest quest = mock(Quest.class);
      SuperQuest superQuest = mock(SuperQuest.class);
      UiSession session = mock(UiSession.class);
      Page page = mock(Page.class);
      BrowserContext browserContext = mock(BrowserContext.class);
      when(context.getStore(ExtensionContext.Namespace.GLOBAL)).thenReturn(store);
      when(store.get(StoreKeys.QUEST)).thenReturn(quest);
      when(applicationContext.getBean(DecoratorsFactory.class)).thenReturn(factory);
      when(factory.decorate(quest, SuperQuest.class)).thenReturn(superQuest);
      when(superQuest.artifact(UiServiceFluent.class, UiSession.class)).thenReturn(session);
      when(session.getPage()).thenReturn(page);
      when(page.context()).thenReturn(browserContext);
      when(context.getExecutionException()).thenReturn(Optional.empty());
      when(context.getDisplayName()).thenReturn("example: failed/test");
      return new Fixture(context, applicationContext, session, page, browserContext);
   }

   @SuppressWarnings("unchecked")
   private static Map<Class<?>, Object> assertionRegistry(String fieldName) throws Exception {
      var field = CustomSoftAssertion.class.getDeclaredField(fieldName);
      field.setAccessible(true);
      return (Map<Class<?>, Object>) field.get(null);
   }

   private static void restore(Map<Class<?>, Object> registry, Object previous) {
      if (previous == null) {
         registry.remove(Page.class);
      } else {
         registry.put(Page.class, previous);
      }
   }

   private record Fixture(ExtensionContext context, ApplicationContext applicationContext, UiSession session,
                          Page page, BrowserContext browserContext) { }

   public static class LoginClient extends BaseLoginClient {
      @Override
      protected <T extends SuperUiServiceFluent<?>> void loginImpl(T uiService, String username, String password) {
         // Extension-registration tests need a concrete client, not an actual login.
      }
      @Override
      protected String successfulLoginSelector() { return "#logged-in"; }
   }

   public static class NoDefaultConstructorLoginClient extends LoginClient {
      public NoDefaultConstructorLoginClient(String ignored) { }
   }

   public static class MissingCtorUiService extends UiServiceFluent<MissingCtorUiService> {
      public MissingCtorUiService(UiSession session) { super(session); }
   }

   public static class ValidUiService extends UiServiceFluent<ValidUiService> {
      @SuppressWarnings("java:S1172") // Preserve the two-argument constructor used by reflection.
      public ValidUiService(UiSession session, SuperQuest quest) { super(session); }
   }
}
