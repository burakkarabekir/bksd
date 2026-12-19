# bksd

bksd is a set of Kotlin Multiplatform SDKs for Android and iOS: design tokens and components, navigation, app state, networking, local storage and paging. The SDKs are published as Maven artifacts. A sample app in this repo uses every SDK and is the only consumer until 0.1.

This file is the project's system prompt. The skills in `.claude/skills/` hold the detailed rules and code patterns. This file gives the big picture, the decisions specific to this project, and how to work here. **When this file and a skill disagree, this file wins.** Mention the conflict when you hit it, so the skill can be fixed.

`docs/plan.md` is the plan this repo was started from. Once a module has an OpenSpec spec under `openspec/specs/`, the spec replaces the plan for that module.

---

## Current state

M0 is done (Gradle 9.6.0, AGP 9.5.3): `build-logic` with the convention plugins (`kmp.library`, `cmp.library`, `serialization`, `publish`, `ktlint`, `detekt`, `kover`, `cmp.application`, `android.application`), the version catalog, `:bom`, and the empty sample (`:sample:composeApp`, `:sample:androidApp`, `sample/iosApp` SwiftUI shell). AppState 1.0.0-alpha03 and Navigation 3 UI 1.2.0 were verified to resolve and compile for Android and iOS, then removed again. The `room` convention plugin arrives with `:store:db`.

`:foundation` is implemented (change `add-foundation`): the `Outcome`/`Fault` result model with helpers, `DispatcherProvider`, and tag-scoped `Logger` with `LogSink`s and platform console sinks (Logcat / os_log). `:foundation:testing` publishes `bksd-foundation-testing` with `TestDispatcherProvider` and `RecordingLogSink`. Connectivity is deferred to the `:network` change.

`:store:prefs` is implemented (change `add-store-prefs`), published as `bksd-store-prefs`: `preferencesStore(path)` in common code plus Android (`Context` + name) and iOS (name) conveniences, one cached instance per file path, stores running on an injected `DispatcherProvider`, corruption resetting to empty preferences. DataStore 1.3.0 and okio 3.17.0 are `api` dependencies. No `-testing` artifact; tests use real stores on temp paths.

`:store:secure` is implemented (change `add-store-secure`), published as `bksd-store-secure`: `SecureStorage` (suspend get/put/remove, String secrets, `Outcome` + sealed `SecureStoreFault`) with named-store factories `secureStorage(...)`. Android encrypts with an AndroidKeyStore AES-GCM key and keeps ciphertext in a private SharedPreferences file; iOS uses Keychain generic passwords (data-protection keychain, AfterFirstUnlockThisDeviceOnly). The engine is common and host-tested over internal cipher seams. `bksd-store-secure-testing` ships `FakeSecureStorage`. Deferred before 0.1: real-device verification of the Keystore and Keychain adapters (the simulator test executable has no app identity, so the Keychain is unavailable there).

