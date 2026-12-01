# Decisions: push-messaging

Part of 0.4.0, which Burak asked for on 2026-12-01. Asked whether bksd should depend on Firebase, Burak chose "No Firebase in bksd": bksd owns the common push API and the APNs side on iOS; on Android the app adds Firebase itself and forwards two callbacks. Asked about verifying Keystore and Keychain storage with no phone connected, Burak chose "Add a check screen". The remaining details were decided by Claude under the standing mandate.

## Summary

Push goes from a payload helper to a working path. `PushMessaging` keeps the device's registration with the push service and turns incoming data messages into notifications whose taps open their deep link. On iOS bksd asks APNs for the token; on Android the app forwards what its Firebase service reports. The sample gains a Diagnostics screen showing the push registration, a simulated push message and a secure-storage round trip to run on real phones. This completes 0.4.0.

## Decisions

### D1 - Common API
- **Question**: What does an app talk to?
- **Decision**: `PushMessaging(notifier)` in `:notifications`: `registration: StateFlow<PushRegistration>` (`None`, `Registered(token)`, `Failed(message)`), `onNewToken(token)`, `onRegistrationFailed(message)`, and `suspend onMessage(data)` returning `Outcome<Boolean, NotificationFault>` (true when a notification was shown, false when the data has no title or body).
- **Alternatives**: Sending the token to a backend from bksd (the backend is the app's); a callback instead of a flow (late subscribers would miss the token).
- **Depends on**: -

### D2 - iOS
- **Question**: What is bksd's part on iOS?
- **Decision**: `PushMessaging.registerWithApns()` calls `registerForRemoteNotifications` on the main thread; `onApnsToken(NSData)` records the token as lowercase hex. The app delegate forwards its two registration callbacks, because only the app delegate receives them. APNs alerts are shown by the system, and their taps already route through `installNotificationHandling`.
- **Alternatives**: Swizzling the app delegate (fragile, surprising).
- **Depends on**: D1

### D3 - Android
- **Question**: What is bksd's part on Android?
- **Decision**: None that needs a dependency. The app's `FirebaseMessagingService` forwards `onNewToken` and the data of `onMessageReceived`; the README shows the six lines. The sample does not add Firebase (it has no Firebase project) and exercises the same path through a simulated message.
- **Alternatives**: A bksd module with Firebase (chosen against by Burak).
- **Depends on**: D1

### D4 - Diagnostics screen in the sample
- **Question**: Where do the push status and the device checks live?
- **Decision**: A Diagnostics screen reached from Settings with three rows: push registration, "Simulate push message" (runs a data message through `onMessage`), and "Secure storage check" (writes a random secret, reads it back, removes it, confirms it is gone, and shows the step that failed otherwise). The sample now depends on `:store:secure`.
- **Depends on**: -

### D5 - Version
- **Decision**: `version=0.4.0`, CHANGELOG dated 2026-12-01; additive. Metro DI is not part of 0.4.0: no consuming app has asked for it. Tagging and pushing stay Burak's call.

## Facts

- On the iPhone simulator the registration row shows the delegate's failure ("no valid aps-environment entitlement"): the sample has no Push Notifications capability, which needs Burak's Apple developer team - source: simulator run on 2026-12-01
- The secure-storage check passes in the sample on the iPhone simulator; it has not been run on a physical iPhone or Android phone - source: same run
- "Simulate push message" reports "Allow notifications first" without the permission; a delivered push was not observed - source: same run

## Out of scope

- A real APNs or FCM delivery (needs the capability, a Firebase project and a sender)
- Topics, silent pushes, notification service extensions, badges
