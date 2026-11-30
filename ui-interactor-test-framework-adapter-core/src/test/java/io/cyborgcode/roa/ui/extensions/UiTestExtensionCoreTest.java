package io.cyborgcode.roa.ui.extensions;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtensionContext;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.annotations.InterceptRequests;
import io.cyborgcode.roa.ui.components.interceptor.ApiResponse;
import io.cyborgcode.roa.ui.config.UiFrameworkConfig;
import io.cyborgcode.roa.ui.config.UiFrameworkConfigHolder;
import io.cyborgcode.roa.framework.util.TestContextManager;
import io.qameta.allure.Allure;
import java.io.InputStream;
import org.mockito.MockedStatic;
import org.springframework.core.ParameterizedTypeReference;

import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static io.cyborgcode.roa.ui.storage.StorageKeysUi.RESPONSES;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UiTestExtensionCoreTest {

   @Test
   void registersAssertionAndServiceConsumersForATestMethod() throws Exception {
      UiTestExtensionCore<?, ?, ?> extension = mock(UiTestExtensionCore.class, CALLS_REAL_METHODS);
      ExtensionContext context = mock(ExtensionContext.class);
      ExtensionContext.Store store = mock(ExtensionContext.Store.class);
      List<Consumer<SuperQuest>> consumers = new ArrayList<>();
      Method method = getClass().getDeclaredMethod("ordinaryTestMethod");
      when(context.getTestMethod()).thenReturn(Optional.of(method));
      when(context.getStore(ExtensionContext.Namespace.GLOBAL)).thenReturn(store);
      when(store.computeIfAbsent(eq(io.cyborgcode.roa.framework.storage.StoreKeys.QUEST_CONSUMERS), any()))
            .thenReturn(consumers);
      when(context.getDisplayName()).thenReturn("ordinary test");

      extension.beforeTestExecution(context);

      assertEquals(2, consumers.size());
      SuperQuest quest = mock(SuperQuest.class);
      consumers.forEach(consumer -> consumer.accept(quest));
      verify(extension).postQuestCreationAssertion(quest, "ordinary test");
      verify(extension).postQuestCreationRegisterCustomServices(quest);
   }

   @SuppressWarnings("java:S1144") // Located by name through getDeclaredMethod in the test above.
   private void ordinaryTestMethod() {
      // Reflection-only marker for a test without extension annotations.
   }

   @InterceptRequests(requestUrlSubStrings = {"/api/", "/auth/"})
   private void interceptedTestMethod() {
      // Reflection-only marker carrying the interception annotation.
   }

   @Test
   void registersRequestInterceptionForAnnotatedTestMethod() throws Exception {
      UiTestExtensionCore<?, ?, ?> extension = mock(UiTestExtensionCore.class, CALLS_REAL_METHODS);
      ExtensionContext context = mock(ExtensionContext.class);
      ExtensionContext.Store store = mock(ExtensionContext.Store.class);
      List<Consumer<SuperQuest>> consumers = new ArrayList<>();
      when(context.getTestMethod()).thenReturn(Optional.of(getClass().getDeclaredMethod("interceptedTestMethod")));
      when(context.getStore(ExtensionContext.Namespace.GLOBAL)).thenReturn(store);
      when(store.computeIfAbsent(eq(io.cyborgcode.roa.framework.storage.StoreKeys.QUEST_CONSUMERS), any()))
            .thenReturn(consumers);

      extension.beforeTestExecution(context);

      assertEquals(3, consumers.size());
      SuperQuest quest = mock(SuperQuest.class);
      consumers.get(0).accept(quest);
      verify(extension).setupRequestInterception(quest, new String[] {"/api/", "/auth/"});
   }

   @Test
   void accumulatesResponsesInUiStorageAndMatchesConfiguredUrls() {
      Storage storage = new Storage();
      ApiResponse first = new ApiResponse("https://example.test/api/first", "GET", 200);
      ApiResponse second = new ApiResponse("https://example.test/auth/login", "POST", 401);

      UiTestExtensionCore.addResponseInStorage(storage, first);
      UiTestExtensionCore.addResponseInStorage(storage, second);

      assertEquals(List.of(first, second), storage.sub(UI).get(RESPONSES,
            new ParameterizedTypeReference<List<ApiResponse>>() {}));
      assertTrue(UiTestExtensionCore.checkUrl(new String[] {"/api/", "/auth/"}, first.getUrl()));
      assertFalse(UiTestExtensionCore.checkUrl(new String[] {"/api/"}, second.getUrl()));
   }

   @Test
   void attachesStoredResponsesAfterTestAndClosesSession() {
      UiTestExtensionCore<?, ?, ?> extension = mock(UiTestExtensionCore.class, CALLS_REAL_METHODS);
      ExtensionContext context = mock(ExtensionContext.class);
      SuperQuest quest = mock(SuperQuest.class);
      Storage storage = new Storage();
      UiTestExtensionCore.addResponseInStorage(storage,
            new ApiResponse("https://example.test/api/one", "GET", 200));
      when(context.getExecutionException()).thenReturn(Optional.of(new AssertionError("failed")));
      when(quest.getStorage()).thenReturn(storage);

      try (MockedStatic<TestContextManager> contextManager = mockStatic(TestContextManager.class);
           MockedStatic<Allure> allure = mockStatic(Allure.class)) {
         contextManager.when(() -> TestContextManager.getSuperQuest(context)).thenReturn(quest);

         extension.afterTestExecution(context);

         allure.verify(() -> Allure.addAttachment(eq("Intercepted Requests"), eq("text/html"),
               any(InputStream.class), eq(".html")));
      }
      verify(extension).closeDriverIfNotKept(context);
   }

   @Test
   void testWithoutInterceptedResponsesStillClosesSession() {
      UiTestExtensionCore<?, ?, ?> extension = mock(UiTestExtensionCore.class, CALLS_REAL_METHODS);
      ExtensionContext context = mock(ExtensionContext.class);
      SuperQuest quest = mock(SuperQuest.class);
      when(context.getExecutionException()).thenReturn(Optional.of(new AssertionError("failed")));
      when(quest.getStorage()).thenReturn(new Storage());

      try (MockedStatic<TestContextManager> contextManager = mockStatic(TestContextManager.class)) {
         contextManager.when(() -> TestContextManager.getSuperQuest(context)).thenReturn(quest);

         assertDoesNotThrow(() -> extension.afterTestExecution(context));
      }
      verify(extension).closeDriverIfNotKept(context);
   }

   @Test
   void screenshotFailureOnPassedTestStillClosesSession() {
      UiTestExtensionCore<?, ?, ?> extension = mock(UiTestExtensionCore.class, CALLS_REAL_METHODS);
      ExtensionContext context = mock(ExtensionContext.class);
      UiFrameworkConfig config = mock(UiFrameworkConfig.class);
      RuntimeException screenshotFailure = new RuntimeException("screenshot unavailable");
      when(context.getExecutionException()).thenReturn(Optional.empty());
      when(context.getDisplayName()).thenReturn("passed test");
      when(config.makeScreenshotOnPassedTest()).thenReturn(true);
      doThrow(screenshotFailure).when(extension).takeScreenshot(context, "passed test");

      try (var holder = mockStatic(UiFrameworkConfigHolder.class)) {
         holder.when(UiFrameworkConfigHolder::getUiFrameworkConfig).thenReturn(config);

         assertSame(screenshotFailure,
               assertThrows(RuntimeException.class, () -> extension.afterTestExecution(context)));
      }
      verify(extension).takeScreenshot(context, "passed test");
      verify(extension).closeDriverIfNotKept(context);
   }

   @Test
   void passedTestCapturesScreenshotAndClosesSession() {
      UiTestExtensionCore<?, ?, ?> extension = mock(UiTestExtensionCore.class, CALLS_REAL_METHODS);
      ExtensionContext context = mock(ExtensionContext.class);
      SuperQuest quest = mock(SuperQuest.class);
      UiFrameworkConfig config = mock(UiFrameworkConfig.class);
      when(context.getExecutionException()).thenReturn(Optional.empty());
      when(context.getDisplayName()).thenReturn("passed test");
      when(config.makeScreenshotOnPassedTest()).thenReturn(true);
      when(quest.getStorage()).thenReturn(new Storage());

      try (var holder = mockStatic(UiFrameworkConfigHolder.class);
           var contextManager = mockStatic(TestContextManager.class)) {
         holder.when(UiFrameworkConfigHolder::getUiFrameworkConfig).thenReturn(config);
         contextManager.when(() -> TestContextManager.getSuperQuest(context)).thenReturn(quest);

         extension.afterTestExecution(context);
      }

      var order = inOrder(extension);
      order.verify(extension).takeScreenshot(context, "passed test");
      order.verify(extension).closeDriverIfNotKept(context);
   }

   @Test
   void skipsBeforeActionsWhenThereIsNoTestMethod() {
      UiTestExtensionCore<?, ?, ?> extension = mock(UiTestExtensionCore.class, CALLS_REAL_METHODS);
      ExtensionContext context = mock(ExtensionContext.class);
      when(context.getTestMethod()).thenReturn(Optional.empty());

      extension.beforeTestExecution(context);

      verify(context, never()).getStore(any());
   }

   @Test
   void rethrowsTheOriginalTestFailureAfterRequestingScreenshot() {
      UiTestExtensionCore<?, ?, ?> extension = mock(UiTestExtensionCore.class, CALLS_REAL_METHODS);
      ExtensionContext context = mock(ExtensionContext.class);
      AssertionError failure = new AssertionError("test failed");
      when(context.getDisplayName()).thenReturn("failed test");

      assertSame(failure, assertThrows(AssertionError.class,
            () -> extension.handleTestExecutionException(context, failure)));
      verify(extension).takeScreenshot(context, "failed test");
   }

   @Test
   void attemptsCleanupEvenWhenReportPreparationFails() {
      UiTestExtensionCore<?, ?, ?> extension = mock(UiTestExtensionCore.class, CALLS_REAL_METHODS);
      ExtensionContext context = mock(ExtensionContext.class);
      RuntimeException reportingFailure = new RuntimeException("report unavailable");
      when(context.getExecutionException()).thenThrow(reportingFailure);

      assertSame(reportingFailure,
            assertThrows(RuntimeException.class, () -> extension.afterTestExecution(context)));
      verify(extension).closeDriverIfNotKept(context);
   }
}
