package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NavigationServiceFluentTest {

   @Test
   void navigationDelegatesToThePageAndKeepsTheFluentChain() {
      UiServiceFluent<?> service = mock(UiServiceFluent.class);
      Page page = mock(Page.class);
      NavigationServiceFluent<UiServiceFluent<?>> navigation = new NavigationServiceFluent<>(service, page);

      assertSame(service, navigation.navigate("https://example.test/account"));
      assertSame(service, navigation.back());
      assertSame(service, navigation.forward());
      assertSame(service, navigation.refresh());

      var order = inOrder(page);
      order.verify(page).navigate("https://example.test/account");
      order.verify(page).goBack();
      order.verify(page).goForward();
      order.verify(page).reload();
   }
}
