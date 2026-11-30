package io.cyborgcode.roa.ui.service.fluent;

import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.components.interceptor.ApiResponse;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;
import io.cyborgcode.roa.validator.core.AssertionResult;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class InterceptorServiceFluentCoreTest {

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void rejectsAStatusMismatchAmongMatchingResponses() {
      UiServiceFluentCore uiService = mock(UiServiceFluentCore.class);
      Storage storage = new Storage();
      storage.sub(StorageKeysUi.UI).put(StorageKeysUi.RESPONSES, List.of(
            new ApiResponse("https://example.test/api/one", "GET", 200),
            new ApiResponse("https://example.test/api/two", "GET", 500),
            new ApiResponse("https://example.test/other", "GET", 500)));
      InterceptorServiceFluentCore fluent = new InterceptorServiceFluentCore(uiService, storage);

      assertSame(uiService, fluent.validateResponseHaveStatus("/api/", 2));
      verify(uiService).validation(argThat(results -> results.size() == 1
            && !((AssertionResult<?>) results.get(0)).isPassed()
            && !((AssertionResult<?>) results.get(0)).isSoft()));
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void ignoresUnrelatedResponsesAndPreservesSoftValidation() {
      UiServiceFluentCore uiService = mock(UiServiceFluentCore.class);
      Storage storage = new Storage();
      storage.sub(StorageKeysUi.UI).put(StorageKeysUi.RESPONSES, List.of(
            new ApiResponse("https://example.test/api/one", "GET", 204),
            new ApiResponse("https://example.test/other", "GET", 503)));
      InterceptorServiceFluentCore fluent = new InterceptorServiceFluentCore(uiService, storage);

      assertSame(uiService, fluent.validateResponseHaveStatus("/api/", 2, true));
      verify(uiService).validation(argThat(results -> results.size() == 1
            && ((AssertionResult<?>) results.get(0)).isPassed()
            && ((AssertionResult<?>) results.get(0)).isSoft()));
   }
}
