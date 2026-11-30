# Proposal

## Why

M4's first half. Every bksd app needs the same navigation model: root trees driven by session state, tabs with their own saved back stacks, guarded pushes, deep links that survive a login detour, and state that survives process death on both platforms. Navigation 3 supplies the primitives but leaves the model, the iOS serializer aggregation and the deep-link plumbing to each app.

## What Changes

- New module `:navigation`, published as `com.bksd:bksd-navigation` (D1, D11):
  - `Route : NavKey` with `requiresAuth` (D2); `routeRegistry { route<R>(deepLinkPatterns…, backStack) }` aggregating serializers and deep-link matchers (D3)
  - `AppRoot` and the pure `appRoot(onboardingCompleted, session)`; `Tab(id, root)` (D4)
  - `Navigator` interface: `root`, `backStack`, `tabs`, `selectedTab`, `navigate`, `back`, `popUpTo`, `replaceStack`, `selectTab`, `handleDeepLink` (D5, D6)
  - `rememberNavigator(registry, stateStore, onboardingStart, authStart, tabs, inbox)` persisting stacks with `rememberSerializable` (D7); `DeepLinkInbox` for platform entry points (D6)
- New `:navigation:testing`, published as `com.bksd:bksd-navigation-testing`: `FakeNavigator` (D10)
- `:state`: `PendingDeepLinkKey` and `LocaleKey` become non-null `String` (`""` = none) because AppState never persists null (D9). **BREAKING** (source and binary), nothing published yet
- Catalog: navigation3-runtime 1.2.2 (D11)
- AGENTS.md: DI row records that Metro is not adopted for 0.1 (D10)

## Capabilities

### New Capabilities
- `navigation`: routes, root trees, tabs, guards, back behaviour, deep links with replay, and persistence of navigation state.

### Modified Capabilities
- `state`: adds the requirement that clearing a persisted value persists. All deltas are ADDED.

## Impact

- Code: new `navigation/` and `navigation/testing/` modules, `state/` (key types), `settings.gradle.kts`, `:bom`, catalog, AGENTS.md
- Published artifacts: `bksd-navigation`, `bksd-navigation-testing` (new), `bksd-state` (breaking key types), `bksd-bom`
- Dependencies: androidx.navigation3:navigation3-runtime 1.2.2 (api), `:foundation`, `:state` (api)
- Consumers: `:navigation-ui` (next change) and the sample's app flow
