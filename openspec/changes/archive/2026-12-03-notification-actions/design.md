# Design

## Public API

Common (`com.bksd.notifications`):

```kotlin
/** A button on a notification. Tapping it calls the app's [NotificationActionHandler] in the background. */
public data class NotificationAction(public val id: String, public val title: String)

public data class LocalNotification(
    public val id: String,
    public val title: String,
    public val body: String,
    public val deepLink: String? = null,
    public val actions: List<NotificationAction> = emptyList(),   // new
)

/** Receives taps on notification action buttons. */
public fun interface NotificationActionHandler {
    public suspend fun onAction(notificationId: String, actionId: String)
}

/**
 * Sets the app's action handler. Call it at process start (Android: `Application.onCreate`;
 * iOS: at launch, with `installNotificationHandling`), so actions work when the app was not running.
 */
public fun onNotificationAction(handler: NotificationActionHandler)
```

No expect/actual. `installNotificationHandling(onDeepLink)` on iOS keeps its signature and now also delivers actions.

## Context

See decisions.md. Android rebuilds scheduled notifications from intent extras; iOS routes every response through one delegate.

## Goals / Non-Goals

**Goals:** one handler shape on both platforms; nothing action-specific in app platform code beyond setting the handler.

**Non-Goals:** foreground actions, input actions.

## Decisions

- The handler is held in an internal common holder. Each tap runs it in a coroutine on `Dispatchers.Default`; a failure in the handler is caught so the notification is still dismissed.
- Android: `NotificationPoster` adds one `Notification.Action` per action, each a broadcast `PendingIntent` to a new non-exported `NotificationActionReceiver` carrying the notification and action ids; the receiver uses `goAsync()`, runs the handler, cancels the notification and finishes. Scheduled notifications carry their actions through the alarm intent as two string arrays.
- iOS: a notification with actions gets a category whose identifier is derived from its action ids and titles; the category is added to the center's existing categories before the request is added. The delegate calls the handler for any response whose action identifier is not the default or dismiss one, and completes afterwards.
- Encoding actions to and from extras and deriving the category identifier are pure functions with unit tests.
- Sample: the scheduled test notification carries a "Mark seen" action whose handler records the tap for the Diagnostics screen.

### Changed during apply

- **Emulator evidence:** the sample's scheduled notification showed "Mark seen"; tapping it left the launcher in front, the Diagnostics row then read "seen on sample-test", and the notification was gone.
- **Sample:** the handler is set in `SampleDependencies`, which both platforms build at start.

## Risks / Trade-offs

- [iOS gives a background action only a few seconds] → Documented on the handler; the water app's handler does one insert.
- [The Android process may be created just for the tap] → The handler must be set in `Application.onCreate`, as documented.
- [Binary break of `LocalNotification`] → Version 0.7.0; no external binary consumers exist.
- [iOS delivery cannot be exercised on the simulator without a user tapping] → Compiled and linked; listed as unverified.
