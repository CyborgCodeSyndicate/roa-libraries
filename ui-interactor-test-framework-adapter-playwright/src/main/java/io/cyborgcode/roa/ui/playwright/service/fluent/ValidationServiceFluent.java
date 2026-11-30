package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.WaitForSelectorState;
import javax.swing.text.html.HTML;
import org.assertj.core.api.Assertions;

/** Text validation with the same hard/soft assertion contract as the Selenium adapter. */
public class ValidationServiceFluent<T extends UiServiceFluent<?>> {

   private final T uiServiceFluent;
   private final Page page;

   public ValidationServiceFluent(T uiServiceFluent, Page page) {
      this.uiServiceFluent = uiServiceFluent;
      this.page = page;
   }

   public T validateTextInField(HTML.Tag tag, String text) {
      return validateTextInField(tag, text, false);
   }

   @SuppressWarnings("java:S5960") // AssertJ implements this library's runtime hard/soft validation API.
   public T validateTextInField(HTML.Tag tag, String text, boolean soft) {
      boolean present;
      try {
         page.locator(tag.toString())
               .filter(new Locator.FilterOptions().setHasText(text))
               .first().waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.VISIBLE));
         present = true;
      } catch (TimeoutError e) {
         present = false;
      }

      final boolean found = present;
      String description = String.format("Validate text: '%s' is present in tag: '%s'", text, tag);
      String errorMessage = String.format("Missing text: %s in tag: %s", text, tag);
      if (soft) {
         uiServiceFluent.validate(assertions -> assertions.assertThat(found)
               .as(description).withFailMessage(errorMessage).isTrue());
      } else {
         uiServiceFluent.validate(() -> Assertions.assertThat(found)
               .as(description).withFailMessage(errorMessage).isTrue());
      }
      return uiServiceFluent;
   }
}
