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

## Authentication settings

The existing test annotation remains:

```java
@AuthenticateViaUi(
      credentials = AdminCredentials.class,
      type = ApplicationLoginClient.class,
      cacheCredentials = true)
```

Add these to the existing Playwright properties file (selected through
`playwright.config.file`) or supply them as JVM system properties:

```properties
# Optional native snapshot mode; false preserves the existing cookie/local-storage path.
authentication.storage.state.enabled=true

# Optional: include login information stored in IndexedDB. Default false.
authentication.storage.state.indexeddb=true

# Optional extra environment/tenant/profile identity. Default empty.
authentication.storage.state.scope=qa-admin-tests

# Optional: use only these stable headers to distinguish login identities.
# Default * includes all headers, preserving existing behavior.
authentication.storage.state.identity.headers=X-Tenant

# Optional cross-run persistence. Empty (default) means memory-only caching.
# target/ is already ignored by this repository.
authentication.storage.state.directory=target/roa-auth

# Optional one-time recovery during setup. Both settings are needed for the default detector.
authentication.storage.state.relogin.enabled=true
authentication.storage.state.rejected.selector=form#login
```

OWNER resolves the existing sources in their existing order: JVM system
properties, the configured properties file, then declared defaults. Configure
these values before configuration holders are initialized; changing JVM globals
per test is not an isolation mechanism.

Native state mode and login reuse are separate choices. `cacheCredentials = false`
always runs the application's sign-in flow for that test. After a successful
sign-in, ROA saves the resulting login in the shared in-memory cache, replacing
any entry for the same login identity. A later test with `cacheCredentials = true`
in the same Java process can reuse that login.

When file persistence is configured, `cacheCredentials = false` skips reading
and writing the authentication state file. A later Java process can still load
the previously saved snapshot from that file.

Native snapshots include context cookies and local storage from captured origins.
IndexedDB is included only when enabled. Session storage is outside this snapshot
workflow.

## Setup flow and precedence

For a normal `@UI` test using `@AuthenticateViaUi(cacheCredentials=true)`:

1. The Playwright extension reads the requested login before user `@BeforeEach`
   methods and Quest parameter resolution can create a session. In native cached
   mode it resolves the credentials provider and each credential value once per
   test, retaining those values for the later login callback. Account-pool or
   changing-value providers therefore use the same identity throughout setup.
2. The context customizer runs. ROA uses the **final** base URL and selected headers,
   the configured extra scope, the user/password, login implementation and
   IndexedDB choice to select the cached state.
3. ROA checks its existing memory cache, then the optional state directory.
4. If state exists, ROA puts it in `Browser.NewContextOptions` **before the first
   page is created**. No login browser is shared between tests.
5. The existing post-Quest login step navigates to the saved destination and
   verifies the application's successful-login selector. It does not apply the
   same snapshot a second time.
6. If no state exists, the existing `loginImpl()` runs and successful state is
   captured in the same cache entry, with an optional file save.

Header selection uses semicolon-separated names, matched case-insensitively.
For example, `X-Tenant;X-Account` keeps those identities separate while allowing
`X-Request-ID` to change without causing another login. Include every header
that affects authentication or tenant selection. The default `*` includes all
headers; an empty value excludes headers from the cache identity. Selection
only affects the cache key: all configured headers still reach the browser.
The base URL, credentials, login implementation and explicit scope continue to
distinguish cached logins.

Passwordless login clients may return `null` from `LoginCredentials.password()`.
ROA can cache and persist their state without inventing a password. The application's
existing `loginImpl()` must perform the passwordless login; ROA does not supply an
SSO, passkey or one-time-code implementation. A missing password and an empty
password remain distinct cache identities.

An explicitly configured `setStorageState()` or `setStorageStatePath()` is still
supported for manually supplied Playwright state. Combining that explicit state
with automatic native annotation caching is rejected as an ambiguous setup.
Choose one owner for the authentication state.

Direct calls to `BaseLoginClient.login()` after a page exists still work. They
restore on the existing page/context during setup; they cannot retroactively
load state before that page's creation. Automatic sessions retain the resolved
context identity. For manually constructed sessions, use a distinct configured
scope for environments/tenants and set the shared base URL appropriately.

To look up the in-memory login after setup, pass the browser context from the
test that signed in. ROA derives the same key it used for the login in either
native or legacy mode. The existing `getAuthentication(LoginKey)` also accepts
an exact key, including its scope when native state is enabled.

