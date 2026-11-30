package io.cyborgcode.roa.framework.decorators;

import java.lang.reflect.Constructor;
import java.util.IdentityHashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/**
 * Factory for creating and caching decorated instances of objects.
 *
 * <p>This class provides a mechanism to dynamically apply decorators to objects at runtime,
 * ensuring that the same decorated instance is reused whenever possible.
 *
 * <p>The factory maintains a cache of decorated objects using an {@code IdentityHashMap},
 * allowing efficient retrieval of previously created decorators. It uses reflection
 * to instantiate decorators by searching for a constructor that accepts the target
 * object's class or its superclass.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Component
public class DecoratorsFactory {

   /**
    * Cache for storing decorated instances mapped to their original objects.
    */
   private final Map<Object, Object> cache = new IdentityHashMap<>();

   /**
    * Decorates a given target object with the specified decorator class.
    *
    * <p>If the target object has already been decorated with the requested class,
    * the existing decorated instance is returned from the cache.
    * Otherwise, a new decorator instance is created and stored.
    *
    * @param target         The object to be decorated.
    * @param decoratorClass The class of the decorator to apply.
    * @param <T>            The type of the target object.
    * @param <K>            The type of the decorator class.
    * @return The decorated instance, or {@code null} if the target is {@code null}.
    * @throws IllegalStateException If no suitable constructor is found for the decorator.
    */
   // Decorator extension points intentionally support non-public constructors.
   @SuppressWarnings({"unchecked", "java:S3011"})
   public <T, K> K decorate(T target, Class<K> decoratorClass) {
      if (target == null) {
         return null;
      }

      if (cache.containsKey(target) && cache.get(target).getClass().equals(decoratorClass)) {
         return (K) cache.get(target);
      }

      try {
         Constructor<?> bestMatch = null;

         for (Constructor<?> constructor : decoratorClass.getDeclaredConstructors()) {
            Class<?>[] parameterTypes = constructor.getParameterTypes();

            if (parameterTypes.length == 1 && parameterTypes[0].isAssignableFrom(target.getClass())) {
               bestMatch = constructor;
               break;
            }
         }

         if (bestMatch == null) {
            throw new IllegalStateException(
                  "Failed to create decorator. No compatible constructor found for "
                        + decoratorClass.getName()
                        + " with " + target.getClass().getName()
            );
         }

         bestMatch.setAccessible(true);
         K decorator = (K) bestMatch.newInstance(target);
         cache.put(target, decorator);
         return decorator;

      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(
               "Failed to create decorator " + decoratorClass.getName()
                     + " for object " + target.getClass().getName(),
               e
         );
      }
   }
}