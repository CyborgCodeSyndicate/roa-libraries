package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.playwright.config.UiConfig;
import io.cyborgcode.roa.ui.playwright.config.UiConfigHolder;
import io.cyborgcode.roa.ui.playwright.service.tables.TableServiceFluent;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UiServiceFluentTest {

   @Test
   void initializesPlaywrightServicesForTheSessionPage() {
      UiSession session = mock(UiSession.class);
      Page page = mock(Page.class);
      SuperQuest quest = mock(SuperQuest.class);
      when(session.getPage()).thenReturn(page);
      when(quest.getStorage()).thenReturn(new Storage());
      TestUiService service = new TestUiService(session);

      UiConfigCore config = mock(UiConfigCore.class);
      UiConfig playwright = mock(UiConfig.class);
      when(config.projectPackages()).thenReturn(new String[]{"io.cyborgcode.roa.ui.service.tables"});
      when(config.tableDefaultType()).thenReturn("DEFAULT");
      try (var coreConfig = mockStatic(UiConfigHolderCore.class);
           var playwrightConfig = mockStatic(UiConfigHolder.class)) {
         coreConfig.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         playwrightConfig.when(UiConfigHolder::getPlaywrightConfig).thenReturn(playwright);
         service.initialize(quest);
         verify(playwright, never()).validationRetryEnabled();
         verify(playwright, never()).validationTimeout();
      }

      assertNotNull(service.getNavigation());
      assertInstanceOf(LinkServiceFluent.class, service.getLinkField());
      assertInstanceOf(LoaderServiceFluent.class, service.getLoaderField());
      assertInstanceOf(CheckboxServiceFluent.class, service.getCheckboxField());
      assertInstanceOf(InputServiceFluent.class, service.getInputField());
      assertInstanceOf(SelectServiceFluent.class, service.getSelectField());
      assertInstanceOf(ListServiceFluent.class, service.getListField());
      assertInstanceOf(AccordionServiceFluent.class, service.getAccordionField());
      assertInstanceOf(ToggleServiceFluent.class, service.getToggleField());
      assertInstanceOf(TabServiceFluent.class, service.getTabField());
      assertInstanceOf(RadioServiceFluent.class, service.getRadioField());
      assertInstanceOf(AlertServiceFluent.class, service.getAlertField());
      assertInstanceOf(ModalServiceFluent.class, service.getModalField());
      assertNotNull(service.getValidation());
      assertNotNull(service.getInsertionService());
      assertInstanceOf(TableServiceFluent.class, service.getTable());
      assertSame(service, service.getNavigation().refresh());
      verify(page).reload();
   }

   private static final class TestUiService extends UiServiceFluent<TestUiService> {
      private TestUiService(UiSession session) {
         super(session);
      }

      private void initialize(SuperQuest quest) {
         setQuest(quest);
         postQuestSetupInitialization();
      }
   }
}
