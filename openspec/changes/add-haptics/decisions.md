# Decisions: add-haptics

Confirmed with Burak on 2026-12-03.

## Summary

A new SDK module, `:haptics`, gives apps a small set of named touch effects (tick, soft tap, firm tap) and a soft continuous hum, with one interface over Android's vibrator and iOS's feedback generators. It has no Compose dependency, declares Android's VIBRATE permission itself, and ships a recording fake. The water app is its first user.

## Decisions

### D1 - A bksd module now
- **Question**: Where does haptics code live (asked in the water app's `add-pour-and-cap` interview)?
- **Decision**: A new bksd module now, planned and released before the app change that uses it.
- **Alternatives**: In the app until a second app needs it (recommended).
- **Why**: Burak's rule: code may enter an SDK when it would be shared across apps.
- **Depends on**: -

### D2 - API shape
- **Question**: What does the API offer?
- **Decision**: Named effects plus a hum: `Haptics.play(HapticEffect)` with `Tick`, `SoftTap`, `FirmTap`; `startHum()` / `stopHum()`; and `supportsHum`. Apps build patterns by playing effects in sequence.
- **Alternatives**: Free-form patterns of pulses.
- **Why**: Each effect maps to the platform's own best primitive; free-form strengths feel different per phone.
- **Depends on**: D1

### D3 - No Compose
- **Question**: Does the module depend on Compose?
- **Decision**: No. Plain factories: `haptics(context)` on Android and `haptics()` on iOS.
- **Alternatives**: A `rememberHaptics()` composable only.
- **Why**: Usable from any layer; held by the app's composition root.
- **Depends on**: D1

### D4 - VIBRATE permission
- **Question**: Who declares Android's VIBRATE permission?
- **Decision**: The module's manifest, so it merges into every app that uses the module.
- **Alternatives**: Each app declares it, as for camera and notifications.
- **Why**: Haptics should work without setup; the permission is granted at install with no prompt.
- **Depends on**: D1

### D5 - Hum on phones without soft vibration
- **Question**: What do phones do that can only vibrate at full strength (asked in the app interview)?
- **Decision**: No hum. `supportsHum` is false there and `startHum()` does nothing.
- **Alternatives**: Light ticks instead.
- **Why**: Silence is better than a harsh buzz.
- **Depends on**: D2

### D6 - Test fake
- **Question**: Does the module ship a fake?
- **Decision**: Yes: `bksd-haptics-testing` with `FakeHaptics`, which records what was played.
- **Alternatives**: No fake.
- **Why**: bksd's practice for modules apps have to test against.
- **Depends on**: D1

## Facts

- bksd modules without Compose use the `kmp.library` convention and platform factories, as `:notifications` does - source: `notifications/build.gradle.kts`
- Published modules must be in the BOM (`checkBomCoverage`) and listed in `settings.gradle.kts` - source: `build.gradle.kts`, `bom/build.gradle.kts`
- minSdk is 26 - source: `gradle/libs.versions.toml`
- Android's and iOS's haptic APIs are not re-verified here; the design names the calls it expects and the first task reads the current references and records what it finds - source: this document

## Out of scope

- Free-form patterns, audio-synchronised haptics, per-effect intensity parameters.
- A Compose entry point.
- A settings toggle; the module follows the system's own haptics settings.
- Game controllers, watches, tablets without a vibrator (calls are no-ops there).

## Deferred

- The exact Android calls per API level and whether Kotlin/Native exposes CoreHaptics for the hum - settle before: implementation (task 1.1)
- More named effects (success, warning) - settle before: an app needs one
