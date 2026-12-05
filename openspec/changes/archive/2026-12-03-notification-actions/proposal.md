# Proposal

## Why

The water app's reminder has two buttons, "Add N ml" (logs without opening the app) and "Later". bksd's notifications have no actions, and the code an action has to pass through (the Android receiver, the iOS delegate) is bksd's.

Use case: `../mono-water-app`, change `add-reminders`. The sample's "Send test notification" gains a button.

## What Changes

- `NotificationAction(id, title)` and `LocalNotification.actions`. **BREAKING** (binary): `LocalNotification`'s constructor gains a parameter with a default; source compatible.
- `NotificationActionHandler` and `onNotificationAction(handler)`: one app-wide handler, called in the background when an action is tapped, after which the notification is dismissed.
- Android: actions on shown and scheduled notifications through a second non-exported receiver.
- iOS: actions through notification categories; `installNotificationHandling` delivers them.
- Version 0.7.0; ABI dumps, README, CHANGELOG, AGENTS.md.

## Capabilities

### New Capabilities

None.

### Modified Capabilities

- `notifications`: a new requirement for action buttons.

## Impact

- `notifications/src` (common, Android, iOS), its manifest, its ABI dumps; the sample's test notification.
- Apps must set the handler at process start (Android `Application.onCreate`, iOS app launch) for actions to work when the app was not running.
