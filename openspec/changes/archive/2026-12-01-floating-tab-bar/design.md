# Design

## Public API

```kotlin
@Composable public fun TabBar(
    navigator: Navigator,
    label: (Tab) -> String,
    modifier: Modifier = Modifier,
    scrollState: BarScrollState? = null,
    accessory: (@Composable () -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    icon: @Composable (tab: Tab, tint: Color) -> Unit,
)
```

## Structure

- `TabBar`: a `BoxWithConstraints` (side margin, navigation-bar padding, fixed expanded height) holding up to three `GlassSurface`s. Each gets `Modifier.boundsBetween(start, end, progress)`, a layout modifier that interpolates a `DpRect` and reads the progress in the layout phase only.
- `TabBarItems` (internal): the row at the bar's full width with the sliding indicator; kept at full width while its glass shrinks (unbounded `wrapContentWidth`), faded with `graphicsLayer`, and stripped of semantics while minimized.
- `TabBarItem` (internal): icon box + label, `selectable` with `Role.Tab`, press scale.
- Minimized layer: the selected tab's icon in the accent color, clickable with the tab's label as content description.

## State

`minimized` flips at fraction 1 and 0 of the scroll state (collected with `snapshotFlow`). `progress = animateFloatAsState(minimized ? 1 : 0, defaultSpatial)`. A `LaunchedEffect` keyed by the selected tab and back-stack size calls `scrollState.expand()`.

## Tests

`TabBarUiTest` (iOS-simulator gate): expanded pieces; swipe a long list → labels gone, accessory and action displayed, tap minimized tab → labels back; a two-row list never minimizes. Tab selection stays covered by `NavHostUiTest`.
