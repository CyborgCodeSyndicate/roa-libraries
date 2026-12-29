package io.cyborgcode.roa.db.extensions;

import io.cyborgcode.roa.db.connector.BaseDbConnectorService;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.springframework.stereotype.Component;
import org.springframework.test.context.junit.jupiter.SpringExtension;

/**
 * Manages database connections shared by test classes in a JUnit Jupiter run.
 *
 * <p>The connector caches connections across Spring contexts. Closing them at
 * class teardown would interrupt other classes still using the same connections.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Order(Integer.MAX_VALUE)
@Component
public class DbTestExtension implements AfterAllCallback {

   private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(DbTestExtension.class);

   /**
    * Registers one cleanup action for the entire run. JUnit closes the action
    * when the root extension store closes.
    *
    * @param context The JUnit extension context.
    */
   @Override
   public void afterAll(ExtensionContext context) {
      context.getRoot().getStore(NAMESPACE)
            .computeIfAbsent(DbTestExtension.class, key -> connectionCleanup(context), AutoCloseable.class);
   }

   private AutoCloseable connectionCleanup(ExtensionContext context) {
      BaseDbConnectorService connector = SpringExtension.getApplicationContext(context)
            .getBean(BaseDbConnectorService.class);
      return connector::closeConnections;
   }
}
