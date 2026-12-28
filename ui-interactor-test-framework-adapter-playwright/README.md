# Playwright test framework adapter

## Native retrying component validations

Supported Playwright fluent validations wait for the expected UI state using
a native Playwright locator assertion. Existing fluent methods, typed element
descriptors, component dispatch and Quest chaining are used. For example, a
button that becomes enabled after a background operation can be validated with
`validateIsEnabled` without adding a separate wait.

### Configuration

Set these properties in the classpath file selected by
`playwright.config.file` (the file name without `.properties`), or supply
them as Java system properties. These are the defaults.

```properties
validation.retry.enabled=true
validation.timeout=5000
```

The timeout is a strictly positive number of milliseconds per native
assertion. Playwright completes the assertion as soon as its condition is
satisfied. Preparing the target, running element hooks and retrieving stored
values can take additional time. The getter uses its existing waiting and
timeout settings. This setting is independent of the session's default
action and navigation timeouts.

Set `validation.retry.enabled=false` to use regular validation, which reads
the component's result once and applies the existing ROA assertion. Existing
components without native validation support can use this mode.

### Supported methods and component extension points

The following tables list the existing fluent methods that use native retries
when enabled and the corresponding extension points in the Playwright
component interfaces. All methods refer to the typed element descriptor as
their first argument. Value and count arguments follow their existing
signatures.

| Component | Fluent validation methods | Component target / preparation method |
| --- | --- | --- |
| Button, Link | `validateIsVisible`, `validateIsHidden` | `validationTarget` / `prepareVisibilityValidation` |
| Button, Link | `validateIsEnabled`, `validateIsDisabled` | `validationTarget` / `prepareEnabledValidation` |
| Loader | `validateIsVisible`, `validateIsHidden` | `validationTarget` / `prepareVisibilityValidation` |
| Checkbox | `validateIsSelected` | `validationTarget` / `prepareSelectedValidation` |
| Checkbox | `validateIsEnabled` | `validationTarget` / `prepareEnabledValidation` |
| Input | `validateIsEnabled`, `validateIsDisabled` | `validationTarget` / `prepareEnabledValidation` |
| Input | `validateValue` | `validationTarget` / `prepareValueValidation` |
| Input | `validateErrorMessage` | `errorMessageValidationTarget` / `prepareErrorMessageValidation` |
| Toggle | `validateIsEnabled`, `validateIsDisabled` | `validationTarget` / `prepareEnabledValidation` |
| Toggle | `validateIsActivated`, `validateIsDeactivated` | `activationValidationTarget` / `prepareActivatedValidation` |
| Tab, Radio | `validateIsEnabled`, `validateIsDisabled` | `validationTarget` / `prepareEnabledValidation` |
| Tab, Radio | `validateIsVisible`, `validateIsHidden` | `visibilityValidationTarget` / `prepareVisibilityValidation` |
| Tab, Radio | `validateIsSelected`, `validateIsNotSelected` | `selectionValidationTarget` / `prepareSelectedValidation` |
| Alert | `validateIsVisible`, `validateIsHidden` | `validationTarget` / `prepareVisibilityValidation` |
| Alert | `validateValue` | `valueValidationTarget` / `prepareValueValidation` |
| Modal | `validateIsOpened`, `validateIsClosed` | `validationTarget()` / `prepareOpenedValidation` |
| Modal | `validateTitle` | `titleValidationTarget()` / `prepareTitleValidation` |
| Modal | `validateContentTitle` | `contentTitleValidationTarget()` / `prepareContentTitleValidation` |
| Modal | `validateBodyText` | `bodyTextValidationTarget()` / `prepareBodyTextValidation` |
| Select | `validateIsOptionVisible`, `validateIsOptionHidden` | `visibilityValidationTarget` / `prepareVisibilityValidation` |
| Select | `validateIsOptionEnabled`, `validateIsOptionDisabled` | `validationTarget` / `prepareEnabledValidation` |
| List (`ItemList`) | `validateIsSelected`, `validateIsNotSelected` | Implement `prepareSelectedValidation` |
| List | `validateIsEnabled`, `validateIsDisabled` | `validationTarget` / `prepareEnabledValidation` |
| List | `validateIsVisible`, `validateIsHidden` | `visibilityValidationTarget` / `prepareVisibilityValidation` |

Each List `validateAreSelected`, `validateAreNotSelected`,
`validateAreEnabled`, `validateAreDisabled`, `validateAreVisible` and
`validateAreHidden` overload also uses the corresponding individual native
assertion when called with exactly one non-null item.

