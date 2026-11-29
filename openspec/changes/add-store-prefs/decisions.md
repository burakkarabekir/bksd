# Decisions: add-store-prefs

Confirmed with Burak on 2026-11-29.

## Summary

`:store:prefs` ships the platform DataStore factory: a common `preferencesStore(path)` taking an okio Path, plus per-platform conveniences (Android with Context, iOS without) that compute the default file location. Instances are cached per resolved path, each store runs on an injected DispatcherProvider's io dispatcher, and a corrupted file resets to empty preferences. No testing artifact; tests use real stores on temp paths.

## Decisions

### D1 - Scope and use case
- **Question**: What does this change cover and which sample flow needs it?
- **Decision**: The DataStore factory only. M1's theme-persistence flow consumes the instance through `statestore-datastore` in `:state`.
- **Alternatives**: Bundling typed stores or key helpers now.
- **Depends on**: -

### D2 - API shape
- **Question**: How do consumers obtain the `DataStore<Preferences>` instance, given Android needs a Context and iOS doesn't?
- **Decision**: Three public factories named `preferencesStore`: commonMain takes an explicit okio `Path` (also the commonTest entry point); androidMain takes `Context` and a name; iosMain takes a name. Platform factories compute the default path and delegate to the common one.
- **Alternatives**: A single expect/actual function with a global Context holder initialized at app start.
- **Why**: No global init step, no hidden statics, and tests get a direct path-based entry point.
- **Depends on**: D1

### D3 - Default file locations
- **Question**: Where does the preferences file live per platform?
- **Decision**: Android `context.filesDir/datastore/<name>.preferences_pb`; iOS `Library/Application Support/datastore/<name>.preferences_pb`.
- **Alternatives**: iOS Documents directory (user-visible if the app exposes Files access).
- **Depends on**: D2

### D4 - Instance caching
- **Question**: Does the module guard against DataStore's multiple-instances-per-file crash?
- **Decision**: Yes: the factory caches one instance per resolved path and returns it on repeated calls. First creation wins; a later call with a different DispatcherProvider still receives the cached instance.
- **Alternatives**: Document-only, caller holds the singleton.
- **Depends on**: D2

### D5 - Dependency exposure
- **Question**: Which third-party types appear in public signatures?
- **Decision**: `DataStore<Preferences>` and okio `Path` do, so `androidx.datastore:datastore-preferences-core` and `com.squareup.okio:okio` are `api` dependencies; `:foundation` is `api` as well for the DispatcherProvider parameter.
- **Alternatives**: String paths to keep okio out of the surface.
- **Why**: The module exists to wrap DataStore; Path is its native path type and gives normalized equality for the cache.
- **Depends on**: D2

### D6 - Scope and dispatchers
- **Question**: Which CoroutineScope runs each DataStore?
- **Decision**: Each factory takes `dispatcherProvider: DispatcherProvider = DispatcherProvider()` and runs the store on its `io` dispatcher with a SupervisorJob. Tests pass `TestDispatcherProvider`.
- **Alternatives**: A hidden internal scope on the platform IO dispatcher.
- **Why**: Project rule: code never hardcodes `Dispatchers.IO`; tests control every dispatcher.
- **Depends on**: D2

### D7 - Corruption handling
- **Question**: What happens when the preferences file is corrupted on disk?
- **Decision**: A corruption handler replaces the file with empty preferences, so every key falls back to its default. The reset is not logged in 0.1.
- **Alternatives**: Propagate the corruption exception on every read; an optional LogSink parameter.
- **Why**: Preference keys are re-derivable defaults; silent reset keeps the factory parameter-light.
- **Depends on**: D1

### D8 - Consumer testing
- **Question**: How do consumers test against this module, and does a fake ship?
- **Decision**: No `-testing` artifact. Tests use a real DataStore on a temporary path through the common factory, per the bksd testing policy.
- **Alternatives**: An in-memory fake DataStore artifact.
- **Depends on**: D2

### D9 - Compatibility
- **Question**: Does any published signature change or disappear?
- **Decision**: No. The change is purely additive; `bksd-store-prefs` is a new artifact.
- **Alternatives**: -
- **Depends on**: -

## Facts

- `androidx.datastore:datastore-preferences-core:1.3.0` publishes iosArm64 and iosSimulatorArm64 targets, as do `datastore-core` and `datastore-core-okio` - source: https://dl.google.com/android/maven2/androidx/datastore/group-index.xml
- DataStore's multiplatform factory is path-based and okio-backed (`datastore-core-okio`), so okio is already in the dependency graph - source: same group index, datastore-core-okio artifacts
- DataStore throws when two instances are active for the same file - source: androidx.datastore documented contract (guide: developer.android.com/topic/libraries/architecture/datastore)
- The DataStore instance for persisted StateStore keys must come from `:store:prefs`; don't create a second one for the same file - source: `.claude/skills/bksd-state/SKILL.md`
- Tests run storage against temporary files per test - source: `.claude/skills/bksd-testing/SKILL.md`
- The plan pins DataStore 1.3.0 - source: `docs/plan.md` section 6

## Out of scope

- Typed `DataStore<T>` with custom serializers
- Migrations
- Encryption or secure storage (that is `:store:secure`)
- Multi-process DataStore
- Logging the corruption reset

## Deferred

- Whether `:store:prefs` grows a typed-store factory - settle before: specs of the first change that needs one
