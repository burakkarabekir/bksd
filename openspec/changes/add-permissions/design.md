# Design

## Modules

- `permissions/` — package `com.bksd.permissions`, cmp.library + publish + ktlint + detekt + kover. androidMain: `implementation(androidx-activity-compose)`; commonMain: `implementation(jetbrains-lifecycle-runtime-compose)`.
- `permissions/testing/` — package `com.bksd.permissions.testing`, cmp.library + publish…; `api(projects.permissions)`.

## Public API

```kotlin
@Immutable public sealed interface Permission {
    public data object Notifications : Permission
    public data object Camera : Permission
}

@Immutable public sealed interface PermissionStatus {
    public data object Granted : PermissionStatus
    public data class NotGranted(val canRequest: Boolean) : PermissionStatus
}

@Stable public interface PermissionState {
    public val permission: Permission
    public val status: PermissionStatus
    public fun request()
    public fun openSettings()
}

@Composable
public fun rememberPermissionState(
    permission: Permission,
    onResult: (PermissionStatus) -> Unit = {},
): PermissionState   // expect/actual
```

## Mapping rules (internal, commonMain, unit-tested on both platforms)

```kotlin
internal fun androidStatus(granted: Boolean, requestedBefore: Boolean, showRationale: Boolean): PermissionStatus
// granted → Granted; else NotGranted(canRequest = !requestedBefore || showRationale)

internal enum class IosAuthorization { NotDetermined, Denied, Restricted, Authorized, Provisional, Ephemeral }
internal fun iosStatus(authorization: IosAuthorization): PermissionStatus
```

## Android

- Manifest names: Notifications → `POST_NOTIFICATIONS` (API ≥ 33), Camera → `CAMERA`. The module's manifest declares nothing; apps declare what they use (the sample does).
- `AndroidPermissionState(permission, activity, launcher)` keeps `status` in `mutableStateOf`; `refresh()` computes it: below API 33 notifications map to `Granted` when `NotificationManager.areNotificationsEnabled()` else `NotGranted(false)`; otherwise `checkSelfPermission` + `RequestHistory` (SharedPreferences `bksd_permissions`, key = manifest name) + `activity.shouldShowRequestPermissionRationale`.
- `request()`: no-op when `Granted` or `NotGranted(false)`; else records the request and launches `ActivityResultContracts.RequestPermission`; the result triggers `refresh()` and `onResult(status)`.
- `openSettings()`: `Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:<pkg>")` with `FLAG_ACTIVITY_NEW_TASK`.
- `rememberPermissionState` (androidMain): `LocalActivity.current` (required), `rememberLauncherForActivityResult`, `LifecycleResumeEffect { state.refresh() }`.

## iOS

- Camera: `AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)`; request with `requestAccessForMediaType`.
- Notifications: `UNUserNotificationCenter.currentNotificationCenter().getNotificationSettingsWithCompletionHandler`; request with `requestAuthorizationWithOptions(alert | sound | badge)`.
- Completion handlers arrive off the main thread; results are applied on the main dispatcher before updating state and calling `onResult`.
- `openSettings()`: `UIApplication.sharedApplication.openURL(NSURL(string = UIApplicationOpenSettingsURLString), options = emptyMap(), completionHandler = null)`.
- `LifecycleResumeEffect` refreshes on resume (CMP maps app activation to resume).

## Testing

- `PermissionStatusTest` (commonTest; host + iOS): every branch of `androidStatus` and `iosStatus`.
- `FakePermissionStateTest`.
- Emulator (Android 16): camera — never asked → requestable; allow via the system dialog → granted; `pm revoke` + deny twice → not requestable; open settings, grant, return → granted. Notifications — same on API 36.
- iOS simulator: launch and read statuses (prompts need taps; verified when simulator access is granted).
