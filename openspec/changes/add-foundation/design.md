# Design

## Public API

All declarations are additive. No expect/actual appears in a public type; the only expect/actual is the `consoleLogSink` factory function, marked below.

### com.bksd.foundation (module :foundation)

```kotlin
/**
 * Root of the bksd error model. Every error a bksd module returns through
 * [Outcome] implements this interface. A Fault carries what a caller needs to
 * decide what to do next; it never carries display text.
 */
public interface Fault

/**
 * The result of an operation that can fail in a way the caller should handle:
 * either a [Success] with the value or a [Failure] with a typed error.
 * The hierarchy is sealed, so a `when` over it is exhaustive.
 */
public sealed interface Outcome<out T, out E : Fault> {

    /** Successful result carrying [value]. */
    public data class Success<out T>(public val value: T) : Outcome<T, Nothing>

    /** Failed result carrying the typed [error]. */
    public data class Failure<out E : Fault>(public val error: E) : Outcome<Nothing, E>
}

/** An [Outcome] whose success carries no meaningful value. */
public typealias EmptyOutcome<E> = Outcome<Unit, E>

/**
 * Transforms the success value with [transform]; a failure passes through
 * unchanged. Exceptions thrown by [transform] propagate.
 */
public inline fun <T, E : Fault, R> Outcome<T, E>.map(transform: (T) -> R): Outcome<R, E>

/**
 * Transforms the error with [transform]; a success passes through unchanged.
 * Exceptions thrown by [transform] propagate.
 */
public inline fun <T, E : Fault, F : Fault> Outcome<T, E>.mapError(transform: (E) -> F): Outcome<T, F>

/**
 * Chains an operation that itself returns an [Outcome]. On failure the chain
 * short-circuits: [transform] is not invoked and the failure is returned.
 */
public inline fun <T, E : Fault, R> Outcome<T, E>.flatMap(transform: (T) -> Outcome<R, E>): Outcome<R, E>

/**
 * Turns a failure into a success by computing a replacement value from the
 * error. The result can no longer fail.
 */
public inline fun <T, E : Fault> Outcome<T, E>.recover(transform: (E) -> T): Outcome<T, Nothing>

/**
 * Combines this outcome with [other]. Both successes yield a success carrying
 * [transform]'s result; otherwise the first failure in argument order
 * (receiver first) is returned and [transform] is not invoked.
 */
public inline fun <T, U, E : Fault, R> Outcome<T, E>.zip(
    other: Outcome<U, E>,
    transform: (T, U) -> R,
): Outcome<R, E>

/** Runs [action] with the value when this is a success, then returns this. */
public inline fun <T, E : Fault> Outcome<T, E>.onSuccess(action: (T) -> Unit): Outcome<T, E>

/** Runs [action] with the error when this is a failure, then returns this. */
public inline fun <T, E : Fault> Outcome<T, E>.onFailure(action: (E) -> Unit): Outcome<T, E>

/** The success value, or null when this is a failure. */
public fun <T, E : Fault> Outcome<T, E>.getOrNull(): T?

/** The success value, or [default] computed from the error. */
public inline fun <T, E : Fault> Outcome<T, E>.getOrElse(default: (E) -> T): T
```

### com.bksd.foundation.coroutines (module :foundation)

```kotlin
/**
 * The dispatchers bksd modules dispatch on. Modules take this as a constructor
 * parameter and never refer to [kotlinx.coroutines.Dispatchers] directly, so
 * tests can substitute every dispatcher.
 */
public interface DispatcherProvider {
    public val main: CoroutineDispatcher
    public val io: CoroutineDispatcher
    public val default: CoroutineDispatcher
}

/**
 * The platform default provider: Dispatchers.Main, Dispatchers.IO and
 * Dispatchers.Default. Lives in commonMain; no expect/actual.
 */
public fun DispatcherProvider(): DispatcherProvider
```

### com.bksd.foundation.logging (module :foundation)

```kotlin
public enum class LogLevel { DEBUG, INFO, WARN, ERROR }

/**
 * Receives log entries. Sinks are the extension point for external backends;
 * an app can register a Sentry-backed sink. Called on the logging thread.
 */
public interface LogSink {

    /** Whether an entry at [level] would be recorded. Defaults to true. */
    public fun isLoggable(level: LogLevel): Boolean = true

    public fun log(level: LogLevel, tag: String, message: String, throwable: Throwable?)
}

/**
 * A logger scoped to one tag. Message lambdas are evaluated at most once, and
 * only when at least one sink reports the level loggable. Calls run on the
 * caller's thread and never throw for sink failures… sink exceptions propagate.
 */
public interface Logger {
    public fun debug(message: () -> String)
    public fun info(message: () -> String)
    public fun warn(throwable: Throwable? = null, message: () -> String)
    public fun error(throwable: Throwable? = null, message: () -> String)
}

/** Creates a [Logger] for [tag] that fans entries out to [sinks] in order. */
public fun Logger(tag: String, sinks: List<LogSink>): Logger

/**
 * The platform console sink: Logcat on Android, the unified logging system
 * (os_log) on iOS. Entries below [minLevel] are dropped by this sink only.
 *
 * expect/actual: expect fun in commonMain; androidMain actual writes through
 * android.util.Log, iosMain actual writes through os_log with one log object
 * per tag lazily created. The returned implementations stay internal.
 */
public expect fun consoleLogSink(minLevel: LogLevel = LogLevel.DEBUG): LogSink
```

