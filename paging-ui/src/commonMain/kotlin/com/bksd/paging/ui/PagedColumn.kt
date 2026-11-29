package com.bksd.paging.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.bksd.components.ListItem
import com.bksd.components.PullToRefreshBox
import com.bksd.foundation.Fault
import kotlinx.coroutines.flow.flowOf

/**
 * A lazy column over [items] that owns the load states: full-screen loading, error and
 * empty views while nothing is loaded, then the items with an inline append footer.
 * [refreshable] adds pull-to-refresh. [errorTitle] maps a failure's fault to wording;
 * null falls back to the library resource, as does a null [emptyTitle].
 */
@Composable
public fun <T : Any> PagedColumn(
    items: LazyPagingItems<T>,
    modifier: Modifier = Modifier,
    refreshable: Boolean = false,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    emptyTitle: String? = null,
    errorTitle: ((Fault?) -> String?)? = null,
    key: ((T) -> Any)? = null,
    itemContent: @Composable (T) -> Unit,
) {
    val content: @Composable () -> Unit = {
        PagedContent(
            items = items,
            state = state,
            contentPadding = contentPadding,
            verticalArrangement = verticalArrangement,
            emptyTitle = emptyTitle,
            errorTitle = errorTitle,
            key = key,
            itemContent = itemContent,
        )
    }
    if (refreshable) {
        PullToRefreshBox(
            refreshing = items.loadState.refresh is LoadState.Loading && items.itemCount > 0,
            onRefresh = items::refresh,
            modifier = modifier,
        ) { content() }
    } else {
        Box(modifier = modifier) { content() }
    }
}

@Preview
@Composable
private fun PagedColumnPreview() {
    val items = flowOf(PagingData.from(List(12) { "Row ${it + 1}" })).collectAsLazyPagingItems()
    PagedColumn(items = items) { row -> ListItem(headline = row) }
}
