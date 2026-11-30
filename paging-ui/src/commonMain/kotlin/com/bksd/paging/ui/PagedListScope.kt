package com.bksd.paging.ui

import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.paging.LoadState
import com.bksd.foundation.Fault
import com.bksd.paging.ui.generated.resources.Res
import com.bksd.paging.ui.generated.resources.paged_append_error
import org.jetbrains.compose.resources.stringResource

/** Emits one lazy item per loaded entry of [items]; placeholder slots are skipped. */
public fun <T : Any> LazyListScope.pagedItems(
    items: PagedItems<T>,
    key: ((T) -> Any)? = null,
    itemContent: @Composable (T) -> Unit,
) {
    items(
        count = items.itemCount,
        key = key?.let { keyOf -> { index -> items.peek(index)?.let(keyOf) ?: index } },
    ) { index ->
        items[index]?.let { item -> itemContent(item) }
    }
}

/**
 * Emits the append footer for [items]: an inline loading row while the next page loads,
 * an inline retry row when it failed, nothing otherwise — and nothing while no items are
 * loaded, so a lone footer never becomes the list's scroll anchor. [errorMessage] maps the failure's
 * fault to wording; null falls back to the library resource.
 */
public fun LazyListScope.appendStateItem(
    items: PagedItems<*>,
    errorMessage: ((Fault?) -> String?)? = null,
) {
    if (items.itemCount == 0) return
    when (val append = items.loadState.append) {
        is LoadState.Loading -> {
            item(key = APPEND_LOADING_TAG) { AppendLoadingRow() }
        }

        is LoadState.Error -> {
            item(key = "paging_append_error") {
                AppendErrorRow(
                    message =
                        errorMessage?.invoke(append.faultOrNull()) ?: stringResource(Res.string.paged_append_error),
                    onRetry = items::retry,
                )
            }
        }

        is LoadState.NotLoading -> {}
    }
}
