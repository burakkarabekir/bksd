package com.bksd.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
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

/**
 * A cold [Flow] of [PagingData] that pages from a local cache while filling it from an
 * offset API, without depending on any database library. Opening it emits the cached
 * items and starts a refresh at once.
 *
 * - [fetch] returns cache rows: map remote items and assign their order inside it.
 * - [cachedCount] returns how many rows the cache holds; appends fetch from that offset,
 *   since the cache is always a prefix of the remote list.
 * - [writePage] stores a fetched page; with `replaceAll` it must clear the cache and
 *   insert the page in one transaction.
 * - [cachedPagingSource] reads the cache and must invalidate itself on writes, as a
 *   Room paging source does.
 *
 * A failed fetch surfaces as a load error carrying `FaultException(fault)` and leaves
 * the cache untouched.
 */
@OptIn(ExperimentalPagingApi::class)
public fun <T : Any> cachedOffsetPager(
    pageSize: Int,
    fetch: suspend (offset: Int, limit: Int) -> Outcome<OffsetPage<T>, Fault>,
    cachedCount: suspend () -> Int,
    writePage: suspend (items: List<T>, replaceAll: Boolean) -> Unit,
    cachedPagingSource: () -> PagingSource<Int, T>,
): Flow<PagingData<T>> =
    Pager(
        config = pagingConfig(pageSize),
        remoteMediator = OffsetRemoteMediator(fetch, cachedCount, writePage),
        pagingSourceFactory = cachedPagingSource,
    ).flow
