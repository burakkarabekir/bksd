# Design

## Module

`paging-ui/` — conventions `com.bksd.convention.cmp.library` + publish + ktlint + detekt + kover. Package `com.bksd.paging.ui`, artifact `bksd-paging-ui`.

Dependencies (commonMain): `api(projects.paging)`, `api(projects.components)`, `api(libs.androidx.paging.compose)` (3.5.3). Compose resources: `composeResources/values/strings.xml`, Res package `com.bksd.paging.ui.generated.resources`.

Strings: `paged_empty_title` ("Nothing here yet"), `paged_error_title` ("Something went wrong"), `paged_append_error` ("Couldn't load more"), `retry` ("Retry").

## PullToRefreshBox (in :components)

```kotlin
@Composable
public fun PullToRefreshBox(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
)
```

Own file + preview. Mechanics:

- A `NestedScrollConnection` held in remembered state. Downward `onPostScroll` deltas (child couldn't consume: list already at top) accumulate into `pullOffset` with a 0.5 drag factor; upward `onPreScroll` drains the offset before the child scrolls. `onPreFling` with `pullOffset >= threshold` fires `onRefresh()` once and consumes the fling; below threshold the offset animates back to 0 (`MotionTokens` medium duration, standard easing).
- Threshold and max indicator travel are private dp constants (no spacing token covers them; same precedent as LoadingArc's sizes).
- Indicator: a small circular surface (`Tokens.colors.surface`, `ShapeTokens.full`, elevation shadow) containing `LoadingArc(Tokens.colors.accent)`; internal visibility of LoadingArc is fine since this lives in :components. While dragging, the arc's rotation maps to pull progress (no infinite animation); while `refreshing` it spins. The surface offsets down by `pullOffset` (clamped) and animates to a rest position while refreshing, then settles away when `refreshing` flips false.
- While `refreshing`, the connection ignores new pulls.
- `Modifier.clipToBounds()` on the box so the indicator hides above the top edge at rest.

## PagedColumn

```kotlin
@Composable
public fun <T : Any> PagedColumn(
    items: LazyPagingItems<T>,
    modifier: Modifier = Modifier,
    refreshable: Boolean = false,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    emptyTitle: String? = null,
    errorTitle: ((Fault?) -> String?)? = null,
    key: ((T) -> Any)? = null,
    itemContent: @Composable (T) -> Unit,
)
```

State switching on `items.loadState` (full-screen only when `itemCount == 0`):

| Condition | Renders |
|---|---|
| refresh Loading, no items | `LoadingView()` |
| refresh Error, no items | `ErrorView(title = errorTitle?(fault) ?: resource, onAction = items::retry)` |
| refresh NotLoading, no items, append end reached | `EmptyView(title = emptyTitle ?: resource)` |
| otherwise | LazyColumn via `pagedItems` + `appendStateItem` |

With `refreshable = true` the whole switch wraps in `PullToRefreshBox(refreshing = items.loadState.refresh is Loading && items.itemCount > 0, onRefresh = items::refresh)` — first-load Loading stays a full-screen LoadingView, not a stuck indicator.

Fault unwrapping (shared private helper): `(loadState as? LoadState.Error)?.error?.let { (it as? FaultException)?.fault }` — non-FaultException throwables map to null, so the resource default shows.

## Granular helpers

```kotlin
public fun <T : Any> LazyListScope.pagedItems(
    items: LazyPagingItems<T>,
    key: ((T) -> Any)? = null,
    itemContent: @Composable (T) -> Unit,
)

public fun LazyListScope.appendStateItem(
    items: LazyPagingItems<*>,
    errorMessage: ((Fault?) -> String?)? = null,
)
```

- `pagedItems`: `items(count = items.itemCount, key = key?.let { k -> { i -> items.peek(i)?.let(k) ?: i } })`, skipping null placeholders (placeholders are off by bksd default).
- `appendStateItem`: on append Loading an `item` with a centered `LoadingArc` row (space3 padding); on append Error a row with `paged_append_error` text (`Tokens.colors.textSecondary`, body) and a Ghost `Button(retry) { items.retry() }`. NotLoading renders nothing.
- These are not composables (LazyListScope builders), so the one-file-per-composable rule applies to the row composables they delegate to: `AppendLoadingRow.kt`, `AppendErrorRow.kt` (internal, each with preview).

## Previews

`PagedColumn` preview builds `flowOf(PagingData.from(list)).collectAsLazyPagingItems()` inside the preview composable; row previews take plain parameters.

## Sample

Catalog gains a "Paged list" entry: dummyjson `/products` via `:network` `httpClient` + `safeCall`, `offsetPager(pageSize = 20)` mapped to `ListItem`s inside `PagedColumn(refreshable = true)`. Lives in `sample/composeApp` only; proves M3 acceptance (loading, empty, error, paging, PTR) on device.

## Testing

- `:components` (common `*UiTest`, run on the iOS-simulator gate; host tests exclude `*UiTest`): PullToRefreshBox threshold fires once / short pull cancels — driven by `performTouchInput` swipes on a scrollable child.
- `:paging-ui` common `*UiTest` on the iOS-simulator gate: state switching (loading/error/empty/list) using `collectAsLazyPagingItems` over controlled `PagingData` flows; append rows via a fake PagingSource that fails the second page; fault-mapper receives the exact fault.
- ABI dumps for `:components` and `:paging-ui` via `updateLegacyAbi`.

## Apply-time fix: offset source keys (:paging)

On-device verification of the sample exposed two bugs in `OffsetPagingSource`: `getRefreshKey` subtracted `pageSize` from the first page's `nextKey`, but that page held `initialLoadSize` items, so a refresh from the top restarted at offset 40; and `prevKey = offset - limit` used the current load's size, so a later prepend skipped items. Fix: a prepend key now means the exclusive end offset (`fetch(max(0, key - loadSize), key - start)`), `prevKey` is the page's own start offset, and the refresh key is the anchored page's start offset. Private class, no ABI change; delta spec `paging` records the contiguity guarantee.

## Apply-time fix: indicator at rest

The indicator's elevation shadow bled below the top edge at rest, so `PullToRefreshBox` composes the indicator only while pulled or refreshing.

## Apply-time note: resource escapes

Compose resources keep `\'` literally; strings use a bare apostrophe.
