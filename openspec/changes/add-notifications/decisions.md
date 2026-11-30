# Decisions: add-notifications

Decided by Claude on 2026-11-30 under Burak's standing mandate (solo, SOLID / clean architecture); no interview was run.

## Summary

`:notifications` posts and schedules local notifications on both platforms behind a `Notifier` interface, routes taps into the app's existing deep-link path (Android: a `VIEW` intent with the link to the launch activity; iOS: a notification-center delegate calling the app back with the link), and offers push as a seam — a payload format and parser feeding the same display and tap routing — without bundling FCM or APNs SDKs. Channel name and icon are the app's. Failures are typed `NotificationFault`s.

## Decisions

### D1 - Local notifications
- **Question**: What does the module do itself?
- **Decision**: `Notifier.show(notification)`, `Notifier.schedule(notification, after: Duration)`, `Notifier.cancel(id)`, all returning `Outcome<Unit, NotificationFault>` (`NotPermitted`, `Unavailable(message)`). `LocalNotification(id, title, body, deepLink?)`. Android posts with the framework `Notification.Builder` on a channel the app describes (`NotificationChannelSpec(id, name)`), schedules with inexact `AlarmManager.setAndAllowWhileIdle` into a library `BroadcastReceiver` (no exact-alarm permission); iOS uses `UNUserNotificationCenter` with a time-interval trigger.
- **Alternatives**: WorkManager scheduling (extra dependency for a single delayed post); exact alarms (needs `SCHEDULE_EXACT_ALARM`).
- **Depends on**: -

### D2 - Tap routing
- **Question**: How does a tap reach navigation?
- **Decision**: Android: the content intent is `ACTION_VIEW` with the deep link as data, targeting the app's launch activity, so the app's existing intent handling (MainActivity → `DeepLinkInbox`) applies unchanged; without a link it just opens the app. iOS: `installNotificationHandling(onDeepLink)` sets a `UNUserNotificationCenterDelegate` that passes `userInfo["deep_link"]` to the callback on tap and shows banners while the app is in the foreground.
- **Alternatives**: A notification-specific router in `:navigation` (couples the modules).
- **Depends on**: D1

### D3 - Push as a seam
- **Question**: How far does push go in 0.1?
- **Decision**: No push SDK (AGENTS: no backend-specific code in SDK modules). The module defines the payload keys (`title`, `body`, `deep_link`, optional `id`) and `pushNotification(data): LocalNotification?`; an app's FCM service calls `notifier.show(pushNotification(data))`, and APNs notifications using `deep_link` route through the same iOS delegate.
- **Alternatives**: Bundling Firebase Messaging (requires a Firebase project; backend-specific).
- **Depends on**: D2

### D4 - Permission and wording
- **Question**: Who asks, and who names things?
- **Decision**: `:notifications` does not depend on `:permissions`; posting without permission returns `NotificationFault.NotPermitted`, and apps request through `:permissions`. Channel name, icon and all text come from the app.
- **Alternatives**: Requesting permission inside `show` (hidden UI side effect).
- **Depends on**: D1

## Facts

- Framework `Notification.Builder` and channels are available from API 26 (minSdk 26), so no androidx.core dependency is needed
- `AlarmManager.setAndAllowWhileIdle` needs no special permission; exact alarms need `SCHEDULE_EXACT_ALARM` on Android 12+
- iOS `UNUserNotificationCenter` requires an app bundle; the Kotlin/Native test runner has none, so its calls are verified in the sample, not unit tests

## Out of scope

- Notification actions, grouping, images, repeating schedules
- Push token registration and delivery

## Deferred

- Push integration helpers for a specific provider - settle before: the first app with a push backend
