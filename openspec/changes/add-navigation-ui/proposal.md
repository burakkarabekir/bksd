# Proposal

## Why

M4's second half and the milestone's proof. `:navigation` models where the user is; apps still need a host that renders it with per-tab saved screen state, token motion, dialog and sheet routes, a tab bar and correct back behaviour — and a way to avoid flashing the onboarding root while persisted state restores.

## What Changes

- New module `:navigation-ui`, published as `com.bksd:bksd-navigation-ui` (D9):
  - `NavHost(navigator, modifier, entryProvider)` with per-tab decorated entries, instant root/tab switches, token transitions, result bus, start-tab back handling (D1, D3, D5)
  - `SheetSceneStrategy` + `SheetSceneStrategy.sheet()` for token bottom-sheet routes with drag-to-dismiss; dialog routes use Nav3's `DialogSceneStrategy.dialog()` (D4)
  - `TabBar(navigator, label, modifier)` (D6)
- `:navigation`: `Navigator.stackOf(tab)`; `FakeNavigator` implements it (D2). Interface addition: binary-incompatible for external implementors, none exist (pre-0.1)
- `:components`: windowless `AlertDialogContent`; `AlertDialog` composes it inside its window (D4). Additive
- `:state`: `appStateDataStore(…)` platform factories and `StateStore.awaitRestored(dataStore)` (D7). Additive
- Catalog: JetBrains navigation3-ui 1.2.0, navigationevent-compose 1.1.0 (D9)
- Sample: the M4 flow with platform deep links (D8)

## Capabilities

### New Capabilities
- `navigation-ui`: hosting a navigator — per-tab state, transitions, overlay routes, tab bar, back handling.

### Modified Capabilities
- `navigation`: adds readable per-tab stacks.
- `state`: adds awaitable restoration.
- `components`: adds windowless dialog content. All deltas are ADDED.

## Impact

- Code: new `navigation-ui/`, `navigation/` (stackOf), `navigation/testing/`, `components/`, `state/`, catalog, settings, `:bom`, sample (Android manifest/activity, iOS Info.plist/Swift), AGENTS.md
- Published artifacts: `bksd-navigation-ui` (new), `bksd-navigation`, `bksd-navigation-testing`, `bksd-components`, `bksd-state`, `bksd-bom`
- Dependencies: navigation3-ui 1.2.0 (api), navigationevent-compose 1.1.0
- Consumers: the sample app
