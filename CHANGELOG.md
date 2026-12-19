# Changelog

## 0.8.0 — 2026-12-20

### Added

- **realtime** (new module, `bksd-realtime`): `realtimeConnection(httpClient, url, gate, scope, headers, backoff, incomingCapacity, onIncomingOverflow, …)` returns a `RealtimeConnection` that is open while the app's `gate: Flow<Boolean>` is `true`. `state` is `Idle`, `Connecting(attempt)`, `Connected`, `Waiting(retryIn, cause)` or `Failed(fault)`; `incoming` carries `RealtimeFrame.Text` and `RealtimeFrame.Binary` (kotlinx-io `ByteString`); `send` returns `Outcome` with `RealtimeFault`; `retryNow()` skips a wait or leaves `Failed`. Reconnection uses `exponentialBackoff()` (2 s doubling to 30 s, up to 20% shorter at random) or any `BackoffPolicy`. Headers are asked for before every attempt. A handshake answered 401, a server close with code 1002, 1003, 1007, 1008, 1009 or 1010, and unnamed errors are not retried; everything else is. The caller's `HttpClient` is used through a derived client, is never closed, and needs no WebSockets plugin; a retry plugin on it does not repeat the handshake. Depends on `foundation` only.
- **realtime**: `bksd-realtime-testing` ships `FakeRealtimeConnection` (`setState`, `receive`, `sent`, `sendFault`, `retryNowCalls`).
- **Sample**: a Realtime screen in Settings, against `wss://echo.websocket.org` by default, built as state, actions and one Transform block (`RealtimeDemo`), which also owns the screen's two `TextFieldState`s.
- **Build**: `kotlinx-io-bytestring` 0.9.3 and `haze-blur` 2.3.0 in the version catalog.

### Changed

- **Build**: Gradle 9.9.3, Kotlin 2.5.0, AGP 9.6.0-rc01, Compose Multiplatform 1.13.0, Ktor 3.6.3, AppState 1.0.0-alpha05, Haze 2.3.0, AndroidX Activity 1.13.1, SavedState 1.6.0-rc01, Play Billing 9.2.1, okio 3.18.2, kotlinx-datetime 0.9.0, detekt 2.0.0-alpha.8, ktlint Gradle 15.0.1, Dokka 2.3.1, Roborazzi 1.82.0. `compileSdk` is 37.1, which Compose 1.13 and Haze 2.3 require: **apps that use bksd must compile against API 37.1 or later**.
- **state**, **navigation**: AppState 1.0.0-alpha05 replaced `StateStore.getState(key)` / `setState(key, value)` with `store[key]` / `store[key] = value`. bksd's own functions are unchanged, but **apps that call the store directly must change those calls**.
- **components**: **BREAKING** `TextField(value, onValueChange, …)` is replaced by `TextField(state: TextFieldState, …)`, built on Compose's state-based `BasicTextField`; the value-based one is deprecated in Compose 1.13. The other parameters are unchanged. To migrate, hold a `TextFieldState` (`rememberTextFieldState()` in a composable, or a `TextFieldState()` property in a state holder), pass it as `state`, read `state.text`, and change it with `setTextAndPlaceCursorAtEnd` or `clearText`. `password = true` now uses `BasicSecureTextField`: copy and cut are blocked, a password keyboard is requested, the field is always single-line, and on Android the last typed character shows briefly when the device's "Show passwords" setting is on (on iOS everything stays hidden).
- **components**: `GlassSurface` blurs through Haze 2's `haze-blur`. Same API and look; the blur is marginally softer, and one screenshot baseline (`own_glass_over_content`) was recorded again.
- **Build**: the Android ABI dumps of `components`, `navigation-ui` and `paging-ui` no longer list compiler-generated `ComposableSingletons` classes (Kotlin 2.5 leaves them out). No declared API changed.

### Verified

- Unit tests on the Android host and the iOS simulator: the state machine against every event, back-off and jitter bounds, gate edges, `send` in every state, buffer overflow in each mode, and that no header, frame text or URL query is logged.
- Android host, real OkHttp engine against a local server: 401 is `Unauthorized`; 403 and 503 are `Rejected` and retried; a closed port and a socket dropped without a close frame are `NoConnection`; server closes with 1008 (`Failed`), 4001 and 1000 (`Waiting`) arrive with their reason; text and binary echo; headers arrive; a client with a retry plugin makes one request per attempt; closing the gate sends a normal close; the caller's client still answers after the connection's scope ends.
- iOS simulator, real Darwin engine against a local server (a scratch run, not a committed test): the same results as on Android for every case above, 404 included, and a 1 s ping interval set on the caller's client produced pings on the derived client's connection.
- The sample by hand: on the Android emulator, connect, text and binary echo, growing waits with the network off, reconnect when it returned, idle on closing the gate; on the iOS simulator, connect, text and binary echo, gate close and reopen.

