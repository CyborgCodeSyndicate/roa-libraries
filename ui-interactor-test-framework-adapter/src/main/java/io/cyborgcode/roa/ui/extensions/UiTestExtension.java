package io.cyborgcode.roa.ui.extensions;

import io.cyborgcode.roa.framework.allure.CustomAllureListener;
import io.cyborgcode.roa.framework.assertion.CustomSoftAssertion;
import io.cyborgcode.roa.framework.decorators.DecoratorsFactory;
import io.cyborgcode.roa.framework.exceptions.ServiceInitializationException;
import io.cyborgcode.roa.framework.log.LogQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.framework.storage.StoreKeys;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.InterceptRequests;
import io.cyborgcode.roa.ui.authentication.BaseLoginClient;
import io.cyborgcode.roa.ui.authentication.LoginCredentials;
import io.cyborgcode.roa.ui.components.interceptor.ApiResponse;
import io.cyborgcode.roa.ui.exceptions.AuthenticationUiException;
import io.cyborgcode.roa.ui.log.LogUi;
import io.cyborgcode.roa.ui.parameters.DataIntercept;
import io.cyborgcode.roa.ui.selenium.exceptions.UiInteractionException;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.ui.util.ResponseFormatter;
import io.cyborgcode.roa.ui.validator.TableAssertionFunctions;
import io.cyborgcode.roa.ui.validator.TableAssertionTypes;
import io.cyborgcode.roa.validator.registry.AssertionRegistry;
import io.cyborgcode.utilities.reflections.ReflectionUtil;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import org.junit.jupiter.api.extension.AfterTestExecutionCallback;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.LauncherSessionListener;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.devtools.DevTools;
import org.openqa.selenium.devtools.v158.network.Network;
import org.openqa.selenium.devtools.v158.network.model.RequestId;
import org.springframework.context.ApplicationContext;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static io.cyborgcode.roa.framework.allure.StepType.TEAR_DOWN;
import static io.cyborgcode.roa.framework.config.FrameworkConfigHolder.getFrameworkConfig;
import static io.cyborgcode.roa.framework.util.TestContextManager.getSuperQuest;
import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static io.cyborgcode.roa.ui.config.UiFrameworkConfigHolder.getUiFrameworkConfig;
import static io.cyborgcode.roa.ui.storage.StorageKeysUi.PASSWORD;
import static io.cyborgcode.roa.ui.storage.StorageKeysUi.RESPONSES;
import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;
import static io.cyborgcode.roa.ui.storage.StorageKeysUi.USERNAME;

