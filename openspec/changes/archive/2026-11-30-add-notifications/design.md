# Design

## Module

`notifications/` — package `com.bksd.notifications`, kmp.library + publish + ktlint + detekt + kover (no Compose). `api(projects.foundation)`. Android manifest (`src/androidMain/AndroidManifest.xml`) declares the non-exported `ScheduledNotificationReceiver`.

## Public API

```kotlin

public data class LocalNotification(val id: String, val title: String, val body: String, val deepLink: String? = null)

public sealed interface NotificationFault : Fault {
    public data object NotPermitted : NotificationFault
    public data class Unavailable(val message: String?) : NotificationFault
}

public interface Notifier {
    public suspend fun show(notification: LocalNotification): Outcome<Unit, NotificationFault>
    public suspend fun schedule(notification: LocalNotification, after: Duration): Outcome<Unit, NotificationFault>
    public fun cancel(id: String)
}

public object PushPayload { public const val TITLE = "title"; BODY = "body"; DEEP_LINK = "deep_link"; ID = "id" }
public fun pushNotification(data: Map<String, String>): LocalNotification?   // id defaults to "push:" + hash of title/body/link

// androidMain
public data class NotificationChannelSpec(val id: String, val name: String)
public fun notifier(context: Context, channel: NotificationChannelSpec, smallIcon: Int): Notifier

// iosMain
public fun notifier(): Notifier
public fun installNotificationHandling(onDeepLink: (String) -> Unit)
```

## Android

- `AndroidNotifier`: creates the channel (idempotent, `IMPORTANCE_DEFAULT`) on first use; `show` checks `NotificationManager.areNotificationsEnabled()` and, on API ≥ 33, `POST_NOTIFICATIONS` → `NotPermitted`; builds `Notification.Builder(context, channel.id)` with small icon, title, body, `setAutoCancel(true)`, and a content `PendingIntent.getActivity` for `Intent(ACTION_VIEW, link).setPackage(pkg)` (or the launch intent without a link), `FLAG_IMMUTABLE | FLAG_UPDATE_CURRENT`; notification int id = `id.hashCode()`.
- `schedule`: same permission check; stores the notification's fields in an intent to `ScheduledNotificationReceiver` (`PendingIntent.getBroadcast`, request code = id hash, `FLAG_IMMUTABLE | FLAG_UPDATE_CURRENT`) and `AlarmManager.setAndAllowWhileIdle(ELAPSED_REALTIME_WAKEUP, now + after)`. The receiver rebuilds the notification from the extras; channel id and icon travel in the extras too, so the receiver needs no app wiring.
- `cancel`: cancels the alarm's pending intent and the shown notification.

## iOS

- `IosNotifier`: checks authorization (`getNotificationSettings`) → `NotPermitted` unless authorized/provisional/ephemeral; `UNMutableNotificationContent` (title, body, `userInfo = {deep_link}`), `UNTimeIntervalNotificationTrigger(max(after, 1s))` for `schedule`, nil trigger for `show`; `addNotificationRequest` completion error → `Unavailable(message)`; `cancel` removes pending and delivered requests with the id.
- `installNotificationHandling(onDeepLink)`: a retained `NotificationDelegate : NSObject, UNUserNotificationCenterDelegateProtocol` set as the center's delegate; `willPresentNotification` → banner + sound + list; `didReceiveNotificationResponse` → `userInfo["deep_link"]` → main thread `onDeepLink`.

## Testing

- `PushPayloadTest` (commonTest; host + iOS): full payload converts; missing title/body → null; id from payload or derived stably.
- Emulator: permission denied → `NotPermitted` path shown in the sample; with permission, "Send test notification" then background the app → the notification appears ~5 s later; tapping it opens product detail; a cold-start tap (app killed) also lands on the detail.
- iOS: builds and installs the delegate; posting/tapping needs simulator access (permission prompt) and is reported as unverified if unavailable.