### Known limitations

- A handshake refused with 403 or 404 is retried for as long as the gate is open, every 24 to 30 s at the cap. The app sees `Waiting(cause = Rejected)` and can close its gate.
- No pings by default. Without them a silently dead socket is only noticed when a send fails. The README shows the two settings; `:network`'s `httpClient` has no hook for OkHttp's `pingInterval`, so on Android the realtime client is built by the app.
- A missed ping is `Timeout` on Android and `Closed(1011)` or `NoConnection` on iOS. Both are retried.
- Not checked: any physical phone, a real server's close codes (only the local test server's), and the network going away on the iOS simulator, which shares the Mac's network.
- An error the module cannot name is `Unknown` and stops reconnection until `retryNow()` or a gate change.

## 0.7.0 — 2026-12-03

### Added

- **notifications**: action buttons. `LocalNotification(…, actions = listOf(NotificationAction(id, title)))`, and `onNotificationAction { notificationId, actionId -> }` sets the app-wide handler, which runs in the background when a button is tapped; the notification is then dismissed. Set the handler at process start (Android `Application.onCreate`, iOS launch) so it works when the app was not running.

### Changed

- **notifications**: `LocalNotification` gained the `actions` parameter. Source compatible; **BREAKING** for binaries built against 0.6.0.
- **Build**: every `-testing` project has its own Gradle group, so a build that includes bksd can use several fakes. Published coordinates are unchanged; the fakes' iOS library names changed from `com.bksd:testing` to `com.bksd.<parent>:testing`.

### Known limitations

- Action buttons were exercised on the Android emulator only. iOS compiles and links; delivery of a tapped action there is not verified.
- Scheduled notifications are lost when an Android phone restarts, until the app schedules again.

## 0.6.0 — 2026-12-03

### Added

- **haptics** (new module, `bksd-haptics`): `Haptics` with `play(HapticEffect.Tick | SoftTap | FirmTap)`, `startHum()` / `stopHum()` and `supportsHum`; `haptics(context)` on Android and `haptics()` on iOS. No Compose dependency. The module's Android manifest declares `VIBRATE`, so apps need no setup. `bksd-haptics-testing` ships `FakeHaptics`.
- **Sample**: haptics rows on the Diagnostics screen.
- **Build**: kotlinx-datetime 0.8.0 in the version catalog for apps that take their catalog from bksd.

### Known limitations

- How the effects feel has not been checked on physical phones; the emulator and simulator only show that the calls are made. The iOS simulator reports the hum as unsupported.
- On iOS the hum ends by itself after 30 seconds; Core Haptics has no endless event.
- Phones that cannot vibrate softly (no amplitude control on Android) get no hum.

## 0.5.1 — 2026-12-02

### Changed

- **components**: `GlassSurface` takes `glass: GlassTokens = Tokens.glass`, so one surface can use its own tint, blur radius and rim colours while the rest of the screen stays on the theme. Source compatible; the compiled signature changed (**BREAKING** for binaries built against 0.5.0).

## 0.5.0 — 2026-12-02

No SDK API or behavior change.

### Added

- **Build**: `./gradlew dokkaGenerate` builds an API reference site for every module into `build/dokka/html` (Dokka 2.3.0). Not hosted.

### Changed

- **Build**: `ktlintCheck` and `detekt` are gates. Every module was reformatted to pass.

## 0.4.0 — 2026-12-01

Additive against 0.3.0.

### Added

- **Monetization**: StoreKit 2 on iOS through `appStore(bridge)`. bksd defines `StoreKit2Bridge` and ships its Swift implementation as source (`monetization/swift/BksdStoreKit2Bridge.swift`) to copy into the app. `appStore()` stays on StoreKit 1.
- **Notifications**: `PushMessaging` keeps the push registration (`PushRegistration`) and shows incoming data messages; `registerWithApns()` and `onApnsToken()` on iOS. No push SDK in bksd: Android apps forward their Firebase service.
- **Sample**: a Diagnostics screen with the push registration, a simulated push message and a secure-storage round trip.

### Not verified

- A real purchase through StoreKit 2 (needs a sandbox account or StoreKit configuration), a delivered APNs or FCM push (needs the Push Notifications capability and a Firebase project), and secure storage on physical phones (run the Diagnostics check there).

## 0.3.0 — 2026-12-01

Additive against 0.2.x.

### Added

- **Navigation**: shared elements between screens. Tag content on two screens with `Modifier.sharedElement(key)` (same content) or `Modifier.sharedBounds(key)` (a container whose content differs) and it moves between them on a push or pop.
- **Paging**: `PagedColumn` fades between its loading, error, empty and list states.
- **Build**: screenshot tests for the controls, the glass surface, the top bar and the tab bar (Roborazzi on the iOS simulator), verified against committed baselines as a gate.

## 0.2.2 — 2026-12-01

