package com.bksd.paging.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import com.bksd.components.EmptyView
import com.bksd.components.ErrorView
import com.bksd.components.ListItem
import com.bksd.components.LoadingView
import com.bksd.design.tokens.Tokens
import com.bksd.foundation.Fault
import com.bksd.paging.ui.generated.resources.Res
import com.bksd.paging.ui.generated.resources.paged_empty_title
import com.bksd.paging.ui.generated.resources.paged_error_title
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

internal const val REFRESH_LOADING_TAG = "paging_refresh_loading"

private val RESTORE_WINDOW = 250.milliseconds

@Composable
internal fun <T : Any> PagedContent(
    items: PagedItems<T>,
    state: LazyListState,
    contentPadding: PaddingValues,
    verticalArrangement: Arrangement.Vertical,
    emptyTitle: String?,
    errorTitle: ((Fault?) -> String?)?,
    key: ((T) -> Any)?,
    itemContent: @Composable (T) -> Unit,
) {
    val loadState = items.loadState
    val fullScreen = Modifier.fillMaxSize()
    val fade = Tokens.motion.defaultEffects.spec<Float>()
    val appearedAt = remember { TimeSource.Monotonic.markNow() }
    AnimatedContent(
        targetState = pagedPhase(items.itemCount, loadState),
        modifier = fullScreen,
        transitionSpec = {
            if (appearedAt.elapsedNow() < RESTORE_WINDOW) {
                (EnterTransition.None togetherWith ExitTransition.None).using(null)
            } else {
                (fadeIn(fade) togetherWith fadeOut(fade)).using(null)
            }
        },
    ) { phase ->
        when (phase) {
            PagedPhase.Failed -> {
                Box(modifier = fullScreen, contentAlignment = Alignment.Center) {
                    ErrorView(
                        title =
                            errorTitle?.invoke(loadState.firstFailure()?.faultOrNull())
                                ?: stringResource(Res.string.paged_error_title),
                        onAction = items::retry,
                    )
                }
            }

            PagedPhase.Empty -> {
                Box(modifier = fullScreen, contentAlignment = Alignment.Center) {
                    EmptyView(title = emptyTitle ?: stringResource(Res.string.paged_empty_title))
                }
            }

            PagedPhase.Loading -> {
                Box(modifier = fullScreen.testTag(REFRESH_LOADING_TAG), contentAlignment = Alignment.Center) {
                    LoadingView()
                }
            }

            PagedPhase.Content -> {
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
}

@Preview
@Composable
private fun PagedContentPreview() {
    PagedContent(
        items = flowOf(PagingData.from(List(6) { "Row ${it + 1}" })).collectAsPagedItems(),
        state = rememberLazyListState(),
        contentPadding = PaddingValues(0.dp),
        verticalArrangement = Arrangement.Top,
        emptyTitle = null,
        errorTitle = null,
        key = null,
    ) { row -> ListItem(headline = row) }
}
