package com.bksd.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.bksd.foundation.Fault
import com.bksd.foundation.FaultException
import com.bksd.foundation.Outcome

@OptIn(ExperimentalPagingApi::class)
internal class OffsetRemoteMediator<T : Any>(
    private val fetch: suspend (offset: Int, limit: Int) -> Outcome<OffsetPage<T>, Fault>,
    private val cachedCount: suspend () -> Int,
    private val writePage: suspend (items: List<T>, replaceAll: Boolean) -> Unit,
) : RemoteMediator<Int, T>() {
    override suspend fun initialize(): InitializeAction = InitializeAction.LAUNCH_INITIAL_REFRESH

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, T>,
    ): MediatorResult =
        when (loadType) {
            LoadType.PREPEND -> MediatorResult.Success(endOfPaginationReached = true)
            LoadType.REFRESH -> loadPage(offset = 0, limit = state.config.initialLoadSize, replaceAll = true)
            LoadType.APPEND -> loadPage(offset = cachedCount(), limit = state.config.pageSize, replaceAll = false)
        }

    private suspend fun loadPage(
        offset: Int,
        limit: Int,
        replaceAll: Boolean,
    ): MediatorResult =
        when (val outcome = fetch(offset, limit)) {
            is Outcome.Failure -> {
                MediatorResult.Error(FaultException(outcome.error))
            }

            is Outcome.Success -> {
                val page = outcome.value
                writePage(page.items, replaceAll)
                MediatorResult.Success(endOfPaginationReached = page.isLast(offset, limit))
            }
        }
}
