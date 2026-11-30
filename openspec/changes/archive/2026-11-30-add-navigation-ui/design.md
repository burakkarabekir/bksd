# Design

## Module

`navigation-ui/` — package `com.bksd.navigation.ui`, artifact `bksd-navigation-ui`. Conventions: cmp.library, publish, ktlint, detekt, kover. `api(projects.navigation)`, `api(projects.designTokens)`, `api(libs.jetbrains.navigation3.ui)` (1.2.0), `implementation(libs.jetbrains.navigationevent.compose)` (1.1.0).

## Public API

```kotlin
@Composable
public fun NavHost(
    navigator: Navigator,
    modifier: Modifier = Modifier,
    entryProvider: EntryProviderScope<Route>.() -> Unit,
)

public class SheetSceneStrategy<T : Any> : SceneStrategy<T> {
    public companion object {
        public fun sheet(): Map<String, Any>
    }
}

@Composable
public fun TabBar(
    navigator: Navigator,
    label: (Tab) -> String,
    modifier: Modifier = Modifier,
)

// :navigation
public interface Navigator { …; public fun stackOf(tab: Tab): List<Route> }

// :components
@Composable
public fun AlertDialogContent(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    dismissLabel: String? = null,
    onDismiss: (() -> Unit)? = null,
)

// :state (common, Android, iOS)
public suspend fun StateStore.awaitRestored(dataStore: DataStore<StateStorePreferences>)
public fun appStateDataStore(context: Context): DataStore<StateStorePreferences>   // androidMain
public fun appStateDataStore(): DataStore<StateStorePreferences>                    // iosMain
```

## NavHost internals

1. `val provider = remember(entryProvider) { entryProvider(builder = entryProvider) }` is not stable across recompositions with a new lambda, so `entryProvider` is read through `rememberUpdatedState` and the provider function built once.
2. Decorators remembered once: `rememberSaveableStateHolderNavEntryDecorator<Route>()`, `rememberResultEventBusNavEntryDecorator<Route>()` (exact signature confirmed from sources).
3. Decorated entries per stack: in Main, `navigator.tabs.forEach { tab -> key(tab.id) { rememberDecoratedNavEntries(navigator.stackOf(tab).map(provider), decorators) } }` into a map; otherwise one call for the visible stack keyed by root. The selected tab's (or root's) decorated list goes to the display.
4. `key(navigator.root, navigator.selectedTab?.id) { NavDisplay(entries = selected, sceneStrategies = listOf(DialogSceneStrategy(), SheetSceneStrategy(), SinglePaneSceneStrategy()), transitionSpec, popTransitionSpec, predictivePopTransitionSpec, onBack = { navigator.back() }) }`.
5. Transitions built from `Tokens.motion` read in composition: `tween(mediumMillis, easing = emphasizedEasing)`; push `slideInHorizontally { it } + fadeIn togetherWith slideOutHorizontally { -it / 4 } + fadeOut`; pop mirrors.
6. `NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), isBackEnabled = startTabBackEnabled, onBackCompleted = { navigator.back() })` where `startTabBackEnabled = root == Main && backStack.size == 1 && selectedTab != tabs.first()`.

## SheetSceneStrategy internals

- `SheetKey : NavMetadataKey<Unit>`; `sheet()` = `metadata { put(SheetKey, Unit) }`.
- `calculateScene`: when the last entry carries `SheetKey`, returns `SheetScene(key = contentKey, entry, previousEntries = dropLast(1), overlaidEntries = dropLast(1), onBack)`.
- `SheetScene : OverlayScene` (internal): `content` composes `SheetContainer(onDismiss = onBack, state)`; `onRemove()` animates the shared offset to hidden. The container (own file + preview): full-size box; scrim `Tokens.colors.scrim` with alpha following the open fraction, tap → dismiss; bottom-aligned surface (`Tokens.colors.surface`, `Tokens.shapes.large`, `space4` padding, drag handle like `SheetSurface`), `navigationBarsPadding`; enter animates from its measured height to 0 (`mediumMillis`, `emphasizedEasing`); `Modifier.draggable(vertical)` moves it down only; on stop, past 30 % of its height or a fling → dismiss, else settle back.

## TabBar internals

Row of equal-weight items, each `Modifier.selectable(selected, role = Role.Tab, onClick = { navigator.selectTab(tab) })`, min height 56dp (≥ 48dp target), label `typography.labelLarge`, selected colour `colors.accent`, unselected `colors.onSurfaceVariant`, top hairline `colors.outline`, background `colors.surface`, `navigationBarsPadding`.

## :state internals

`awaitRestored`: `val prefs = dataStore.data.first()`; write it with `StateStoreSerializer.writeTo` into an okio `Buffer`; decode the JSON map; for each shared key with a persisted entry, decode its value with the key's serializer and `snapshotFlow { getState(key).value }.first { it == persisted }`. Keys without a persisted entry are not waited on. `appStateDataStore` returns `dataStore(path, StateStoreSerializer)` at the existing `statestore.preferences_pb` location; `appStateStore(context, scope)` / `appStateStore(scope)` delegate to it.

