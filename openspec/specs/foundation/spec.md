# foundation Specification

## Purpose

The base contracts every bksd module and consumer builds on: typed success/failure results with a shared root error model, injectable coroutine dispatchers, and tag-scoped logging with pluggable sinks.

## Requirements

### Requirement: Typed result values
A function that can fail in a way the caller SHALL handle returns a result value that is either a success carrying the value or a failure carrying a typed error. The two cases form a closed hierarchy, so a `when` over a result is exhaustive without an `else` branch.

#### Scenario: Success carries the value
- **WHEN** an operation completes and its result is matched
- **THEN** the success case yields exactly the value the operation produced

#### Scenario: Failure carries the typed error
- **WHEN** an operation fails and its result is matched
- **THEN** the failure case yields the error value, typed as the operation's declared error type, not as a plain exception

#### Scenario: Empty success
- **WHEN** an operation has nothing to return on success
- **THEN** the consumer can declare it with the empty-result alias and the success case carries no meaningful value

### Requirement: Root error contract
Every error type a bksd module returns SHALL implement the shared root error interface `Fault`. A result's error type parameter is bounded by that interface, so values outside the bksd error model cannot appear as failures.

#### Scenario: Module errors are Faults
- **WHEN** a module declares its own error hierarchy for results
- **THEN** each of its error types is accepted wherever the root error interface is expected

#### Scenario: Non-Fault types are rejected
- **WHEN** a consumer tries to declare a result whose error type does not implement the root interface
- **THEN** the code does not compile

### Requirement: Result transformation
A result SHALL support transforming its success value (`map`), its error (`mapError`), and chaining a dependent operation that itself returns a result (`flatMap`). A transformation touches only its own case and leaves the other case unchanged; a chain short-circuits on the first failure.

#### Scenario: map transforms only success
- **WHEN** `map` is applied to a success
- **THEN** the result is a success carrying the transformed value
- **AND** applied to a failure it returns the same failure untouched

#### Scenario: mapError transforms only failure
- **WHEN** `mapError` is applied to a failure
- **THEN** the result is a failure carrying the transformed error
- **AND** applied to a success it returns the same success untouched

#### Scenario: flatMap short-circuits
- **WHEN** two operations are chained with `flatMap` and the first fails
- **THEN** the second operation is never invoked and the chain's result is the first failure

### Requirement: Result recovery and extraction
A result SHALL support recovering from failure (`recover`), extracting the value with a fallback (`getOrElse`), and extracting it as nullable (`getOrNull`).

#### Scenario: recover replaces a failure
- **WHEN** `recover` is applied to a failure
- **THEN** the result is a success carrying the recovery value computed from the error

#### Scenario: getOrElse falls back on failure
- **WHEN** `getOrElse` is applied to a failure
- **THEN** it returns the fallback computed from the error, and on a success it returns the carried value

#### Scenario: getOrNull on failure
- **WHEN** `getOrNull` is applied to a failure
- **THEN** it returns null, and on a success it returns the carried value

### Requirement: Result combination
Two results SHALL be combinable (`zip`) into one result whose success carries both values. When either input is a failure, the combined result is the first failure in argument order.

#### Scenario: zip of two successes
- **WHEN** two successes are zipped
- **THEN** the result is a success carrying the combination of both values

#### Scenario: zip with a failure
- **WHEN** a success and a failure are zipped, in either order
- **THEN** the result is the failure, and the combining function is never invoked

### Requirement: Result observation
A result SHALL support side-effect observation of each case (`onSuccess`, `onFailure`). The observer runs only for its own case, and the original result is returned so calls chain.

#### Scenario: onSuccess runs only for success
- **WHEN** `onSuccess` is applied to a success
- **THEN** the action runs with the value and the same result is returned
- **AND** applied to a failure the action does not run

#### Scenario: onFailure runs only for failure
- **WHEN** `onFailure` is applied to a failure
- **THEN** the action runs with the error and the same result is returned
- **AND** applied to a success the action does not run

### Requirement: Results never swallow exceptions
Result helpers SHALL NOT catch exceptions. An exception thrown by a caller-supplied lambda, including `CancellationException`, propagates to the caller unchanged. Foundation provides no builder that converts thrown exceptions into failures.

#### Scenario: Lambda exceptions propagate
- **WHEN** a lambda passed to a result helper throws
- **THEN** the exception reaches the caller unchanged and no failure value is produced

### Requirement: Injectable dispatchers
Foundation SHALL provide a dispatcher provider exposing `main`, `io` and `default` coroutine dispatchers, and a factory returning the platform defaults. Modules take the provider as a constructor parameter instead of referring to global dispatchers, so tests can substitute every dispatcher.

#### Scenario: Platform defaults
- **WHEN** the default provider is created on Android or iOS
- **THEN** its main, io and default dispatchers dispatch to that platform's main thread, I/O pool and CPU pool respectively

#### Scenario: Tests substitute dispatchers
- **WHEN** a test hands a module a provider backed by a test dispatcher
- **THEN** all of the module's dispatched work runs on that test dispatcher and the test controls its execution

### Requirement: Tag-scoped logging
Foundation SHALL provide a logger created for a tag with debug, info, warn and error levels, where warn and error accept an optional throwable. Messages are supplied as lambdas and SHALL NOT be evaluated when no sink records the entry. Log calls run on the caller's thread.

#### Scenario: Entry reaches the sink with its tag and level
- **WHEN** a logger created for tag "sync" logs at info
- **THEN** each registered sink receives the entry with tag "sync", level info, the message text and no throwable

#### Scenario: Lazy message is not evaluated
- **WHEN** a log call's level is recorded by no sink
- **THEN** the message lambda is never invoked

### Requirement: Log sinks fan out
A logger SHALL forward every recorded entry to each of its sinks in registration order. Sinks are the extension point for external backends; foundation itself ships no remote or vendor-specific sink.

#### Scenario: Two sinks both receive an entry
- **WHEN** a logger with two sinks logs an error with a throwable
- **THEN** both sinks receive the same level, tag, message and throwable, in registration order

### Requirement: Platform console sink
Foundation SHALL ship a console sink that writes to Logcat on Android and to os_log on iOS, created with a minimum level that defaults to debug. Entries below the minimum level are dropped by that sink only.

#### Scenario: Below minimum level is dropped
- **WHEN** a console sink is created with minimum level warn and an info entry is logged
- **THEN** the console sink writes nothing, while other sinks still receive the entry

#### Scenario: Platform backend
- **WHEN** an entry at or above the minimum level is logged
- **THEN** it appears in Logcat on Android and in the unified logging system on iOS, carrying the tag and level

### Requirement: Published test fakes
Foundation SHALL publish a testing artifact with a dispatcher provider that routes main, io and default to one caller-supplied dispatcher, and a recording sink that stores every entry it receives for assertions.

#### Scenario: Test provider routes everything to one dispatcher
- **WHEN** the test provider wraps a standard test dispatcher
- **THEN** main, io and default all return that dispatcher

#### Scenario: Recording sink exposes entries
- **WHEN** a logger backed by the recording sink logs two entries
- **THEN** the sink exposes both entries with level, tag, message and throwable in logging order

### Requirement: Fault bridge for exception transports
Foundation SHALL provide an exception type carrying a Fault, for APIs that transport errors as exceptions. Wrapping and unwrapping preserve the fault value.

#### Scenario: Bridge preserves the fault
- **WHEN** a fault is wrapped in the bridge exception and read back
- **THEN** it is the same fault value
