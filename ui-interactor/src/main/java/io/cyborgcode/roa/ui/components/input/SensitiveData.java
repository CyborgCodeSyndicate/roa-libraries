package io.cyborgcode.roa.ui.components.input;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.Locale;
import java.util.regex.Pattern;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;

/**
 * Explicitly marks an input value for redaction in ROA input reports and logs.
 *
 * <p>The actual value is still sent to the application. This is a reporting marker,
 * not encryption; custom component implementations must also avoid logging raw values.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class SensitiveData {

   private static final String REDACTED = "[REDACTED]";
   private static final ThreadLocal<List<String>> ACTIVE_VALUES = new ThreadLocal<>();
   private static final Pattern SENSITIVE_NAME = Pattern.compile(
         "(?i)password|passwd|secret|token|authorization|cookie");

   private final String secret;

   private SensitiveData(String secret) {
      this.secret = Objects.requireNonNull(secret, "Sensitive input must not be null");
   }

   /** Creates a reporting marker for a sensitive input. */
   public static SensitiveData of(String secret) {
      return new SensitiveData(secret);
   }

   /** Returns the actual value for insertion. Do not log this result. */
   public String value() {
      return secret;
   }

   /** Redacts values marked within the current input operation. */
   public static String forReport(String value) {
      List<String> active = ACTIVE_VALUES.get();
      return active != null && active.contains(value) ? REDACTED : value;
   }

   /** Redacts an input whose element name, label or locator contains a sensitive name. */
   public static String forReport(String value, String name) {
      return value != null && isSensitive(name) ? REDACTED : forReport(value);
   }

   /** Matches built-in credential names and consumer-configured literal name fragments. */
   public static boolean isSensitive(String name) {
      if (name == null) {
         return false;
      }
      if (SENSITIVE_NAME.matcher(name).find()) {
         return true;
      }
      String[] additional = getUiConfig().sensitiveDataKeys();
      if (additional != null) {
         for (String key : additional) {
            if (key != null && !key.isBlank() && name.toLowerCase(Locale.ROOT)
                  .contains(key.trim().toLowerCase(Locale.ROOT))) {
               return true;
            }
         }
      }
      return false;
   }

   /** Runs an input operation with this value redacted in ROA input logging. */
   public void runMasked(Runnable action) {
      callMasked(() -> {
         action.run();
         return null;
      });
   }

   /** Runs a fluent input operation and restores the previous scope, including on failure. */
   public <T> T callMasked(Supplier<T> action) {
      List<String> previous = ACTIVE_VALUES.get();
      List<String> active = previous == null ? new ArrayList<>() : new ArrayList<>(previous);
      active.add(secret);
      ACTIVE_VALUES.set(active);
      try {
         return action.get();
      } finally {
         if (previous == null) {
            ACTIVE_VALUES.remove();
         } else {
            ACTIVE_VALUES.set(previous);
         }
      }
   }

   @Override
   public String toString() {
      return REDACTED;
   }

}