The following collection, aggregate and selected-value validations use
component-defined live conditions.

| Component | Fluent validation methods | Component target / preparation method |
| --- | --- | --- |
| Select | `validateAvailableOptions(element, String...)` | `availableOptionsValidationTarget` / `prepareAvailableOptionsValidation` |
| Select | `validateAvailableOptions(element, int)` | `availableOptionsCountValidationTarget` / `prepareAvailableOptionsCountValidation` |
| Select | `validateSelectedOptions` | `selectedOptionsValidationTarget` / `prepareSelectedOptionsValidation` |
| List | `validateSelectedItems` | `selectedItemsValidationTarget` / `prepareSelectedItemsValidation` |
| List | `validateAllItems` | `allItemsValidationTarget` / `prepareAllItemsValidation` |
| List | `validateAreSelected` (multiple items) | `allSelectedValidationTarget` / `prepareAllSelectedValidation` |
| List | `validateAreEnabled` (multiple items) | `allEnabledValidationTarget` / `prepareAllEnabledValidation` |
| List | `validateAreVisible` (multiple items) | `allVisibleValidationTarget` / `prepareAllVisibleValidation` |
| Accordion | `validateExpandedItems` | `expandedItemsValidationTarget` / `prepareExpandedItemsValidation` |
| Accordion | `validateCollapsedItems` | `collapsedItemsValidationTarget` / `prepareCollapsedItemsValidation` |
| Accordion | `validateAllItems` | `allItemsValidationTarget` / `prepareAllItemsValidation` |
| Accordion | `validateAreEnabled` | `allEnabledValidationTarget` / `prepareAllEnabledValidation` |
| Radio | `validateAllRadioInputs` | `allRadioInputsValidationTarget` / `prepareAllRadioInputsValidation` |
| Radio | `validateSelected` | `selectedValueValidationTarget` / `prepareSelectedValueValidation` |

### Implementing native validation targets

Implement the target or override the preparation method for each native
validation your component uses. The default target methods return
`PwElement` and accept `PwBy` for ordinary elements, `(PwBy, String)`
for individual Select options and List items, and no arguments for Modal.
Collection and aggregate target signatures are described below. Modal
resolves its elements by component type and can validate a descriptor without
a locator.

The target must identify the same logical element and state as the component's
regular getter. A selector may point to a container, so resolve its actual
interactive descendant where appropriate. For example, in an Input component
whose selector identifies a field wrapper:

```java
@Override
public PwElement validationTarget(PwBy selector) {
    return selector.on(page).locator("input");
}
```

Here and in the examples below, `page` is the component's Playwright
`Page`, supplied through the existing component factory. Import `PwBy` and
`PwElement` from `io.cyborgcode.roa.ui.playwright.base`.

The default preparation methods use the following native assertions.

- Visibility uses `isVisible` / `isHidden`. An absent element can satisfy
  hidden and Modal closed validation. Loader wait operations retain their
  existing behavior.
- Enabled state uses `isEnabled` / `isDisabled`. CSS-only disabled states
  require a custom assertion when the regular getter recognizes them.
  For example, a plain HTML anchor with a `disabled` attribute remains
  enabled under Playwright's native rules, while `aria-disabled="true"`
  can make it disabled. Read-only input state also differs from disabled
  state.
- Checkbox selection, Radio selection and Toggle activation use `isChecked`
  with the appropriate expected state. Checkbox expects a single logical
  checkbox. Tab selection uses an explicit `aria-selected="true"` or
  `"false"`. Radio and Tab can override their selection and visibility
  targets, and Toggle can override its activation target. These targets
  otherwise delegate to `validationTarget`.
- Input values use `hasValue(String)`. Input error messages, Alert values
  and Modal text fields use `hasJSProperty("innerText", expected)`.
  These comparisons preserve significant whitespace and accept empty
  strings. The default preparations reject null expectations. Empty text
  requires an existing element. If the regular getter returns an empty
  string for an absent element, or reads a different property, override
  the preparation method to implement equivalent semantics.

