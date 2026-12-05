# Proposal

## Why

The water app's design calls for touch feedback: a tick per step while swiping, a firm tap on a log, two soft taps on the first glass of a day and a soft hum while pouring. That needs platform code on both sides, and it is not specific to one app. Burak chose to make it an SDK now rather than app code.

Use case: the water app's pour-and-cap change (`../mono-water-app`, `add-pour-and-cap`). The sample's Diagnostics screen gets a row to try each effect.

## What Changes

- New module `:haptics` (`bksd-haptics`, package `com.bksd.haptics`): `Haptics`, `HapticEffect`, and factories `haptics(context)` (Android) and `haptics()` (iOS).
- New module `:haptics:testing` (`bksd-haptics-testing`): `FakeHaptics`.
- The module's Android manifest declares `android.permission.VIBRATE`.
- Both modules join the BOM; version 0.6.0; README, CHANGELOG and AGENTS.md updated; ABI dumps added.
- Sample: a "Haptics" section on the Diagnostics screen.

Nothing existing changes, so nothing is breaking.

## Capabilities

### New Capabilities

- `haptics`: named touch effects and a continuous hum over the platform vibrator, with capability reporting and a recording fake.

### Modified Capabilities

None.

## Impact

- New directories `haptics/` and `haptics/testing/`; `settings.gradle.kts`, `bom/build.gradle.kts`, `gradle.properties`.
- AGENTS.md: module list, dependency rules (`haptics` depends only on `foundation` if at all), capability list.
- Apps using the module gain the VIBRATE permission in their merged manifest.
- No new third-party dependency; platform APIs only.
