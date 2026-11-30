package io.cyborgcode.roa.ui.components.factory;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.utilities.reflections.ReflectionUtil;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComponentFactoryCoreTest {

   @Test
   void prefersExactDriverConstructor() {
      Driver driver = new Driver();

      ExactComponent component = ComponentFactoryCore.createInstance(ExactComponent.class, driver);

      assertSame(driver, component.driver);
      assertEquals("exact", component.constructorUsed);
   }

   @Test
   void acceptsConstructorDeclaredForImplementedInterface() {
      Driver driver = new Driver();

      InterfaceComponent component = ComponentFactoryCore.createInstance(InterfaceComponent.class, driver);

      assertSame(driver, component.driver);
   }

   @Test
   void reportsMissingCompatibleConstructor() {
      ComponentFactoryCore.ComponentCreationException failure = assertThrows(
            ComponentFactoryCore.ComponentCreationException.class,
            () -> ComponentFactoryCore.createInstance(IncompatibleComponent.class, new Driver()));

      assertInstanceOf(NoSuchMethodException.class, failure.getCause());
   }

   @Test
   void ignoresConstructorsThatNeedMoreThanTheDriver() {
      ComponentFactoryCore.ComponentCreationException failure = assertThrows(
            ComponentFactoryCore.ComponentCreationException.class,
            () -> ComponentFactoryCore.createInstance(TwoArgumentComponent.class, new Driver()));

      assertInstanceOf(NoSuchMethodException.class, failure.getCause());
   }

   @Test
   void discoversMatchingImplementationAndPassesTheDriver() {
      Driver driver = new Driver();
      String[] packages = {"app.components"};
      try (var reflection = mockStatic(ReflectionUtil.class)) {
         reflection.when(() -> ReflectionUtil.findImplementationsOfInterface(SampleComponent.class, packages))
               .thenReturn(new ArrayList<>(List.of(ReadyComponent.class)));
         reflection.when(() -> ReflectionUtil.findImplementationsOfInterface(SampleComponent.class,
               "io.cyborgcode.roa")).thenReturn(new ArrayList<>());

         SampleComponent component = ComponentFactoryCore.getComponent(SampleComponent.class, Type.READY,
               packages, driver);

         assertInstanceOf(ReadyComponent.class, component);
         assertSame(driver, ((ReadyComponent) component).driver);
      }
   }

   @Test
   void reportsWhenNoImplementationMatchesTheRequestedType() {
      String[] packages = {"app.components"};
      try (var reflection = mockStatic(ReflectionUtil.class)) {
         reflection.when(() -> ReflectionUtil.findImplementationsOfInterface(SampleComponent.class, packages))
               .thenReturn(new ArrayList<>(List.of(ReadyComponent.class)));
         reflection.when(() -> ReflectionUtil.findImplementationsOfInterface(SampleComponent.class,
               "io.cyborgcode.roa")).thenReturn(new ArrayList<>());

         var failure = assertThrows(ComponentFactoryCore.ComponentNotFoundException.class,
               () -> ComponentFactoryCore.getComponent(SampleComponent.class, Type.OTHER, packages, new Driver()));

         assertTrue(failure.getMessage().contains("OTHER"));
      }
   }

   @Test
   void preservesConstructorFailureWhenCreatingDiscoveredComponent() {
      String[] packages = {"app.components"};
      try (var reflection = mockStatic(ReflectionUtil.class)) {
         reflection.when(() -> ReflectionUtil.findImplementationsOfInterface(SampleComponent.class, packages))
               .thenReturn(new ArrayList<>(List.of(FailingComponent.class)));
         reflection.when(() -> ReflectionUtil.findImplementationsOfInterface(SampleComponent.class,
               "io.cyborgcode.roa")).thenReturn(new ArrayList<>());

         var failure = assertThrows(ComponentFactoryCore.ComponentCreationException.class,
               () -> ComponentFactoryCore.getComponent(SampleComponent.class, Type.READY, packages, new Driver()));

         assertInstanceOf(InvocationTargetException.class, failure.getCause());
         assertEquals("construction failed", failure.getCause().getCause().getMessage());
      }
   }

   private enum Type implements ComponentType {
      READY, OTHER;
      @Override public Enum<?> getType() { return this; }
   }

   private interface SampleComponent { }

   @ImplementationOfType("READY")
   public static class ReadyComponent implements SampleComponent {
      final DriverContract driver;
      public ReadyComponent(DriverContract driver) { this.driver = driver; }
   }

   @ImplementationOfType("READY")
   public static class FailingComponent implements SampleComponent {
      public FailingComponent(Driver driver) { throw new IllegalStateException("construction failed"); }
   }

   interface DriverContract {
   }

   static class Driver implements DriverContract {
   }

   public static class ExactComponent {
      final DriverContract driver;
      final String constructorUsed;

      public ExactComponent(Driver driver) {
         this.driver = driver;
         this.constructorUsed = "exact";
      }

      public ExactComponent(DriverContract driver) {
         this.driver = driver;
         this.constructorUsed = "interface";
      }
   }

   public static class InterfaceComponent {
      final DriverContract driver;

      @SuppressWarnings("java:S1144") // Invoked by the factory through reflection.
      private InterfaceComponent(DriverContract driver) {
         this.driver = driver;
      }
   }

   public static class IncompatibleComponent {
      public IncompatibleComponent(String ignored) {
      }
   }

   public static class TwoArgumentComponent {
      public TwoArgumentComponent(DriverContract driver, String name) {
      }
   }
}
