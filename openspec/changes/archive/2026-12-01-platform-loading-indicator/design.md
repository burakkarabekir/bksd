# Design

## Public API

```kotlin
public enum class LoadingIndicatorStyle { Platform, Arc, Ticks }
public val LocalLoadingIndicatorStyle: ProvidableCompositionLocal<LoadingIndicatorStyle>   // default Platform
@Composable public fun LoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    size: Dp = 20.dp,
    style: LoadingIndicatorStyle = LocalLoadingIndicatorStyle.current,
)
```

## Implementation

- `internal expect val platformLoadingIndicatorStyle` (Android `Arc`, iOS `Ticks`); `resolved()` maps `Platform` to it.
- `LoadingTicks` (internal): a `Canvas` with eight round-capped lines from half the radius to the edge; an infinite linear 0→8 animation gives the leading tick, and each tick's alpha falls from 1 to 0.25 with its distance behind it. `revealed` (0..1) draws only the first ticks, static, for pull-to-refresh.
- `LoadingIndicator` picks the composable and the default color and sets `progressBarRangeInfo = Indeterminate`.
- `LoadingView`, `Button` and `PullIndicator` call it instead of `LoadingArc`.

## Tests

`LoadingIndicatorUiTest`: style resolution; three indicators exposed as indeterminate progress; a provided ticks style reaches `LoadingView` and a loading `Button`. The look is checked on the iOS simulator and the Android emulator.
