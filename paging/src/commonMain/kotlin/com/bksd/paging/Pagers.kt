package com.bksd.paging

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.bksd.foundation.Fault
import com.bksd.foundation.Outcome
import kotlinx.coroutines.flow.Flow

private fun pagingConfig(pageSize: Int): PagingConfig =
    PagingConfig(
        pageSize = pageSize,
        prefetchDistance = pageSize,
        enablePlaceholders = false,
    )

/** A cold [Flow] of [PagingData] over [offsetPagingSource] with bksd defaults. */
public fun <T : Any> offsetPager(
    pageSize: Int,
    fetch: suspend (offset: Int, limit: Int) -> Outcome<OffsetPage<T>, Fault>,
): Flow<PagingData<T>> = Pager(pagingConfig(pageSize)) { offsetPagingSource(fetch) }.flow

/** A cold [Flow] of [PagingData] over [cursorPagingSource] with bksd defaults. */
public fun <T : Any> cursorPager(
    pageSize: Int,
    fetch: suspend (cursor: String?) -> Outcome<CursorPage<T>, Fault>,
): Flow<PagingData<T>> = Pager(pagingConfig(pageSize)) { cursorPagingSource(fetch) }.flow
