# Decisions: own-state-persistence

Decided by Claude on 2026-11-30 under Burak's standing mandate (solo, SOLID / clean architecture); no interview was run. This reverses the AGENTS.md decision "persisted keys go through statestore-datastore", on evidence below.

## Summary

`:state` stops using AppState's `syncToDataStore` and persists its shared keys itself: restore once from the DataStore, then write each change. The file format (a JSON map of key name to JSON value) and location are unchanged, so existing installs keep their state. Restoration never writes, values changed before restoration completes are not overwritten, and `awaitRestored` reflects the store's own restore.

## Decisions

### D1 - Own the sync
- **Question**: AppState's per-key save effect captures the key's value at composition but reads its `restored` flag live when it runs; when the effect is composed with the default and runs after restoration, it persists the stale default. On the emulator this reset `onboarding_completed` and `theme_mode` once each across process-death restarts. How should bksd persist?
- **Decision**: `:state` runs its own sync for the shared keys: one read of the DataStore, decode and apply the persisted values, then observe each key (`snapshotFlow`) and write changes with `DataStore.updateData`. No write happens during restore. A key whose value was changed in memory before restoration finishes keeps that value (restore only fills keys still at their default).
- **Alternatives**: Pre-seeding values before AppState's sync (narrows but does not close the race); waiting for an upstream fix (alpha, no timeline).
- **Depends on**: -

### D2 - Types and format
- **Question**: The AppState persistence types (`StateStorePreferences`, `PersistToDataStore`) cannot be constructed or written outside AppState.
- **Decision**: `:state` defines `PersistedState` (an immutable map of key name to JSON value) with `PersistedStateSerializer` (same JSON map format AppState wrote, empty file = empty state) and a `PersistedKey<T>` interface (`name`, `serializer`) the five shared keys implement. `appStateStore`, `appStateDataStore` and `awaitRestored` take/return `DataStore<PersistedState>`. The statestore-datastore dependency is removed; StateStore and Transform stay. **BREAKING** (pre-0.1, nothing published).
- **Alternatives**: Round-tripping `StateStorePreferences` through its public serializer on every write.
- **Depends on**: D1

### D3 - Restoration signal
- **Question**: How do apps wait for restoration now?
- **Decision**: Keep `StateStore.awaitRestored(dataStore)` with the same contract; it still compares the store's values with the persisted ones, which the owned restore applies deterministically.
- **Alternatives**: A wrapper type carrying a `Deferred`.
- **Depends on**: D1

## Facts

- AppState statestore-datastore 1.0.0-alpha03 `SyncKey`: `LaunchedEffect(value, restored.value) { if (restored.value && value != null && value != lastSynced.value) … }` — `value` is captured, `restored.value` read live - source: statestore-datastore sources jar
- Emulator: across process-death restarts `theme_mode` went `Dark` → `Auto` once and `onboarding_completed` `true` → `false` once; force-stop restarts never reset them - source: add-navigation-ui verification, 2026-11-30
- AppState's file format is a JSON object mapping key name to the key's JSON-encoded value - source: `StateStoreSerializer` sources

## Out of scope

- Persisting arbitrary app keys (only the shared key set is persisted, as before)

## Deferred

- None
