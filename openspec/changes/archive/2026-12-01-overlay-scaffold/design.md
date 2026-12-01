# Design

## Public API

```kotlin
@Composable public fun Screen(
    modifier: Modifier = Modifier,
    topBar: (@Composable () -> Unit)? = null,
    bottomBar: (@Composable () -> Unit)? = null,
    snackbarHost: (@Composable () -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
)
public val LocalScreenPadding: ProvidableCompositionLocal<PaddingValues?>

@Stable public class BarScrollState {            // internal constructor
    public val collapsedFraction: Float
    public fun expand()
}
@Composable public fun rememberBarScrollState(collapseDistance: Dp = Tokens.spacing.space8 * 2): BarScrollState
public fun Modifier.barScroll(state: BarScrollState): Modifier
```

## Layout

`Screen` is a `SubcomposeLayout`: bars are subcomposed and measured first (inside a `LocalGlassBackdrop` provider), the padding is computed, then the content is subcomposed with the padding inside a full-size box marked `glassBackdrop`, then the snackbar host. Placement order is content, top bar, bottom bar, snackbar host.

`inherited = LocalScreenPadding.current`. Top padding is `inherited.top + topBarHeight` with a top bar, else `inherited.top`, or the safe-drawing top inset at the root; bottom likewise. Own bars are offset by the inherited padding.

## Scroll state

`BarScrollState` keeps an offset in pixels, clamped to `0..collapseDistance`, changed in `onPostScroll` by `-consumed.y`. It consumes nothing, so pull-to-refresh and nested lists behave as before.

## Tests

`OverlayScaffoldUiTest`: padding with both bars, nested inheritance, and the scroll state fed through its connection (unconsumed, half, over the limit, back, `expand`).
