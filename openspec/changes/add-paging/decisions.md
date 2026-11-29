# Decisions: add-paging

Confirmed with Burak on 2026-11-29 (standing rule: decisions recorded directly after the summary).

## Summary

`:paging` ships offset and cursor PagingSource factories plus one-call pager flows over AndroidX paging-common 3.5.3, with failures carried as Fault values through a new `FaultException` bridge in `:foundation`. Page models: `OffsetPage(items, total?)` and `CursorPage(items, nextCursor?)`.

## Decisions

### D1 - Surface
- **Question**: Sources only, or also pager-flow one-calls?
- **Decision**: Both: `offsetPagingSource`/`cursorPagingSource` factories and `offsetPager`/`cursorPager` returning `Flow<PagingData<T>>`. PagingConfig defaults: placeholders off, prefetchDistance = pageSize, library-default initial load size; `pageSize` is the required parameter.
- **Alternatives**: Sources only.
- **Depends on**: -

### D2 - Fault bridge in foundation
- **Question**: Paging transports errors as Throwable; where does the Fault bridge live?
- **Decision**: `public class FaultException(public val fault: Fault) : Exception()` in `:foundation` — a general bridge any Throwable-based API can reuse. `:paging` wraps each failed fetch into `LoadResult.Error(FaultException(fault))`; `:paging-ui` unwraps for the error views.
- **Alternatives**: A paging-local exception.
- **Depends on**: -

### D3 - Page models
- **Question**: What do the page models carry?
- **Decision**: `OffsetPage<T>(items, total: Int? = null)` — with total, end-of-pagination is exact (offset + items.size >= total); without, a page shorter than requested ends pagination. `CursorPage<T>(items, nextCursor: String?)` — null cursor ends pagination. String cursors in 0.1; a generic key variant can arrive later as an overload.
- **Alternatives**: Items-only offset pages; generic cursor key now.
- **Depends on**: D1

### D4 - Fetch signature and refresh
- **Question**: What do fetch callbacks return and how does refresh behave?
- **Decision**: Fetch returns `Outcome<Page, Fault>` (the root Fault, so any module's errors flow through without a :network dependency). Offset refresh key is the standard anchor-based computation; cursor refresh restarts from null.
- **Alternatives**: NetworkFault-typed fetch (couples paging to network).
- **Depends on**: D2

### D5 - Version and compatibility
- **Question**: Which paging version, and is anything breaking?
- **Decision**: androidx.paging:paging-common 3.5.3 (latest stable; iOS targets verified on Google Maven; the plan's 3.5.0 row says to check for newer at setup), `api` scope since PagingSource/PagingData/Flow appear in signatures. Additive only: `bksd-paging` is new, `:foundation` gains one additive class with regenerated dumps.
- **Alternatives**: Keeping 3.5.0; 3.6.0-alpha01.
- **Depends on**: -

## Facts

- paging-common publishes iosArm64/iosSimulatorArm64; latest stable 3.5.3, latest overall 3.6.0-alpha01 - source: dl.google.com androidx/paging group index (2026-11-29)
- `paging` exposes suspend functions and Flow and does not apply the Compose compiler - source: `AGENTS.md`
- dummyjson /products returns limit/skip/total - source: add-network decisions (D7)
- LoadResult.Error carries a Throwable - source: AndroidX Paging API
- M3 is done when a paged list loads with loading, empty and error states - source: `docs/plan.md` section 11

## Out of scope

- RemoteMediator / layered caching
- Jumping support and placeholders
- paging-compose interop (that is :paging-ui, next change)
- A -testing artifact (sources are tested by calling load directly)

## Deferred

- A generic-key cursor overload - settle before: a consumer that needs non-String cursors
