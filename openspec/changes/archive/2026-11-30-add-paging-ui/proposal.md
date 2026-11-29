# Proposal

## Why

M3 closes when the sample pages a dummyjson list with loading, empty and error states. `:paging` produces `Flow<PagingData<T>>`, but rendering it still means hand-wiring LazyPagingItems load states to components' views in every app — and bksd has no pull-to-refresh, which the user confirmed is core for 0.1.

## What Changes

- New module `:paging-ui`, published as `com.bksd:bksd-paging-ui` (Compose):
  - `PagedColumn(items, ...)` one-call: owns the LazyColumn, switches full-screen refresh states to LoadingView / EmptyView / ErrorView, renders the append footer, and optionally wraps itself in pull-to-refresh (D1, D4)
  - `LazyListScope.pagedItems` and `LazyListScope.appendStateItem` granular helpers for custom layouts (D1)
  - Wording from paging-ui's own overridable string resources, with an optional `(Fault?) -> String?` mapper over the unwrapped `FaultException` fault (D2)
  - Append failure renders an inline retry row calling `retry()`; appending renders an inline loading row (D3)
- `:components` gains `PullToRefreshBox(refreshing, onRefresh, content)` — a token-styled, nested-scroll pull-to-refresh container, no Material dependency (D4)
- `:paging` offset source fix: refresh and prepend keys keep the loaded window contiguous (found verifying the sample on device)
- Catalog: `androidx-paging-compose` 3.5.3 (D5)
- Sample: a paged dummyjson list demo proving M3's acceptance

No **BREAKING** changes (D5).

## Capabilities

### New Capabilities
- `paging-ui`: how paged data renders — load-state switching, append-row behavior, fault unwrapping to wording, and pull-to-refresh wiring.

### Modified Capabilities
- `components`: adds the pull-to-refresh container requirement.
- `paging`: adds the contiguous-window requirement for offset sources. All deltas are ADDED.

## Impact

- Code: new `paging-ui/` module, `components/` (PullToRefreshBox), `settings.gradle.kts`, `:bom`, catalog, sample, AGENTS.md
- Published artifacts: `bksd-paging-ui` (new), `bksd-components` (additive API), `bksd-bom`
- Dependencies: androidx.paging:paging-compose 3.5.3 (api), `:paging` (api), `:components` (api)
- Consumers: the sample's paged list demo; app list screens
