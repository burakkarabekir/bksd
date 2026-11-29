package com.bksd.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.bksd.foundation.Fault
import com.bksd.foundation.FaultException
import com.bksd.foundation.Outcome

/**
 * A [PagingSource] over an offset/limit API. Fetch failures surface as
 * `LoadResult.Error(FaultException(fault))`.
 */
public fun <T : Any> offsetPagingSource(
    fetch: suspend (offset: Int, limit: Int) -> Outcome<OffsetPage<T>, Fault>,
): PagingSource<Int, T> = OffsetPagingSource(fetch)

private class OffsetPagingSource<T : Any>(
    private val fetch: suspend (offset: Int, limit: Int) -> Outcome<OffsetPage<T>, Fault>,
) : PagingSource<Int, T>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        val offset = params.key ?: 0
        val limit = params.loadSize
        return when (val outcome = fetch(offset, limit)) {
            is Outcome.Failure -> LoadResult.Error(FaultException(outcome.error))
            is Outcome.Success -> {
                val page = outcome.value
                val nextOffset = offset + page.items.size
                val ended =
                    when (val total = page.total) {
                        null -> page.items.size < limit
                        else -> nextOffset >= total
                    }
                LoadResult.Page(
                    data = page.items,
                    prevKey = if (offset == 0) null else (offset - limit).coerceAtLeast(0),
                    nextKey = if (ended) null else nextOffset,
                )
            }
        }
    }

    override fun getRefreshKey(state: PagingState<Int, T>): Int? {
        val anchor = state.anchorPosition ?: return null
        val page = state.closestPageToPosition(anchor) ?: return null
        val prev = page.prevKey
        if (prev != null) return prev + state.config.pageSize
        return page.nextKey?.let { (it - state.config.pageSize).coerceAtLeast(0) }
    }
}
