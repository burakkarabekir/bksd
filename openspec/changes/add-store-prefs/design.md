# Design

## Public API

All declarations are additive. There is no expect/actual: the platform factories are ordinary functions in androidMain and iosMain with platform-natural signatures.

### com.bksd.store.prefs — commonMain (module :store:prefs)

```kotlin
/**
 * Creates or returns the preferences store for [path]. One instance exists per
 * resolved path: repeated calls return the cached store, and later arguments
 * are ignored for a cached path (first creation wins). The store's work runs
 * on [dispatcherProvider]'s io dispatcher. A corrupted file is replaced with
 * empty preferences, so every key falls back to its default.
 */
public fun preferencesStore(
    path: Path,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): DataStore<Preferences>
```

### com.bksd.store.prefs — androidMain

```kotlin
/**
 * Creates or returns the preferences store named [name] at the Android default
 * location `filesDir/datastore/<name>.preferences_pb`. See the common
 * [preferencesStore] for caching, dispatching and corruption behavior.
 */
public fun preferencesStore(
    context: Context,
    name: String,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): DataStore<Preferences>
```

### com.bksd.store.prefs — iosMain

```kotlin
/**
 * Creates or returns the preferences store named [name] at the iOS default
 * location `Library/Application Support/datastore/<name>.preferences_pb`,
 * creating the directory when missing. See the common [preferencesStore] for
 * caching, dispatching and corruption behavior.
 */
public fun preferencesStore(
    name: String,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): DataStore<Preferences>
```

## Context

See proposal.md — Why. Built on: `:foundation` (DispatcherProvider), the `kmp.library`/`publish` conventions, and DataStore 1.3.0's multiplatform path-based factory (okio-backed). Constraints: explicit API mode, committed ABI dumps, no hardcoded `Dispatchers.IO` (decisions D6), no DI annotations (foundation D12 applies SDK-wide; this module has no graph).

## Goals / Non-Goals

**Goals:**
- One obvious way to obtain the app's preferences store per platform, safe against the duplicate-instance crash
- A common, path-based entry point so `:state` commonTests run against real stores on temp paths

**Non-Goals:**
- Typed `DataStore<T>`, migrations, multi-process support, encryption, reset logging (decisions: Out of scope)

## Decisions

- **Delegate to `PreferenceDataStoreFactory.createWithPath`** with `ReplaceFileCorruptionHandler { emptyPreferences() }` and `CoroutineScope(dispatcherProvider.io + SupervisorJob())`. Alternative (hand-rolled storage) reimplements DataStore for no gain.
- **Cache: copy-on-write map behind `kotlin.concurrent.atomics.AtomicReference`** (internal, `@OptIn(ExperimentalAtomicApi)` stays inside the module). A CAS loop keeps creation lock-free in common code; the loser of a race discards its instance, which is safe because an unused DataStore never opens its file. Alternatives: no guard (crash remains possible), expect/actual platform locks (more surface for the same effect). Paths are normalized before use as the cache key.
- **Platform factories compute the default path, then call the common factory**, so caching and corruption behavior exist in exactly one place. The iOS factory creates `Application Support/datastore/` when missing via NSFileManager, since Application Support does not exist by default in a fresh container.
- **okio version pin**: the catalog pins okio to the version `datastore-core-okio:1.3.0` declares in its POM (read at implementation time), so the `api` surface and the transitive one cannot diverge.
- **Round-trip testability**: the spec's re-creation scenario needs a second instance on the same path, which the cache prevents; an `internal` cache-clear function, visible to the module's own commonTest only, releases instances between test phases. It is not public API.

## Risks / Trade-offs

- [First-creation-wins can surprise a caller passing a different DispatcherProvider for a cached path] → documented in KDoc and spec'd; in practice each file has one owner (`:state`).
- [Cached stores live for the process lifetime] → intended; DataStore instances are designed to be process singletons.
- [`ExperimentalAtomicApi` may change shape in a future Kotlin] → usage is internal only; a change touches one file and no consumer.
- [okio in the public surface ties bksd to okio's major version] → accepted in D5; DataStore itself has the same coupling.

## Migration Plan

Additive only: a new artifact, new catalog entries, a new BOM constraint. Nothing published is consumed outside this repo yet; no rollback concerns.