/**
 * JUnit 5 test extension for managing UI-related test execution lifecycle.
 *
 * <p>This extension provides support for:
 * <ul>
 *     <li>Intercepting UI-related HTTP requests using {@link InterceptRequests}.</li>
 *     <li>Automating login via UI authentication using {@link AuthenticateViaUi}.</li>
 *     <li>Capturing screenshots on test failures and optionally on passed tests.</li>
 *     <li>Registering UI assertions and handling WebDriver session cleanup.</li>
 *     <li>Intercepting backend requests in Chrome DevTools.</li>
 * </ul>
 *
 * <p>It integrates with {@link SmartWebDriver} for Selenium interactions and works
 * with {@link Quest} for structured test execution.
 * </p>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class UiTestExtension implements BeforeTestExecutionCallback, AfterTestExecutionCallback,
   TestExecutionExceptionHandler, LauncherSessionListener {

   private static final String SELENIUM_PACKAGE = "org.openqa.selenium";
   private static final String UI_MODULE_PACKAGE = "cyborgcode.roa.ui";

   static {
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.TABLE_NOT_EMPTY,
         TableAssertionFunctions::validateTableNotEmpty);
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.TABLE_ROW_COUNT,
         TableAssertionFunctions::validateTableRowCount);
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.EVERY_ROW_CONTAINS_VALUES,
         TableAssertionFunctions::validateEveryRowContainsValues);
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.TABLE_DOES_NOT_CONTAIN_ROW,
         TableAssertionFunctions::validateTableDoesNotContainRow);
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.ALL_ROWS_ARE_UNIQUE,
         TableAssertionFunctions::validateAllRowsAreUnique);
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.NO_EMPTY_CELLS,
         TableAssertionFunctions::validateNoEmptyCells);
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.COLUMN_VALUES_ARE_UNIQUE,
         TableAssertionFunctions::validateColumnValuesAreUnique);
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.TABLE_DATA_MATCHES_EXPECTED,
         TableAssertionFunctions::validateTableDataMatchesExpected);
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.ROW_NOT_EMPTY,
         TableAssertionFunctions::validateRowNotEmpty);
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.ROW_CONTAINS_VALUES,
         TableAssertionFunctions::validateRowContainsValues);
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.ALL_CELLS_ENABLED,
         TableAssertionFunctions::validateAllCellsEnabled);
      AssertionRegistry.registerCustomAssertion(TableAssertionTypes.ALL_CELLS_CLICKABLE,
         TableAssertionFunctions::validateAllCellsClickable);
   }

   /**
    * Executes actions before the test runs, such as:
    * <ul>
    *     <li>Intercepting UI-related requests.</li>
    *     <li>Setting up authentication via UI.</li>
    *     <li>Registering custom assertions.</li>
    * </ul>
    *
    * @param context The current test execution context.
    */
   @Override
   public void beforeTestExecution(final ExtensionContext context) {
      context.getTestMethod().ifPresent(method -> {
         processInterceptRequestsAnnotation(context, method);
         registerAssertionConsumer(context);
         processAuthenticateViaUiAsAnnotation(context, method);
         registerCustomServices(context);
      });
   }


   private void registerCustomServices(ExtensionContext context) {

      Consumer<SuperQuest> questConsumer = UiTestExtension::postQuestCreationRegisterCustomServices;
      addQuestConsumer(context, questConsumer);
   }


   private void processInterceptRequestsAnnotation(ExtensionContext context, Method method) {
      Optional.ofNullable(method.getAnnotation(InterceptRequests.class))
         .ifPresent(intercept -> {
            String[] urlsForIntercepting;
            try {
               List<Class<? extends Enum>> enumClassImplementations =
                  ReflectionUtil.findEnumClassImplementationsOfInterface(
                     DataIntercept.class, getFrameworkConfig().projectPackages());

               if (enumClassImplementations.isEmpty()) {
                  urlsForIntercepting = intercept.requestUrlSubStrings();
               } else {
                  List<String> resolvedEndpoints = Arrays.stream(intercept.requestUrlSubStrings())
                     .map(target -> {
                        for (Class<? extends Enum> enumClass : enumClassImplementations) {
                           try {
                              @SuppressWarnings("rawtypes")
                              Enum enumValue = Enum.valueOf((Class) enumClass, target);
                              return ((DataIntercept<?>) enumValue).getEndpointSubString();
                           } catch (IllegalArgumentException ignore) {
                              //ignore
                           }
                        }
                        return target;
                     })
                     .toList();

                  urlsForIntercepting = resolvedEndpoints.toArray(new String[0]);
               }
            } catch (Exception e) {
               urlsForIntercepting = intercept.requestUrlSubStrings();
            }

            final String[] finalUrlsForIntercepting = urlsForIntercepting;
            Consumer<SuperQuest> questConsumer =
               quest -> postQuestCreationIntercept(quest, finalUrlsForIntercepting);
            addQuestConsumer(context, questConsumer);
         });
   }


   private static void postQuestCreationIntercept(final SuperQuest quest, final String[] urlsForIntercepting) {
      SmartWebDriver artifact = quest.artifact(UiServiceFluent.class, SmartWebDriver.class);
      WebDriver driver = unwrapDriver(artifact.getOriginal());
      if (driver instanceof ChromeDriver chromeDriver) {
         DevTools chromeDevTools = chromeDriver.getDevTools();
         chromeDevTools.createSessionIfThereIsNotOne(chromeDriver.getWindowHandle());
         chromeDevTools.send(Network.enable(Optional.empty(), Optional.empty(), Optional.empty(),
            Optional.empty(), Optional.empty()));

         List<ApiResponse> responses = new CopyOnWriteArrayList<>();
         quest.getStorage().sub(UI).put(RESPONSES, responses);

         Map<String, String> requestMethodMap = new ConcurrentHashMap<>();
         Map<String, CompletableFuture<ApiResponse>> pendingResponses = new ConcurrentHashMap<>();

         chromeDevTools.addListener(Network.requestWillBeSent(),
            event -> requestMethodMap.put(event.getRequestId().toString(), event.getRequest().getMethod()));

         chromeDevTools.addListener(Network.responseReceived(), entry -> {
            String url = entry.getResponse().getUrl();
            String method = requestMethodMap.remove(entry.getRequestId().toString());
            ApiResponse response = new ApiResponse(url, method, entry.getResponse().getStatus());
            if (!checkUrl(urlsForIntercepting, url)) {
               addResponse(responses, response);
            }
            pendingResponses.computeIfAbsent(entry.getRequestId().toString(), key -> new CompletableFuture<>())
               .complete(response);
         });

         // Observe completed responses without changing Fetch interception owned by HTTP authentication.
         chromeDevTools.addListener(Network.loadingFinished(), finished -> {
            String requestId = finished.getRequestId().toString();
            CompletableFuture<ApiResponse> headers =
               pendingResponses.computeIfAbsent(requestId, key -> new CompletableFuture<>());
            headers.thenAccept(response -> {
               pendingResponses.remove(requestId, headers);
               if (checkUrl(urlsForIntercepting, response.getUrl())) {
                  response.setBody(readResponseBody(chromeDevTools, finished.getRequestId()));
                  addResponse(responses, response);
               }
            });
         });
         chromeDevTools.addListener(Network.loadingFailed(), failed -> {
            CompletableFuture<ApiResponse> headers = pendingResponses.remove(failed.getRequestId().toString());
            if (headers != null) {
               headers.cancel(false);
            }
            requestMethodMap.remove(failed.getRequestId().toString());
         });
      } else {
         throw new IllegalArgumentException("Intercepting Backend Requests is only acceptable with Chrome browser");
      }
   }


   private void processAuthenticateViaUiAsAnnotation(ExtensionContext context, Method method) {
      Optional.ofNullable(method.getAnnotation(AuthenticateViaUi.class))
         .ifPresent(login -> {
            try {
               ApplicationContext appCtx = SpringExtension.getApplicationContext(context);
               DecoratorsFactory decoratorsFactory = appCtx.getBean(DecoratorsFactory.class);
               LoginCredentials credentials = login.credentials().getDeclaredConstructor().newInstance();
               Consumer<SuperQuest> questConsumer =
                  quest -> postQuestCreationLogin(quest, decoratorsFactory, credentials.username(),
                     credentials.password(), login.type(), login.cacheCredentials());
               addQuestConsumer(context, questConsumer);
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException
                     | NoSuchMethodException e) {
               throw new AuthenticationUiException("Failed to instantiate login credentials", e);
            }
         });
   }


   private void registerAssertionConsumer(ExtensionContext context) {
      Consumer<SuperQuest> questConsumer = quest -> postQuestCreationAssertion(quest, context.getDisplayName());
      addQuestConsumer(context, questConsumer);
   }


   private void addQuestConsumer(ExtensionContext context, Consumer<SuperQuest> questConsumer) {
      var consumers = getOrCreateQuestConsumers(context);
      consumers.add(questConsumer);
   }


   @SuppressWarnings("unchecked")
   private List<Consumer<SuperQuest>> getOrCreateQuestConsumers(ExtensionContext context) {
      return (List<Consumer<SuperQuest>>) context.getStore(ExtensionContext.Namespace.GLOBAL)
         .computeIfAbsent(StoreKeys.QUEST_CONSUMERS,
            key -> new ArrayList<>());
   }


   private static String readResponseBody(DevTools devTools,
                                                RequestId requestId) {
      try {
         Network.GetResponseBodyResponse body = devTools.send(Network.getResponseBody(requestId));
         if (body.getBody() != null && Boolean.TRUE.equals(body.getBase64Encoded())) {
            return new String(Base64.getDecoder().decode(body.getBody()), StandardCharsets.UTF_8);
         }
         return body.getBody();
      } catch (Exception e) {
         return "Error retrieving response body: " + e.getMessage();
      }
   }


   private static void addResponse(List<ApiResponse> responses, ApiResponse apiResponse) {
      responses.add(apiResponse);
      LogUi.extended("Response added to storage: URL={}, Status={}", apiResponse.getUrl(), apiResponse.getStatus());
   }


   private static boolean checkUrl(String[] urlsForIntercepting, String url) {
      return Arrays.stream(urlsForIntercepting).anyMatch(url::contains);
   }


   /**
    * Executes actions after the test completes, such as:
    * <ul>
    *     <li>Taking screenshots if enabled.</li>
    *     <li>Cleaning up the WebDriver session.</li>
    * </ul>
    *
    * @param context The current test execution context.
    */
   @Override
   public void afterTestExecution(ExtensionContext context) {
      if (context.getStore(ExtensionContext.Namespace.GLOBAL).get(StoreKeys.QUEST) == null) {
         return;
      }
      ApplicationContext appCtx = SpringExtension.getApplicationContext(context);
      DecoratorsFactory decoratorsFactory = appCtx.getBean(DecoratorsFactory.class);
      SmartWebDriver smartWebDriver = getSmartWebDriver(decoratorsFactory, context);
      WebDriver driver = unwrapDriver(smartWebDriver);
      if (context.getExecutionException().isEmpty() && getUiFrameworkConfig().makeScreenshotOnPassedTest()) {
         takeScreenshot(driver, context.getDisplayName());
      }
      List<ApiResponse> responses = getSuperQuest(context).getStorage().sub(UI)
         .get(RESPONSES, new ParameterizedTypeReference<>() {});
      if (responses != null && !responses.isEmpty()) {
         String formattedResponses = ResponseFormatter.formatResponses(responses);
         Allure.addAttachment("Intercepted Requests", "text/html",
            new ByteArrayInputStream(formattedResponses.getBytes(StandardCharsets.UTF_8)), ".html");
      }
      if (!smartWebDriver.isKeepDriverForSession()) {
         driver.quit();
         LogUi.info("WebDriver closed successfully.");
      }
   }


   /**
    * Handles test execution exceptions by capturing a screenshot and throwing the error.
    *
    * @param context   The current test execution context.
    * @param throwable The exception that occurred during test execution.
    * @throws Throwable The rethrown exception.
    */
   @Override
   public void handleTestExecutionException(ExtensionContext context, Throwable throwable) throws Throwable {
      LogUi.error("Unhandled exception during UI test execution ({}).",
         context.getDisplayName(), throwable);

      if (context.getStore(ExtensionContext.Namespace.GLOBAL).get(StoreKeys.QUEST) == null) {
         throw throwable;
      }

      ApplicationContext appCtx = SpringExtension.getApplicationContext(context);
      DecoratorsFactory decoratorsFactory = appCtx.getBean(DecoratorsFactory.class);

      SmartWebDriver smartWebDriver = getSmartWebDriver(decoratorsFactory, context);
      WebDriver driver = unwrapDriver(smartWebDriver);
      takeScreenshot(driver, context.getDisplayName());
      if (!smartWebDriver.isKeepDriverForSession()) {
         driver.quit();
      }
      throw throwable;
   }


   @Override
   public void launcherSessionClosed(LauncherSession session) {
      BaseLoginClient.getDriverToKeep().forEach(smartWebDriver -> {
         WebDriver driver = unwrapDriver(smartWebDriver);
         driver.quit();
      });

   }


   private static void postQuestCreationRegisterCustomServices(SuperQuest quest) {
      String[] projectPackages = getUiConfig().projectPackages();

      List<Class<? extends UiServiceFluent>> customUiServices =
         ReflectionUtil.findImplementationsOfInterface(
            UiServiceFluent.class,
            projectPackages
         );

      if (customUiServices.size() > 1) {
         if (haveMultipleCodeSources(customUiServices)) {

            customUiServices =
               ReflectionUtil.findImplementationsOfInterface(
                  UiServiceFluent.class,
                  projectPackages[0]
               );
         }

         if (customUiServices.size() > 1) {
            throw new IllegalStateException(
               "There is more than one UI service that extends UiServiceFluent. Only 1 is allowed. Found: "
                  + customUiServices
            );
         }
      }
      if (!customUiServices.isEmpty()) {
         Class<? extends UiServiceFluent> customUiServiceFluentClass = customUiServices.get(0);
         try {
            SmartWebDriver driver = quest.artifact(UiServiceFluent.class, SmartWebDriver.class);
            quest.registerRing(customUiServiceFluentClass, customUiServiceFluentClass.getDeclaredConstructor(
               SmartWebDriver.class, SuperQuest.class).newInstance(driver, quest));
            quest.removeRing(UiServiceFluent.class);
         } catch (InstantiationException | IllegalAccessException | InvocationTargetException
                  | NoSuchMethodException e) {
            throw new ServiceInitializationException("Failed to register custom UI service", e);
         }
      }

   }

   private static boolean haveMultipleCodeSources(List<Class<? extends UiServiceFluent>> classes) {
      return classes.stream()
         .map(UiTestExtension::getCodeSourceLocationSafe)
         .distinct()
         .limit(2)              // we only care if there are at least 2 different ones
         .count() > 1;
   }

   private static URL getCodeSourceLocationSafe(Class<?> clazz) {
      CodeSource codeSource = clazz.getProtectionDomain().getCodeSource();
      return codeSource != null ? codeSource.getLocation() : null;
   }


   private static void postQuestCreationLogin(SuperQuest quest, DecoratorsFactory decoratorsFactory,
                                              final String username, final String password,
                                              final Class<? extends BaseLoginClient> type, boolean cache) {
      quest.getStorage().sub(UI).put(USERNAME, username);
      quest.getStorage().sub(UI).put(PASSWORD, password);
      UiServiceFluent<?> uiServiceFluent = quest.use(UiServiceFluent.class);

      try {
         BaseLoginClient baseLoginClient = type.getDeclaredConstructor().newInstance();
         baseLoginClient.login(decoratorsFactory.decorate(uiServiceFluent, SuperUiServiceFluent.class), username,
            password, cache);
      } catch (InstantiationException | IllegalAccessException | InvocationTargetException
               | NoSuchMethodException e) {
         throw new AuthenticationUiException("Failed to instantiate or execute login client", e);
      }
   }


   private static void postQuestCreationAssertion(SuperQuest quest, String testName) {
      SmartWebDriver smartWebDriver = quest.artifact(UiServiceFluent.class, SmartWebDriver.class);
      quest.getSoftAssertions().registerObjectForPostErrorHandling(SmartWebDriver.class, smartWebDriver);

      CustomSoftAssertion.registerCustomAssertion(
         SmartWebDriver.class,
         (assertionError, driver) -> takeScreenshot(unwrapDriver(driver.getOriginal()),
            "soft_assert_failure_" + testName),
         stackTrace -> Arrays.stream(stackTrace)
            .anyMatch(element -> element.getClassName().contains(SELENIUM_PACKAGE)
               || element.getClassName().contains(UI_MODULE_PACKAGE))
      );
   }


   private static void takeScreenshot(WebDriver driver, String testName) {
      if (!Objects.equals(CustomAllureListener.getActiveStepName(), TEAR_DOWN.getDisplayName())) {
         CustomAllureListener.stopStep();
         CustomAllureListener.startStep(TEAR_DOWN);
      }
      try {
         TakesScreenshot screenshot = (TakesScreenshot) driver;
         byte[] screenshotBytes = screenshot.getScreenshotAs(OutputType.BYTES);
         Allure.addAttachment(testName, new ByteArrayInputStream(screenshotBytes));
         LogQuest.info("Screenshot taken and stored for: " + testName);
      } catch (Exception e) {
         LogUi.error("Failed to take screenshot for test '{}': {}", testName, e.getMessage());
      }
   }


   private static SmartWebDriver getSmartWebDriver(DecoratorsFactory decoratorsFactory, ExtensionContext context) {
      Quest quest = (Quest) context.getStore(ExtensionContext.Namespace.GLOBAL).get(StoreKeys.QUEST);
      if (quest == null) {
         throw new UiInteractionException("UI Quest is unavailable");
      }
      SuperQuest superQuest = decoratorsFactory.decorate(quest, SuperQuest.class);
      if (superQuest == null) {
         throw new UiInteractionException("UI Quest decoration is unavailable");
      }
      return superQuest.artifact(UiServiceFluent.class, SmartWebDriver.class);
   }


   private static WebDriver unwrapDriver(WebDriver maybeProxy) {
      try {
         Method getOriginalMethod = maybeProxy.getClass().getMethod("getOriginal");
         return (WebDriver) getOriginalMethod.invoke(maybeProxy);
      } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
         throw new UiInteractionException("Failed to unwrap WebDriver", e);
      }
   }

}
