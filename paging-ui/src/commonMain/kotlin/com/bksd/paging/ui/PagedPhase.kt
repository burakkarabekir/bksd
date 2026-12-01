package com.bksd.paging.ui

import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState

internal enum class PagedPhase { Failed, Empty, Loading, Content }

internal fun pagedPhase(
    itemCount: Int,
    loadState: CombinedLoadStates,
): PagedPhase =
    when {
        itemCount > 0 -> PagedPhase.Content
        loadState.firstFailure() != null -> PagedPhase.Failed
        loadState.refresh is LoadState.NotLoading && loadState.append.endOfPaginationReached -> PagedPhase.Empty
        else -> PagedPhase.Loading
    }

internal fun CombinedLoadStates.firstFailure(): LoadState.Error? =
    refresh as? LoadState.Error ?: append as? LoadState.Error
