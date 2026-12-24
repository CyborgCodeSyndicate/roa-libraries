package io.cyborgcode.roa.ui.playwright.service.fluent;

import org.opentest4j.AssertionFailedError;

/** Creates fixtures matching the Java exception shape emitted by Playwright 1.65.1's AssertionsBase. */
final class PlaywrightAssertionFailureFixture {

   private PlaywrightAssertionFailureFixture() {
   }

   static AssertionFailedError failure(String message, Object expected, Object actual) {
      AssertionFailedError error = new AssertionFailedError(message, expected, actual);
      StackTraceElement[] original = error.getStackTrace();
      StackTraceElement[] nativeStack = new StackTraceElement[original.length + 1];
      nativeStack[0] = new StackTraceElement("com.microsoft.playwright.impl.AssertionsBase", "expectImpl",
            "AssertionsBase.java", 76);
      System.arraycopy(original, 0, nativeStack, 1, original.length);
      error.setStackTrace(nativeStack);
      return error;
   }
}
