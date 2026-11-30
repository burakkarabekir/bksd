# Decisions: add-navigation-ui

Decided by Claude on 2026-11-30 under Burak's standing mandate (solo, SOLID / clean architecture); no interview was run. Reasoning is recorded per decision.

## Summary

`:navigation-ui` renders a `Navigator` with JetBrains Navigation 3 UI 1.2.0: a `NavHost` that decorates every tab's stack separately (so tab switches keep each screen's saved state), switches roots and tabs instantly, animates pushes and pops with motion tokens, installs Nav3's result bus, and handles "back to the start tab". Dialog routes use Nav3's own `DialogSceneStrategy`; sheet routes use a token-styled `SheetSceneStrategy` with drag-to-dismiss. A token `TabBar` drives tabs. `:state` gains a deterministic `awaitRestored` so apps show a splash instead of flashing the onboarding root. The sample becomes the M4 flow: onboarding → fake login → Home/Settings tabs with a deep link into product detail.

## Decisions

### D1 - Host and per-tab state
- **Question**: How does one host keep per-tab screen state, given Nav3's saveable-state decorator discards state for entries that leave the displayed list?
- **Decision**: `NavHost(navigator, modifier, entryProvider)` decorates each tab's stack with its own `rememberDecoratedNavEntries` call (remembered outside the display) and passes only the selected tab's decorated entries to `NavDisplay(entries = …)`. The display is keyed by root and selected tab, so switching is instant and never reads as a pop. Decorators: saveable state holder and Nav3's result event bus (typed results, add-navigation D8).
- **Alternatives**: One `NavDisplay` over the visible stack (loses tab state on every switch); keeping every tab's display composed (cost without benefit).
- **Depends on**: -

### D2 - `Navigator.stackOf(tab)`
- **Question**: The host needs every tab's stack, not only the visible one.
- **Decision**: `Navigator` gains `stackOf(tab): List<Route>` (additive to the interface; `FakeNavigator` implements it). Read-only, snapshot-observable.
- **Alternatives**: Exposing the internal stacks holder.
- **Depends on**: D1

### D3 - Transitions
- **Question**: What do pushes and pops look like?
- **Decision**: Push: incoming slides in from the end edge with a fade while the outgoing shifts a quarter width and fades; pop mirrors it; predictive pop uses the pop spec. Duration `motion.mediumMillis`, `motion.emphasizedEasing`. Root and tab switches are instant (D1).
- **Alternatives**: Nav3's defaults (not token-driven).
- **Depends on**: D1

### D4 - Overlay routes
- **Question**: How are dialogs and sheets routes?
- **Decision**: Dialogs: Nav3's `DialogSceneStrategy.dialog()` metadata, used directly (Material-free window plus lifecycle owner; no wrapper adds value). `:components` gains a windowless `AlertDialogContent` (the existing `AlertDialog` becomes window + content) so dialog routes can use the kit. Sheets: bksd `SheetSceneStrategy` + `SheetSceneStrategy.sheet()` metadata — an `OverlayScene` with a token scrim, token surface, enter animation, exit animation in `onRemove`, scrim tap and drag-down past a threshold to dismiss (settles the sheet-gesture item deferred from add-components).
- **Alternatives**: A bksd dialog strategy (duplicates Nav3's); sheets as local booleans (AGENTS: overlays are routes).
- **Depends on**: D1

### D5 - Back to the start tab
- **Question**: `NavDisplay` disables its back handling on a one-entry stack, but the navigator's rule sends back from a non-start tab root to the start tab.
- **Decision**: `NavHost` adds a `NavigationBackHandler` enabled exactly when the visible stack has one entry, the root is main and the selected tab is not the start tab; completing it calls `navigator.back()`. Otherwise the platform handles back (exit).
- **Alternatives**: Handling it in each app.
- **Depends on**: D1

### D6 - Tab bar
- **Question**: Who draws tabs?
- **Decision**: `TabBar(navigator, label, modifier)` in navigation-ui: token-styled, one item per tab, selected state from the navigator, accessible (tab role, selected semantics, 48dp targets). Apps place it in their screen scaffold.
- **Alternatives**: Each app draws its own (the sample would need one anyway).
- **Depends on**: D2

### D7 - Restoration signal in `:state`
- **Question**: AppState restores keys asynchronously and exposes no signal, so a logged-in user briefly sees the onboarding root on every cold start.
- **Decision**: `:state` gains `appStateDataStore(…)` platform factories (the existing `appStateStore` conveniences use them) and `suspend fun StateStore.awaitRestored(dataStore)`: it reads the persisted map through the public `StateStoreSerializer`, decodes the shared keys, and waits until the store holds those values. Apps show a splash until it returns. Additive.
- **Alternatives**: Parsing the file directly; a fixed delay.
- **Depends on**: -

### D8 - Sample flow and platform deep links
- **Question**: What proves M4?
- **Decision**: The sample becomes: splash (until restored) → onboarding (components template) → fake login → Home (cached products → detail) and Settings (theme mode, component catalog, log-out dialog route, about sheet route) tabs with a `TabBar`. `bksd://product/{id}` opens `[Products, ProductDetail(id)]`, requires auth, and replays after login. Android: intent filter + `onCreate`/`onNewIntent` posting to a `DeepLinkInbox`; iOS: URL scheme in Info.plist + SwiftUI `onOpenURL` calling an exported `handleDeepLink`.
- **Alternatives**: A separate demo app.
- **Depends on**: D1–D7

### D9 - Dependencies
- **Question**: Which artifacts?
- **Decision**: `org.jetbrains.androidx.navigation3:navigation3-ui` 1.2.0 (`api`: `SceneStrategy` and `EntryProviderScope` appear in signatures), `org.jetbrains.androidx.navigationevent:navigationevent-compose` 1.1.0 (implementation), `:navigation` and `:design-tokens` (`api`); cmp.library convention.
- **Alternatives**: AndroidX `navigation3-ui` (Android-only).
- **Depends on**: D1

## Facts

- `rememberDecoratedNavEntries` treats an entry absent from the latest list as popped and calls `onPop`, which makes the saveable-state decorator remove its state - source: navigation3-runtime 1.2.2 `DecoratedNavEntries.kt`
- `NavDisplay(entries: List<NavEntry<T>>, …, onBack)` exists alongside the back-stack overload - source: navigation3-ui 1.2.0 `NavDisplay.kt`
- `DialogSceneStrategy` wraps the entry in `androidx.compose.ui.window.Dialog` with a lifecycle owner; `OverlayScene.onRemove()` is a suspend hook before removal - source: navigation3-ui 1.2.0 sources
- `NavigationBackHandler(state, isBackEnabled, onBackCancelled, onBackCompleted)` and `rememberNavigationEventState(currentInfo, …)` - source: navigationevent-compose 1.1.1 sources
- AppState's `syncToDataStore` restores each active key in its own effect and exposes no completion signal; `StateStoreSerializer` (public) stores a JSON map of key name to JSON value - source: statestore-datastore 1.0.0-alpha03 sources

## Out of scope

- Adaptive panes, browser history (plan)
- Shared-element transitions
- Per-route transition overrides

## Deferred

- None
