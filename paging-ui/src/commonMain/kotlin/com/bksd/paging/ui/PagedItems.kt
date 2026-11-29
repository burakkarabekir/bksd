package com.bksd.paging.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.paging.CombinedLoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import kotlinx.coroutines.flow.Flow
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Paged items collected for composition. Every observable property is backed by
 * snapshot state, so composables taking it skip and recompose correctly.
 */
@Stable
public class PagedItems<T : Any> internal constructor(
    private val delegate: LazyPagingItems<T>,
) {
    /** The number of items currently loaded. */
    public val itemCount: Int get() = delegate.itemCount

    /** The current load states of the refresh, prepend and append loads. */
    public val loadState: CombinedLoadStates get() = delegate.loadState

    /** Returns the item at [index], triggering loads near the edges; null for a placeholder. */
    public operator fun get(index: Int): T? = delegate[index]

    /** Returns the item at [index] without triggering loads; null for a placeholder. */
    public fun peek(index: Int): T? = delegate.peek(index)

    /** Reloads the data from the start. */
    public fun refresh() {
        delegate.refresh()
    }

    /** Retries the last failed load. */
    public fun retry() {
        delegate.retry()
    }
}

/** Collects this flow into [PagedItems] for the current composition. */
@Composable
public fun <T : Any> Flow<PagingData<T>>.collectAsPagedItems(
    context: CoroutineContext = EmptyCoroutineContext,
): PagedItems<T> {
    val lazyItems = collectAsLazyPagingItems(context)
    return remember(lazyItems) { PagedItems(lazyItems) }
}
