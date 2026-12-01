# Design

`PushMessaging` holds a `MutableStateFlow<PushRegistration>`; the two registration callbacks set it, so they are safe from any thread. `onMessage` converts the data with the existing `pushNotification(data)` and shows the result through the notifier it was built with.

`ApnsRegistration.kt` (iOS) hops to the main queue when needed before `registerForRemoteNotifications`, copies the `NSData` token into a `ByteArray` and formats each byte as two lowercase hex digits (`apnsTokenString`, tested on its own).

The sample builds `PushMessaging(notifier)` in `SampleDependencies`; the iOS entry point exposes `onApnsToken` and `onApnsRegistrationFailed` for `AppDelegate.swift`, attached with `@UIApplicationDelegateAdaptor`. `DiagnosticsRoot` collects the registration and runs the checks; `DiagnosticsScreen` is stateless with a preview.

Tests: `PushMessagingTest` (registration transitions, a message shown with its deep link, a message without a body, the notifier's fault passed through) on both platforms; `ApnsTokenTest` on iOS.
