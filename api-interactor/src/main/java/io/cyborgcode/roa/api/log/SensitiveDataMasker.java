package io.cyborgcode.roa.api.log;

import java.util.regex.Pattern;
import java.util.regex.Matcher;
import java.util.Map;
import java.util.LinkedHashMap;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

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
         "(?m)^([\\t ]*+([\\w.-]++)[\\t ]*+:[\\t ]*+)[^\\r\\n]*+");
   private static final String DEFAULT_NAMES = "username|password|passwd|secret|token|authorization|cookie";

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
      Pattern sensitiveKey = Pattern.compile("(?i)" + sensitiveNames());
      Matcher headers = HEADERS.matcher(content);
      StringBuilder headerResult = new StringBuilder();
      while (headers.find()) {
         if (sensitiveKey.matcher(headers.group(2)).find()) {
            headers.appendReplacement(headerResult, Matcher.quoteReplacement(headers.group(1) + MASK));
         }
      }
      headers.appendTail(headerResult);
      String masked = headerResult.toString();
      StringBuilder result = new StringBuilder();
      int copied = 0;
      int index = 0;
      while (index < masked.length()) {
         int nameEnd = nameEnd(masked, index);
         if (nameEnd == index) {
            index++;
            continue;
         }
         int separator = skipWhitespace(masked, nameEnd);
         if (separator == masked.length() || ":=".indexOf(masked.charAt(separator)) < 0) {
            index = nameEnd;
            continue;
         }
         int valueStart = skipWhitespace(masked, separator + 1);
         if (sensitiveKey.matcher(masked.substring(index, nameEnd)).find()) {
            int end = valueEnd(masked, valueStart, masked.charAt(separator) == '=');
            result.append(masked, copied, valueStart).append('"').append(MASK).append('"');
            copied = end;
            index = end;
         } else {
            index = valueStart;
         }
      }
      return result.append(masked, copied, masked.length()).toString();
   }

   private static int nameEnd(String text, int start) {
      char first = text.charAt(start);
      if (first == '"' || first == '\'') {
         return quotedEnd(text, start);
      }
      int end = start;
      while (end < text.length() && (Character.isLetterOrDigit(text.charAt(end))
            || "_.-".indexOf(text.charAt(end)) >= 0)) {
         end++;
      }
      return end;
   }

   private static int skipWhitespace(String text, int start) {
      int end = start;
      while (end < text.length() && Character.isWhitespace(text.charAt(end))) {
         end++;
      }
      return end;
   }

   private static int valueEnd(String text, int start, boolean formValue) {
      if (start == text.length()) {
         return start;
      }
      char first = text.charAt(start);
      if (!formValue && (first == '"' || first == '\'')) {
         return quotedEnd(text, start);
      }
      if (!formValue && (first == '{' || first == '[')) {
         return containerEnd(text, start);
      }
      String delimiters = formValue ? "&\r\n" : "&,;}\r\n]";
      int end = start;
      while (end < text.length() && delimiters.indexOf(text.charAt(end)) < 0) {
         end++;
      }
      return end;
   }

   private static int quotedEnd(String text, int start) {
      char quote = text.charAt(start);
      int index = start + 1;
      while (index < text.length()) {
         if (text.charAt(index) == '\\') {
            index += 2;
         } else if (text.charAt(index) == quote) {
            return index + 1;
         } else {
            index++;
         }
      }
      return text.length();
   }

   private static int containerEnd(String text, int start) {
      int depth = 0;
      int index = start;
      while (index < text.length()) {
         char current = text.charAt(index);
         if (current == '"' || current == '\'') {
            index = quotedEnd(text, index);
         } else {
            if (current == '[' || current == '{') {
               depth++;
            } else if ((current == ']' || current == '}') && --depth == 0) {
               return index + 1;
            }
            index++;
         }
      }
      return text.length();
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
      return maskedOutput(text -> {
         target.print(text);
         target.flush();
      });
   }

   /** Routes optional REST Assured diagnostics through the masked ROA API logger. */
   public static PrintStream loggerOutput() {
      return maskedOutput(text -> LogApi.info("{}", text));
   }

   private static PrintStream maskedOutput(Consumer<String> target) {
      OutputStream output = new ByteArrayOutputStream() {
         private String emitted = "";
         private boolean stopped;

         @Override
         public synchronized void flush() {
            if (stopped) {
               return;
            }
            String masked = mask(toString(StandardCharsets.UTF_8));
            if (!masked.startsWith(emitted)) {
               // Do not report an uncertain continuation (for example, incomplete raw UTF-8).
               stopped = true;
               target.accept(MASK);
               return;
            }
            if (masked.length() > emitted.length()) {
               target.accept(masked.substring(emitted.length()));
            }
            emitted = masked;
         }

         @Override
         public synchronized void close() {
            flush();
            reset();
            emitted = "";
         }
      };
      return new PrintStream(output, true, StandardCharsets.UTF_8);
   }
}