### com.bksd.foundation.testing (new module :foundation:testing)

```kotlin
/**
 * A [DispatcherProvider] for tests: main, io and default all return
 * [dispatcher], typically a kotlinx-coroutines-test TestDispatcher.
 */
public class TestDispatcherProvider(
    public val dispatcher: CoroutineDispatcher,
) : DispatcherProvider

/**
 * A [LogSink] that records every entry for assertions, in logging order.
 * Not thread-safe; intended for single-threaded test bodies.
 */
public class RecordingLogSink : LogSink {

    public class Entry(
        public val level: LogLevel,
        public val tag: String,
        public val message: String,
        public val throwable: Throwable?,
    )

    public val entries: List<Entry>

    override fun log(level: LogLevel, tag: String, message: String, throwable: Throwable?)
}
```

## Context

See proposal.md — Why. The repo state this builds on: `:foundation` exists with an internal placeholder and empty ABI dumps; the `kmp.library`, `publish`, `ktlint`, `detekt`, `kover` convention plugins work end to end (M0). Constraints that shape the design: explicit API mode, committed ABI dumps, no DI annotations in foundation (decisions D12), no exception catching in result helpers (D6), and the per-sink filter model (D10).

## Goals / Non-Goals

**Goals:**
- A result model later modules can build sealed error hierarchies on without foundation changing again
- Zero expect/actual in public types; the single expect factory keeps platform types out of signatures
- Fakes that make M1 modules testable from day one

**Non-Goals:**
- Connectivity (D2), any Sentry artifact (D11), Metro wiring (D12), structured/JSON logging, log buffering or background delivery

## Decisions

- **`Success`/`Failure` as public data classes.** The public-api skill prefers regular classes for types that may grow; these carry exactly one property each and are closed by the sealed parent, so `copy`/`componentN` cannot become a liability. Alternative (regular classes with hand-written equals) adds boilerplate for no flexibility gain.
- **Helpers as inline extension functions, not members.** Keeps the sealed interface minimal, lets lambdas be non-capturing at call sites, and matches stdlib style. Alternative (members) would freeze a larger ABI on the type itself.
- **`recover` returns `Outcome<T, Nothing>`.** Encodes "cannot fail anymore" in the type instead of documentation.
- **`zip` as an extension on the first operand** (receiver-first failure order, per spec). Alternative: top-level function — reads worse in chains.
- **Lazy messages via `LogSink.isLoggable` with a `true` default.** The logger asks sinks before evaluating the lambda, which is what makes per-sink filtering (D10) compatible with the lazy-evaluation requirement. Alternative: a minLevel on Logger — rejected in D10.
- **`DispatcherProvider()` default lives entirely in commonMain.** `Dispatchers.IO` has been available in common code since kotlinx-coroutines 1.7 (pinned: 1.11.0), so no expect/actual is needed.
- **iOS console sink targets the unified logging system.** The actual calls os_log through the `platform.darwin` bindings; if the macro-based entry points prove uncallable from Kotlin/Native, NSLog is an acceptable implementation detail because it forwards into unified logging — the observable behavior in the spec is unchanged.
- **`:foundation:testing` is a separate published KMP module** (path → `bksd-foundation-testing`, package `com.bksd.foundation.testing`), depending on `:foundation` with `api` scope since `DispatcherProvider` and `LogSink` appear in its signatures. kotlinx-coroutines-core reaches consumers transitively through foundation's `api`.

## Risks / Trade-offs

- [`isLoggable` on the sink interface couples filtering to sinks] → it has a safe default; a sink that ignores it only loses lazy evaluation, never entries.
- [os_log bindings differ across Xcode/Kotlin versions] → verified by an iOS-simulator test in tasks; NSLog fallback keeps the spec satisfied (see Decisions).
- [Rich helper set freezes a large ABI before any consumer exists] → accepted in D5; every helper gets a commonTest, and until 0.1 breaking changes are allowed but marked.
- [Data-class `copy` on Success/Failure is public API] → accepted; single-property wrappers in a sealed hierarchy cannot grow.

## Migration Plan

Additive only. The internal `FoundationModule` placeholder and its test are deleted in the same commit that lands the first real sources; ABI dumps are regenerated with `updateLegacyAbi` and committed alongside. No rollback concerns: nothing published is consumed outside this repo yet.
