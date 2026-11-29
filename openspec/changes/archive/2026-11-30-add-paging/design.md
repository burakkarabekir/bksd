# Design

## Public API

Additive. `:paging` in `com.bksd.paging`; the bridge in `com.bksd.foundation`. No expect/actual anywhere. paging-common types in signatures make it `api`.

```kotlin
// com.bksd.foundation (module :foundation, additive)

/** Carries a [Fault] through APIs that transport errors as exceptions. */
public class FaultException(
    public val fault: Fault,
) : Exception()
```

```kotlin
// com.bksd.paging (new module :paging)

/** One offset page. With [total], end-of-pagination is exact; without it, a short page ends it. */
public class OffsetPage<T>(
    public val items: List<T>,
    public val total: Int? = null,
)

/** One cursor page. A null [nextCursor] ends pagination. */
public class CursorPage<T>(
    public val items: List<T>,
    public val nextCursor: String?,
)

/** A PagingSource over an offset/limit API. Failures surface as LoadResult.Error(FaultException). */
public fun <T : Any> offsetPagingSource(
    fetch: suspend (offset: Int, limit: Int) -> Outcome<OffsetPage<T>, Fault>,
): PagingSource<Int, T>

/** A PagingSource over a cursor API; refresh restarts from the first page. */
public fun <T : Any> cursorPagingSource(
    fetch: suspend (cursor: String?) -> Outcome<CursorPage<T>, Fault>,
): PagingSource<String, T>

/** A cold Flow<PagingData> over [offsetPagingSource] with bksd defaults (no placeholders, prefetch = pageSize). */
public fun <T : Any> offsetPager(
    pageSize: Int,
    fetch: suspend (offset: Int, limit: Int) -> Outcome<OffsetPage<T>, Fault>,
): Flow<PagingData<T>>

/** A cold Flow<PagingData> over [cursorPagingSource] with the same defaults. */
public fun <T : Any> cursorPager(
    pageSize: Int,
    fetch: suspend (cursor: String?) -> Outcome<CursorPage<T>, Fault>,
): Flow<PagingData<T>>
```

## Context

See proposal.md — Why, and the delta specs for behavior. Constraints: suspend/Flow-only module, Fault-value errors (never raw Throwables in bksd semantics), paging-common 3.5.3 pinned.

## Goals / Non-Goals

**Goals:**
- A dummyjson-style list pages with one `offsetPager` call in the sample
- Typed faults reach paging-ui intact for ErrorView rendering

**Non-Goals:**
- RemoteMediator, placeholders, jumping, generic cursor keys, a testing artifact (decisions: Out of scope)

## Decisions

- **Sources are internal classes behind public factory functions** (platform-declaration rule): `OffsetPagingSource` computes keys as `prevKey = offset - limit (null at 0)`, `nextKey = offset + items.size` (null at end); end detection per D3. `getRefreshKey` uses the standard anchor-position computation. Cursor source: `prevKey` always null (forward-only), refresh key null.
- **Fetch dispatches on the caller's context**: Paging invokes load on the Pager's worker; fetch implementations (safeCall) are main-safe already, so no DispatcherProvider parameter — recorded as the module's concurrency stance.
- **Pager creation**: `Pager(PagingConfig(pageSize, prefetchDistance = pageSize, enablePlaceholders = false)) { source }.flow` — a new source per flow materialization, as Paging requires.
- **Cancellation**: factories never catch; Paging itself handles CancellationException from load.
- **Tests call `load` directly** with `LoadParams.Refresh/Append` (no differ needed): offset advance, exact-total end, short-page end, cursor chaining, null-cursor end, fault-in-error for both kinds, refresh-key computation. FaultException round-trip tests live in foundation's commonTest.

## Risks / Trade-offs

- [paging-common 3.5.3 bumps the plan's 3.5.0 pin] → sanctioned by the plan's own "check for newer" note; recorded in decisions D5.
- [String-only cursors] → generic overload deferred until a consumer needs it; additive later.
- [No DispatcherProvider in fetch] → fetch implementations are suspend and main-safe by bksd convention; revisit only if a consumer must pin fetch dispatching.

## Migration Plan

Additive: new artifact + one new foundation class (dumps regenerated in the same commit). No external consumers.