No SDK API or behavior change.

### Removed

- **Breaking for consumers**: bksd is no longer published to GitHub Packages, and the packages there (0.1.0, 0.2.0) are deleted. Build from source with `./gradlew publishToMavenLocal` and resolve from `mavenLocal()`. 0.2.1 was tagged but never published.

### Fixed

- **Sample**: the tab bar is hidden on the component catalog, which applies its own theme.

### Verified

- iOS edge-swipe back (simulator); the Android sample with animations removed (emulator). Still not verified: reduced motion on iOS, blur cost on low-end Android, the fallback below Android 12, physical devices.

## 0.2.1 — 2026-12-01

### Added

- **Components**: `LoadingIndicator`, and platform-styled loading everywhere: the iOS system-style spinner on iOS, the arc on Android (`LocalLoadingIndicatorStyle` forces one style).

## 0.2.0 — 2026-12-01

UI and motion: spring tokens, a glass material, floating bars that react to scrolling, and animated controls and navigation. Breaking against 0.1.0.

### Added

- MIT license; published POMs declare it.
- **Design tokens**: spring motion tokens (`MotionSpring`; fast/default/slow springs for spatial movement and for effects), reduced motion (`ProvideTheme(reduceMotion = …)`, `Tokens.reduceMotion`, `systemReduceMotion()`); glass tokens (`GlassTokens`: tint, blur radius, rim).
- **Components**: `GlassSurface` blurring a backdrop marked with `Modifier.glassBackdrop`; `Screen` draws content under its bars, has a `bottomBar` slot and handles system-bar insets; `BarScrollState` for bars that react to scrolling; glass `TopBar` that covers the status bar, fades in on scroll and can collapse a large title; `PullToRefreshBox(indicatorPadding)`. Controls animate: button press and colors, sliding segmented selection, text field focus and error, snackbar, page indicator.
- **Navigation**: floating glass `TabBar` with icons, a sliding selection capsule, optional accessory and trailing action, and minimize-on-scroll. Spring screen transitions, a back-gesture preview, fading tab switches, spring sheets.

### Fixed

- System back with a sheet open dismisses the sheet instead of leaving the app.

### Changed

- **Breaking**: `MotionTokens` takes six spring parameters; `ProvideTheme` gained `reduceMotion` before `content`; `DesignTokens` takes `glass`; `Screen`'s content takes `PaddingValues`; `TabBar` requires an `icon` lambda.

## 0.1.0 — 2026-11-30

First release: 20 modules plus the BOM, published to GitHub Packages.

### Added

- **Foundation**: `Outcome`/`Fault` with helpers, `FaultException` bridge, `DispatcherProvider`, `Logger` with platform sinks.
- **Storage**: cached DataStore preferences and typed stores; `SecureStorage` (Android Keystore AES-GCM, iOS Keychain); Room 3 builders with the bundled SQLite driver and a `room` convention plugin.
- **State**: `StateStore` with five persisted shared keys, persistence owned by `:state` (restore once without writing, then write changes) and `awaitRestored()`.
- **Design system**: token contract and theming; token-only components including `PullToRefreshBox`, `AlertDialogContent` and templates.
- **Networking and paging**: `httpClient` with auth refresh, retries, timeouts and redacted logging; `safeCall`; offset/cursor pagers; `cachedOffsetPager`; `PagedColumn` with `PagedItems`.
- **Navigation**: routes, root trees driven by session state, per-tab stacks with saved screen state, guards, deep links with replay after login, `NavHost`, dialog and sheet routes, `TabBar`.
- **Permissions**: notifications and camera with one status model, Compose requests and settings recovery.
- **Notifications**: local post/schedule/cancel, taps routed as deep links, push payload seam.
- **Monetization**: store abstraction, entitlements, Play Billing 9.1.0 and StoreKit 1 adapters.
- **Build**: Compose stability gate (`checkComposeStability`), ABI validation, BOM coverage check, tag-triggered publishing to GitHub Packages.

### Known limitations

- Not verified on physical devices: Keystore/Keychain storage (the iOS simulator test runner has no Keychain access), real Play and App Store purchases (need store accounts and configured products), the final iOS deep-link hop after the system's open-URL confirmation, iOS notification taps and permission prompts (simulator interaction was not available).
- `bksd-state` depends on AndroidX AppState 1.0.0-alpha03.
- The iOS store adapter uses StoreKit 1 (deprecated since iOS 18, still supported); StoreKit 2 is Swift-only.
- No server-side purchase validation: client-side entitlements can be tampered with on compromised devices.
- Push notifications are a seam only; no FCM or APNs SDK is bundled.
- GitHub Packages needs a GitHub token with `read:packages` to download, even for public packages; bksd is not on Maven Central.
- The 0.1.0 POMs declare no license; the repository has been MIT-licensed since 2026-11-30 (see `LICENSE`).
