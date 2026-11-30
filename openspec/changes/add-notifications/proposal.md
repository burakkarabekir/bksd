# Proposal

## Why

M5's second core module. Apps post reminders and receive pushes, and every notification tap should land on the right screen through the deep-link path M4 built. Each platform has its own APIs and pitfalls (channels, alarms and pending intents on Android; the notification center and its delegate on iOS).

## What Changes

- New module `:notifications`, published as `com.bksd:bksd-notifications`:
  - `LocalNotification`, `NotificationFault`, `Notifier` (`show`, `schedule`, `cancel`) (D1)
  - Android `notifier(context, channel, smallIcon)` with a library `BroadcastReceiver` for scheduled posts; iOS `notifier()` (D1)
  - Tap routing: Android `VIEW` intent with the link; iOS `installNotificationHandling(onDeepLink)` (D2)
  - Push seam: payload keys and `pushNotification(data)` (D3)
- Sample: Settings "Send test notification" — posts a notification after a few seconds that opens a product detail

## Capabilities

### New Capabilities
- `notifications`: posting, scheduling and cancelling local notifications, routing taps to deep links, and the push payload seam.

### Modified Capabilities
None.

## Impact

- Code: new `notifications/`, settings, `:bom`, sample (Settings, Android wiring, iOS delegate install), AGENTS.md
- Published artifacts: `bksd-notifications` (new), `bksd-bom`
- Dependencies: none beyond `:foundation` (framework APIs only)
