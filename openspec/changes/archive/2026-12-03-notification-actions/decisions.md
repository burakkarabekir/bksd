# Decisions: notification-actions

Decided by Claude on 2026-12-03 under Burak's instruction that night: "keep working on the plan and finalize the app ... do it yourself if everything is clear". Burak has not reviewed these; each is his to change.

## Summary

Local notifications can carry action buttons. Tapping one runs app code in the background without opening the app. The water app needs this for its reminder's "Add N ml" and "Later" buttons, and any app with actionable notifications needs the same.

## Decisions

### D1 - In bksd, not the app
- **Question**: Where do notification actions live?
- **Decision**: In bksd `:notifications`.
- **Alternatives**: App-side platform code beside bksd's notifier.
- **Why**: Burak's rule that shared code goes into the SDK; bksd already owns the Android receiver and the iOS delegate that actions must go through.
- **Depends on**: -

### D2 - API shape
- **Question**: How are actions declared and handled?
- **Decision**: `LocalNotification` gains `actions: List<NotificationAction>` (id and title). One app-wide handler, set with `onNotificationAction { notificationId, actionId -> }`, is called in the background when a button is tapped; the notification is dismissed afterwards.
- **Alternatives**: A callback per notification (cannot survive process death); actions that open the app.
- **Why**: A handler set at process start is the only shape that works when the app was not running.
- **Depends on**: D1

### D3 - Actions run in the background only
- **Question**: Can an action open the app?
- **Decision**: Not in this change. Tapping the notification body still opens the app or its deep link.
- **Alternatives**: A flag per action.
- **Why**: The water app needs none; added when an app does.
- **Depends on**: D2

### D4 - Version
- **Question**: Which version?
- **Decision**: 0.7.0. `LocalNotification`'s constructor changes: source compatible, binary breaking.
- **Alternatives**: 0.6.1.
- **Why**: bksd's rule that a breaking release bumps the minor version.
- **Depends on**: -

## Facts

- `LocalNotification(id, title, body, deepLink)` has no actions; scheduled Android notifications are rebuilt from intent extras in `ScheduledNotificationReceiver`; iOS taps go through `installNotificationHandling`'s delegate - source: `notifications/src/`
- Android alarms set with `AlarmManager` do not survive a reboot and bksd has no boot receiver, so scheduled notifications are lost on reboot until the app schedules again - source: `notifications/src/androidMain/kotlin/com/bksd/notifications/AndroidNotifier.kt`

## Out of scope

- Actions that open the app, text-input actions, custom notification layouts.
- Rescheduling after reboot.

## Deferred

- Whether to restore scheduled notifications after a reboot - settle before: an app needs it
