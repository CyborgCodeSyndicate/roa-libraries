package io.cyborgcode.roa.api.log;

import java.util.regex.Pattern;
import java.util.Map;
import java.util.LinkedHashMap;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static io.cyborgcode.roa.api.config.ApiConfigHolder.getApiConfig;

/**
 * Masks authentication material in diagnostic copies without changing requests or responses.
 *
 * <p>The sensitive keys must match the names in {@code SensitiveValues} of the {@code test-framework} module.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class SensitiveDataMasker {
   private static final String MASK = "[REDACTED]";
   private static final Pattern HEADERS = Pattern.compile(
         "(?im)((?:authorization|proxy-authorization|cookie|set-cookie)\\s*[:=]\\s*)[^\\r\\n]*");
   private static final String DEFAULT_NAMES = "password|passwd|secret|token|authorization|cookie";

   private SensitiveDataMasker() {
   }

   /**
    * Masks sensitive field and header values in reporting text.
    *
    * @param content the diagnostic text, which may be null
    * @return the diagnostic text with authentication values masked
    */
   public static String mask(String content) {
      if (content == null) {
         return null;
      }
      String masked = HEADERS.matcher(content).replaceAll("$1" + MASK);
      String names = sensitiveNames();
      Pattern headers = Pattern.compile("(?im)^([\\t ]*[\\w.-]*(?:" + names
            + ")[\\w.-]*[\\t ]*:[\\t ]*)[^\\r\\n]*");
      masked = headers.matcher(masked).replaceAll("$1" + MASK);
      Pattern fields = Pattern.compile("(?i)([\"']?[\\w.-]*(?:" + names
            + ")[\\w.-]*[\"']?\\s*[:=]\\s*)"
            + "(\"(?:\\\\.|[^\"\\\\])*\"|'[^']*'|[^&\\r\\n,;}]+)");
      return fields.matcher(masked).replaceAll("$1\"" + MASK + "\"");
   }

   /**
    * Masks complete sensitive parameter values before rendering a diagnostic map.
    *
    * @param parameters the request parameters
    * @return a diagnostic representation with sensitive values masked
    */
   public static String maskParameters(Map<?, ?> parameters) {
      Map<Object, Object> masked = new LinkedHashMap<>();
      Pattern sensitiveKey = Pattern.compile("(?i)" + sensitiveNames());
      parameters.forEach((key, value) -> masked.put(key,
            sensitiveKey.matcher(String.valueOf(key)).find() ? MASK : value));
      return masked.toString();
   }

   private static String sensitiveNames() {
      StringBuilder names = new StringBuilder(DEFAULT_NAMES);
      String[] additional = getApiConfig().sensitiveDataKeys();
      if (additional != null) {
         for (String key : additional) {
            if (key != null && !key.isBlank()) {
               names.append('|').append(Pattern.quote(key.trim()));
            }
         }
      }
      return names.toString();
   }

   /**
    * Creates a masking stream for optional REST Assured diagnostics.
    *
    * @param target the destination for diagnostic output
    * @return a stream that masks each diagnostic write before forwarding it
    */
   public static PrintStream output(PrintStream target) {
      OutputStream output = new ByteArrayOutputStream() {
         @Override
         public synchronized void flush() {
            target.print(mask(toString(StandardCharsets.UTF_8)));
            reset();
            target.flush();
         }

         @Override
         public void close() {
            flush();
         }
      };
      return new PrintStream(output, true, StandardCharsets.UTF_8);
   }
}
