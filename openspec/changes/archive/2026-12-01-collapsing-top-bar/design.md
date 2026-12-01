# Design

## Public API

```kotlin
@Composable public fun TopBar(
    title: String,
    modifier: Modifier = Modifier,
    navigation: (@Composable () -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
    largeTitle: Boolean = false,
    scrollState: BarScrollState? = null,
)
public enum class BarScrollMode { ExpandOnScrollUp, ExpandAtTop }
@Composable public fun rememberBarScrollState(
    mode: BarScrollMode = BarScrollMode.ExpandOnScrollUp,
    collapseDistance: Dp = Tokens.spacing.space8 * 2,
): BarScrollState
@Composable public fun GlassSurface(modifier, shape, backdrop, rim: Boolean = true, content)
@Composable public fun PullToRefreshBox(refreshing, onRefresh, modifier, indicatorPadding: Dp = 0.dp, content)
```

## TopBar

A `Box` of fixed height (top inset + 56dp row + 56dp large area when enabled) holding: a rimless `GlassSurface` whose height (layout phase) and alpha (layer) follow the fraction; the row, padded by the top inset; and the large title, moved and faded in a `graphicsLayer`. The fraction is `scrollState.collapsedFraction`, or 0 for a large-title bar and 1 for a plain bar without a state. All fraction reads happen in layout or draw.

## Scroll state

`offsetPx` is unclamped in `ExpandAtTop` (`max(0, offset - consumed.y)`, reset to 0 when `available.y > 0`) and clamped to the distance in `ExpandOnScrollUp`; the fraction clamps to 0..1. `rememberSaveable` with a `Saver` over the offset.

## Tests

`OverlayScaffoldUiTest`: expand-at-top sequence; a large-title bar exposes its title once.
