package io.cyborgcode.roa.db.extensions;

import io.cyborgcode.roa.db.config.DatabaseConfiguration;
import io.cyborgcode.roa.db.config.DbType;
import io.cyborgcode.roa.db.connector.BaseDbConnectorService;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.support.descriptor.ClassSource;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectClass;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(DbTestExtensionTest.Probe.class)
class DbTestExtensionTest {

   @Autowired
   private Probe probe;

   @Test
   @DisplayName("A class finishing must not close another class's connection before the run ends")
   void shouldCloseSharedConnectionOnceAfterBothClassesFinish() throws SQLException {
      var request = LauncherDiscoveryRequestBuilder.request()
            .selectors(selectClass(ActiveClass.class), selectClass(FinishingClass.class))
            .configurationParameter("junit.jupiter.execution.parallel.enabled", "true")
            .configurationParameter("junit.jupiter.execution.parallel.mode.classes.default", "concurrent")
            .configurationParameter("junit.jupiter.execution.parallel.config.strategy", "fixed")
            .configurationParameter("junit.jupiter.execution.parallel.config.fixed.parallelism", "2")
            .build();
      var results = new SummaryGeneratingListener();
      LauncherFactory.create().execute(request, results, probe);

      assertThat(results.getSummary().getFailures()).isEmpty();
      assertThat(results.getSummary().getTestsSucceededCount()).isEqualTo(2);
      verify(probe.connector).closeConnections();
      assertThat(probe.connection.isClosed()).isTrue();
   }

   @Configuration
   static class Probe implements TestExecutionListener {
      private final CountDownLatch acquired = new CountDownLatch(1);
      private final CountDownLatch finished = new CountDownLatch(1);
      private final BaseDbConnectorService connector = spy(new BaseDbConnectorService());
      private Connection connection;

      @Bean
      BaseDbConnectorService connector() {
         return connector;
      }

      @Override
      public void executionFinished(TestIdentifier identifier, TestExecutionResult result) {
         if (identifier.getSource().orElse(null) instanceof ClassSource source
               && source.getJavaClass() == FinishingClass.class) {
            finished.countDown();
         }
      }
   }

   @SpringJUnitConfig(Probe.class)
   @ExtendWith(DbTestExtension.class)
   static class ActiveClass {
      @Autowired
      private Probe probe;

      @Test
      void useConnectionAfterOtherClassTeardown() throws SQLException, InterruptedException {
         DbType<?> type = mock(DbType.class);
         when(type.driver()).thenReturn(org.h2.Driver.load());
         var config = DatabaseConfiguration.builder().dbType(type)
               .fullConnectionString("jdbc:h2:mem:db-extension-test").build();
         probe.connection = probe.connector.getConnection(config);
         probe.acquired.countDown();
         assertThat(probe.finished.await(10, TimeUnit.SECONDS)).isTrue();
         try (var statement = probe.connection.prepareStatement("SELECT 1");
              var rows = statement.executeQuery()) {
            assertThat(rows.next()).isTrue();
         }
      }
   }

   @SpringJUnitConfig(Probe.class)
   @ExtendWith(DbTestExtension.class)
   static class FinishingClass {
      @Autowired
      private Probe probe;

      @Test
      void finishWhileOtherClassHoldsConnection() throws InterruptedException {
         assertThat(probe.acquired.await(10, TimeUnit.SECONDS)).isTrue();
      }
   }

   @Test
   @DisplayName("DbTestExtension should have proper annotations")
   void testDbTestExtensionAnnotations() {
      // Given
      Class<DbTestExtension> extensionClass = DbTestExtension.class;

      // When
      Order orderAnnotation = extensionClass.getAnnotation(Order.class);
      Component componentAnnotation = extensionClass.getAnnotation(Component.class);

      // Then
      assertThat(orderAnnotation)
            .as("@Order annotation should be present")
            .isNotNull();
      assertThat(orderAnnotation.value())
            .as("@Order should have Integer.MAX_VALUE")
            .isEqualTo(Integer.MAX_VALUE);

      assertThat(componentAnnotation)
            .as("@Component annotation should be present")
            .isNotNull();
   }
}
