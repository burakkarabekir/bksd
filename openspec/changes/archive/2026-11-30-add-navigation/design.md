# Design

## Modules

- `navigation/` — package `com.bksd.navigation`, artifact `bksd-navigation`. Conventions: kmp.library, compose.runtime, serialization, publish, ktlint, detekt, kover. `api(projects.foundation)`, `api(projects.state)`, `api(libs.androidx.navigation3.runtime)` (1.2.2), `api(libs.kotlinx.collections.immutable)`.
- `navigation/testing/` — package `com.bksd.navigation.testing`, artifact `bksd-navigation-testing`. `api(projects.navigation)`.

## Public API

```kotlin
@Immutable
public interface Route : NavKey {
    public val requiresAuth: Boolean get() = false
}

public enum class AppRoot { Onboarding, Auth, Main }

public fun appRoot(onboardingCompleted: Boolean, session: Session): AppRoot

@Immutable
public data class Tab(val id: String, val root: Route)

public class RouteRegistry internal constructor(…)
public fun routeRegistry(build: RouteRegistryBuilder.() -> Unit): RouteRegistry
public class RouteRegistryBuilder internal constructor() {
    public inline fun <reified R : Route> route(
        vararg deepLinkPatterns: String,
        noinline backStack: (R) -> List<Route> = { listOf(it) },
    )
    @PublishedApi internal fun <R : Route> register(kClass: KClass<R>, serializer: KSerializer<R>, patterns: List<String>, backStack: (R) -> List<Route>)
}

@Stable
public interface Navigator {
    public val root: AppRoot
    public val backStack: List<Route>
    public val tabs: List<Tab>
    public val selectedTab: Tab?
    public fun navigate(route: Route): Boolean
    public fun back(): Boolean
    public fun popUpTo(route: Route, inclusive: Boolean = false): Boolean
    public fun replaceStack(route: Route)
    public fun selectTab(tab: Tab)
    public fun handleDeepLink(uri: String): Boolean
}

public class DeepLinkInbox {
    public fun post(uri: String)
}

@Composable
public fun rememberNavigator(
    registry: RouteRegistry,
    stateStore: StateStore,
    onboardingStart: Route,
    authStart: Route,
    tabs: ImmutableList<Tab>,
    deepLinkInbox: DeepLinkInbox? = null,
): Navigator
```

`Route` and `Tab` are `@Immutable` and `Navigator` `@Stable` so composables taking them pass the stability gate; the KDoc of `Route` makes immutability part of its contract (implementations are `@Serializable` data classes/objects).

## Internals

- `RouteRegistry` keeps a `SerializersModule` (`polymorphic(Route::class) { subclass(…) }` built from captured per-route registrations) and a list of `BackStackMatcher<Route, Route>` built as `UriDeepLinkMatcher(DeepLinkUri(pattern), serializer).withBackStack { backStack(it.key) }`. `internal fun match(uri: String): List<Route>?` builds a `DeepLinkRequest(DeepLinkUri(uri))`, collects every match and takes the most specific (`MatchResult` is `Comparable`).
- `NavStacks` (internal): `onboarding`, `auth` as `SnapshotStateList<Route>`, `tabStacks: SnapshotStateMap<String, SnapshotStateList<Route>>`, `selectedTabId` (`mutableStateOf`). Serialized through a surrogate (`List<Route>` / `Map<String, List<Route>>`, polymorphic through the registry module). `reconcile(tabs)` adds stacks for new tabs and drops unknown ones after restore.
- `StateNavigator` (internal, implements `Navigator`) over `NavStacks`, the registry, the `StateStore`, tabs, start routes and a `TimeSource` (default `TimeSource.Monotonic`, double-tap window 300 ms):
  - `root` reads `OnboardingCompletedKey` and `SessionKey` state (snapshot-observed).
  - `backStack` returns the onboarding stack, auth stack or selected tab stack.
  - `onRootChanged(previous, current)`: resets the stacks of the root that was left to their start routes; on entering Main replays `PendingDeepLinkKey` (non-empty) and clears it to `""`.
  - Deep link outside Main: writes the URI to `PendingDeepLinkKey` and returns true when it matches; unmatched links return false and are not stored.
- `rememberNavigator`: `SavedStateConfiguration { serializersModule = registry.serializersModule }`, `rememberSerializable(…, serializer = NavStacksSerializer) { NavStacks.initial(…) }`, then `remember { StateNavigator(…) }`; a `LaunchedEffect(navigator.root)` tracks the previous root and calls `onRootChanged`; a `LaunchedEffect(deepLinkInbox)` drains the inbox into `handleDeepLink` on the composition's dispatcher. The exact `rememberSerializable` signature is confirmed against savedstate-compose sources in task 2.1.
- `DeepLinkInbox` wraps `Channel<String>(UNLIMITED)`; `post` is `trySend` (thread-safe, callable from any platform callback before composition exists).

## `:state` change (D9)

`PendingDeepLinkKey: StateStoreKey<String>(defaultValue = "")` and `LocaleKey: StateStoreKey<String>(defaultValue = "")`, serializers `String.serializer()`, KDoc: empty means none / system locale. Existing state tests move from null to `""`, and a new test proves a cleared pending link stays cleared across a re-wired store (raw-file level, following the one-store-per-file rule).

## `FakeNavigator`

`public class FakeNavigator(root: AppRoot = AppRoot.Main, tabs: List<Tab> = emptyList(), initialStack: List<Route> = emptyList()) : Navigator` with `public val operations: List<NavigatorOperation>` and a simple coherent stack (navigate pushes, back pops, replaceStack resets, selectTab sets); `root` and `selectedTab` are settable `var`s. `public sealed interface NavigatorOperation` with `Navigate(route)`, `Back`, `PopUpTo(route, inclusive)`, `ReplaceStack(route)`, `SelectTab(tab)`, `HandleDeepLink(uri)`.

## Testing

- `StateNavigatorTest` (commonTest; host + iOS) with an in-memory `StateStore()` and `TestTimeSource`: root derivation and transitions, logout reset, per-tab stacks, reselect-to-root, back to start tab then not handled, guard refusal, single-top, double-tap window, `popUpTo` inclusive/exclusive, `replaceStack`, `NavStacks` serialization round trip through Json with the registry module.
- `DeepLinkDeviceTest` (commonTest, iOS gate only — Nav3's Android `DeepLinkUri` is backed by `android.net.Uri`, absent on the host JVM): pattern with argument decodes the route and builds its stack, most specific match wins, unmatched returns false, logged-out link stored then replayed and cleared on entering Main, link in Main selects the owning tab. The Android path is verified on the emulator through the sample in add-navigation-ui.
- `FakeNavigatorTest`: records operations and keeps a coherent stack.
- `:state`: cleared-key persistence test.

## Risks

- `rememberSerializable` and `SavedStateConfiguration` signatures come from savedstate-compose (pulled in by nav3-runtime); confirmed from sources before use.
- Process-death restoration through `rememberSerializable` is not unit-tested here (no common `StateRestorationTester` on iOS); the serializer round trip is, and the sample verifies restoration on the emulator in add-navigation-ui.
