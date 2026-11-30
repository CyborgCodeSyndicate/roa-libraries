package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.playwright.service.tables.TableServiceFluent;
import io.cyborgcode.roa.ui.playwright.session.UiSession;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UiServiceFluentTest {

   static {
      System.setProperty("project.packages", "io.cyborgcode.roa");
      System.setProperty("ui.config.file", "ui-config");
      System.setProperty("table.default.type", "DEFAULT");
   }

   @Test
   void initializesPlaywrightServicesForTheSessionPage() {
      UiSession session = mock(UiSession.class);
      Page page = mock(Page.class);
      SuperQuest quest = mock(SuperQuest.class);
      when(session.getPage()).thenReturn(page);
      when(quest.getStorage()).thenReturn(new Storage());
      TestUiService service = new TestUiService(session);

      service.initialize(quest);

      assertNotNull(service.getNavigation());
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
