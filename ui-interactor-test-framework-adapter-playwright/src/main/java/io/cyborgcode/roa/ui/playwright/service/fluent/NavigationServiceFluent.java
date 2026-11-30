package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.qameta.allure.Allure;

/** Fluent navigation for the page owned by the current UI service. */
public class NavigationServiceFluent<T extends UiServiceFluent<?>> {

   private final T uiServiceFluent;
   private final Page page;

   public NavigationServiceFluent(T uiServiceFluent, Page page) {
      this.uiServiceFluent = uiServiceFluent;
      this.page = page;
   }

   public T navigate(String url) {
      Allure.ThrowableRunnableVoid action = () -> page.navigate(url);
      Allure.step("[UI - Navigation] Navigate to " + url, action);
      return uiServiceFluent;
   }

   public T back() {
      Allure.ThrowableRunnableVoid action = page::goBack;
      Allure.step("[UI - Navigation] Navigate back in the browser history", action);
      return uiServiceFluent;
   }

   public T forward() {
      Allure.ThrowableRunnableVoid action = page::goForward;
      Allure.step("[UI - Navigation] Navigate forward in the browser history", action);
      return uiServiceFluent;
   }

   public T refresh() {
      Allure.ThrowableRunnableVoid action = page::reload;
      Allure.step("[UI - Navigation] Refresh the current page", action);
      return uiServiceFluent;
   }
}
