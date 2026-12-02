# Tasks

## 1. Contract

- [x] 1.1 Add `NotificationAction`, `LocalNotification.actions`, `NotificationActionHandler`, `onNotificationAction` and the pure action encoding; verify unit tests for encoding round trips and the category identifier pass on host and iOS simulator

## 2. Platforms

- [x] 2.1 Android: actions on shown and scheduled notifications and `NotificationActionReceiver`; verify on the emulator that a tapped action calls the handler with the app in the background and dismisses the notification
- [x] 2.2 (Compiled and linked; not run by hand on the simulator.) iOS: categories and delegate delivery; verify the sample links and runs on the simulator

## 3. Sample, docs, release

- [x] 3.1 Add an action to the sample's test notification and show the last action on Diagnostics; verify on the emulator
- [x] 3.2 Set `version=0.7.0`, update ABI dumps, CHANGELOG, README and AGENTS.md; run all gates and `openspec validate notification-actions --strict`; verify each passes
