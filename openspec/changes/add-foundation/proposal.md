# Proposal

## Why

Every bksd module needs a shared way to report expected failures, run off the caller's thread, and log — and M1's sample use case (theme mode persists across restarts, through `store:prefs` and `state`) is blocked until that base exists. Today `:foundation` publishes an empty placeholder.

## What Changes

- `:foundation` gains its real public API, replacing the internal placeholder:
  - the result and error model: `Outcome<T, E : Fault>`, the `Fault` root interface, and the rich helper set agreed in decisions.md (D3–D6)
  - `DispatcherProvider` with a platform-default factory (D7)
  - per-tag `Logger` with `LogSink` fan-out, `LogLevel`, and a per-platform console sink — Logcat on Android, os_log on iOS, filtered per sink (D8–D10)
- New module `:foundation:testing`, published as `com.bksd:bksd-foundation-testing`: a test `DispatcherProvider` wrapping a provided dispatcher and a recording `FakeLogSink` (D14)
- kotlinx-coroutines-core becomes an `api` dependency of `:foundation` (D7)
- AGENTS.md decision rewrite: Metro replaces the "no DI framework inside SDK modules" rule; foundation stays annotation-free, Metro tooling arrives with the first change that assembles an object graph (D12)
- Deferred, recorded in decisions.md: connectivity (M3), Sentry sink (app-side), annotation-generated auth guards (M4)

No **BREAKING** changes: the published surface is empty today, so everything is additive (D15).

## Capabilities

### New Capabilities
- `foundation`: the base contracts every bksd module and consumer builds on — typed success/failure results with the Fault error model, injectable coroutine dispatchers, and tag-scoped logging with pluggable sinks.

### Modified Capabilities

None — this is the first spec.

## Impact

- Code: `foundation/` (new sources + tests), new `foundation/testing/` module, `settings.gradle.kts`, `:bom` constraints, `gradle/libs.versions.toml` (kotlinx-coroutines-core library entry), AGENTS.md (DI decision, module list)
- Published artifacts: `bksd-foundation` gains API (ABI dumps update), `bksd-foundation-testing` is new, `bksd-bom` gains a constraint
- Dependencies: kotlinx-coroutines-core (api, pinned 1.11.0); no new third-party tools in this change
- Consumers: `store:prefs` and `state` (M1) build directly on these contracts
