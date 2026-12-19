# bksd

Kotlin Multiplatform SDKs for Android and iOS: design tokens and components, navigation, app state, networking, paging, local storage, permissions, notifications and in-app purchases. Every module targets Android (minSdk 26) and iOS (`iosArm64`, `iosSimulatorArm64`) from common code, and the `sample` app in this repo uses all of them.

Version **0.7.0** — see [CHANGELOG.md](CHANGELOG.md) for what is in it and what is not yet verified.

## Modules

All artifacts use the group `com.bksd`; versions come from the BOM.

| Artifact | What it gives you |
|---|---|
| `bksd-bom` | Versions for every module below |
| `bksd-foundation` | `Outcome<T, E : Fault>` results, `DispatcherProvider`, tag-scoped `Logger` |
| `bksd-foundation-testing` | `TestDispatcherProvider`, `RecordingLogSink` |
| `bksd-store-prefs` | Cached DataStore preferences and typed stores per file |
| `bksd-store-secure` | `SecureStorage` on Android Keystore and the iOS Keychain |
| `bksd-store-secure-testing` | `FakeSecureStorage` |
| `bksd-store-db` | Room 3 builders preconfigured with the bundled SQLite driver |
| `bksd-state` | AppState `StateStore` with persisted shared keys (session, theme, locale, onboarding, pending deep link) |
| `bksd-design-tokens` | The token contract (colors, type, spacing, shapes, spring motion, glass) and theming |
| `bksd-components` | Token-only UI kit: controls, glass surfaces and bars, an overlay screen scaffold, feedback views, snackbar, templates, pull-to-refresh |
| `bksd-network` | Configured Ktor `httpClient` and `safeCall` mapping to `NetworkFault` |
| `bksd-realtime` | A WebSocket connection that opens while a gate is open, reconnects with back-off and reports its state |
| `bksd-realtime-testing` | `FakeRealtimeConnection` |
| `bksd-paging` | Offset/cursor paging sources and a cached offset pager over a local database |
| `bksd-paging-ui` | `PagedColumn` with loading, empty, error and append states |
| `bksd-navigation` | `Route`, `Navigator`, root trees, per-tab stacks, deep links with replay after login |
| `bksd-navigation-testing` | `FakeNavigator` |
| `bksd-navigation-ui` | `NavHost` with spring transitions, dialog and sheet routes, floating `TabBar` |
| `bksd-permissions` | One permission status model and Compose requests |
| `bksd-permissions-testing` | `FakePermissionState` |
| `bksd-notifications` | Local notifications with deep-link taps and background action buttons, push registration and messages (no push SDK) |
| `bksd-haptics` | Named touch effects (tick, soft tap, firm tap) and a soft continuous hum; `bksd-haptics-testing` has a recording fake |
| `bksd-monetization` | Store abstraction, entitlements, Play Billing and StoreKit 1 / StoreKit 2 adapters |
| `bksd-monetization-testing` | `FakeStore` |

## Getting started

bksd is not published to a remote repository. Build it from source: clone this repo, run `./gradlew publishToMavenLocal`, and resolve it from Maven local:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        mavenLocal()
    }
}
```

```kotlin
// shared/build.gradle.kts (Kotlin Multiplatform)
kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project.dependencies.platform("com.bksd:bksd-bom:0.7.0"))
            implementation("com.bksd:bksd-foundation")
            implementation("com.bksd:bksd-navigation-ui")
            implementation("com.bksd:bksd-paging-ui")
        }
    }
}
```

Modules that ship Compose UI expect the Compose Multiplatform and Compose compiler plugins in the consuming module (Kotlin 2.4.20, Compose Multiplatform 1.12.1).

## Usage

### Results and faults

```kotlin
val outcome: Outcome<Product, NetworkFault> = safeCall { client.get("products/1") }
outcome
    .onSuccess { show(it) }
    .onFailure { fault -> if (fault == NetworkFault.NoConnection) showOffline() }
```

### Networking and paging

```kotlin
val client = httpClient(baseUrl = "https://dummyjson.com/")

