package com.bksd.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.bksd.foundation.Fault
import com.bksd.foundation.FaultException
import com.bksd.foundation.Outcome

/**
 * A [PagingSource] over a cursor API; refresh restarts from the first page.
 * Fetch failures surface as `LoadResult.Error(FaultException(fault))`.
 */
public fun <T : Any> cursorPagingSource(
    fetch: suspend (cursor: String?) -> Outcome<CursorPage<T>, Fault>,
): PagingSource<String, T> = CursorPagingSource(fetch)

private class CursorPagingSource<T : Any>(
    private val fetch: suspend (cursor: String?) -> Outcome<CursorPage<T>, Fault>,
) : PagingSource<String, T>() {
    override suspend fun load(params: LoadParams<String>): LoadResult<String, T> =
        when (val outcome = fetch(params.key)) {
            is Outcome.Failure -> {
                LoadResult.Error(FaultException(outcome.error))
            }

            is Outcome.Success -> {
                LoadResult.Page(
                    data = outcome.value.items,
                    prevKey = null,
                    nextKey = outcome.value.nextCursor,
                )
            }
        }

    override fun getRefreshKey(state: PagingState<String, T>): String? = null
}
