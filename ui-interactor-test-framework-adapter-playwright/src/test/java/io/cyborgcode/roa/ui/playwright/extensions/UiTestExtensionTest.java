package io.cyborgcode.roa.ui.playwright.extensions;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.decorators.DecoratorsFactory;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.framework.storage.StoreKeys;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.playwright.service.fluent.UiServiceFluent;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import io.cyborgcode.roa.ui.validator.TableAssertionTypes;
import io.cyborgcode.roa.validator.registry.AssertionRegistry;
import io.cyborgcode.utilities.reflections.ReflectionUtil;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UiTestExtensionTest {

   @Test
   void registersPlaywrightTableAssertions() {
      new UiTestExtension();

      for (TableAssertionTypes type : TableAssertionTypes.values()) {
         assertNotNull(AssertionRegistry.getValidator(type), type.name());
      }
      var rowCount = AssertionRegistry.getValidator(TableAssertionTypes.TABLE_ROW_COUNT);
      assertTrue(rowCount.test(List.of("one", "two"), 2));
      assertFalse(rowCount.test(List.of("one", "two"), 3));
   }

   @Test
   @SuppressWarnings({"rawtypes", "unchecked"})
   void customServiceReceivesTheWholeSession() {
      SuperQuest quest = mock(SuperQuest.class);
      UiSession session = mock(UiSession.class);
      Page page = mock(Page.class);
      UiConfigCore config = mock(UiConfigCore.class);
      String[] packages = {"test.playwright.services"};
      when(config.projectPackages()).thenReturn(packages);
      when(quest.artifact(UiServiceFluent.class, UiSession.class)).thenReturn(session);
      when(session.getPage()).thenReturn(page);
      try (var configuration = mockStatic(UiConfigHolderCore.class);
           var reflection = mockStatic(ReflectionUtil.class)) {
         configuration.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         reflection.when(() -> ReflectionUtil.findImplementationsOfInterface(UiServiceFluent.class, packages))
               .thenReturn((List) List.of(CustomUiService.class));

         new UiTestExtension().postQuestCreationRegisterCustomServices(quest);

         ArgumentCaptor<io.cyborgcode.roa.framework.chain.FluentService> registered =
               ArgumentCaptor.forClass(io.cyborgcode.roa.framework.chain.FluentService.class);
         verify(quest).registerRing(eq(CustomUiService.class), registered.capture());
         assertSame(session, ((CustomUiService) registered.getValue()).getUiSession());
         verify(quest).removeRing(UiServiceFluent.class);
      }
   }

   @Test
   void closesTheSessionWhenVideoMetadataCannotBeRead() {
      ExtensionContext context = mock(ExtensionContext.class);
      ExtensionContext.Store store = mock(ExtensionContext.Store.class);
      ApplicationContext applicationContext = mock(ApplicationContext.class);
      DecoratorsFactory decoratorsFactory = mock(DecoratorsFactory.class);
      Quest quest = mock(Quest.class);
      SuperQuest superQuest = mock(SuperQuest.class);
      UiSession session = mock(UiSession.class);
      Page page = mock(Page.class);
      BrowserContext browserContext = mock(BrowserContext.class);
      UiConfig config = mock(UiConfig.class);
      when(context.getStore(ExtensionContext.Namespace.GLOBAL)).thenReturn(store);
      when(store.get(StoreKeys.QUEST)).thenReturn(quest);
      when(applicationContext.getBean(DecoratorsFactory.class)).thenReturn(decoratorsFactory);
      when(decoratorsFactory.decorate(quest, SuperQuest.class)).thenReturn(superQuest);
      when(superQuest.artifact(UiServiceFluent.class, UiSession.class)).thenReturn(session);
      when(session.getPage()).thenReturn(page);
      when(context.getExecutionException()).thenReturn(Optional.empty());
      when(context.getDisplayName()).thenReturn("example test");
      when(page.context()).thenReturn(browserContext);
      when(page.video()).thenThrow(new IllegalStateException("video unavailable"));

      try (var spring = mockStatic(SpringExtension.class);
           var configuration = mockStatic(UiConfigHolder.class)) {
         spring.when(() -> SpringExtension.getApplicationContext(context)).thenReturn(applicationContext);
         configuration.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);

         new UiTestExtension().closeDriverIfNotKept(context);

         verify(session).close();
      }
   }

   @Test
   void closesTheSessionWhenPageContextCannotBeRead() {
      ExtensionContext context = mock(ExtensionContext.class);
      ExtensionContext.Store store = mock(ExtensionContext.Store.class);
      ApplicationContext applicationContext = mock(ApplicationContext.class);
      DecoratorsFactory decoratorsFactory = mock(DecoratorsFactory.class);
      Quest quest = mock(Quest.class);
      SuperQuest superQuest = mock(SuperQuest.class);
      UiSession session = mock(UiSession.class);
      Page page = mock(Page.class);
      UiConfig config = mock(UiConfig.class);
      when(context.getStore(ExtensionContext.Namespace.GLOBAL)).thenReturn(store);
      when(store.get(StoreKeys.QUEST)).thenReturn(quest);
      when(applicationContext.getBean(DecoratorsFactory.class)).thenReturn(decoratorsFactory);
      when(decoratorsFactory.decorate(quest, SuperQuest.class)).thenReturn(superQuest);
      when(superQuest.artifact(UiServiceFluent.class, UiSession.class)).thenReturn(session);
      when(session.getPage()).thenReturn(page);
      when(context.getExecutionException()).thenReturn(Optional.empty());
      when(page.context()).thenThrow(new IllegalStateException("context unavailable"));

      try (var spring = mockStatic(SpringExtension.class);
           var configuration = mockStatic(UiConfigHolder.class)) {
         spring.when(() -> SpringExtension.getApplicationContext(context)).thenReturn(applicationContext);
         configuration.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);

         new UiTestExtension().closeDriverIfNotKept(context);

         verify(session).close();
      }
   }

   @Test
   void closesTheSessionAfterSuccessfulTestWithoutRecording() {
      ExtensionContext context = mock(ExtensionContext.class);
      ExtensionContext.Store store = mock(ExtensionContext.Store.class);
      ApplicationContext applicationContext = mock(ApplicationContext.class);
      DecoratorsFactory decoratorsFactory = mock(DecoratorsFactory.class);
      Quest quest = mock(Quest.class);
      SuperQuest superQuest = mock(SuperQuest.class);
      UiSession session = mock(UiSession.class);
      Page page = mock(Page.class);
      BrowserContext browserContext = mock(BrowserContext.class);
      UiConfig config = mock(UiConfig.class);
      when(context.getStore(ExtensionContext.Namespace.GLOBAL)).thenReturn(store);
      when(store.get(StoreKeys.QUEST)).thenReturn(quest);
      when(applicationContext.getBean(DecoratorsFactory.class)).thenReturn(decoratorsFactory);
      when(decoratorsFactory.decorate(quest, SuperQuest.class)).thenReturn(superQuest);
      when(superQuest.artifact(UiServiceFluent.class, UiSession.class)).thenReturn(session);
      when(session.getPage()).thenReturn(page);
      when(context.getExecutionException()).thenReturn(Optional.empty());
      when(context.getDisplayName()).thenReturn("successful test");
      when(page.context()).thenReturn(browserContext);

      try (var spring = mockStatic(SpringExtension.class);
           var configuration = mockStatic(UiConfigHolder.class)) {
         spring.when(() -> SpringExtension.getApplicationContext(context)).thenReturn(applicationContext);
         configuration.when(UiConfigHolder::getPlaywrightConfig).thenReturn(config);

         new UiTestExtension().closeDriverIfNotKept(context);

         verify(session).close();
         verify(page).video();
         verifyNoInteractions(browserContext);
      }
   }

   public static class CustomUiService extends UiServiceFluent<CustomUiService> {
      @SuppressWarnings("java:S1172") // Preserve the two-argument constructor used by reflection.
      public CustomUiService(UiSession session, SuperQuest quest) {
         super(session);
      }
   }
}
