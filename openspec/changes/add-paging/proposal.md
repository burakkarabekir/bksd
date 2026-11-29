# Proposal

## Why

M3's acceptance needs the sample's Home list paging from dummyjson with loading, empty and error states. AndroidX Paging provides the machinery, but every consumer would otherwise hand-write PagingSources, end-of-pagination logic, and a Throwable bridge for bksd's Fault values.

## What Changes

- New module `:paging`, published as `com.bksd:bksd-paging` (suspend/Flow only):
  - `offsetPagingSource` / `cursorPagingSource` factories over `OffsetPage(items, total?)` and `CursorPage(items, nextCursor?)` (D1, D3)
  - `offsetPager` / `cursorPager` one-calls returning `Flow<PagingData<T>>` with bksd PagingConfig defaults (D1)
  - fetch callbacks return `Outcome<_, Fault>`; failures surface as `LoadResult.Error(FaultException(fault))` (D2, D4)
- `:foundation` gains `FaultException(fault)` — the general Fault↔Throwable bridge (additive, dumps regenerated) (D2)
- Catalog: androidx-paging-common pinned 3.5.3 (plan-sanctioned bump from 3.5.0) (D5)

No **BREAKING** changes (D5).

## Capabilities

### New Capabilities
- `paging`: how bksd apps page remote data — source construction for offset and cursor APIs, end-of-pagination semantics, and typed failure transport.

### Modified Capabilities
- `foundation`: adds the Fault↔Throwable bridge requirement. All deltas are ADDED.

## Impact

- Code: new `paging/` module, `foundation/` (FaultException), `settings.gradle.kts`, `:bom`, catalog, AGENTS.md
- Published artifacts: `bksd-paging` (new), `bksd-foundation` (additive API), `bksd-bom`
- Dependencies: androidx.paging:paging-common 3.5.3 (api), `:foundation` (api)
- Consumers: `:paging-ui` (next change) and the sample's Home list
