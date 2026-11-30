# Proposal

## Why

AppState's DataStore sync can persist a stale default captured before restoration; on device it intermittently reset `onboarding_completed` and `theme_mode` across process-death restarts — silent user-data loss in the module every bksd app relies on.

## What Changes

- `:state` persists the shared keys itself: restore once, then write each change; restoration never writes; values set before restoration finishes are kept (D1)
- New `PersistedState`, `PersistedStateSerializer` (same JSON map format and file as before) and `PersistedKey<T>`; the five shared keys implement `PersistedKey` instead of AppState's `PersistToDataStore` (D2)
- `appStateStore`, `appStateDataStore`, `awaitRestored` use `DataStore<PersistedState>` (D2, D3)
- statestore-datastore dependency removed
- **BREAKING** for `:state` (source and binary); nothing is published yet
- AGENTS.md: the State decision records owned persistence

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `state`: adds that restoration never overwrites and that values set before restoration are kept. All deltas are ADDED.

## Impact

- Code: `state/`, sample dependency wiring, catalog (statestore-datastore entry), AGENTS.md
- Published artifacts: `bksd-state` (breaking), `bksd-bom`
- Dependencies: removes androidx.appstate.statestore:statestore-datastore
