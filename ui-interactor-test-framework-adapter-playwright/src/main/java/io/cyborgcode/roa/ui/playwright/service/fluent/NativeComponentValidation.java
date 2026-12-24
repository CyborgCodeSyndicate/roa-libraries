package io.cyborgcode.roa.ui.playwright.service.fluent;

import com.microsoft.playwright.Page;
import io.cyborgcode.roa.framework.storage.Storage;
import io.cyborgcode.roa.ui.elements.UiElementCore;
import io.cyborgcode.roa.ui.playwright.base.PwBy;
import io.qameta.allure.Allure;
import java.time.Duration;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.function.Supplier;
import org.opentest4j.AssertionFailedError;

import static io.cyborgcode.roa.ui.playwright.config.UiConfigHolder.getPlaywrightConfig;
import static io.cyborgcode.roa.ui.storage.StorageKeysUi.UI;

/** The fluent lifecycle and Quest storage behavior for a native component assertion. */
final class NativeComponentValidation<T extends UiServiceFluent<?>> {

   private final T owner;
   private final Storage storage;
   private final Supplier<Page> pageLookup;

   NativeComponentValidation(T owner, Storage storage, Supplier<Page> pageLookup) {
      this.owner = owner;
      this.storage = storage;
      this.pageLookup = pageLookup;
   }

   static Duration timeout() {
      long timeout = getPlaywrightConfig().validationTimeout();
      if (timeout <= 0) {
         throw new IllegalArgumentException("validation.timeout must be strictly positive");
      }
      return Duration.ofMillis(timeout);
   }

   static boolean useNativeValues(String... values) {
      return values != null && values.length > 0 && Arrays.stream(values).allMatch(Objects::nonNull)
            && getPlaywrightConfig().validationRetryEnabled();
   }

   T validateCollection(UiElementCore<PwBy, Page> element, boolean soft, Supplier<String> step,
                        Function<PwBy, Runnable> prepare, Function<PwBy, ?> readActual) {
      return validate(element, soft, null, step, prepare, readActual, true);
   }

   T validate(UiElementCore<PwBy, Page> element, boolean soft, Object expected, Supplier<String> step,
              Function<PwBy, Runnable> prepare, Function<PwBy, ?> readActual) {
      return validate(element, soft, expected, step, prepare, readActual, false);
   }

   private T validate(UiElementCore<PwBy, Page> element, boolean soft, Object expected, Supplier<String> step,
                      Function<PwBy, Runnable> prepare, Function<PwBy, ?> readActual, boolean readOnSuccess) {
      return validate(element, soft, expected, step, () -> {
         PwBy locator = Objects.requireNonNull(element.locator(), "element.locator");
         return new PreparedValidation(prepare.apply(locator), () -> readActual.apply(locator));
      }, readOnSuccess);
   }

   /** Validates a component that resolves its own target without a descriptor locator. */
   T validate(UiElementCore<PwBy, Page> element, boolean soft, Object expected, Supplier<String> step,
              Supplier<Runnable> prepare, Supplier<?> readActual) {
      return validate(element, soft, expected, step, () -> new PreparedValidation(prepare.get(), readActual), false);
   }

   private T validate(UiElementCore<PwBy, Page> element, boolean soft, Object expected, Supplier<String> step,
                      Supplier<PreparedValidation> prepare, boolean readOnSuccess) {
      Objects.requireNonNull(element, "element");
      Page page = pageLookup.get();
      element.before().accept(page);
      Storage uiStorage = storage.sub(UI);
      Enum<?> key = element.enumImpl();
      Throwable failure = null;
      AtomicReference<AssertionError> retainedFailure = new AtomicReference<>();
      try {
         PreparedValidation prepared = prepare.get();
         Runnable nativeCheck = Objects.requireNonNull(prepared.assertion(), "native assertion");
         AtomicBoolean passed = new AtomicBoolean();
         Runnable check = () -> Allure.step(step.get(), () -> {
            try {
               nativeCheck.run();
            } catch (AssertionError error) {
               if (isPlaywrightExecutionFailure(error)) {
                  uiStorage.remove(key);
                  throw error;
               }
               try {
                  uiStorage.put(key, prepared.readActual().get());
                  retainedFailure.set(error);
               } catch (RuntimeException | Error retrievalFailure) {
                  uiStorage.remove(key);
                  if (error != retrievalFailure) {
                     error.addSuppressed(retrievalFailure);
                  }
               }
               throw error;
            } catch (RuntimeException | Error error) {
               uiStorage.remove(key);
               throw error;
            }
            if (!readOnSuccess) {
               uiStorage.put(key, expected);
            }
            passed.set(true);
         });
         if (soft) {
            owner.validate(assertions -> assertions.check(check::run));
         } else {
            owner.validate(check);
         }
         // A successful collection read is outside soft assertion collection: a getter error must propagate.
         if (readOnSuccess && passed.get()) {
            uiStorage.put(key, prepared.readActual().get());
         }
         return owner;
      } catch (RuntimeException | Error error) {
         // A hard assertion propagates after its actual value has already been stored.
         if (retainedFailure.get() != error) {
            uiStorage.remove(key);
         }
         failure = error;
         throw error;
      } finally {
         try {
            element.after().accept(page);
         } catch (RuntimeException | Error afterFailure) {
            if (failure == null) {
               throw afterFailure;
            }
            if (failure != afterFailure) {
               failure.addSuppressed(afterFailure);
            }
         }
      }
   }

   /**
    * Playwright 1.65.1's AssertionsBase adds server diagnostics immediately after the
    * locator assertion heading. A missing element is also reported there, as a normal
    * assertion mismatch. The public AssertionFailedError has no separate diagnostic field.
    */
   private static boolean isPlaywrightExecutionFailure(AssertionError error) {
      if (!(error instanceof AssertionFailedError) || error.getMessage() == null) {
         return false;
      }
      StackTraceElement[] stack = error.getStackTrace();
      if (stack.length == 0 || !"com.microsoft.playwright.impl.AssertionsBase".equals(stack[0].getClassName())
            || !"expectImpl".equals(stack[0].getMethodName())) {
         return false;
      }
      String[] lines = error.getMessage().split("\\R", 3);
      return lines.length >= 2
            && isCompleteLocatorHeading(lines[0])
            && lines[1].startsWith("Error: ")
            && !lines[1].equals("Error: element(s) not found");
   }

   private static boolean isCompleteLocatorHeading(String heading) {
      if (!heading.startsWith("Locator expected to ") && !heading.startsWith("Locator expected not to ")) {
         return false;
      }
      // Playwright inserts property and attribute names into single quotes in the heading.
      int openingQuote = heading.indexOf('\'');
      if (openingQuote < 0) {
         return true;
      }
      int closingQuote = heading.lastIndexOf('\'');
      return closingQuote > openingQuote
            && (heading.endsWith("'") || heading.endsWith("' matching regex"));
   }

   private record PreparedValidation(Runnable assertion, Supplier<?> readActual) {
   }
}
