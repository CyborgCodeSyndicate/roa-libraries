package io.cyborgcode.roa.ui.playwright.components.base;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.assertions.LocatorAssertions;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.cyborgcode.roa.ui.playwright.base.PwElement;
import java.time.Duration;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/** Prepares a native assertion against a live component locator. */
public final class NativeValidation {

   private NativeValidation() {
   }

   /** Resolves the target and checks its selector before returning the assertion to the caller. */
   public static Runnable prepare(PwBy selector, Duration timeout, Function<PwBy, PwElement> resolveTarget,
                                  String targetMethod, BiConsumer<Locator, Double> assertion) {
      Objects.requireNonNull(selector, "selector");
      return prepare(timeout, () -> resolveTarget.apply(selector), targetMethod, assertion);
   }

   /** Prepares an assertion for a component that resolves its own target. */
   public static Runnable prepare(Duration timeout, Supplier<PwElement> resolveTarget,
                                  String targetMethod, BiConsumer<Locator, Double> assertion) {
      Objects.requireNonNull(timeout, "timeout");
      if (timeout.isNegative() || timeout.isZero()) {
         throw new IllegalArgumentException("timeout must be strictly positive");
      }
      double milliseconds = timeout.getSeconds() * 1000.0 + timeout.getNano() / 1_000_000.0;
      Locator target = Objects.requireNonNull(resolveTarget.get(), targetMethod + " must return an element");
      while (target instanceof PwElement wrapped) {
         target = wrapped.unwrap();
      }
      // Validate selector syntax before soft assertion handling. The assertion handles zero matches.
      target.count();
      Locator locator = target;
      return () -> assertion.accept(locator, milliseconds);
   }

   /** Prepares a single native count assertion against live collection or condition matches. */
   public static Runnable prepareCount(PwBy selector, Duration timeout, Function<PwBy, PwElement> resolveTarget,
                                       String targetMethod, int expectedCount) {
      return prepare(selector, timeout, resolveTarget, targetMethod,
            (locator, milliseconds) -> assertThat(locator).hasCount(expectedCount,
                  new LocatorAssertions.HasCountOptions().setTimeout(milliseconds)));
   }
}
