package io.cyborgcode.roa.ui.playwright.authentication;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.Cookie;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.authentication.LoginCredentials;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.exceptions.AuthenticationUiException;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.playwright.config.UiInteractionAutoConfiguration;
import io.cyborgcode.roa.ui.playwright.extensions.UiTestExtension;
import io.cyborgcode.roa.ui.playwright.service.fluent.SuperUiServiceFluent;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import io.cyborgcode.roa.ui.playwright.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.framework.quest.QuestFactory;
import io.cyborgcode.roa.framework.decorators.DecoratorsFactory;
import io.cyborgcode.roa.framework.extension.Oracle;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.beans.factory.config.BeanPostProcessor;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.HashMap;
import java.util.function.Function;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.ParameterResolver;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.MockedStatic;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Explicit browser/in-process lifecycle and separate-JVM persistence checks. */
public class AuthenticationStateLifecycleIT {
   private static final ThreadLocal<State> ACTIVE = new ThreadLocal<>();

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   void failedBeforeEachClosesSessionAndAllowsTheFollowingTest(boolean nativeState) throws Exception {
      try (Fixture fixture = new Fixture("failed-setup-" + UUID.randomUUID(), null);
           var spring = mockStatic(SpringExtension.class)) {
         when(fixture.playwright.useStorageState()).thenReturn(nativeState);
         fixture.enableQuestFlow();
         spring.when(() -> SpringExtension.getApplicationContext(any(ExtensionContext.class))).thenReturn(fixture.spring);
         SummaryGeneratingListener listener = new SummaryGeneratingListener();
         var launcher = LauncherFactory.create();
         launcher.registerTestExecutionListeners(listener);
         launcher.execute(LauncherDiscoveryRequestBuilder.request()
               .configurationParameter("junit.jupiter.execution.parallel.enabled", "false")
               .selectors(selectClass(FailedSetupLifecycleFixture.class)).build());
         var summary = listener.getSummary();
         assertEquals(1, summary.getTestsFailedCount());
         assertEquals("expected setup failure", summary.getFailures().get(0).getException().getMessage());
         assertEquals(1, fixture.sessions.size());
         assertTrue(fixture.sessions.get(0).getPage().isClosed());
         assertFalse(fixture.sessions.get(0).getBrowser().isConnected());
         assertTrue(AuthenticationStateSetup.testSessions().isEmpty());

         fixture.prepare();
         UiSession next = fixture.session();
         assertFalse(next.getPage().isClosed());
         fixture.extension.afterEach(fixture.context);
         assertTrue(next.getPage().isClosed());
      }
   }

