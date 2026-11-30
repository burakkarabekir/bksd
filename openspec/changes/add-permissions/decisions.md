# Decisions: add-permissions

Decided by Claude on 2026-11-30 under Burak's standing mandate (solo, SOLID / clean architecture); no interview was run.

## Summary

`:permissions` gives Compose screens one way to read, request and recover runtime permissions on both platforms: `rememberPermissionState(permission)` returns a `@Stable PermissionState` (`status`, `request()`, `openSettings()`) whose status refreshes on resume. Statuses are `Granted` or `NotGranted(canRequest)`, where `canRequest = false` means the system will not ask again and only settings can grant it. The first permissions are the ones the sample uses — notifications and camera — behind a sealed `Permission` type that grows one object at a time. `:permissions:testing` ships `FakePermissionState`.

## Decisions

### D1 - Scope
- **Question**: Which permissions ship in 0.1?
- **Decision**: `Permission.Notifications` and `Permission.Camera` (plan rule 6: the sample uses both). Adding one later is a new sealed object plus its Android manifest name and iOS adapter.
- **Alternatives**: A broad catalogue (location, microphone, photos, contacts) without a consumer.
- **Depends on**: -

### D2 - Status model
- **Question**: How are platform states unified?
- **Decision**: `PermissionStatus.Granted` and `PermissionStatus.NotGranted(canRequest)`. iOS: authorized/provisional/ephemeral → Granted, notDetermined → NotGranted(true), denied/restricted → NotGranted(false). Android: granted → Granted; otherwise canRequest = not requested before, or the system says to show a rationale. Android can only tell "never asked" from "permanently denied" by remembering requests, so `:permissions` records them per permission in a private SharedPreferences file. Notifications below Android 13 map from whether notifications are enabled (no runtime prompt exists: NotGranted(false) when disabled).
- **Alternatives**: A three-state enum with NotDetermined (not knowable on Android without the same bookkeeping, and less actionable).
- **Depends on**: D1

### D3 - API shape
- **Question**: Composable state or a service?
- **Decision**: Requests need an Activity on Android, so the primary API is `@Composable rememberPermissionState(permission, onResult = {})`, returning a `@Stable` interface. Status is re-read on every resume (returning from settings updates it). `openSettings()` opens the app's system settings page. The mapping rules are pure internal functions, unit-tested on both platforms.
- **Alternatives**: A suspend `PermissionRequester` service (needs an Activity reference held outside composition).
- **Depends on**: D2

### D4 - Dependencies and testing
- **Question**: Which artifacts and fakes?
- **Decision**: cmp.library; androidx `activity-compose` (Android launcher and `LocalActivity`), JetBrains `lifecycle-runtime-compose` 2.11.0 (resume effect); iOS uses AVFoundation, UserNotifications and UIKit directly. `:permissions:testing` publishes `FakePermissionState` (settable status, records requests and settings opens). System prompts are verified on the emulator, not in unit tests.
- **Alternatives**: Accompanist permissions (Android-only, deprecated).
- **Depends on**: D3

## Facts

- `androidx.activity:activity-compose` 1.13.0 is already in the catalog; it provides `rememberLauncherForActivityResult` and `LocalActivity`
- JetBrains `lifecycle-runtime-compose` latest release is 2.11.0 - source: Maven Central metadata
- `POST_NOTIFICATIONS` is a runtime permission from Android 13 (API 33); minSdk is 26

## Out of scope

- Background location and other two-step permissions
- Permission rationale UI (apps own the wording)

## Deferred

- More permissions - settle before: a consumer needs one
