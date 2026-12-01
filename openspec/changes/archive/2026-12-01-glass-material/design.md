# Design

## Public API

```kotlin
// :design-tokens
@Immutable public class GlassTokens(tint: Color, blurRadius: Dp, edgeHighlight: Color, edgeShade: Color)
public class DesignTokens(colors, typography, spacing, shapes, motion, glass: GlassTokens)
public object Tokens { public val glass: GlassTokens @Composable get }

// :components
@Stable public class GlassBackdropState            // internal constructor
@Composable public fun rememberGlassBackdropState(): GlassBackdropState
public fun Modifier.glassBackdrop(state: GlassBackdropState): Modifier
public val LocalGlassBackdrop: ProvidableCompositionLocal<GlassBackdropState?>
@Composable public fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = Tokens.shapes.full,
    backdrop: GlassBackdropState? = LocalGlassBackdrop.current,
    content: @Composable BoxScope.() -> Unit,
)
```

## Rendering

`GlassBackdropState` wraps a Haze `HazeState`. `glassBackdrop` is `hazeSource`; `GlassSurface` is a `Box` with `clip(shape)`, then `hazeEffect(state, HazeStyle(tint, blurRadius, noiseFactor = 0))` or `background(tint)` when there is no backdrop, then a 1dp `border` with the rim gradient. The style and the rim brush are remembered per `GlassTokens` instance.

## Tests

- `TokenContractTest`: baseline glass tints are translucent and differ per mode.
- `GlassUiTest`: content renders with a backdrop, without one, and with one provided through `LocalGlassBackdrop`.
- Blur itself is checked visually on the emulator and simulator when the tab bar lands (change 4).
