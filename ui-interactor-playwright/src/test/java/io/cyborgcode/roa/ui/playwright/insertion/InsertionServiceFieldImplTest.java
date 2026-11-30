package io.cyborgcode.roa.ui.playwright.insertion;

import io.cyborgcode.roa.ui.insertion.InsertionServiceRegistry;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.config.UiConfigCore;
import io.cyborgcode.roa.ui.config.UiConfigHolderCore;
import io.cyborgcode.roa.ui.playwright.annotations.InsertionField;
import io.cyborgcode.roa.ui.playwright.annotations.PlaywrightLocator;
import io.cyborgcode.utilities.reflections.ReflectionUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InsertionServiceFieldImplTest {

   enum InputType implements InputComponentType { TEST; public Enum<?> getType() { return this; } }

   private final InsertionServiceFieldImpl service = new InsertionServiceFieldImpl(new InsertionServiceRegistry<>());

   @Test
   void rawSelectorTakesPriorityOverOtherLocatorAttributes() {
      PlaywrightLocator locator = locator();
      when(locator.selector()).thenReturn("role=button[name='Save']");
      when(locator.css()).thenReturn("#save");

      assertEquals("role=button[name='Save']", service.buildLocator(annotation(locator)).selector());
   }

   @Test
   void resolvesCssAndXPathLocators() {
      PlaywrightLocator css = locator();
      when(css.css()).thenReturn("#save");
      PlaywrightLocator xpath = locator();
      when(xpath.xpath()).thenReturn("//button[@id='save']");

      assertEquals("#save", service.buildLocator(annotation(css)).selector());
      assertEquals("xpath=//button[@id='save']", service.buildLocator(annotation(xpath)).selector());
   }

   @Test
   void resolvesTestIdAndTextLocatorsAndAllowsMissingLocator() {
      PlaywrightLocator testId = locator();
      when(testId.testId()).thenReturn("save");
      PlaywrightLocator text = locator();
      when(text.text()).thenReturn("Save");

      assertEquals("[data-testid='save']", service.buildLocator(annotation(testId)).selector());
      assertEquals("text=Save", service.buildLocator(annotation(text)).selector());
      assertNull(service.buildLocator(annotation(locator())));
   }

   @Test
   void resolvesComponentTypeFromTheConfiguredProjectPackages() {
      InsertionField annotation = mock(InsertionField.class);
      UiConfigCore config = mock(UiConfigCore.class);
      String[] packages = {"test.components"};
      doReturn(InputComponentType.class).when(annotation).type();
      when(annotation.componentType()).thenReturn("TEST");
      when(config.projectPackages()).thenReturn(packages);
      try (var holder = mockStatic(UiConfigHolderCore.class);
           var reflection = mockStatic(ReflectionUtil.class)) {
         holder.when(UiConfigHolderCore::getUiConfig).thenReturn(config);
         reflection.when(() -> ReflectionUtil.findEnumImplementationsOfInterface(
               InputComponentType.class, "TEST", packages)).thenReturn(InputType.TEST);

         assertSame(InputType.TEST, service.getType(annotation));
      }
   }

   private static InsertionField annotation(PlaywrightLocator locator) {
      InsertionField annotation = mock(InsertionField.class);
      when(annotation.locator()).thenReturn(locator);
      return annotation;
   }

   private static PlaywrightLocator locator() {
      PlaywrightLocator locator = mock(PlaywrightLocator.class);
      when(locator.selector()).thenReturn("");
      when(locator.css()).thenReturn("");
      when(locator.xpath()).thenReturn("");
      when(locator.testId()).thenReturn("");
      when(locator.text()).thenReturn("");
      return locator;
   }
}