```java
var context = quest.use(UiServiceFluent.class).getUiSession().getBrowserContext();
var cached = loginClient.getAuthentication(context, username, password);
```

Create test sessions through the normal per-test Quest/setup path. Sessions
created eagerly during class construction, field injection or `beforeAll` exist
before the method's authentication request can be prepared; the later login step
can restore them, but cannot make that restoration occur before their creation.

State metadata is scoped to the test thread and removed in `afterEach`, including
setup failures. Resolved credentials are held in the individual JUnit test's
store and removed in `afterEach`. Weak context associations support standalone Spring sessions
without retaining closed browser resources.

Sessions created through the Spring session factory while a test is active are
tracked as complete `UiSession` owners, including when native state is disabled.
Normal reporting/cleanup remains in `afterTestExecution`; `afterEach` also closes
test-owned sessions if failed `@BeforeEach` setup skipped that callback. Closing
an already closed session is safe. Cleanup attempts every session and always
removes metadata/credentials, including after a close failure. Deliberately kept
sessions retain their existing ownership, and standalone sessions created outside
the test lifecycle remain caller-owned.

## Rejected state and errors

Recovery is disabled by default. When enabled, ROA allows **one fresh login** only
after the successful-login wait times out **and** the configured rejection marker
is visible. Applications may override the Playwright login client's protected
`isAuthenticationRejected(...)` hook for another positive rejection signal.

ROA removes the rejected entry from memory. It deletes the saved file only if
it still matches the rejected revision. If another process has saved a newer
revision, ROA tries it once, even when its browser state is identical, and
continues setup if login verification succeeds.
If no replacement is available or the app also rejects the replacement, ROA
clears native context storage, runs `loginImpl()` once, verifies it, and saves the
new state. It keeps the original page, context and service bindings. A failed
fresh login stops setup. The test body and its actions are never retried.

Network/navigation errors, browser closure, corrupted files and an absent success
marker without positive rejection do not trigger a fresh login. This does not
predict a server's exact session expiry time or recover a session mid-test.

## State files and parallel execution

ROA-managed files include a version, a unique revision for each write, an identity
fingerprint, the post-login URL and the native snapshot. ROA can still read files
without a revision and compares their contents when both copies lack a revision.
These files are not raw Playwright state files to pass directly to
`setStorageStatePath()`. The filename is a SHA-256 digest; raw credentials and
headers are not placed in filenames or file metadata.

Upgrade all workers sharing an authentication-state directory to a ROA version
that checks revisions. Older workers can delete a snapshot that an upgraded
worker just saved. During a mixed-version rollout, configure separate
`authentication.storage.state.directory` values for the old and new workers.
For example, keep older workers on `target/roa-auth` and use `target/roa-auth-v2`
for upgraded workers.

State files contain authentication material. Keep the chosen directory out of
source control and reports. Missing files cause a fresh login; malformed,
incompatible or unreadable files fail setup with a clear error.

Native-state loading, login, restoration and refresh coordinate by login identity
within the existing memory cache. Different identities can proceed independently;
concurrent requests for the same identity still coordinate one initial login.
The core's legacy default synchronization is preserved. Identity lock entries
are removed when no operations hold or await them. File reads/writes
use per-directory coordination within the JVM, a directory lock across processes
and atomic file replacement. Waiting for a directory's file lock does not hold a
global file-operation monitor, so unrelated directories can be accessed independently.
Canonical directory paths coordinate aliases of the same folder; local lock
entries are removed when no operations hold or await them. Distinct identities
use separate files. This coordinates file integrity, not the
application's policy for simultaneous logins: applications that invalidate
other sessions on login should use separate accounts/scopes/directories for
independent workers.

The installed Playwright Java API accepts a `Path` when restoring state on an
existing context. ROA uses a temporary file for that operation and deletes it on
success or failure, preserving the original exception if cleanup also fails.

## Verification

Run unit tests plus the explicit local browser checks:

```powershell
mvn -o -pl ui-interactor-test-framework-adapter-playwright,ui-interactor-test-framework-adapter -am '-Dtest=*Test,*IT' '-Dsurefire.failIfNoSpecifiedTests=false' '-Dplaywright.test.channel=chrome' test
```

The authentication checks cover legacy behavior, multi-origin/IndexedDB snapshots,
first-page loading, environment/header/user separation, context isolation,
positive rejection and bounded recovery, failure paths, parallel file writers,
state reuse/refresh in separate Java processes, failed-setup session cleanup,
same-identity login coordination and independent native-state lookups while
another directory is locked by a separate process.