   public static class SetupQuestResolver implements ParameterResolver {
      @Override public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
         return Quest.class.isAssignableFrom(parameter.getParameter().getType());
      }
      @Override public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
         return new Oracle().resolveParameter(parameter, context);
      }
   }

   @ParameterizedTest
   @ValueSource(booleans = {false, true})
   @SuppressWarnings({"unchecked", "rawtypes"})
   void existingQuestResolutionAuthenticatesAndClosesEachSession(boolean changingCredentials) throws Exception {
      try (Fixture fixture = new Fixture("quest-" + UUID.randomUUID(), null);
           var springExtension = mockStatic(SpringExtension.class)) {
         fixture.state.changingCredentials = changingCredentials;
         fixture.enableQuestFlow();
         springExtension.when(() -> SpringExtension.getApplicationContext(fixture.context)).thenReturn(fixture.spring);
         for (int i = 0; i < 2; i++) {
            var values = new HashMap<Object, Object>();
            ExtensionContext.Store store = mock(ExtensionContext.Store.class);
            when(fixture.context.getStore(any())).thenReturn(store);
            when(store.get(any())).thenAnswer(call -> values.get(call.getArgument(0)));
            when(store.get(any(), any(Class.class))).thenAnswer(call -> values.get(call.getArgument(0)));
            doAnswer(call -> { values.put(call.getArgument(0), call.getArgument(1)); return null; })
                  .when(store).put(any(), any());
            when(store.remove(any())).thenAnswer(call -> values.remove(call.getArgument(0)));
            when(store.computeIfAbsent(any(), any(Function.class))).thenAnswer(call ->
                  values.computeIfAbsent(call.getArgument(0), call.getArgument(1)));
            when(fixture.context.getDisplayName()).thenReturn("authentication lifecycle");
            fixture.prepare();
            fixture.extension.beforeTestExecution(fixture.context);
            Quest quest = (Quest) new Oracle().resolveParameter(mock(ParameterContext.class), fixture.context);
            UiSession session = quest.use(UiServiceFluent.class).getUiSession();
            assertEquals(changingCredentials ? "account-" + (i + 1) + "-read-" + (i + 1) : "admin",
                  session.getPage().locator("#logged-in").textContent());
            assertEquals(changingCredentials ? i + 1 : 1, fixture.state.logins);
            assertEquals(i + 1, fixture.state.credentialProviders);
            assertEquals(i + 1, fixture.state.usernameReads);
            assertEquals(i + 1, fixture.state.passwordReads);
            fixture.extension.afterTestExecution(fixture.context);
            fixture.extension.afterEach(fixture.context);
            assertTrue(session.getPage().isClosed());
         }
      }
   }

   @Test
   void preloadsFirstPageAndKeepsContextsIsolatedAfterOriginalCloses() throws Exception {
      try (Fixture fixture = new Fixture("isolation-" + UUID.randomUUID(), null)) {
         fixture.prepare();
         UiSession first = fixture.session();
         fixture.login(first);
         assertEquals(1, fixture.state.logins);
         first.close();
         assertTrue(first.getPage().isClosed());

         fixture.prepare();
         UiSession second = fixture.session();
         second.getPage().navigate(fixture.state.url());
         assertEquals("admin", second.getPage().locator("#logged-in").textContent());
         assertTrue(second.getBrowserContext().cookies().stream().anyMatch(cookie -> "session".equals(cookie.name)));
         fixture.login(second);
         assertEquals(1, fixture.state.logins);
         second.getPage().evaluate("localStorage.setItem('user', 'changed')");

         fixture.prepare();
         UiSession third = fixture.session();
         third.getPage().navigate(fixture.state.url());
         assertEquals("admin", third.getPage().locator("#logged-in").textContent());
         assertEquals("changed", second.getPage().evaluate("localStorage.getItem('user')"));
         assertNotSame(second.getBrowserContext(), third.getBrowserContext());
         assertEquals(1, third.getBrowserContext().pages().size());
      }
   }

   @Test
   void finalCustomizerBaseUrlHeadersAndUserSeparateCacheEntries() throws Exception {
      try (Fixture fixture = new Fixture("scope-" + UUID.randomUUID(), null)) {
         for (int i = 0; i < 4; i++) {
            if (i == 1) fixture.state.tenant = "tenant-b";
            if (i == 2) fixture.state.baseUrl = "http://staging.roa.test";
            if (i == 3) fixture.state.username = "viewer";
            fixture.prepare();
            UiSession session = fixture.session();
            session.getPage().navigate(fixture.state.url());
            assertEquals(1, session.getPage().locator("#login-form").count());
            fixture.login(session);
            assertEquals(i + 1, fixture.state.logins);
            session.close();
         }
      }
   }

   @Test
   void selectedHeadersReuseLoginAcrossRequestIdsButKeepTenantsSeparate() throws Exception {
      try (Fixture fixture = new Fixture("selected-headers-" + UUID.randomUUID(), null)) {
         when(fixture.playwright.authenticationStateIdentityHeaders()).thenReturn(new String[]{"X-Tenant"});
         fixture.state.requestId = "request-1";
         fixture.prepare();
         UiSession first = fixture.session();
         fixture.login(first);
         first.close();

         fixture.state.requestId = "request-2";
         fixture.prepare();
         UiSession second = fixture.session();
         second.getPage().navigate(fixture.state.url());
         assertEquals("admin", second.getPage().locator("#logged-in").textContent());
         fixture.login(second);
         assertEquals(1, fixture.state.logins);
         second.close();

         fixture.state.tenant = "tenant-b";
         fixture.prepare();
         UiSession third = fixture.session();
         third.getPage().navigate(fixture.state.url());
         assertEquals(1, third.getPage().locator("#login-form").count());
         fixture.login(third);
         assertEquals(2, fixture.state.logins);
      }
   }

   @Test
   void passwordlessClientSavesAndRestoresItsLogin(@TempDir Path directory) throws Exception {
      try (Fixture fixture = new Fixture("passwordless-" + UUID.randomUUID(), directory)) {
         fixture.state.password = null;
         fixture.prepare();
         UiSession first = fixture.session();
         fixture.login(first);
         first.close();
         try (var files = Files.list(directory)) {
            assertEquals(1, files.filter(path -> path.toString().endsWith(".json")).count());
         }

         fixture.prepare();
         UiSession second = fixture.session();
         second.getPage().navigate(fixture.state.url());
         assertEquals("admin", second.getPage().locator("#logged-in").textContent());
         fixture.login(second);
         assertEquals(1, fixture.state.logins);
      }
   }

   @ParameterizedTest
   @CsvSource({"true,true,false", "false,true,false", "true,false,false", "true,true,true"})
   void rejectedStateGetsAtMostOneOptInFreshLogin(boolean recover, boolean positiveMarker,
                                                boolean failFreshLogin, @TempDir Path directory) throws Exception {
      try (Fixture fixture = new Fixture("recovery-" + UUID.randomUUID(), directory)) {
         when(fixture.playwright.reloginOnRejectedState()).thenReturn(recover);
         when(fixture.playwright.authenticationRejectedSelector()).thenReturn(positiveMarker ? "#login-form" : "");
         fixture.prepare();
         UiSession first = fixture.session();
         fixture.login(first);
         first.close();
         fixture.state.version = 2; // Application rejects the old token.
         fixture.state.failFreshLogin = failFreshLogin;
         fixture.prepare();
         UiSession next = fixture.session();
         if (recover && positiveMarker && !failFreshLogin) {
            fixture.login(next);
            assertEquals("2", next.getPage().evaluate("localStorage.getItem('version')"));
         } else {
            assertThrows(AuthenticationUiException.class, () -> fixture.login(next));
         }
         assertEquals(recover && positiveMarker ? 2 : 1, fixture.state.logins);
         try (var files = Files.list(directory)) {
            assertEquals(failFreshLogin && recover && positiveMarker ? 0 : 1,
                  files.filter(path -> path.toString().endsWith(".json")).count());
         }
      }
   }

   @Test
   void networkFailureDuringRestoreDoesNotTriggerLogin(@TempDir Path directory) throws Exception {
      try (Fixture fixture = new Fixture("network-" + UUID.randomUUID(), directory)) {
         when(fixture.playwright.reloginOnRejectedState()).thenReturn(true);
         when(fixture.playwright.authenticationRejectedSelector()).thenReturn("#login-form");
         fixture.prepare();
         UiSession first = fixture.session();
         fixture.login(first);
         first.close();
         fixture.prepare();
         UiSession next = fixture.session();
         next.getBrowserContext().unroute("**/*");
         next.getBrowserContext().route("**/*", Route::abort);
         assertThrows(AuthenticationUiException.class, () -> fixture.login(next));
         assertEquals(1, fixture.state.logins);
      }
   }

   @Test
   void savedStateIsReusableAndRefreshableInSeparateJavaProcesses(@TempDir Path directory) throws Exception {
      String scope = "process-" + UUID.randomUUID();
      runProcess(directory, scope, "seed");
      runProcess(directory, scope, "reuse");
      runProcess(directory, scope, "reject");
   }

   private void runProcess(Path directory, String scope, String mode) throws Exception {
      Path output = directory.resolve(mode + ".log");
      String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
      String java = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
      Process process = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", java).toString(),
            "-Dplaywright.test.channel=" + System.getProperty("playwright.test.channel", ""), "-cp", classpath,
            getClass().getName(), directory.toString(), scope, mode)
            .redirectErrorStream(true).redirectOutput(output.toFile()).start();
      try {
         assertTrue(process.waitFor(55, TimeUnit.SECONDS), "Authentication state subprocess timed out");
         assertEquals(0, process.exitValue(), () -> "Process " + mode + " failed: " + read(output));
      } finally {
         process.destroyForcibly();
      }
   }

   private static String read(Path path) {
      try { return Files.readString(path); } catch (Exception e) { return e.getClass().getSimpleName(); }
   }

   public static void main(String[] args) throws Exception {
      try (Fixture fixture = new Fixture(args[1], Path.of(args[0]))) {
         if ("reject".equals(args[2])) {
            fixture.state.version = 2;
            when(fixture.playwright.reloginOnRejectedState()).thenReturn(true);
            when(fixture.playwright.authenticationRejectedSelector()).thenReturn("#login-form");
         }
         fixture.prepare();
         UiSession session = fixture.session();
         session.getPage().navigate(fixture.state.url());
         if ("reuse".equals(args[2])) {
            assertEquals("admin", session.getPage().locator("#logged-in").textContent());
         }
         fixture.login(session);
         assertEquals("reuse".equals(args[2]) ? 0 : 1, fixture.state.logins);
      }
   }

   public static class Credentials implements LoginCredentials {
      private final State state = ACTIVE.get();
      private final int account = ++state.credentialProviders;
      public String username() {
         state.usernameReads++;
         return state.changingCredentials ? "account-" + account + "-read-" + state.usernameReads : state.username;
      }
      public String password() {
         state.passwordReads++;
         return state.changingCredentials ? "password-" + state.passwordReads : state.password;
      }
   }

   public static class Client extends BaseLoginClient {
      @Override
      protected <T extends SuperUiServiceFluent<?>> void loginImpl(T ui, String username, String password) {
         State state = ACTIVE.get();
         state.logins++;
         Page page = ui.getDriver();
         page.navigate(state.url());
         if (!state.failFreshLogin) {
            page.evaluate("data => {localStorage.setItem('user', data.user); localStorage.setItem('version', data.version);}",
                  Map.of("user", username, "version", String.valueOf(state.version)));
            page.context().addCookies(List.of(new Cookie("session", "test-session").setUrl(state.baseUrl)));
            page.navigate(state.url());
         }
      }

      @Override protected String successfulLoginSelector() { return "#logged-in"; }
   }

   public static class Methods {
      @AuthenticateViaUi(credentials = Credentials.class, type = Client.class, cacheCredentials = true)
      public void cached() { }
   }

   static class State {
      String baseUrl = "http://app.roa.test";
      String tenant = "tenant-a";
      String username = "admin";
      String password = "test-password";
      String requestId;
      boolean changingCredentials;
      int credentialProviders;
      int usernameReads;
      int passwordReads;
      int version = 1;
      int logins;
      boolean failFreshLogin;
      String url() { return baseUrl + "/account"; }
   }

   @Configuration
   static class Settings {
      @Bean("playwrightContextOptionsCustomizer")
      Consumer<Browser.NewContextOptions> customize(State state) {
         return options -> options.setBaseURL(state.baseUrl).setExtraHTTPHeaders(state.requestId == null
               ? Map.of("X-Tenant", state.tenant)
               : Map.of("X-Tenant", state.tenant, "X-Request-ID", state.requestId));
      }
   }

   static class Fixture implements AutoCloseable {
      final State state = new State();
      final UiConfigCore core = mock(UiConfigCore.class);
      final UiConfig playwright = mock(UiConfig.class);
      final MockedStatic<UiConfigHolderCore> coreHolder = mockStatic(UiConfigHolderCore.class);
      final MockedStatic<UiConfigHolder> playwrightHolder = mockStatic(UiConfigHolder.class);
      final AnnotationConfigApplicationContext spring = new AnnotationConfigApplicationContext();
      final List<UiSession> sessions = new ArrayList<>();
      final UiTestExtension extension = new UiTestExtension();
      final ExtensionContext context = mock(ExtensionContext.class);

      Fixture(String scope, Path directory) throws Exception {
         ACTIVE.set(state);
         when(core.browserType()).thenReturn("CHROMIUM");
         when(core.headless()).thenReturn(true);
         when(core.baseUrl()).thenReturn("http://unused-default.roa.test");
         when(playwright.browserChannel()).thenReturn(System.getProperty("playwright.test.channel", ""));
         when(playwright.viewportWidth()).thenReturn(1280);
         when(playwright.viewportHeight()).thenReturn(720);
         when(playwright.defaultTimeout()).thenReturn(300.0);
         when(playwright.navigationTimeout()).thenReturn(3000.0);
         when(playwright.validationTimeout()).thenReturn(300L);
         when(playwright.useStorageState()).thenReturn(true);
         when(playwright.authenticationStateScope()).thenReturn(scope);
         when(playwright.authenticationStateDirectory()).thenReturn(directory == null ? "" : directory.toString());
         coreHolder.when(UiConfigHolderCore::getUiConfig).thenReturn(core);
         playwrightHolder.when(UiConfigHolder::getPlaywrightConfig).thenReturn(playwright);
         when(context.getTestMethod()).thenReturn(Optional.of(Methods.class.getMethod("cached")));
         var values = new HashMap<Object, Object>();
         ExtensionContext.Store store = mock(ExtensionContext.Store.class);
         when(context.getStore(any())).thenReturn(store);
         when(store.get(any())).thenAnswer(call -> values.get(call.getArgument(0)));
         when(store.get(any(), any(Class.class))).thenAnswer(call -> values.get(call.getArgument(0)));
         doAnswer(call -> { values.put(call.getArgument(0), call.getArgument(1)); return null; })
               .when(store).put(any(), any());
         when(store.remove(any())).thenAnswer(call -> values.remove(call.getArgument(0)));
         spring.registerBean(State.class, () -> state);
         spring.register(UiInteractionAutoConfiguration.class, Settings.class);
         spring.refresh();
      }

      void prepare() { extension.beforeEach(context); }

      void enableQuestFlow() {
         when(core.projectPackages()).thenReturn(new String[]{"io.cyborgcode.roa.noapplication"});
         when(core.tableDefaultType()).thenReturn("DEFAULT");
         spring.register(QuestFactory.class, DecoratorsFactory.class, UiServiceFluent.class);
         spring.getBeanFactory().addBeanPostProcessor(new BeanPostProcessor() {
            @Override public Object postProcessAfterInitialization(Object bean, String name) {
               if (bean instanceof UiSession session) {
                  sessions.add(session);
                  installRoutes(session);
               }
               return bean;
            }
         });
      }

      UiSession session() {
         UiSession session = spring.getBean(UiSession.class);
         sessions.add(session);
         installRoutes(session);
         return session;
      }

      void installRoutes(UiSession session) {
         session.getBrowserContext().route("**/*", route -> route.fulfill(new Route.FulfillOptions()
               .setContentType("text/html").setBody("""
                     <html><body><script>
                     const marker = document.createElement('div');
                     if (localStorage.getItem('user') && localStorage.getItem('version') === '%s') {
                        marker.id='logged-in'; marker.textContent=localStorage.getItem('user');
                     } else { marker.id='login-form'; marker.textContent='Login'; }
                     document.body.append(marker);
                     </script></body></html>
                     """.formatted(state.version))));
      }

      void login(UiSession session) {
         SuperUiServiceFluent<?> service = mock(SuperUiServiceFluent.class);
         when(service.getDriver()).thenReturn(session.getPage());
         new Client().login(service, state.username, state.password, true);
      }

      @Override public void close() {
         try {
            for (UiSession session : sessions) session.close();
         } finally {
            extension.afterEach(context);
            spring.close();
            playwrightHolder.close();
            coreHolder.close();
            ACTIVE.remove();
            io.cyborgcode.roa.framework.quest.QuestHolder.clear();
         }
      }
   }
}

/** Selected explicitly by the lifecycle regression; excluded by normal test-class naming conventions. */
@ExtendWith({UiTestExtension.class, AuthenticationStateLifecycleIT.SetupQuestResolver.class})
class FailedSetupLifecycleFixture {
   @BeforeEach void setup(Quest quest) {
      quest.use(UiServiceFluent.class).getUiSession();
      throw new IllegalStateException("expected setup failure");
   }

   @Test
   @AuthenticateViaUi(credentials = AuthenticationStateLifecycleIT.Credentials.class,
         type = AuthenticationStateLifecycleIT.Client.class, cacheCredentials = true)
   void scenario() { fail("Test body must not execute"); }
}
