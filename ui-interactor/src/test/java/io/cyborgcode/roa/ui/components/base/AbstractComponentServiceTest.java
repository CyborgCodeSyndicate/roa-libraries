package io.cyborgcode.roa.ui.components.base;

import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

class AbstractComponentServiceTest {

   @Test
   void shouldRejectNullDriverWithExistingMessage() {
      NullPointerException exception = assertThrows(NullPointerException.class, () -> new TestService(null));

      assertEquals("Driver must not be null", exception.getMessage());
   }

   @Test
   void shouldKeepDriverAndReuseComponents() {
      SmartWebDriver driver = mock(SmartWebDriver.class);
      TestService service = new TestService(driver);
      ComponentType type = mock(ComponentType.class);

      assertSame(driver, service.driver);
      assertEquals(0, service.components.size());
      Object component = service.getOrCreateComponent(type);
      assertSame(component, service.getOrCreateComponent(type));
      assertEquals(1, service.components.size());
   }

   private static class TestService extends AbstractComponentService<ComponentType, Object> {

      private TestService(SmartWebDriver driver) {
         super(driver);
      }

      @Override
      protected Object createComponent(ComponentType componentType) {
         return new Object();
      }
   }
}
