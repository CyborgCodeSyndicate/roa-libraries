package io.cyborgcode.roa.api.log;

import java.util.regex.Pattern;

/** Masks authentication material in diagnostic copies without changing requests or responses. */
public final class SensitiveDataMasker {
   private static final String MASK = "[REDACTED]";
   private static final Pattern HEADERS = Pattern.compile(
         "(?im)((?:authorization|proxy-authorization|cookie|set-cookie)\\s*[:=]\\s*)[^\\r\\n]*");
   private static final Pattern FIELDS = Pattern.compile(
         "(?i)([\"']?(?:password|passwd|secret|client_secret|access_token|refresh_token|token|_token)[\"']?\\s*[:=]\\s*)"
               + "(\"(?:\\\\.|[^\"\\\\])*\"|'[^']*'|[^&\\s,;}]+)");

   private SensitiveDataMasker() {
   }

   public static String mask(String content) {
      if (content == null) {
         return null;
      }
      String masked = HEADERS.matcher(content).replaceAll("$1" + MASK);
      return FIELDS.matcher(masked).replaceAll("$1\"" + MASK + "\"");
   }
}
