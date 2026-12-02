# Design

## Public API

New in `:haptics` (`com.bksd.haptics`):

```kotlin
/** A named touch effect. Each maps to the platform's own primitive for that feel. */
public enum class HapticEffect {
    /** A very light click, for a step or a detent. */
    Tick,

    /** A gentle tap. */
    SoftTap,

    /** A short, strong tap that confirms an action. */
    FirmTap,
}

/**
 * Touch feedback. Calls return at once and never fail: on a device that cannot play something,
 * or with the system's touch feedback off, they do nothing.
 */
public interface Haptics {
    /** Whether this device can play the soft continuous hum. */
    public val supportsHum: Boolean

    /** Plays [effect] once. */
    public fun play(effect: HapticEffect)

    /** Starts the soft continuous hum; does nothing if it is running or unsupported. */
    public fun startHum()

    /** Stops the hum; does nothing if it is not running. */
    public fun stopHum()
}
```

`androidMain`:

```kotlin
/** Haptics on the device vibrator. Needs no permission declaration in the app. */
public fun haptics(context: Context): Haptics
```

`iosMain`:

```kotlin
/** Haptics on UIKit's feedback generators and, for the hum, Core Haptics. */
public fun haptics(): Haptics
```

New in `:haptics:testing` (`com.bksd.haptics.testing`):

```kotlin
/** What a [FakeHaptics] was asked to do. */
public sealed interface HapticCall {
    public data class Played(public val effect: HapticEffect) : HapticCall
    public data object HumStarted : HapticCall
    public data object HumStopped : HapticCall
}

/** A [Haptics] that records calls instead of vibrating. */
public class FakeHaptics(override val supportsHum: Boolean = true) : Haptics {
    public val calls: List<HapticCall>
    public val humming: Boolean
    public fun clear()
}
```

No expect/actual declarations: the interface is common and the two factories are platform functions, as in `:notifications`.

## Context

- Model: `:notifications` (no Compose, `kmp.library` convention, platform factories, internal adapters).
- Coding standard (AGENTS.md): the public contract knows nothing of its adapters; one mapping rule per platform in one place.

## Goals / Non-Goals

**Goals:**
- Choosing which platform primitive to use is a pure function of the device's capabilities, tested on the host.
- The adapters are thin and contain no decisions.

**Non-Goals:**
- Anything beyond the three effects and the hum (decisions.md, Out of scope).

## Decisions

### 1. Android

`AndroidHaptics(vibrator, capabilities)`, where `AndroidHapticCapabilities(apiLevel, hasVibrator, hasAmplitudeControl, supportedPrimitives)` is read once at creation. A pure `androidPlan(effect, capabilities): AndroidHapticPlan` picks, in order of preference:

| Effect | API 30+ with primitives | API 29+ | API 26 to 28 |
|---|---|---|---|
| Tick | composition primitive tick | predefined tick | one-shot of a few ms at low amplitude, or default amplitude without control |
| SoftTap | composition primitive click at reduced scale | predefined click | short one-shot at medium amplitude |
| FirmTap | composition primitive click at full scale | predefined heavy click | short one-shot at full amplitude |

Hum: a repeating waveform at low amplitude, only when `hasAmplitudeControl`; otherwise unsupported (D5). The vibrator comes from the vibrator manager on API 31+ and the legacy service below. Vibrations are tagged as touch feedback so the system's touch-feedback setting applies. The manifest declares `VIBRATE` (D4). The exact constants and their API levels are read from the current Android reference in task 1.1 and recorded; the table is the intent, not a quotation.

### 2. iOS

`IosHaptics`: selection feedback for `Tick`, impact feedback in the soft and rigid (or heavy) styles for `SoftTap` and `FirmTap`, each prepared after use so the next one is prompt; all calls hop to the main thread. Hum: a Core Haptics engine playing one continuous event at low intensity and sharpness, started and stopped on request; `supportsHum` comes from the hardware's capabilities. If Kotlin/Native does not expose Core Haptics, the hum is reported unsupported on iOS and Burak is told before the change is finished; a Swift bridge like the StoreKit one would be the alternative.

### 3. Module wiring

- `haptics/build.gradle.kts`: `kmp.library`, `publish`, `ktlint`, `detekt`, `kover`. No dependency on other bksd modules is needed; none is added.
- `haptics/testing`: depends on `:haptics` as `api`.
- `settings.gradle.kts`, BOM entries, ABI dumps for both, AGENTS.md (module map, dependency rules, capability list), README section, CHANGELOG 0.6.0, `version=0.6.0`.

### 4. Sample

Diagnostics screen: a "Haptics" section with a button per effect, a hold-to-hum button and a line showing `supportsHum`. `SampleDependencies` gains `haptics`.

### 5. Tests

- Unit (host and iOS): `androidPlan` for every effect across API 26, 29, 30 with and without primitives and amplitude control (Android source set tests on the host); `FakeHaptics` recording, `humming`, `clear`.
- No automated test can feel a vibration: the adapters are verified by hand on the emulator (logcat shows vibrator calls) and on the simulator only as "does not crash"; real feel needs physical phones and is listed as unverified until then.

### Changed during apply

- **iOS hum limit.** Core Haptics has no endless event, so the hum is one 30-second event; the interface's KDoc and the CHANGELOG say so.
- **Emulator evidence.** The vibrator service logged `Primitive=TICK(scale=1.00)`, `Primitive=CLICK(scale=0.50)`, `Primitive=CLICK(scale=1.00)` and a 1,002 ms step at amplitude 0.16, all with usage TOUCH, from the sample's Diagnostics rows. The APK's permissions include `VIBRATE`.
- **No bksd dependency.** `:haptics` depends on nothing in bksd.
- **iOS** was compiled and linked only.

## Risks / Trade-offs

- [Feel cannot be verified without physical devices] → Stated in CHANGELOG's known limitations; the Diagnostics section exists for that check.
- [Core Haptics from Kotlin/Native may be awkward or unavailable] → Task 1.1 finds out first; fallback and escalation in decision 2.
- [VIBRATE appears in every consuming app's permission list] → Accepted in D4; documented in the README.
- [Effects differ in strength across Android phones] → Named effects use the platform's primitives where they exist, which vendors tune per device.
- [A forgotten `stopHum()` leaves a phone vibrating] → Documented on the interface; the Android waveform is cancelled when the process dies. An automatic time limit is not added without Burak's decision.

## Open Questions

- Whether a safety time limit on the hum is wanted: raised with Burak when he first feels it; no effect on the tasks.
