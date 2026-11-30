# Decisions: add-navigation

Decided by Claude on 2026-11-30 under Burak's standing mandate ("complete all steps … decide according to SOLID and clean architecture, as a solo developer"); no interview was run. Each decision records its reasoning so it can be revisited.

## Summary

`:navigation` is the UI-free navigation model over Navigation 3 runtime 1.2.2: `Route` keys, a `Navigator` interface screens depend on, an internal state holder implementing root trees (onboarding / auth / main tabs with per-tab stacks), guards, single-top and double-tap protection, a route registry that aggregates serializers and deep links, one deep-link entry point with replay after login, and a `DeepLinkInbox` platform glue posts into. `:navigation:testing` ships `FakeNavigator`. Typed results use Nav3's own result bus (wired by navigation-ui), not a bksd wrapper. `:state`'s nullable persisted keys become non-null because AppState never persists null.

## Decisions

### D1 - Model and UI split
- **Question**: What lives in `:navigation` versus `:navigation-ui`?
- **Decision**: `:navigation` owns keys, state, rules and deep links, with only the Compose runtime (snapshot state, `rememberNavigator`); `:navigation-ui` owns `NavDisplay`, transitions and overlays. Screens depend on the `Navigator` interface (DIP); the state holder is internal.
- **Alternatives**: One navigation module with UI.
- **Depends on**: -

### D2 - Route contract
- **Question**: How are destinations declared and protected?
- **Decision**: `Route : NavKey`, implemented by `@Serializable` classes/objects, with `open val requiresAuth: Boolean = false` (an interface default) as the guard metadata checked before a push. No bksd metadata system beyond that (rule 6).
- **Alternatives**: Guard metadata on UI entries (unavailable before a push); annotation processing.
- **Depends on**: D1

### D3 - Registry
- **Question**: How do features contribute routes without the SDK knowing them?
- **Decision**: `routeRegistry { … }` with `RouteRegistryBuilder.route<R>(vararg deepLinkPatterns, backStack = { listOf(it) })`. Features ship `RouteRegistryBuilder.featureRoutes()` extensions (open/closed). The registry aggregates `polymorphic(Route::class)` subclasses (required on iOS) and Nav3 `UriDeepLinkMatcher(…).withBackStack(…)` matchers.
- **Alternatives**: A `FeatureRegistration` interface per feature (more types, same effect).
- **Depends on**: D2

### D4 - Root trees
- **Question**: How are app roots and tabs modelled?
- **Decision**: `AppRoot { Onboarding, Auth, Main }` derived by the pure `appRoot(onboardingCompleted, session)` from `:state` keys, never set directly. Onboarding and auth each keep one stack; Main keeps one stack per `Tab(id, root)` plus the selected tab. Leaving a root resets that root's stacks (logout starts the next session fresh). Selecting the current tab pops it to its root.
- **Alternatives**: An imperative `switchRoot` (can disagree with session state).
- **Depends on**: D1

### D5 - Navigator operations
- **Question**: Which operations, and what protection?
- **Decision**: `navigate(route): Boolean` (refused when guarded and logged out, a no-op when the route is already on top — single-top — and ignored within 300 ms of the previous accepted navigate — double-tap guard, injectable clock), `back(): Boolean` (pops; at a tab root returns to the start tab; false means the platform should exit), `popUpTo(route, inclusive)`, `replaceStack(route)`, `selectTab(tab)`, `handleDeepLink(uri): Boolean`. Read side: `root`, `backStack`, `tabs`, `selectedTab`, all snapshot-observable.
- **Alternatives**: The plan's `replaceRoot`/`switchRoot` names (roots are derived, so they would mislead).
- **Depends on**: D4