## Sample

- Routes (`@Serializable`): `OnboardingRoute`, `LoginRoute`, `ProductsRoute`, `ProductDetailRoute(id)` (requiresAuth), `SettingsRoute`, `CatalogRoute`, `LogoutRoute` (dialog), `AboutRoute` (sheet). Tabs: `home → ProductsRoute`, `settings → SettingsRoute`. Registry: `route<ProductDetailRoute>("bksd://product/{id}") { listOf(ProductsRoute, it) }`.
- `SampleDependencies` gains `stateDataStore`, `stateStore`, `deepLinkInbox`; Android builds them in `SampleApplication`, iOS in the lazy top-level value.
- `App(dependencies)`: `SplashScreen` until `awaitRestored`, then `ProvideTheme(theme, useDark = themeMode…)` + a `MainScaffold` (NavHost, plus `TabBar` when root is main).
- Screens follow Root/Screen: `OnboardingRoot/Screen` (components `OnboardingScreen`, done → `OnboardingCompletedKey`), `LoginRoot/Screen` (name field + button → `SessionKey`), `ProductsRoot` (existing, item click → detail), `ProductDetailRoot/Screen` (DAO `byId`), `SettingsRoot/Screen` (theme `SegmentedControl`, catalog, about, log out), `LogoutDialog` (`AlertDialogContent`), `AboutSheet`.
- Android: intent filter `bksd://product`, `launchMode="singleTop"`; `onCreate`/`onNewIntent` post `intent.data` to the inbox. iOS: `CFBundleURLTypes` scheme `bksd` in Info.plist; `iOSApp.swift` `.onOpenURL { MainViewControllerKt.handleDeepLink(uri: $0.absoluteString) }`; `handleDeepLink` posts to the inbox.

## Testing

- `NavHostUiTest` (iOS gate): renders the top route; push and back; a `rememberSaveable` counter survives a tab round trip; dialog route shows over its parent; sheet route shows over its parent and a scrim tap pops it; `TabBar` click selects the tab. Uses the real `rememberNavigator` with an in-memory `StateStore`.
- `:components`: `AlertDialogContent` confirm fires without a window.
- `:state`: `awaitRestored` returns with the persisted session on a rewired store.
- `:navigation`: `stackOf` reads a hidden tab's stack; `FakeNavigator.stackOf`.
- Emulator: the full flow — onboarding, login, product detail, tab state, theme toggle, logout dialog, about sheet (drag and scrim), back from Settings root to Home then exit, deep link logged out → login → detail, deep link while in Settings, process death restoring stacks (`am kill` while backgrounded), no onboarding flash on cold start.

## Apply-time findings

- `awaitRestored` must obtain each key's `State` before `snapshotFlow`: `getState` registers the key (a map write), which is illegal inside `snapshotFlow`'s read-only snapshot.
- Cancelling a wired store's scope while AppState is still restoring broke later stores in the same JVM (a later store's session key never synced; no exception). The cleared-link test cancelled mid-restore and asserted only a default value; it now asserts the cleared value on disk and awaits restoration before cancelling. Rule for apps and tests: await restoration before cancelling a store's scope. After the fix, 14 of 15 repeated runs of `:state` on both platforms passed; the one failure was not captured and did not recur in 12 further runs.
- `NavDisplay` emits overlay scenes as siblings of its `AnimatedContent` into the caller's layout. Placed directly in a `Column`, a sheet took all the height and collapsed the screen beneath. `NavHost` now wraps `NavDisplay` in its own `Box`; the overlay UI tests assert the parent is displayed (not merely present), which failed before the fix.
- Logging out from a dialog route crashed with "Key … was used multiple times": `NavDisplay` was keyed by root and selected tab even outside main, so the root switch recreated it twice in consecutive frames while one shared saveable-state holder registered the same auth entry in both. Fixed by keying only on the root plus (in main) the tab, and by giving each tab and each root its own saveable-state holder (equal routes in two tabs no longer share or collide). Covered by two logout UI tests, one from a dialog route.
- Emulator verification (Pixel 10a): onboarding → login; a deep link while logged out replays after login; per-tab scroll state survives switching; dark theme; sheet over a dimmed parent with drag and scrim dismissal; dialog route; logout and re-login start fresh; back from the Settings root selects Home and from Home exits; a deep link while in Settings selects Home with the detail; process death restores the navigation stacks; no onboarding flash on cold start.
- Found during that verification and handed to a separate change: AppState's save effect can persist a stale default captured before restoration (`theme_mode` and `onboarding_completed` were each reset once across process-death restarts).
- iOS (simulator, iPhone 18 Pro Max, iOS 27): the app builds with the URL scheme and `onOpenURL`, launches into onboarding, and with seeded logged-in state restores straight into Main with cached/network products and the tab bar. `simctl openurl bksd://product/5` reaches the system "Open in BksdSample?" confirmation; accepting it needs a tap, which was not available headlessly, so the final iOS deep-link hop is unverified.
