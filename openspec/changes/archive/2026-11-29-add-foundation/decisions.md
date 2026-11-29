# Decisions: add-foundation

Confirmed with Burak on 2026-11-29.

## Summary

Foundation ships its real API: the `Outcome`/`Fault` result and error model with a rich helper set, an injectable `DispatcherProvider`, and a per-tag `Logger` with pluggable `LogSink`s and platform console sinks. Connectivity is deferred to the `:network` change. A new `:foundation:testing` module publishes fakes. The AGENTS.md DI rule is rewritten: Metro becomes the SDK-wide DI framework, applied starting with the first change that assembles an object graph.

## Decisions

### D1 - Scope of this change
- **Question**: Which of the plan's four foundation areas (result/error model, dispatchers, logging, connectivity) go into this change?
- **Decision**: Result/error model, dispatchers and logging.
- **Alternatives**: Any subset; all four.
- **Why**: The M1 theme-persistence flow (store:prefs, state) consumes these three; connectivity has no consumer before :network.
- **Depends on**: -

### D2 - Connectivity deferred
- **Question**: Keep connectivity in this change although nothing consumes it until M3?
- **Decision**: Defer to the :network change (M3).
- **Alternatives**: Include now with an offline indicator in the sample.
- **Why**: Rule 6: a feature enters an SDK only when the sample flow needs it.
- **Depends on**: D1

### D3 - Result type
- **Question**: Name and shape of the result type?
- **Decision**: `Outcome<out T, out E : Fault>`, a sealed interface with `Success<T>` and `Failure<E>`.
- **Alternatives**: Names OpResult, Either; single type param with the root error fixed.
- **Why**: Must not shadow `kotlin.Result`; the bounded error param lets callers match on the exact error type of each call.
- **Depends on**: -

### D4 - Root error interface
- **Question**: Name of the root error interface all module error types implement?
- **Decision**: `Fault`.
- **Alternatives**: AppError, SdkError.
- **Why**: Plain `Error` shadows `kotlin.Error`; Fault is short and pairs well with NetworkFault, StoreFault.
- **Depends on**: -

### D5 - Helper set
- **Question**: Which helpers ship on Outcome in 0.1?
- **Decision**: Rich set: `map`, `mapError`, `onSuccess`, `onFailure`, `getOrNull`, `getOrElse`, `flatMap`, `recover`, `zip`, and the `EmptyOutcome<E>` typealias.
- **Alternatives**: Minimal (none); core set only.
- **Depends on**: D3

### D6 - No exception-catching builder
- **Question**: Does foundation ship an `outcomeOf { }` builder that wraps thrown exceptions?
- **Decision**: No. Each module maps its own specific exceptions to its own Fault types.
- **Alternatives**: Builder plus an UnknownFault wrapper.
- **Why**: The error-handling skill forbids broad catches; a generic wrapper risks swallowing programmer errors.
- **Depends on**: D5

### D7 - Dispatchers
- **Question**: Shape of the dispatcher abstraction?
- **Decision**: `DispatcherProvider` interface with `main`, `io`, `default` plus a public factory returning the platform default; implementations stay internal.
- **Alternatives**: expect/actual object.
- **Why**: An interface is trivially faked in tests; no expect/actual leaks into the public surface. Exposing `CoroutineDispatcher` makes kotlinx-coroutines-core an `api` dependency of foundation.
- **Depends on**: D1

### D8 - Logging shape
- **Question**: Shape of the logging facade?
- **Decision**: Injectable per-tag `Logger` with lazy message lambdas; `LogSink` fan-out; `LogLevel` enum. No global mutable state.
- **Alternatives**: Kermit-style static facade.
- **Depends on**: D1

### D9 - Console sink backends
- **Question**: Which backend does the built-in console sink use per platform?
- **Decision**: `android.util.Log` (Logcat) on Android, `os_log` on iOS.
- **Alternatives**: NSLog on iOS; println everywhere.
- **Depends on**: D8

### D10 - Log filtering
- **Question**: Where is the minimum level controlled?
- **Decision**: Per sink; the console sink factory takes `minLevel` (default DEBUG).
- **Alternatives**: Global Logging.minLevel; no filtering.
- **Depends on**: D8

### D11 - Sentry stays app-side
- **Question**: How does Sentry remote logging fit the rule that SDK modules carry no crash reporting or backend code?
- **Decision**: Foundation only defines the `LogSink` seam; the sample app registers a Sentry-backed sink in a later change. The rule in AGENTS.md stands.
- **Alternatives**: Sentry dependency inside foundation; an optional bksd-logging-sentry artifact.
- **Depends on**: D8

### D12 - DI rule change: Metro
- **Question**: Where does annotation-processor / compile-time DI land, given AGENTS.md said "no DI framework inside SDK modules"?
- **Decision**: Rewrite the rule: Metro (compiler-plugin DI) becomes the SDK-wide framework. Foundation stays annotation-free in this change; the Metro convention plugin and version pin arrive with the first change that assembles an object graph. AGENTS.md is updated in this change.
- **Alternatives**: kotlin-inject + anvil; Koin Annotations; keep the no-DI rule (sample-only DI).
- **Why**: User chose Metro, citing kotlin-inject-anvil's own recommendation of Metro as the long-term solution.
- **Depends on**: -

### D13 - Auth gating stays in navigation
- **Question**: Where does the annotation-generated secure/auth-screen idea fit?
- **Decision**: Keep Navigation-3 route-metadata guards (`requiresAuth`) as planned; evaluate an annotation layer in the M4 navigation design.
- **Alternatives**: Commit to annotations now; drop the idea.
- **Depends on**: D12

### D14 - Testing artifact
- **Question**: Do fakes ship as a published artifact now?
- **Decision**: Yes: new module `:foundation:testing` publishing `bksd-foundation-testing`, containing a test `DispatcherProvider` that wraps a provided dispatcher and a recording `FakeLogSink`.
- **Alternatives**: Local fakes in commonTest, promoted later.
- **Why**: store:prefs and state tests need them in M1.
- **Depends on**: D7, D8

### D15 - Compatibility
- **Question**: Does any published signature change or disappear?
- **Decision**: No. Everything is additive; the internal `FoundationModule` placeholder is removed but never appeared in the ABI dumps.
- **Alternatives**: -
- **Depends on**: -

## Facts

- The current foundation ABI dumps contain no declarations (the placeholder is internal) - source: `foundation/api/foundation.klib.api`, `foundation/api/android/foundation.api`
- `Dispatchers.IO` exists on Kotlin/Native Darwin targets since kotlinx-coroutines 1.7; the pinned version is 1.11.0 - source: `gradle/libs.versions.toml`, kotlinx.coroutines changelog
- A type appearing in a public signature forces the owning dependency to `api` scope - source: `.claude/skills/bksd-public-api/SKILL.md`
- `os_log` is reachable from Kotlin/Native via `platform.darwin` - source: Kotlin/Native platform libraries
- kotlin-inject-anvil's README recommends Metro as the long-term successor - source: user, quoting github.com/amzn/kotlin-inject-anvil README
- M1 is done when theme mode persists across restarts on both platforms - source: `docs/plan.md` section 11

## Out of scope

- Connectivity observation (arrives with :network in M3)
- Any Sentry dependency or sink implementation (app-side, later change)
- Metro convention plugin, version pin and any annotation on foundation code
- Annotation-generated auth guards (M4 navigation design)
- Exception-catching result builders

## Deferred

- Metro version pin and convention plugin shape - settle before: design of the first change that assembles an object graph
- Connectivity API shape - settle before: specs of the :network change (M3)
