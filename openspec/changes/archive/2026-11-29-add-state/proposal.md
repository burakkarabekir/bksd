# Proposal

## Why

M1 closes only when theme mode persists across restarts on both platforms, and every later flow (auth roots, onboarding, deep-link replay) reads the same shared state. Nothing defines those keys or wires AppState persistence today. The user has also declared monetization, permissions and notifications core bksd features, which changes the build order.

## What Changes

- New module `:state`, published as `com.bksd:bksd-state`:
  - the five shared `@Serializable` keys — session (sealed LoggedOut/LoggedIn), theme mode (Auto/Light/Dark), locale, onboarding completed, pending deep link — all persisted under contract names (D3, D4)
  - `appStateStore(dataStore, scope, dispatcherProvider)` creating the `StateStore` and launching `syncToDataStore` on the injected io dispatcher, plus platform default-path conveniences (D6)
  - `screenState(...)`, a thin Transform wrapper that injects `DispatcherProvider` instead of AppState's hardcoded `Dispatchers.Default` (D7)
- `:store:prefs` gains the deferred typed factory `dataStore(path, OkioSerializer<T>, dispatcherProvider)` with the existing per-path cache and corruption-reset behavior (D5)
- New convention plugin `com.bksd.convention.compose.runtime` (Compose compiler + compose-runtime, no UI stack) (D8)
- Dependencies: AppState statestore, statestore-datastore and transform at 1.0.0-alpha03 as `api`; transform-testing in commonTest (D9)
- **Plan amendment**: docs/plan.md and AGENTS.md gain `:permissions`, `:notifications`, `:monetization` as core modules in a new M5; BOM/docs/0.1 becomes M6 (D2)

No **BREAKING** changes: `bksd-state` is new and `bksd-store-prefs` only gains API (D10).

## Capabilities

### New Capabilities
- `state`: shared application state — the key set every bksd consumer reads and writes, its persistence across restarts, and screen-state production.

### Modified Capabilities
- `store`: adds the typed-store requirement (creating a cached `DataStore<T>` from a path and serializer, corruption resetting to the serializer's default). All deltas are ADDED.

## Impact

- Code: new `state/` module, `store/prefs` (typed factory), `build-logic` (compose.runtime plugin), catalog (appstate entries), `settings.gradle.kts`, `:bom`, AGENTS.md, docs/plan.md
- Published artifacts: `bksd-state` (new), `bksd-store-prefs` (additive API + ABI dump update), `bksd-bom`
- Dependencies: androidx.appstate.statestore:statestore + statestore-datastore, androidx.appstate.transform:transform (+ transform-testing, test only), all 1.0.0-alpha03 (api)
- Consumers: the sample's theme flow (M1 check), navigation roots and deep-link replay (M4)
