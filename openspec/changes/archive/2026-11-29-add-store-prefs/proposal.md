# Proposal

## Why

M1's sample use case — theme mode persists across restarts — stores StateStore keys through `statestore-datastore`, which needs a `DataStore<Preferences>` instance. Nothing in the repo can create one, and DataStore instances need per-platform file paths and a singleton guarantee that every consumer would otherwise reimplement.

## What Changes

- New module `:store:prefs`, published as `com.bksd:bksd-store-prefs`:
  - `preferencesStore(path)` in commonMain taking an okio `Path` (also the test entry point), plus platform conveniences — Android with `Context` + name, iOS with name — that compute the default file location (D2, D3)
  - one instance cached per resolved path, so DataStore's multiple-instances crash is impossible through this API (D4)
  - each store runs on an injected `DispatcherProvider`'s `io` dispatcher (D6)
  - a corrupted file resets to empty preferences; every key falls back to its default (D7)
- Dependencies: `androidx.datastore:datastore-preferences-core` 1.3.0 and okio as `api` (both appear in signatures), `:foundation` as `api` (D5); catalog gains the datastore and okio entries
- `:bom` gains the `bksd-store-prefs` constraint
- No `-testing` artifact: consumers test against a real store on a temporary path (D8)

No **BREAKING** changes: `bksd-store-prefs` is a new artifact (D9).

## Capabilities

### New Capabilities
- `store`: local storage for bksd consumers — creating and sharing platform-correct preference stores (and, in later changes, secure storage and databases).

### Modified Capabilities

None.

## Impact

- Code: new `store/prefs/` module, `settings.gradle.kts`, `bom/build.gradle.kts`, `gradle/libs.versions.toml`, AGENTS.md current state
- Published artifacts: `bksd-store-prefs` (new), `bksd-bom` (new constraint)
- Dependencies: datastore-preferences-core 1.3.0 (api), okio (api, version aligned with what datastore 1.3.0 ships against), foundation (api)
- Consumers: `:state` (M1) builds its persisted StateStore keys on this instance