`:state` is implemented (change `add-state`), published as `bksd-state`, on AppState 1.0.0-alpha03 used directly: the five shared `@Serializable` keys (session, theme_mode, locale, onboarding_completed, pending_deep_link — all persisted; session carries non-secret identity only), `appStateStore(...)` wiring with platform conveniences, and `screenState(...)` injecting `DispatcherProvider` into transform. `:store:prefs` gained the typed `dataStore(path, serializer)` factory and public `defaultDataStoreDirectory`; a new `compose.runtime` convention carries the Compose compiler without UI dependencies, and `kmp.library` host tests run with `isReturnDefaultValues` (Compose's Recomposer touches `android.os.Trace`). Known AppState constraints, recorded in the change: wire exactly one StateStore per file (a freshly wired store writes registered defaults back when restore finds nothing), upstream sync skips null values on save (clearing nullable keys is a deferred M4 decision), and its sync dispatchers are internal — persistence tests poll real time. The M1 criterion is met at module level; the sample demonstrates it when it wires `:state`.

`:design-tokens` is implemented (change `add-design-tokens`), published as `bksd-design-tokens`: the frozen token contract (12 color roles, 15 type slots, spacing space1–space8 on a 4dp grid, 5 shapes, 3 durations + 3 easings), `Theme(light, dark)` with `ProvideTheme(theme, useDark)`, the `Tokens` accessor over static CompositionLocals (baseline-light fallback without a provider), and the public plain `baselineTheme`. Material-free; compose runtime/ui/foundation/animation-core are `api`. The theme-provision tests are `*UiTest` classes running on the iOS-simulator gate.

`:components` is implemented (change `add-components`), published as `bksd-components` — **M2 is done**: token-only controls (Button, TextField, SegmentedControl, SettingsRow, ListItem), containers (Card, TopBar, Screen, SheetSurface, AlertDialog), feedback (LoadingView, Empty/Error/SuccessView, Snackbar + simple host) and templates (SplashScreen, OnboardingScreen, multi-page ConsentScreen with visit-gated accept and a Next affordance). Built on foundation + material-ripple's node API (rememberRipple is deprecated at error level); kotlinx-collections-immutable is `api` for public list parameters; library strings are overridable CMP resources. Previews live in each composable's own file, and the `XxxRoot`/`XxxScreen` skeleton is the project standard (skill updated). The sample ships two throwaway themes and the catalog (CatalogRoot/CatalogScreen) rendering every component with theme and light/dark switching.

`:network` is implemented (change `add-network`), published as `bksd-network`: `httpClient(baseUrl, tokenProvider?, logger?, configure)` over OkHttp/Darwin with JSON negotiation, bearer auth (one refresh-and-replay on 401), retries (max 2, backoff, GET/HEAD, connection/timeout/502-504), 10s/30s timeouts and redacted optional wire logging; the status-grouped `NetworkFault`; and `safeCall<T>` mapping everything to `Outcome` (cancellation rethrown). ktor-client-core is `api`. No `-testing` artifact — consumers test with Ktor MockEngine. The sample's data source is dummyjson.com (plan open item 3 settled).

`:paging` is implemented (change `add-paging`), published as `bksd-paging`: `offsetPagingSource`/`cursorPagingSource` over `OffsetPage(items, total?)` and `CursorPage(items, nextCursor?)`, plus one-call `offsetPager`/`cursorPager` returning `Flow<PagingData<T>>` (placeholders off, prefetch = pageSize). Fetch callbacks return `Outcome<_, Fault>`; failures surface as `LoadResult.Error(FaultException(fault))` via the new `FaultException` bridge in `:foundation` (additive). androidx paging-common 3.5.3 is `api` (bumped from the plan's 3.5.0 per its own check-for-newer note).

`:paging-ui` is implemented (change `add-paging-ui`), published as `bksd-paging-ui` — **M3's paging half is done**: `PagedColumn(items, …)` owns the LazyColumn and switches full-screen Loading/Error(retry)/Empty views while nothing is loaded, then renders items with an inline append footer (loading row, or a retry row that never replaces loaded items); `refreshable = true` wraps it in pull-to-refresh. `LazyListScope.pagedItems`/`appendStateItem` serve custom lists. Wording comes from paging-ui's own overridable resources plus an optional `(Fault?) -> String?` mapper over the unwrapped `FaultException` fault. paging-compose 3.5.3, `:paging` and `:components` are `api`. `:components` gained the generic `PullToRefreshBox` (nested-scroll, token-styled, no Material). Verifying the sample on an emulator exposed a `:paging` offset-key bug (refresh from the top restarted at offset 40 and prepends skipped items); fixed so offset windows stay contiguous. The sample catalog opens a live dummyjson product list (ProductsRoot/ProductsScreen) proving M3's acceptance on Android: loading, append paging, offline error with retry, and pull-to-refresh. Compose resources keep `\'` literally — use a bare apostrophe. Pre-existing sample issue, not yet fixed: the TopBar draws under the status bar (no window insets).

`:store:db` is implemented (change `add-store-db`), published as `bksd-store-db` — **M3 is done**: `roomDatabaseBuilder(path, factory, dispatcherProvider)` (an `expect inline` over Room 3.0.3's per-platform builder) returns Room's own `RoomDatabase.Builder` preconfigured with the bundled SQLite driver (2.7.1) and the provider's io dispatcher; Android adds `roomDatabaseBuilder(context, name, …)`, iOS adds `databasePath(name)` (Application Support). The factory is required (the generated `…Constructor::initialize`), and destructive migration is never enabled by bksd. The new `com.bksd.convention.room` plugin applies KSP 2.3.14 + the Room 3 Gradle plugin, room3-compiler for Android and both iOS targets, and schema export to `schemas/`. Room-backed tests are `*DeviceTest` classes (host runs exclude them; the Android build of sqlite-bundled has no host-JVM native library) and run on the iOS-simulator gate. `:paging` gained `cachedOffsetPager(…)` over an internal RemoteMediator (refreshes on every open; appends from the cached row count; failures keep the cache), and `PagedColumn` gained `onRefreshError`. Room 3 DAOs returning `PagingSource` need `@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)` from `room3-paging`. The same change made composable stability a gate: `checkComposeStability` fails on any restartable composable parameter the compiler does not infer stable, which led paging-ui to wrap `LazyPagingItems` in its own `@Stable PagedItems` (`collectAsPagedItems()`; paging-compose is now an implementation detail). On-device verification also fixed a paging-ui bug where a lone append footer became the scroll anchor. The sample caches dummyjson products in Room (DTO/entity/UI models mapped at the pager boundary, app-lifetime `SampleDependencies` passed explicitly) and was verified on the emulator: offline cold start shows cached rows plus a snackbar, an empty cache offline shows the full-screen error, retry and pull-to-refresh replace the cache contiguously.

`:navigation` is implemented (change `add-navigation`), published as `bksd-navigation` with `bksd-navigation-testing` (`FakeNavigator`, `NavigatorOperation`): `Route : NavKey` (`@Immutable`, `requiresAuth` as a getter), `routeRegistry { route<R>(deepLinkPatterns…) { backStack } }` aggregating the `polymorphic(Route::class)` serializers iOS needs and Nav3 `UriDeepLinkMatcher(…).withBackStack` matchers, `AppRoot` derived by `appRoot(onboardingCompleted, session)`, `Tab(id, root)`, and the `@Stable Navigator` interface (`navigate` with auth guard, single-top and a 300 ms double-tap window; `back` popping then returning to the start tab then reporting not handled; `popUpTo`; `replaceStack`; `selectTab` with reselect-to-root; `handleDeepLink`). `rememberNavigator(registry, stateStore, onboardingStart, authStart, tabs, deepLinkInbox)` persists stacks with `rememberSerializable`, resets a root's stacks when it is left, replays and clears `PendingDeepLinkKey` on reaching main, and drains a `DeepLinkInbox` platform code posts into. Navigation 3 runtime 1.2.2 is `api`. Deep-link tests are `*DeviceTest` (Nav3's Android `DeepLinkUri` wraps `android.net.Uri`). `:state`'s `PendingDeepLinkKey` and `LocaleKey` became non-null `String` (`""` = none) because AppState never persists null. Typed results use Nav3's own `ResultEventBus` (installed by navigation-ui), and no DI framework is adopted for 0.1.

`:navigation-ui` is implemented (change `add-navigation-ui`), published as `bksd-navigation-ui` — **M4 is done**: `NavHost(navigator, modifier, entryProvider)` over JetBrains Navigation 3 UI 1.2.0 boxes `NavDisplay` (overlays are emitted as its siblings and would otherwise escape into the caller's layout), gives each tab and each root its own saveable-state holder (tab switches keep screen state; equal routes in two tabs never collide), keys the display only by root and main tab (instant switches; keying by tab outside main crashed logout from a dialog), animates pushes/pops with motion tokens, installs Nav3's result bus, and adds a back handler that returns a non-start tab's root to the start tab. Dialog routes use Nav3's `DialogSceneStrategy.dialog()`; sheet routes use `SheetSceneStrategy.sheet()` (token scrim and surface, enter/exit animation, scrim tap and drag-to-dismiss). `TabBar(navigator, label)` is token-styled and accessible. `Navigator.stackOf(tab)` was added; `:components` gained windowless `AlertDialogContent`; `:state` gained `appStateDataStore(…)` and `StateStore.awaitRestored(dataStore)` (apps splash until it returns; obtain each key's `State` before `snapshotFlow`, and await restoration before cancelling a store's scope). The sample is the M4 flow — splash → onboarding → fake login → Home (cached products → detail) / Settings (theme, catalog, about sheet, logout dialog) with `bksd://product/{id}` deep links on Android (intent filter, `singleTop`) and iOS (URL scheme, `onOpenURL`) — verified on the Android emulator end to end, including process death and cold start without an onboarding flash; on iOS up to the system's open-URL confirmation. Known issue handed to the next change: AppState's DataStore sync can persist a stale default captured before restoration.

`:permissions` is implemented (change `add-permissions`), published as `bksd-permissions` with `bksd-permissions-testing` (`FakePermissionState`): `Permission.Notifications` / `Permission.Camera` (rule 6: what the sample uses; adding one = a sealed object + its Android manifest name + iOS adapter), `PermissionStatus.Granted` / `NotGranted(canRequest)`, and `@Composable rememberPermissionState(permission, onResult)` returning a `@Stable PermissionState` (`status`, `request()`, `openSettings()`) re-read on every resume. Android records past requests in a private SharedPreferences file to tell "never asked" from "denied for good" (with `shouldShowRequestPermissionRationale`); notifications below API 33 map from `areNotificationsEnabled`. iOS maps AVFoundation and UserNotifications authorizations. The mapping rules are pure functions tested on both platforms; on the emulator (API 37) never-asked → deny → deny-for-good → open settings → grant → "Allowed" and the notification prompt were verified. Apps declare the manifest permissions and iOS usage strings they use (the sample declares `CAMERA`, `POST_NOTIFICATIONS`, `NSCameraUsageDescription`).

`:notifications` is implemented (change `add-notifications`), published as `bksd-notifications` (no Compose): `Notifier.show` / `schedule(after)` / `cancel(id)` returning `Outcome<Unit, NotificationFault>` (`NotPermitted`, `Unavailable`), `LocalNotification(id, title, body, deepLink?)`. Android: `notifier(context, NotificationChannelSpec(id, name), smallIcon)` posts with the framework builder, schedules inexactly via `AlarmManager.setAndAllowWhileIdle` into the library's non-exported `ScheduledNotificationReceiver` (no exact-alarm permission), and a tap fires `ACTION_VIEW` with the deep link at the app's own package, so the existing intent → `DeepLinkInbox` path handles it. iOS: `notifier()` on `UNUserNotificationCenter`; `installNotificationHandling(onDeepLink)` makes bksd the center's delegate (foreground banners; taps deliver `userInfo["deep_link"]`). Push is a seam only (no FCM/APNs SDK): `PushPayload` keys (`title`, `body`, `deep_link`, `id`) and `pushNotification(data)`. Verified on the emulator: scheduled notification in the background, warm and cold-start taps opening the product detail, and `NotPermitted` without permission. Channel name and icon are the app's.

`:monetization` is implemented (change `add-monetization`), published as `bksd-monetization` with `bksd-monetization-testing` (`FakeStore`) — **M5 is done**: `Store` (`products(ids)`, `purchase(product)`, `ownedPurchases()`, all `Outcome<_, StoreFault>` with `NotAvailable`, `Cancelled`, `ProductNotFound(id)`, `AlreadyOwned`, `Network`, `Unknown`), `Product`/`Purchase` models, and `Entitlements(store, grants)` whose `active` set is exactly the granted entitlements of completed owned purchases (pending grants nothing; the store is the source of truth, nothing persisted). Android: `playStore(context, currentActivity)` on Play Billing 9.1.0 (auto-reconnect, pending one-time purchases, first subscription offer, acknowledgement; `SERVICE_DISCONNECTED` maps to `NotAvailable`). iOS: `appStore()` on StoreKit 1 — StoreKit 2 is Swift-only; Kotlin/Native exposes StoreKit enums as enum classes and forbids fields on an ObjC subclass's companion. No server-side receipt validation (backend-specific); client-side entitlements can be tampered with on compromised devices. The sample's Premium screen buys and restores on the demo `FakeStore`, and "Check platform store" exercises the real adapter (on the emulator: a typed "billing unavailable"). Real purchase sheets need store accounts and remain unverified.

**M6 is done — bksd 0.1.0** (change `release-0-1`): `version=0.1.0`; `checkBomCoverage` (root build) fails when a module applying the publish convention is missing from the BOM; all 20 modules plus the BOM publish to Maven local; a fresh consumer project outside the repo resolved version-less `com.bksd:bksd-*` dependencies through `platform("com.bksd:bksd-bom:0.1.0")` and compiled for Android and the iOS simulator, including SDK composables. README.md is the user guide; CHANGELOG.md lists 0.1.0 and its known limitations. Releases publish to GitHub Packages (change `publish-github-packages`): the publish convention adds the `GitHubPackages` repository from `bksd.githubPackagesUrl` in `gradle.properties` with `GitHubPackagesUsername` / `GitHubPackagesPassword` credentials (never committed), and `.github/workflows/publish.yml` publishes every module and the BOM when a `v<version>` tag is pushed, after checking the tag against `version` and running `checkBomCoverage` and `checkLegacyAbi`. The repository is public on GitHub; `main` and `v0.1.0` are pushed. bksd is MIT-licensed (`LICENSE`, change `add-mit-license`); every published POM declares the license from the release after 0.1.0. Every module is one OpenSpec change; all gates pass. Update this section at the end of every milestone.

**bksd is not published anywhere remote** (change `remove-github-packages`, 2026-12-01): Burak asked to remove all 81 GitHub packages and stop publishing. The publish workflow, the `GitHubPackages` repository in the publish convention and `bksd.githubPackagesUrl` are gone; `publishToMavenLocal` is the only publishing task and consumers build from source. Tags `v0.1.0`, `v0.2.0`, `v0.2.1` stay as source markers; 0.2.1 was never published. All 81 packages (every version) were deleted from GitHub on 2026-12-01 after Burak granted the package scopes; the account has no packages left. Statements below about publishing to GitHub Packages are history.

**0.2.0 is released — UI and motion** (`docs/ui-motion-plan.md`, eight changes; `main` and `v0.2.0` pushed on 2026-12-01 on Burak's ask, published to GitHub Packages by the tag workflow). Checked on the Android emulator and the iOS simulator; not checked: reduced motion on a device, iOS edge-swipe back, low-end blur performance, Android below 12. Deferred: shared elements, `PagedColumn` state crossfades, Liquid Glass refraction. The changes:

- `motion-springs`: `MotionSpring(dampingRatio, stiffness)` with `spec<T>()`, six springs in `MotionTokens` (fast/default/slow for spatial movement and for effects), `ProvideTheme(…, reduceMotion)` removing spatial overshoot, `Tokens.reduceMotion`, and `systemReduceMotion()` (Android animator scale 0, iOS Reduce Motion). BREAKING against 0.1.0.
- `glass-material`: `GlassTokens(tint, blurRadius, edgeHighlight, edgeShade)` as a sixth token group (BREAKING), and in `:components` `GlassSurface`, `rememberGlassBackdropState()`, `Modifier.glassBackdrop(state)` and `LocalGlassBackdrop`. Blur is Haze 1.7.2, an `implementation` detail of `:components` (wrapped; never in a public signature). No backdrop, or no platform blur (Android below 12), renders the tint alone.
- `overlay-scaffold`: `Screen(topBar, bottomBar, snackbarHost) { padding -> }` is a `SubcomposeLayout` whose content draws under the bars (BREAKING: content takes `PaddingValues`); padding is the bar height, or the safe-drawing inset where there is no bar, published as `LocalScreenPadding` so a nested `Screen` (inside the shell's `Screen(bottomBar = tab bar)`) inherits it; bars get the content as `LocalGlassBackdrop`. `BarScrollState` / `rememberBarScrollState()` / `Modifier.barScroll` give bars a 0..1 collapse fraction from consumed scroll. Apps no longer pad for system bars around a `Screen`.
- `floating-tab-bar`: `TabBar(navigator, label, scrollState?, accessory?, trailingAction?) { tab, tint -> icon }` (BREAKING: icon required) is a floating glass capsule with a spring-driven selection capsule; with a `BarScrollState` it minimizes to the selected tab's icon, the accessory moving inline and the action shrinking beside it, and expands on reverse scroll, tap, tab change or navigation. It always reports its expanded height. `:navigation-ui` now depends on `:components`. Checked on the Android emulator.
- `collapsing-top-bar`: `TopBar(title, navigation, actions, largeTitle, scrollState)` is rimless glass that covers the status bar (`Screen` places top bars at the top edge; a custom top bar pads itself by `LocalScreenPadding` or the status-bar inset), fades in with the scroll state and can collapse a large title. `BarScrollMode.ExpandAtTop` for bars that should only reopen at the top; the state is saveable. A glass backdrop must be opaque: `Screen` paints its background inside the backdrop and the blur draws the background color first — a transparent backdrop blurs to smears and the sharp content shows through. `PullToRefreshBox(indicatorPadding)`.
- `control-motion`: Button press scale and animated colors, sliding SegmentedControl selection, TextField focus/error motion, animated SnackbarHost and page indicator, all on the spring tokens; no API change. Deferred: crossfading `PagedColumn`'s states (interferes with its scroll-anchor fix).
- `nav-motion`: pushes and pops slide on `defaultSpatial.withoutOvershoot()` (now public), the back gesture previews the pop (outgoing screen shrinks to 90%), tab and root switches fade the entering content in (the display is still re-keyed; only the entering side animates), sheets show and settle on springs. Deferred: shared elements (experimental API in public signatures; overlay draws above glass bars). iOS edge-swipe back not checked. Sheets now install their own back handler (0.1.0 left the app on back with a sheet over a tab root) and pad their content by the screen padding.

**0.2.1 is released** (`main` and `v0.2.1` pushed on 2026-12-01 on Burak's ask): `platform-loading-indicator` — loading indicators follow the platform by default (`LoadingIndicatorStyle.Platform`: drawn iOS-style ticks on iOS, the arc on Android), overridable with `LocalLoadingIndicatorStyle`; public `LoadingIndicator`; `LoadingView`, loading `Button` and pull-to-refresh use it. Drawn, never an embedded UIKit view (Burak's choice): interop views do not take part in Compose clipping, alpha or blur. `:components` now has `androidMain`/`iosMain` for the platform default.

**0.2.2** (change `release-0-2-2`, 2026-12-01, no SDK change): the sample hides the tab bar on the component catalog; iOS edge-swipe back and Android with animations removed were checked on the simulator and emulator. Still unchecked: reduced motion on iOS, low-end blur cost, Android below 12 (no system image installed), physical devices. **Compose Styles API: not adopted.** It is experimental, already broke binary compatibility once, and Foundation 1.14 alpha deprecates `Style` / `styleable()` for a `StyleResolver` design; revisit when Compose Multiplatform ships that as non-deprecated, and never put it in a public signature (now a `build-logic` requirement).

**0.3.0 is complete** (`version=0.3.0`; committed, tagging and pushing are Burak's call): `paged-state-crossfade` (`PagedColumn` fades between loading / failed / empty / content on the effects spring, immediately within 250 ms of first composition so returning to a cached list does not flash a spinner) and `shared-elements` (`Modifier.sharedElement(key)` / `Modifier.sharedBounds(key)` in `:navigation-ui`; `NavHost` hosts a `SharedTransitionLayout` and an internal scope local, no upstream scope types in bksd signatures; no-op outside a host, in sheets and with reduced motion; Nav3's own `sharedTransitionScope` parameter is deliberately not passed). Checked on the Android emulator and the iOS simulator with the sample's product row growing into its page. `screenshot-tests`: Roborazzi 1.80.0 on the iOS simulator (approved by Burak), the `com.bksd.convention.screenshot` plugin, `*ScreenshotTest` classes in `src/iosTest` of `:components` and `:navigation-ui`, baselines in `src/screenshots`, and `verifyRoborazziIosSimulatorArm64` as a gate. Static frames only. The plugin prints an `isIncludeAndroidResources` advisory on configuration that does not apply.

**0.4.0 is complete** (`version=0.4.0`; tagging and pushing are Burak's call). Burak chose: a Swift bridge file for StoreKit 2, no Firebase in bksd, and a check screen for device verification. `storekit2-bridge`: `StoreKit2Bridge` (callback interface reporting bksd's `Product` / `Purchase` or `StoreKit2Error`), `appStore(bridge)` over `StoreKit2Store`, and the shipped Swift implementation `monetization/swift/BksdStoreKit2Bridge.swift` (iOS 15+, verified transactions only, finishes them, listens to `Transaction.updates`); `appStore()` stays on StoreKit 1. The sample's iOS target holds an identical copy at `sample/iosApp/iosApp/BksdStoreKit2Bridge.swift`: change both together. `push-messaging`: `PushMessaging(notifier)` with `registration: StateFlow<PushRegistration>`, `onNewToken`, `onRegistrationFailed`, `onMessage(data)`; iOS `registerWithApns()` / `onApnsToken(NSData)` (lowercase hex); Android apps forward their own `FirebaseMessagingService`. Sample: Diagnostics screen (push registration, simulated push, secure-storage round trip), `AppDelegate.swift`, dependency on `:store:secure`. Not verified: a StoreKit 2 purchase, a delivered push (the sample has no Push Notifications capability or Firebase project), secure storage on physical phones. Metro DI stays deferred.

**0.5.0 is complete** (change `lint-gates-and-docs`, `version=0.5.0`, no SDK change; tagging and pushing are Burak's call). Burak chose no Maven Central for now (and no publishing setup) and local-only API docs. `ktlintCheck` and `detekt` are gates; the whole repository was formatted once, and the sample's iOS `MainViewController` carries `@Suppress("ktlint:standard:function-naming")`. Dokka 2.3.0 is applied by the publish convention to every published Kotlin module and aggregated in the root build: `./gradlew dokkaGenerate` → `build/dokka/html`.

**0.5.1 is complete** (change `glass-surface-overrides`, `version=0.5.1`; tagging and pushing are Burak's call): `GlassSurface(…, glass: GlassTokens = Tokens.glass)` lets one surface use its own tint, blur radius and rim colours (binary-breaking, source compatible). Saturation was left out: Haze 1.7.2 has no such setting. It is the first SDK change driven by an app outside this repo: the water app (`../mono-water-app`, its own repository and OpenSpec root) consumes bksd through a Gradle composite build. Burak's rule: code may enter an SDK when it would be shared across apps; SDKs never depend on an application.

**0.6.0 is complete** (change `add-haptics`, `version=0.6.0`; tagging and pushing are Burak's call): new `:haptics` (`bksd-haptics`, no Compose, no bksd dependency) with `Haptics.play(HapticEffect.Tick | SoftTap | FirmTap)`, `startHum()` / `stopHum()`, `supportsHum`, and factories `haptics(context)` / `haptics()`; `:haptics:testing` ships `FakeHaptics`. Android picks composition primitives (API 30+ where supported), predefined effects (API 29+) or one-shots through the pure `androidPlan`, tags vibrations as touch feedback, and declares `VIBRATE` in the module manifest (Burak's choice: apps need no setup). iOS uses UIKit feedback generators and Core Haptics for the hum (30 s at most). No hum without amplitude control. Burak chose an SDK module over app code because haptics are shared across apps. Not verified: how anything feels on a physical phone.

**0.7.0 is complete** (change `notification-actions`, `version=0.7.0`; decided by Claude overnight on 2026-12-03 under Burak's "do it yourself" instruction, so its decisions are his to review): `LocalNotification.actions` (`NotificationAction(id, title)`) and `onNotificationAction(handler)`; taps run the handler in the background and dismiss the notification. Android uses a second non-exported receiver and carries actions through the alarm intent; iOS uses categories and the existing delegate. Binary-breaking for `LocalNotification`. Known gap: Android alarms do not survive a reboot. Also in 0.7.0: `unique-testing-project-identity` (each `testing` project has its own Gradle group).

**0.8.0 is complete** (change `add-realtime`, `version=0.8.0`; tagging and pushing are Burak's call): new `:realtime` (`bksd-realtime`, depends on `foundation` only) with `realtimeConnection(httpClient, url, gate, scope, …)`: a WebSocket that is open while the app's `gate: Flow<Boolean>` is true, reconnects with jittered exponential back-off (`exponentialBackoff()` / `BackoffPolicy`), reports `ConnectionState` (`Idle`, `Connecting`, `Connected`, `Waiting`, `Failed`), carries text and binary `RealtimeFrame`s, and returns `Outcome` with `RealtimeFault` from `send`. One coroutine owns the state and runs a pure `step(machine, event, backoff)`; Ktor sits behind an internal transport seam on a client derived from the caller's, closed when the scope ends. Only a 401 handshake, six client-fault close codes and unnamed errors stop reconnection (Burak's D7/D12: 403 and 404 are retried). `:realtime:testing` ships `FakeRealtimeConnection`. `iosMain` depends on `ktor-client-darwin` to read the `NSError` behind a failure (approved). Verified on both engines against a local server and in the sample on the emulator and simulator; not on physical phones. The same release carries a catalog bump that was in the working tree on 2026-12-20 and that Burak asked to keep and fix for (Kotlin 2.5.0, AGP 9.6.0-rc01, Compose Multiplatform 1.13.0, Ktor 3.6.3, AppState 1.0.0-alpha05, Haze 2.3.0 and others): `compileSdk` is now 37.1 (`projectCompileSdkMinorVersion`), `:state` / `:navigation` / the sample use AppState's `store[key]` operators, and `GlassSurface` uses `haze-blur` (new catalog entry, approved). Also in 0.8.0 (change `text-field-state`): `components`' `TextField` takes a hoisted `TextFieldState` instead of `value` / `onValueChange` (**breaking**), on Compose's state-based `BasicTextField`; password mode is `BasicSecureTextField` with the platform's masking. In an MVI screen the state holder owns the `TextFieldState` and the Transform block reads its `text`.

---

## Tech stack

| Area | Choice |
|---|---|
| Targets | Android (minSdk 26) and iOS (`iosArm64`, `iosSimulatorArm64`). No desktop, no web, no `iosX64`. |
| Build | Kotlin 2.5, Gradle 9, AGP 9 (`com.android.kotlin.multiplatform.library` for KMP modules), version catalog, convention plugins in `build-logic/` |
| UI | Compose Multiplatform. Material 3 is opt-in per module and never used by `design-tokens`. |
| App state | AndroidX AppState: StateStore for shared state, Transform for screen state. Alpha, used on purpose. |
| Navigation | Navigation 3 (`NavKey`, `NavBackStack`, `NavDisplay`), wrapped by the `navigation` modules |
| Networking | Ktor client (OkHttp on Android, Darwin on iOS), kotlinx.serialization |
| Realtime | Ktor client WebSockets from `ktor-client-core`; binary frames carry kotlinx-io `ByteString` (`kotlinx-io-bytestring`, `api` of `:realtime`) |
| Local storage | DataStore for preferences, Android Keystore and iOS Keychain for secrets, Room 3 for databases |
| Blur | Haze 2.x (`haze` and `haze-blur`), wrapped by `:components`' glass surface; never exposed |
| Screenshot tests | Roborazzi 1.82.x on the iOS simulator (`roborazzi-compose-ios`), test-only, through the `screenshot` convention |
| Paging | AndroidX Paging (multiplatform `paging-common`, `paging-compose` in `paging-ui`) |
| DI | No DI framework in 0.1 (decided in add-navigation D10): SDK modules expose constructors and factory functions and no DI types; the sample passes its few app-lifetime objects explicitly. Metro is the candidate once the sample's graph outgrows that. |
| Tests | `kotlin.test`, AssertK, Turbine, kotlinx-coroutines-test, Ktor `MockEngine`, Compose `ui-test` |
| Lint / format | ktlint and detekt through convention plugins. Gates, but not part of `check`. |
| API docs | Dokka 2.3.x through the publish convention; `dokkaGenerate` on the root, local only |
| Dates | kotlinx-datetime 0.9.x is in the catalog for apps that take their catalog from bksd (the water app). No SDK module uses it. |
| Foldables | androidx.window 1.5.x is in the catalog for apps that take their catalog from bksd (the water app). No SDK module uses it. |
| Coverage | Kover, on demand |
| API stability | Explicit API mode and committed ABI dumps |

Versions live only in `gradle/libs.versions.toml`. Add a dependency in the change that first needs it, and ask before adding one that isn't in this table.

---

## Naming

| Thing | Convention | Example |
|---|---|---|
| Maven group | `com.bksd`, set once in `gradle.properties` | `com.bksd` |
| Artifact ID | `bksd-` plus the project path with `:` replaced by `-` | `:store:prefs` → `bksd-store-prefs` |
| Package root | `com.bksd.` plus the project path with `:` and `-` replaced by `.` | `:paging-ui` → `com.bksd.paging.ui` |
| Type names | No `Bksd` prefix. The package is the namespace. | `com.bksd.navigation.Route` |
| Convention plugin IDs | `com.bksd.convention.<name>` | `com.bksd.convention.kmp.library` |
| Version | One version for every module, from `gradle.properties` | `0.1.0` |

Public type names must not shadow Kotlin or Compose types that consumers import all the time, such as `Result` or `State`.

---

## Modules

```
build-logic/              convention plugins
:foundation               result and error model, dispatchers, logging, connectivity
:foundation:testing       published fakes for foundation (bksd-foundation-testing)
:store:prefs              platform DataStore factory
:store:secure             expect-free secure storage (Keystore, Keychain)
:store:secure:testing     published fake for secure storage (bksd-store-secure-testing)
:store:db                 Room 3 setup helpers
:state                    StateStore keys, DataStore persistence, Transform helpers
:network                  Ktor client factory, auth-token provider, retry, error mapping
:realtime                 gated WebSocket connection with reconnection and state
:realtime:testing         published FakeRealtimeConnection (bksd-realtime-testing)
:paging                   paging source factories
:paging-ui                PagedColumn, load-state rows and list helpers
:design-tokens            color roles, type scale, spacing, shape, motion, theme
:components               token-only UI components
:navigation               Route, Navigator, root trees, deep links, guards
:navigation:testing       published FakeNavigator (bksd-navigation-testing)
:navigation-ui            NavHost, sheet/dialog overlay routes, TabBar, transitions
:permissions              runtime permission status, requests, settings
:permissions:testing      published FakePermissionState (bksd-permissions-testing)
:notifications            local notifications, deep-link taps, push payload seam
:haptics                  named touch effects and a soft hum (vibrator, feedback generators)
:haptics:testing          published FakeHaptics (bksd-haptics-testing)
:monetization             store abstraction, entitlements, Play Billing and StoreKit adapters
:monetization:testing     published FakeStore (bksd-monetization-testing)
:bom                      version alignment
:sample:composeApp        KMP library with the sample's App(), wiring and screens
:sample:androidApp        thin Android shell
sample/iosApp/            thin SwiftUI shell
```

Dependency rules:

- `foundation` depends on no other bksd module. Every other module may depend on it.
- `state` depends on `store:prefs`. `navigation` depends on `state`. `components` depends on `design-tokens`. `paging-ui` depends on `paging` and `components`. `navigation-ui` depends on `navigation`, `design-tokens` and `components` (floating-tab-bar D1).
- `realtime` depends on `foundation` only. It takes the caller's `HttpClient` and does not depend on `network`.
- No other dependency between SDK modules without asking.
- Nothing depends on `sample`. `sample` may depend on everything.
- Every `-testing` artifact is a nested project named `testing`. The `kmp.library` convention gives each one the Gradle group `com.bksd.<parent path>` so a build that includes bksd can tell them apart; the `publish` convention pins published groups to `com.bksd`. Keep both when adding a fake.
- `network`, `realtime`, `store:*` and `paging` expose `suspend` functions and `Flow`, and do not apply the Compose compiler.

Don't create a new module without asking.

---

## Project decisions

### Coding standard

Burak's standard for bksd and every app built on it (stated 2026-12-03): **Clean architecture, DRY, SOLID**, and **MVI** for mobile UI where AppState allows it.

- Dependencies point inward: contracts and rules do not know their implementations or the UI. In an SDK module that means public interfaces and models with internal platform adapters behind them; in an app it means `domain` / `data` / presentation with one composition root.
- One rule lives in one place. Before adding a helper, look for the existing one.
- A type has one reason to change; depend on the narrowest contract that does the job; extend through new types or parameters rather than editing callers.
- SDKs never depend on an application. Code enters an SDK when it would be shared across apps.

### Public API

- Explicit API mode is on in every SDK module. Declarations are `internal` unless a consumer needs them.
- Every change to a public declaration is planned in the **Public API** section of the change's `design.md` before it is written.
- ABI dumps are committed. A change that alters them says so in its proposal, and marks it **BREAKING** when a published signature changes or disappears.
- Until 0.1 is tagged, breaking changes are allowed but still marked.

### State

- Shared app state lives in StateStore keys in `:state`: session, theme mode, locale, onboarding completed, pending deep link.
- Persisted keys are synced by `:state` itself (restore once, never writing; then write each change) on the DataStore instance that `:store:prefs` creates, in the JSON map format AppState used. AppState's `statestore-datastore` sync is not used: it can persist a stale default captured before restoration (decided in own-state-persistence).
- Screen state is produced with Transform. UI follows MVI on top of it: intents go to a pure reducer, the reducer's result is the state, and side effects run in the Transform's composable. No ViewModel. The water app (`../mono-water-app`, `water/`) is the reference; the sample's older screens that use plain Compose state are moved over when they are next touched.
- AppState is alpha. Read its current API reference before writing code against it, and never write its signatures from memory.

### Navigation

- App roots are onboarding, auth and main. The active root is derived from the session key in `:state`.
- The main root is tab-based. Each tab keeps its own saved back stack. Back returns to the start tab, then exits.
- One `handleDeepLink(uri)` entry point serves Android intents, iOS URLs and notification taps. A link that arrives while logged out is stored and replayed after login.
- Dialogs and bottom sheets are routes, not local booleans.
- Not in 0.1: browser history, adaptive list-detail panes, dynamic feature modules.

### Design system

- `design-tokens` defines the token contract and a theme mechanism. An app supplies its own theme.
- `components` reads only tokens: no hardcoded colors, sizes or durations, and no Material theme lookups.
- The sample app ships two throwaway themes to prove theming works.
- Every parameter of every restartable composable is inferred stable (gate: `checkComposeStability`). Own types get `@Stable`/`@Immutable` at the source; Compose-compiled external types get a bksd `@Stable` wrapper (the stability config cannot override their runtime-inferred stability); other external types go in `build-logic/convention/compose-stability.conf` after checking their source meets the contract. Decided in add-store-db D9.

### Scope

- A feature enters an SDK only when the sample flow needs it: onboarding → login (fake auth) → tabs with Home (paged list → detail) and Settings (theme toggle) → a deep link straight to a detail screen.
- No analytics, crash reporting or backend-specific code in SDK modules.

---

## Testing

| Type | Where | What's real | Runs on |
|---|---|---|---|
| Unit | `commonTest` of the module | Pure logic. Fakes for collaborators. No I/O. | Android host + iOS simulator |
| Integration | `commonTest` of the module | Ktor client with `MockEngine`, DataStore and Room on temporary files | Android host + iOS simulator |
| UI | `commonTest`, classes named `*UiTest` | Components and navigation hosts through `runComposeUiTest` | iOS simulator |

- Fakes, not mocks. No MockK or Mockito.
- Every public declaration has at least one test.
- Fakes that consumers need ship in a `-testing` artifact of the module.
- A test is done when it is green on Android host and iOS simulator.

### Commands

| Command | What it does |
|---|---|
| `./gradlew :sample:androidApp:assembleDebug` | Build the sample Android app |
| `./gradlew testAndroidHostTest` | Tests on the host JVM, all modules |
| `./gradlew iosSimulatorArm64Test` | Tests on the iOS simulator, all modules |
| `./gradlew :sample:composeApp:linkDebugFrameworkIosSimulatorArm64` | Link the sample iOS framework |
| `./gradlew publishToMavenLocal` | Publish every SDK module to Maven local |
| `./gradlew checkLegacyAbi` | Check the current ABI against the committed dumps. A gate. |
| `./gradlew verifyRoborazziIosSimulatorArm64` | Compare screenshots with the baselines in `<module>/src/screenshots`. A gate. Re-record a deliberate change with `recordRoborazziIosSimulatorArm64` and commit the images. |
| `./gradlew checkComposeStability` | Fail when a restartable composable has a parameter the Compose compiler does not infer stable (full, non-incremental compile). A gate. |
| `./gradlew updateLegacyAbi` | Regenerate the committed ABI dumps after an intended API change |
| `./gradlew ktlintCheck` / `ktlintFormat` | Check or fix formatting. `ktlintCheck` is a gate. |
| `./gradlew detekt` | Static analysis. A gate. |
| `./gradlew dokkaGenerate` | Build the API reference site into `build/dokka/html`. Not a gate. |
| `openspec schema validate careful-planning` | Validate the planning schema |
| `openspec validate --strict` | Validate changes and specs |

The ABI reference dumps live in each module's `api/` directory (`<name>.klib.api` for iOS, `android/<name>.api` for Android). `checkLegacyAbi` and `updateLegacyAbi` delegate to `checkKotlinAbi` and `updateKotlinAbi`; both spellings work.

**The gates:** `:sample:androidApp:assembleDebug`, `testAndroidHostTest`, `iosSimulatorArm64Test`, the sample iOS framework link, the ABI check, `checkComposeStability`, `verifyRoborazziIosSimulatorArm64`, `ktlintCheck` and `detekt` must all pass before a commit. Releases also run `checkBomCoverage`.

---

## OpenSpec workflow

- Every change after M0 goes through OpenSpec with the `careful-planning` schema: decisions → proposal → specs → design → tasks.
- `decisions.md` is written only by the `careful-planning` skill, after the user confirms the interview summary.
- One capability per SDK module: `build-logic`, `foundation`, `store`, `state`, `network`, `paging`, `paging-ui`, `design-tokens`, `components`, `navigation`, `realtime`.
- Archiving the change is part of done.

---

## Git workflow

- Commit as soon as a logical chunk of work is done and all gates pass. One logical change per commit.
- Never commit when a gate fails or hasn't been run.
- Conventional Commits with the module as scope: `feat(navigation): ...`, `fix(network): ...`, `build: ...`, `docs(openspec): ...`.
- Commit locally only. **Never push.** The user pushes.
- Never amend or rewrite existing commits, never skip hooks, never commit `local.properties` or other secrets.

---

## Decision rules

- **Never assume a decision the user hasn't made.** If something isn't specified here, in a spec or in `docs/plan.md`, ask.
- Ask before adding a dependency, a module, a target or a published artifact.
- If you think a different approach would be better than a decision in this file, propose it with the trade-off, then keep following the decision until the user changes it.
- Never write the API of an alpha library from memory. Look it up, and record the version you read.
- If a skill's example conflicts with this file, follow this file and mention the conflict.

---

## Open items

Ask before building anything that depends on these:

- A remote repository for releases. Maven Central is the candidate (needs the `bksd.com` domain, or the `io.github.burakkarabekir` group, plus signing).

---

## Skill map

| Skill | Use it when |
|---|---|
| `careful-planning` | Planning a change, before any proposal or spec is written |
| `bksd-module-structure` | Adding a module, convention plugins, `build-logic`, the version catalog, adding a dependency |
| `bksd-public-api` | Adding or changing anything public, ABI dumps, deprecation, publishing |
| `bksd-state` | StateStore keys, persistence, producing screen state with Transform |
| `bksd-navigation` | Routes, the Navigator, root trees, deep links, results, the navigation host |
| `bksd-components` | Design tokens, any composable in `components`, previews, accessibility |
| `bksd-error-handling` | The result and error model, safe call helpers, mapping errors |
| `bksd-testing` | Any test: unit, integration with `MockEngine`, Compose UI tests |
| `openspec-*` | Proposing, applying, archiving or exploring an OpenSpec change |
