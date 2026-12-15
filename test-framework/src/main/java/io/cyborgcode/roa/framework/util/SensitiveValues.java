package io.cyborgcode.roa.framework.util;

import java.util.regex.Pattern;

/**
 * Hides authentication values in reports, such as passwords and tokens, based on the name they are stored under.
 *
 * <p>The names must match the sensitive keys of {@code SensitiveDataMasker} in the {@code api-interactor} module,
 * which this module does not depend on.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
final class SensitiveValues {

   static final String MASK = "[REDACTED]";
   private static final Pattern SENSITIVE_NAME = Pattern.compile(
         "(?i)password|passwd|secret|token|authorization|cookie");

   private SensitiveValues() {
   }

   /**
    * Tells whether a config key or field name marks a sensitive value.
    *
    * @param name the config key or field name
    * @return true when values stored under that name must not be reported
    */
   static boolean isSensitive(String name) {
      return SENSITIVE_NAME.matcher(name).find();
   }

   /**
    * Returns the value to report for a config key or a field.
    *
    * @param name  the config key or field name
    * @param value the value stored under that name, which may be null
    * @return a mask when the name marks a sensitive value that is not null, otherwise the value itself
    */
   static Object maskIfSensitive(String name, Object value) {
      return value != null && isSensitive(name) ? MASK : value;
   }
}
