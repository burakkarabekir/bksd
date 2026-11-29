# Decisions: add-paging-ui

Confirmed with Burak on 2026-11-30 (standing rule: decisions recorded directly after the summary).

## Summary

`:paging-ui` renders paged data with components' views: a one-call `PagedColumn` owning the list, refresh states and the append footer, plus granular LazyListScope helpers. Pull-to-refresh ships now as a generic `PullToRefreshBox` in `:components`, wired into PagedColumn. Wording defaults come from overridable resources with an optional Fault-aware mapper.

## Decisions

### D1 - Surface
- **Question**: Full-service list or granular helpers only?
- **Decision**: Both: `PagedColumn(items, ...)` owning the LazyColumn, refresh-state switching (LoadingView / EmptyView / ErrorView) and the append footer; plus `LazyListScope.pagedItems` and `LazyListScope.appendStateItem` for custom layouts.
- **Alternatives**: Granular only.
- **Depends on**: -

### D2 - Wording
- **Question**: Where does error/empty wording come from, given the SDK-never-decides-wording rule?
- **Decision**: Overridable resource defaults (generic empty/error/append strings live in paging-ui's own compose resources, since each module's generated Res is internal), and an optional `errorTitle: (Fault?) -> String?` mapper receiving the unwrapped FaultException fault for precise app wording; a null mapping falls back to the resource default.
- **Alternatives**: Required text parameters on every call.
- **Depends on**: D1

### D3 - Append states
- **Question**: How does a mid-list (append) failure present?
- **Decision**: A compact inline row at the list end: short message plus a retry button calling `items.retry()`; while appending, a small inline loading row renders.
- **Alternatives**: Snackbar-based append errors.
- **Depends on**: D1

### D4 - Pull-to-refresh now, in components
- **Question**: Is pull-to-refresh part of 0.1 (the user said yes), and where does it live?
- **Decision**: `PullToRefreshBox(refreshing, onRefresh, modifier, content)` ships in `:components` as a generic container (nested-scroll based, threshold-triggered, token-styled indicator; no Material dependency). `PagedColumn(refreshable = true)` wires it to `items.refresh()` and the refresh LoadState. Placement in components is the delegated design call: any scrollable can use it, and paging-ui already depends on components.
- **Alternatives**: PTR local to paging-ui; deferring PTR.
- **Depends on**: D1

### D5 - Dependencies and compatibility
- **Question**: Which artifacts and scopes?
- **Decision**: androidx.paging:paging-compose 3.5.3 (multiplatform with iOS targets, verified) as `api` — `LazyPagingItems` appears in signatures; `:paging` and `:components` as `api` per the AGENTS dependency row. cmp.library convention. Additive only: `bksd-paging-ui` is new, `bksd-components` gains PullToRefreshBox.
- **Alternatives**: Collecting PagingData without paging-compose.
- **Depends on**: D4

## Facts

- paging-compose 3.5.3 publishes iosArm64/iosSimulatorArm64 - source: dl.google.com androidx/paging group index (2026-11-30)
- `paging-ui` depends on `paging` and `components` - source: `AGENTS.md` dependency rules
- Load errors carry `FaultException(fault)` from :paging - source: add-paging decisions D2
- Compose foundation ships no pull-to-refresh primitive; Material3's is off-limits - source: CMP artifact survey; AGENTS Material rule
- M3 is done when a paged list loads with loading, empty and error states - source: `docs/plan.md` section 11

## Out of scope

- Grids and staggered layouts (LazyColumn only in 0.1)
- Placeholders and separators helpers
- Snackbar-based load-state reporting

## Deferred

- A PagedGrid variant - settle before: a consumer that needs grids
