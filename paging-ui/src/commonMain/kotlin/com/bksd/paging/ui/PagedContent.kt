package com.bksd.paging.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.bksd.components.EmptyView
import com.bksd.components.ErrorView
import com.bksd.components.ListItem
import com.bksd.components.LoadingView
import com.bksd.foundation.Fault
import com.bksd.paging.ui.generated.resources.Res
import com.bksd.paging.ui.generated.resources.paged_empty_title
import com.bksd.paging.ui.generated.resources.paged_error_title
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource

internal const val REFRESH_LOADING_TAG = "paging_refresh_loading"

@Composable
internal fun <T : Any> PagedContent(
    items: LazyPagingItems<T>,
    state: LazyListState,
    contentPadding: PaddingValues,
    verticalArrangement: Arrangement.Vertical,
    emptyTitle: String?,
    errorTitle: ((Fault?) -> String?)?,
    key: ((T) -> Any)?,
    itemContent: @Composable (T) -> Unit,
) {
    val loadState = items.loadState
    val refresh = loadState.refresh
    val isEmpty = items.itemCount == 0
    val fullScreen = Modifier.fillMaxSize()
    when {
        isEmpty && refresh is LoadState.Loading -> {
            Box(modifier = fullScreen.testTag(REFRESH_LOADING_TAG), contentAlignment = Alignment.Center) {
                LoadingView()
            }
        }

        isEmpty && refresh is LoadState.Error -> {
            Box(modifier = fullScreen, contentAlignment = Alignment.Center) {
                ErrorView(
                    title = errorTitle?.invoke(refresh.faultOrNull()) ?: stringResource(Res.string.paged_error_title),
                    onAction = items::retry,
                )
            }
        }

        isEmpty && loadState.append.endOfPaginationReached -> {
            Box(modifier = fullScreen, contentAlignment = Alignment.Center) {
                EmptyView(title = emptyTitle ?: stringResource(Res.string.paged_empty_title))
            }
        }

        else -> {
            LazyColumn(
                modifier = fullScreen,
                state = state,
                contentPadding = contentPadding,
                verticalArrangement = verticalArrangement,
            ) {
                pagedItems(items = items, key = key, itemContent = itemContent)
                appendStateItem(items = items, errorMessage = errorTitle)
            }
        }
    }
}

@Preview
@Composable
private fun PagedContentPreview() {
    PagedContent(
        items = flowOf(PagingData.from(List(6) { "Row ${it + 1}" })).collectAsLazyPagingItems(),
        state = rememberLazyListState(),
        contentPadding = PaddingValues(0.dp),
        verticalArrangement = Arrangement.Top,
        emptyTitle = null,
        errorTitle = null,
        key = null,
    ) { row -> ListItem(headline = row) }
}
