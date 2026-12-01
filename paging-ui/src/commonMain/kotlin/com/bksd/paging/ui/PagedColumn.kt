package com.bksd.paging.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import com.bksd.components.ListItem
import com.bksd.components.PullToRefreshBox
import com.bksd.foundation.Fault
import kotlinx.coroutines.flow.flowOf

/**
 * A lazy column over [items] that owns the load states: full-screen loading, error and
 * empty views while nothing is loaded, then the items with an inline append footer.
 * [refreshable] adds pull-to-refresh. [errorTitle] maps a failure's fault to wording;
 * null falls back to the library resource, as does a null [emptyTitle].
 * [onRefreshError] fires once per failed refresh while items stay on screen (for example
 * cached rows while offline), with the failure's fault; presentation is the caller's.
 */
@Composable
public fun <T : Any> PagedColumn(
    items: PagedItems<T>,
    modifier: Modifier = Modifier,
    refreshable: Boolean = false,
    state: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    emptyTitle: String? = null,
    errorTitle: ((Fault?) -> String?)? = null,
    key: ((T) -> Any)? = null,
    onRefreshError: ((Fault?) -> Unit)? = null,
    itemContent: @Composable (T) -> Unit,
) {
    val refresh = items.loadState.refresh
    val currentOnRefreshError by rememberUpdatedState(onRefreshError)
    LaunchedEffect(refresh) {
        if (refresh is LoadState.Error && items.itemCount > 0) {
            currentOnRefreshError?.invoke(refresh.faultOrNull())
        }
    }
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
            refreshing = refresh is LoadState.Loading && items.itemCount > 0,
            onRefresh = items::refresh,
            modifier = modifier,
            indicatorPadding = contentPadding.calculateTopPadding(),
        ) { content() }
    } else {
        Box(modifier = modifier) { content() }
    }
}

@Preview
@Composable
private fun PagedColumnPreview() {
    val items = flowOf(PagingData.from(List(12) { "Row ${it + 1}" })).collectAsPagedItems()
    PagedColumn(items = items) { row -> ListItem(headline = row) }
}