val products: Flow<PagingData<Product>> =
    offsetPager(pageSize = 20) { offset, limit ->
        safeCall<ProductsResponse> { client.get("products") { parameter("limit", limit); parameter("skip", offset) } }
            .map { OffsetPage(items = it.products, total = it.total) }
    }

@Composable
fun ProductList() {
    val items = remember { products }.collectAsPagedItems()
    PagedColumn(items = items, refreshable = true, key = { it.id }) { product ->
        ListItem(headline = product.title, supportingText = product.description)
    }
}
```

`cachedOffsetPager(pageSize, fetch, cachedCount, writePage, cachedPagingSource)` pages from a Room table filled from the network, so lists work offline; `PagedColumn(onRefreshError = …)` reports refresh failures while cached rows stay visible.

### Realtime

```kotlin
val connection =
    realtimeConnection(
        httpClient = client,
        url = "wss://example.com/socket",
        gate = combine(online, loggedIn, inForeground) { a, b, c -> a && b && c },
        scope = appScope,
        headers = { mapOf("Authorization" to "Bearer ${tokens.current()}") },
    )

connection.state.collect { state -> /* Idle, Connecting, Connected, Waiting, Failed */ }
connection.incoming.collect { frame -> /* RealtimeFrame.Text or RealtimeFrame.Binary */ }
connection.send("hello")
```

The connection is open while `gate` is `true` and closed while it is `false`; the app decides what the gate means (network, login, foreground). It carries frames only: decoding and message types stay in the app. Any `HttpClient` works and it is not closed by the connection; no WebSockets plugin is needed.

- **Reconnecting**: a failed attempt or a dropped connection moves to `Waiting(retryIn, cause)` and tries again after 2 s, doubling up to 30 s, shortened by up to 20% at random. Pass `backoff = exponentialBackoff(…)` or your own `BackoffPolicy` to change that. `retryNow()` skips a wait.
- **Not retried** (`Failed(fault)`): a handshake answered 401 (`Unauthorized`), a server close with code 1002, 1003, 1007, 1008, 1009 or 1010, and errors the module cannot name (`Unknown`, which includes TLS failures). `retryNow()`, or closing and opening the gate, starts again. Every other refused handshake (403, 404, 5xx) is `Rejected` and is retried.
- **Headers** are asked for before every attempt, so a refreshed token is used on the next one.
- **Sending** returns `Outcome`: `NotConnected` unless the state is `Connected`, `SendFailed` when the connection drops during the write. Nothing is queued for later.
- **Incoming frames** wait in a buffer of 100 for a slow observer and then hold the socket back; `incomingCapacity` and `onIncomingOverflow` change that. Frames that arrive while nobody observes are not replayed. Memory is not bounded by this buffer, because the engine's own queue is unlimited.
- **Pings** are off unless you turn them on in the client you pass, and without them a silently dead socket is only noticed when a send fails. On iOS, `install(WebSockets) { pingInterval = 20.seconds }` on that client. On Android, Ktor ignores that setting; set OkHttp's own:

```kotlin
val realtimeClient = HttpClient(OkHttp) { engine { config { pingInterval(20, TimeUnit.SECONDS) } } }
```

  A missed ping shows up as `Timeout` on Android and as `Closed(1011)` or `NoConnection` on iOS; both are retried.
- **Tests**: `FakeRealtimeConnection` from `bksd-realtime-testing` lets a test set the state, push frames and read what was sent.

### Theme, motion and glass

```kotlin
ProvideTheme(theme = myTheme, useDark = isSystemInDarkTheme(), reduceMotion = systemReduceMotion()) {
    val barScroll = rememberBarScrollState(mode = BarScrollMode.ExpandAtTop, collapseDistance = 56.dp)
    Screen(
        modifier = Modifier.barScroll(barScroll),
        topBar = { TopBar(title = "Products", largeTitle = true, scrollState = barScroll) },
    ) { padding ->
        PagedColumn(items = items, contentPadding = padding) { product -> ListItem(headline = product.title) }
    }
}
```

`Screen` draws content under its bars and passes the padding that clears them; bars are glass that blurs the content behind. A theme supplies `GlassTokens` (tint, blur radius, rim) and `MotionTokens` (durations, easings and six springs); animate with `Tokens.motion.defaultSpatial.spec()` for movement and `defaultEffects.spec()` for color and opacity. Loading indicators (`LoadingIndicator`, `LoadingView`, loading buttons, pull-to-refresh) follow the platform — the system-style spinner on iOS, an arc on Android — unless `LocalLoadingIndicatorStyle` provides one style for both. `GlassSurface` is the material on its own; outside a `Screen`, mark what it should blur with `Modifier.glassBackdrop(rememberGlassBackdropState())` and give that content an opaque background. Pass `glass = GlassTokens(…)` to style one surface differently from the theme.

### App state

```kotlin
val stateStore = appStateStore(context, scope)   // Android; appStateStore(scope) on iOS