### D6 - Deep links
- **Question**: How are deep links applied, and what if the user is not in Main?
- **Decision**: `handleDeepLink` matches the registry. In Main, a match whose stack starts with a tab root selects that tab and replaces its stack; otherwise the stack is pushed on the current tab. Outside Main the URI is stored in `PendingDeepLinkKey` and replayed (then cleared) when the root becomes Main. A `DeepLinkInbox` (thread-safe, buffered) is what platform code posts into (Android intents, iOS URLs, later notification taps); `rememberNavigator` drains it.
- **Alternatives**: Platform code holding a navigator reference (couples entry points to composition).
- **Depends on**: D3, D4

### D7 - Persistence
- **Question**: How do stacks survive process death?
- **Decision**: An internal `NavStacks` holder serialised with `rememberSerializable` and a `SavedStateConfiguration` carrying the registry's serializers module; the navigator behaviour is a separate internal class over it (persistence vs rules).
- **Alternatives**: Nav3 `NavBackStack` per stack (still needs our own tab/selection persistence).
- **Depends on**: D3

### D8 - Typed results
- **Question**: Is a bksd result layer needed?
- **Decision**: No. navigation-ui installs Nav3's `ResultEventBus` decorator, so Nav3's `ResultEffect`/`LocalResultEventBus` work as-is. Wrapping a good API adds nothing (rule 6).
- **Alternatives**: A bksd `NavResult` wrapper.
- **Depends on**: D1

### D9 - Null persistence fix in `:state`
- **Question**: AppState skips null values on save, so clearing `PendingDeepLinkKey` (and `LocaleKey`) never persists; a handled deep link would replay after every restart.
- **Decision**: Both keys become non-null `String` with `""` meaning none/system. **BREAKING** for `:state` (pre-0.1, nothing published).
- **Alternatives**: A wrapper value class; leaving locale as is.
- **Depends on**: D6

### D10 - Testing artifact and DI
- **Question**: Testing support, and does Metro arrive here?
- **Decision**: `:navigation:testing` publishes `FakeNavigator` (records calls, settable state). Metro is not adopted for 0.1: SDK modules expose constructors and factories (plan rule 2), and the sample's graph is a handful of objects passed explicitly; a compiler plugin would add Kotlin 2.4.20 compatibility risk for no gain. AGENTS.md's DI row is updated accordingly.
- **Alternatives**: Adopting Metro in the sample now.
- **Depends on**: D1

### D11 - Dependencies
- **Question**: Which artifacts?
- **Decision**: `androidx.navigation3:navigation3-runtime` 1.2.2 (`api`: `NavKey` is in signatures), `:foundation` and `:state` (`api`), kotlinx-serialization; conventions kmp.library + compose.runtime + serialization.
- **Alternatives**: The 1.3.0 alphas.
- **Depends on**: D1

## Facts

- navigation3-runtime 1.2.2 is the latest stable, multiplatform with iOS; it contains `NavKey`, `NavBackStack`, `rememberNavBackStack(SavedStateConfiguration, …)` (which requires registered `NavKey` subtypes off Android), `entryProvider`, metadata keys, `UriDeepLinkMatcher(DeepLinkUri, KSerializer, filters)`, `withBackStack`, and `ResultEventBus`/`ResultEffect` - source: navigation3-runtime 1.2.2 sources jar
- JetBrains navigation3-ui 1.2.0 provides `NavDisplay(backStack, onBack, entryDecorators, sceneStrategies, transitionSpec, popTransitionSpec, predictivePopTransitionSpec, entryProvider)` and `OverlayScene` - source: navigation3-ui 1.2.0 sources jar
- `StateStore.getState(key)` returns Compose `State<T>`; `setState(key, value)` writes - source: statestore 1.0.0-alpha03 sources
- AppState's DataStore sync skips null values on save - source: add-state apply notes

## Out of scope

- Browser history, adaptive list-detail panes, dynamic feature modules (plan)
- Per-route transition overrides
- Guards beyond `requiresAuth`

## Deferred

- Metro DI - settle before: the sample's graph outgrows explicit construction
