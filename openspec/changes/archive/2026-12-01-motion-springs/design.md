# Design

## Public API

```kotlin
@Immutable
public class MotionSpring(public val dampingRatio: Float, public val stiffness: Float) {
    public fun <T> spec(visibilityThreshold: T? = null): SpringSpec<T>
}

public class MotionTokens(
    fastMillis, mediumMillis, slowMillis, standardEasing, emphasizedEasing, exitEasing,   // unchanged
    public val fastSpatial: MotionSpring,
    public val defaultSpatial: MotionSpring,
    public val slowSpatial: MotionSpring,
    public val fastEffects: MotionSpring,
    public val defaultEffects: MotionSpring,
    public val slowEffects: MotionSpring,
)

@Composable public fun ProvideTheme(theme: Theme, useDark: Boolean, reduceMotion: Boolean = false, content: @Composable () -> Unit)
public object Tokens { public val reduceMotion: Boolean @Composable get }
@Composable public expect fun systemReduceMotion(): Boolean
```

`MotionSpring` has value equality so remembered specs keyed by a token stay stable.

## Reduced motion

`ProvideTheme` remembers, per `(tokens.motion, reduceMotion)`, either the theme's motion tokens or a copy whose three spatial springs have `dampingRatio = max(1, dampingRatio)`. A `LocalReduceMotion` static local carries the flag. `MotionTokens.withoutOvershoot()` is internal.

## Platform reads

- Android (`androidMain`): `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` from `LocalContext`'s content resolver, re-read by a `ContentObserver` registered in a `DisposableEffect`.
- iOS (`iosMain`): `UIAccessibilityIsReduceMotionEnabled()`, re-read on `UIAccessibilityReduceMotionStatusDidChangeNotification`.

## Tests

- `TokenContractTest`: baseline spring families (overshoot, ordering); `MotionSpring.spec` carries its values.
- `ThemeProvisionUiTest`: reduced motion removes overshoot and keeps stiffness; the flag reads true/false.
- The platform reads are thin adapters, verified by running the sample.