@Composable
fun App() {
    var restored by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { stateStore.awaitRestored(); restored = true }
    if (!restored) SplashScreen(title = "My app") else Content()
}

stateStore[SessionKey] = Session.LoggedIn(userId = "42")
val theme by stateStore[ThemeModeKey]
```

Shared keys are persisted by `:state` itself (restore once without writing, then write each change).

### Navigation

```kotlin
@Serializable data object Home : Route
@Serializable data class Detail(val id: Int) : Route { override val requiresAuth get() = true }

val routes = routeRegistry {
    route<Home>()
    route<Detail>("myapp://product/{id}") { listOf(Home, it) }
}

@Composable
fun Shell(stateStore: StateStore, inbox: DeepLinkInbox) {
    val navigator = rememberNavigator(routes, stateStore, onboardingStart = Welcome, authStart = Login,
        tabs = persistentListOf(Tab("home", Home), Tab("settings", Settings)), deepLinkInbox = inbox)
    val barScroll = rememberBarScrollState()
    Screen(
        modifier = Modifier.barScroll(barScroll),
        bottomBar = { TabBar(navigator, label = { it.id }, scrollState = barScroll) { tab, tint -> TabIcon(tab, tint) } },
    ) {
        NavHost(navigator, Modifier.fillMaxSize()) {
            entry<Home> { HomeScreen(onOpen = { navigator.navigate(Detail(it)) }) }
            entry<Detail> { DetailScreen(it.id) }
            entry<ConfirmLogout>(metadata = DialogSceneStrategy.dialog()) { /* AlertDialogContent(...) */ }
            entry<About>(metadata = SheetSceneStrategy.sheet()) { /* sheet content */ }
        }
    }
}
```

The tab bar floats over the content as glass and, with a `BarScrollState`, minimizes to the selected tab while the content scrolls down; `accessory` and `trailingAction` add the two extra pieces. Screens inside use `Screen(topBar = …) { padding -> … }` and apply the padding (lists as `contentPadding`). The active root (onboarding → auth → main) follows the onboarding and session keys. Post deep links from platform code with `inbox.post(uri)`; links that arrive while logged out replay after login.

### Permissions

```kotlin
val camera = rememberPermissionState(Permission.Camera)
when (val status = camera.status) {
    PermissionStatus.Granted -> CameraPreview()
    is PermissionStatus.NotGranted ->
        Button(text = "Allow camera", onClick = { if (status.canRequest) camera.request() else camera.openSettings() })
}
```

### Notifications

```kotlin
val notifier = notifier(context, NotificationChannelSpec(id = "updates", name = "Updates"), R.drawable.ic_notification) // Android
val notifier = notifier()                                                                                             // iOS