See the [Playwright locator assertions reference](https://playwright.dev/java/docs/api/class-locatorassertions)
for the engine's state semantics.

Preparation must resolve the live locator and preflight it, then return a
`Runnable` that uses the supplied timeout to perform one native assertion.
`NativeValidation.prepare` unwraps the `PwElement`, checks the selector
with `count()` and returns that deferred assertion. Zero matches during
preparation are permitted. Avoid reading the current state or waiting for an
element to appear while constructing the locator. Missing capability raises a
descriptive exception when native validation is requested.

The standard Playwright component services delegate the preparation to the
component selected by its type. A custom replacement service must expose the
corresponding Playwright service interface and support its preparation methods
to participate in native validation. These methods are also available to
standalone interactor callers, who can supply a `Duration` and execute the
returned `Runnable` directly. Quest's assertion lifecycle and storage apply
when using the fluent adapter.

ItemList selection is application-specific and requires an implementation of
`prepareSelectedValidation(PwBy, String, boolean, Duration)`. For example,
a list whose regular getter checks a checkbox for each item can implement:

```java
@Override
public Runnable prepareSelectedValidation(PwBy selector, String value,
                                          boolean expectedSelected, Duration timeout) {
    return NativeValidation.prepare(selector, timeout,
        locator -> validationTarget(locator, value), "ItemList.validationTarget",
        (checkbox, milliseconds) -> PlaywrightAssertions.assertThat(checkbox)
            .isChecked(new LocatorAssertions.IsCheckedOptions()
                .setChecked(expectedSelected)
                .setTimeout(milliseconds)));
}
```

Import `NativeValidation` from
`io.cyborgcode.roa.ui.playwright.components.base`,
`PlaywrightAssertions` and `LocatorAssertions` from
`com.microsoft.playwright.assertions`, and `Duration` from `java.time`.
This example requires the checkbox to exist. A component whose getter
handles absence or uses a different selection mechanism should implement
its own equivalent native condition.

### Collection and aggregate semantics

The native collection membership conditions reproduce ROA's existing
`containsAll` comparison. Expected values must match the getter's exact
representation. Expected order is irrelevant, additional observed items
are permitted and duplicate expectations may match the same item.

The default preparation uses `hasCount(1)` on a live condition locator
that matches one element when the entire comparison is satisfied and zero
when it is unsatisfied. This is also the contract for positive multi-item
List aggregates, Accordion enabled validation and Radio selected-value
validation. Aggregate locators must reproduce the complete corresponding
Boolean getter, including repeated and missing items. Accordion uses
`areEnabled(PwBy...)` with the descriptor's single locator. Radio must
match the exact value returned by `getSelected`, including the component's
missing-selection and ambiguous-label rules.

For example, a Select whose available-option getter returns each option's
exact `data-testid` value can implement membership as follows when
Playwright's test ID attribute is configured as `data-testid`.

```java
@Override
public PwElement availableOptionsValidationTarget(PwBy selector, String... values) {
    PwElement container = selector.on(page);
    for (String value : values) {
        Locator option = page.locator("option").and(page.getByTestId(value));
        container = container.filter(new Locator.FilterOptions().setHas(option));
    }
    return container;
}
```

Import `Locator` from `com.microsoft.playwright`. The container must be
unique, and the relative filters must describe the same collection as the
getter. All filters form one live condition evaluated by a single assertion.
Include selection or expansion state in the condition for those collections.

For Select option count, implement `availableOptionsCountValidationTarget(PwBy)`
to match one node per entry returned by `getAvailableOptions`. The
preparation uses `hasCount(count)`, including zero. If the getter
distinguishes an absent container from a present empty collection, override
`prepareAvailableOptionsCountValidation(PwBy, int, Duration)` to assert
the real empty state. For example, assert one container with no matching
option descendants for the zero-count case.

Membership and positive multi-item List aggregate preparations accept
`(PwBy, Duration, String...)`. Their targets accept `(PwBy, String...)`.
Accordion enabled uses `(PwBy, Duration)` for preparation and `PwBy` for
the target. Radio selected-value uses `(PwBy, String, Duration)` for
preparation and `(PwBy, String)` for the target. Override the preparations
when a different single live assertion is needed.

### Hard and soft assertions, hooks and Quest storage

Use the existing overload without a `soft` argument for a hard assertion,
or set `soft=true` to collect an assertion failure and continue the Quest.
The latter is reported when `Quest.complete()` (or fluent `complete()`)
runs. Both use the same retry timeout. Argument order follows the existing
overload: for instance Input value and Radio selected-value take `soft`
after the text, whereas List, Accordion, Select collection and Modal text
overloads take it before the value arguments.

For example, with `RING_OF_UI` and typed elements defined by your application:

```java
var ui = quest.use(RING_OF_UI);
ui.getButtonField().validateIsEnabled(ButtonFields.SAVE); // hard
ui.getInputField().validateValue(InputFields.STATUS, "Ready", true); // soft
ui.getSelectField().validateAvailableOptions(SelectFields.COUNTRY, true, "UK", "US");
quest.complete();
```

The Playwright adapter invokes the typed element's before hook before
preparation and the after hook when the validation lifecycle finishes,
including when assertion or preparation fails. Both receive the page selected
when validation begins. Preparation failures and other execution errors can
propagate immediately even for a soft validation.

Results are appended under the element's `enumImpl()` key in Quest's
`StorageKeysUi.UI` sub-storage.
The following rules apply to native validation.

| Outcome | Storage and assertion behavior |
| --- | --- |
| Successful scalar (Boolean or text, including Radio selected-value and Boolean aggregates) | Append the confirmed Boolean or expected string. The regular getter is unnecessary. |
| Successful collection membership or Select count | Read the regular getter once, appending the complete observed list with its order and duplicates. If retrieval fails, clear the element's history and propagate the retrieval error, including in soft mode. |
| Ordinary native assertion mismatch | Read the corresponding regular getter once and append its actual value. Preserve the original hard or soft assertion failure, even if the later observation matches the expectation. |
| Assertion mismatch with failed retrieval | Clear all stored values for that element and preserve the original assertion failure, with the retrieval error suppressed. |
| Recognized Playwright execution diagnostic reported inside an assertion | Clear the element's history without calling the regular getter. Preserve the original hard or soft assertion failure. |
| Target preparation failure within the validation lifecycle or runtime execution error | Clear the element's history and propagate the error. |

For example, after the successful button validation above, the latest Boolean
can be read with the existing storage API (using `SuperQuest` from
`io.cyborgcode.roa.framework.quest` and `StorageKeysUi` from
`io.cyborgcode.roa.ui.storage`):

```java
var uiStorage = new SuperQuest(quest).getStorage().sub(StorageKeysUi.UI);
Boolean enabled = uiStorage.get(ButtonFields.SAVE.enumImpl(), Boolean.class);
```

The collection read after success and the actual-value read after failure
are separate observations of a potentially changing UI. A Select count
validation stores the list itself. Boolean aggregate validations store the
Boolean result.

Execution diagnostics inside an assertion are recognized using the
Playwright Java 1.65.1 exception format. An absent expected element is
handled as an ordinary mismatch, and unfamiliar assertion error formats
also use ordinary observed-value retrieval. Invalid timeout configuration
and incompatible service types are rejected before the native storage
lifecycle begins. A failing before hook also preserves prior storage and
prevents preparation and the after hook. If the after hook fails after storing
a result, that result is retained. When an error is already propagating, an
after-hook error is suppressed on that original error.

Regular validation uses its existing getter, assertion, hooks and storage
behavior. It stores the observed value before the assertion, including on
ordinary mismatches.

### Validations retaining regular behavior

- Multi-item List `validateAreNotSelected`, `validateAreDisabled` and
  `validateAreHidden`, List `validateNotSelectedItems`, and Accordion
  `validateAreDisabled`.
- Null Select option values and null individual List item values, null or
  empty expected arrays or arrays containing a null entry, negative Select
  counts and null Radio selected-value expectations. These follow the
  existing regular behavior, including its handling of invalid input.
  Empty strings are valid exact values for membership and Radio equality.
- General `validateTextInField` retains its existing text-visibility wait and
  assertion behavior. Standalone interactor reads and waits, and component
  operations other than the supported fluent validations, also retain their
  existing behavior.

The retry configuration applies to the Playwright component validations
listed here. Table and network response validations have their own existing
behavior.

## Context settings

The existing `ui.base.url` is passed into the Playwright context. A Spring
configuration loaded by the tests can optionally supply:

```java
@Bean("playwrightContextOptionsCustomizer")
Consumer<Browser.NewContextOptions> contextOptions() {
   return options -> options
         .setTimezoneId("Europe/Skopje")
         .setLocale("en-GB")
         .setExtraHTTPHeaders(Map.of("X-Tenant", "company-a"));
}
```

ROA applies property defaults, then this customizer, then creates the context
and its first page. Explicit customizer values win; collection setters replace
their collection rather than merging it. Browser launch settings use the
separate launch configuration.

### Video recordings in Allure

For local Playwright sessions, add these settings to the properties file
selected by `playwright.config.file` to attach recordings from failed tests to
Allure:

```properties
record.video=true
video.dir=target/videos
```

ROA removes the local recording it processes after the test. Set
`video.on.successful.test=true` to attach recordings from passing tests too.

If you enable recording only through `setRecordVideoDir(...)` in
`playwrightContextOptionsCustomizer`, your project manages the recorded files.
Keep `record.video=true` when using the bean to customize recordings you want
ROA to attach and clean up.
