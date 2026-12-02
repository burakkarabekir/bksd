# Platform notes (task 1.1)

Read on 2026-12-03. The Android calls were checked by compiling against compile SDK 37; the iOS calls by compiling against Kotlin/Native 2.4.20's `platform.UIKit` and `platform.CoreHaptics` (both present under `klib/platform/ios_simulator_arm64`). No web reference was fetched.

## Android (`android.os`)

| Call | Since |
|---|---|
| `VibrationEffect.createOneShot(millis, amplitude)`, `createWaveform(timings, amplitudes, repeat)`, `Vibrator.hasAmplitudeControl()` | API 26 |
| `VibrationEffect.createPredefined(EFFECT_TICK / EFFECT_CLICK / EFFECT_HEAVY_CLICK)` | API 29 |
| `VibrationEffect.startComposition().addPrimitive(PRIMITIVE_TICK / PRIMITIVE_CLICK, scale).compose()`, `Vibrator.areAllPrimitivesSupported(...)` | API 30 |
| `VibratorManager.getDefaultVibrator()` | API 31 |
| `Vibrator.vibrate(effect, VibrationAttributes.createForUsage(USAGE_TOUCH))` | API 33 |
| `Vibrator.vibrate(effect, AudioAttributes)` with `USAGE_ASSISTANCE_SONIFICATION` (below API 33) | API 26, deprecated in 33 |

Permission: `android.permission.VIBRATE` (normal, granted at install).

## iOS

- `UISelectionFeedbackGenerator.selectionChanged()` for the tick; `UIImpactFeedbackGenerator(style)` with the soft and rigid styles (iOS 13) for the taps. Called on the main queue.
- Hum: `CHHapticEngine`, one `CHHapticEventTypeHapticContinuous` event with intensity and sharpness parameters, played through a pattern player. Core Haptics has no endless event, so the event is 30 seconds long: on iOS the hum ends by itself after 30 seconds.
- `CHHapticEngine.capabilitiesForHardware().supportsHaptics` gives `supportsHum`. The simulator reports no haptics.