notifier.schedule(LocalNotification(id = "reminder", title = "Back in stock", body = "Tap to see it", deepLink = "myapp://product/5"), after = 5.seconds)
```

On iOS call `installNotificationHandling { uri -> inbox.post(uri) }` once at startup.

Push needs no SDK in bksd. `PushMessaging` keeps the registration and shows incoming data messages (keys `title`, `body`, `deep_link`, `id`):

```kotlin
val push = PushMessaging(notifier)
push.registration.collect { if (it is PushRegistration.Registered) backend.register(it.token) }
```

Android: add Firebase Messaging to your app and forward its service.

```kotlin
class AppMessagingService : FirebaseMessagingService() {
    override fun onNewToken(token: String) = push.onNewToken(token)

    override fun onMessageReceived(message: RemoteMessage) {
        scope.launch { push.onMessage(message.data) }
    }
}
```

iOS: enable the Push Notifications capability, call `push.registerWithApns()` at startup and forward the app delegate's callbacks. APNs alerts are shown by the system; send `deep_link` as a top-level custom key.

```swift
func application(_ application: UIApplication, didRegisterForRemoteNotificationsWithDeviceToken deviceToken: Data) {
    MainViewControllerKt.onApnsToken(deviceToken: deviceToken)   // calls push.onApnsToken(deviceToken)
}

func application(_ application: UIApplication, didFailToRegisterForRemoteNotificationsWithError error: Error) {
    MainViewControllerKt.onApnsRegistrationFailed(message: error.localizedDescription)   // calls push.onRegistrationFailed
}
```

### Monetization

```kotlin
val store = playStore(context, currentActivity = { activityTracker.resumed })   // Android; appStore() on iOS
val entitlements = Entitlements(store, grants = mapOf("premium_lifetime" to "premium"))

entitlements.refresh()
entitlements.purchase(product)
val isPremium = "premium" in entitlements.active.value
```

StoreKit 2 on iOS (iOS 15+): copy `monetization/swift/BksdStoreKit2Bridge.swift` into your Xcode target, change its `import` and type aliases to your Kotlin framework's names, and create the store with it. `appStore()` without a bridge uses StoreKit 1.

```kotlin
fun MainViewController(bridge: StoreKit2Bridge): UIViewController {
    val store = appStore(bridge)
    // ...
}
```

```swift
MainViewControllerKt.MainViewController(bridge: BksdStoreKit2Bridge())
```

## Platform setup

- **Android manifest**: declare the permissions you request (`CAMERA`, `POST_NOTIFICATIONS`, `INTERNET`), and a `VIEW` intent filter for your deep-link scheme on a `singleTop` launch activity; post `intent.data` to your `DeepLinkInbox` from `onCreate` and `onNewIntent`. Notification taps reuse that intent filter.
- **iOS Info.plist**: `NSCameraUsageDescription` when requesting the camera; `CFBundleURLTypes` for your scheme; call your Kotlin deep-link entry point from SwiftUI's `onOpenURL`.
- **Room**: apply KSP and the Room 3 Gradle plugin in the module that declares your `@Database`; DAOs returning `PagingSource` need `@DaoReturnTypeConverters(PagingSourceDaoReturnTypeConverter::class)` from `room3-paging`.

## Developing bksd

- `AGENTS.md`: project rules, decisions and current state. `CLAUDE.md` imports it.
- `openspec/`: the `careful-planning` schema, living specs (`openspec/specs/`) and archived changes, one per module.
- Gates before every commit: `./gradlew :sample:androidApp:assembleDebug testAndroidHostTest iosSimulatorArm64Test :sample:composeApp:linkDebugFrameworkIosSimulatorArm64 checkLegacyAbi checkComposeStability verifyRoborazziIosSimulatorArm64 ktlintCheck detekt`, plus `checkBomCoverage` for releases.
- Releasing: set `version` in `gradle.properties`, run the gates with `checkBomCoverage`, commit, and tag `v<version>`. Tags mark the source of a release; nothing is uploaded.
- API reference: `./gradlew dokkaGenerate` writes a site for every module to `build/dokka/html`; open `index.html`. `./gradlew ktlintFormat` fixes formatting.
- `docs/plan.md`: the plan the repo started from.

## License

bksd is released under the [MIT License](LICENSE).
