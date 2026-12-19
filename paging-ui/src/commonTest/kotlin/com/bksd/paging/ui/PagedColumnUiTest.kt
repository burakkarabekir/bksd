package com.bksd.paging.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isSameInstanceAs
import com.bksd.components.ListItem
import com.bksd.foundation.Fault
import com.bksd.foundation.Outcome
import com.bksd.paging.OffsetPage
import com.bksd.paging.offsetPager
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlin.test.Test

private data object ListFault : Fault

@OptIn(ExperimentalTestApi::class)
class PagedColumnUiTest {
    private fun rows(
        from: Int,
        count: Int,
    ): List<String> = (from until from + count).map { "item-$it" }

    private fun ComposeUiTest.awaitText(text: String) {
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun ComposeUiTest.awaitTag(tag: String) {
        waitUntil(timeoutMillis = 5_000) { onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun ComposeUiTest.setPagedColumn(
        refreshable: Boolean = false,
        errorTitle: ((Fault?) -> String?)? = null,
        onRefreshError: ((Fault?) -> Unit)? = null,
        fetch: suspend (offset: Int, limit: Int) -> Outcome<OffsetPage<String>, Fault>,
    ) {
        setContent {
            val items = remember { offsetPager(pageSize = 2, fetch = fetch) }.collectAsPagedItems()
            PagedColumn(
                items = items,
                modifier = Modifier.fillMaxSize().testTag("paged"),
                refreshable = refreshable,
                errorTitle = errorTitle,
                onRefreshError = onRefreshError,
            ) { row -> ListItem(headline = row) }
        }
    }

    @Test
    fun `first page loading fills the screen`() =
        runComposeUiTest {
            setPagedColumn { _, _ -> awaitCancellation() }
            awaitTag(REFRESH_LOADING_TAG)
            onNodeWithTag(REFRESH_LOADING_TAG).assertExists()
        }

    @Test
    fun `first page failure shows the error view and retries`() =
        runComposeUiTest {
            var calls = 0
            setPagedColumn { _, _ ->
                calls++
                Outcome.Failure(ListFault)
            }
            awaitText("Something went wrong")
            onNodeWithText("Retry").performClick()
            waitUntil(timeoutMillis = 5_000) { calls == 2 }
            assertThat(calls).isEqualTo(2)
        }

    @Test
    fun `fault mapper receives the exact fault`() =
        runComposeUiTest {
            var received: Fault? = null
            setPagedColumn(
                errorTitle = { fault ->
                    received = fault
                    "Custom failure"
                },
            ) { _, _ -> Outcome.Failure(ListFault) }
            awaitText("Custom failure")
            assertThat(received).isSameInstanceAs(ListFault)
        }

    @Test
    fun `settled empty list shows the empty view`() =
        runComposeUiTest {
            setPagedColumn { _, _ -> Outcome.Success(OffsetPage(emptyList())) }
            awaitText("Nothing here yet")
        }

    @Test
    fun `append failure keeps items and retries inline`() =
        runComposeUiTest {
            var appendCalls = 0
            setPagedColumn { offset, limit ->
                if (offset == 0) {
                    Outcome.Success(OffsetPage(rows(offset, limit)))
                } else {
                    appendCalls++
                    Outcome.Failure(ListFault)
                }
            }
            awaitText("Couldn't load more")
            onNodeWithText("item-0").assertExists()
            onNodeWithText("Retry").performClick()
            waitUntil(timeoutMillis = 5_000) { appendCalls == 2 }
            assertThat(appendCalls).isEqualTo(2)
        }

    @Test
    fun `pull to refresh reloads from the first page`() =
        runComposeUiTest {
            var firstPageCalls = 0
            setPagedColumn(refreshable = true) { offset, limit ->
                if (offset == 0) firstPageCalls++
                Outcome.Success(OffsetPage(rows(offset, limit), total = 6))
            }
            awaitText("item-0")
            onNodeWithTag("paged").performTouchInput { swipeDown() }
            waitUntil(timeoutMillis = 5_000) { firstPageCalls == 2 }
            assertThat(firstPageCalls).isEqualTo(2)
        }

    @Test
    fun `append helpers render inside a custom list`() =
        runComposeUiTest {
            setContent {
                val items =
                    remember {
                        offsetPager(pageSize = 2) { offset, limit ->
                            if (offset == 0) Outcome.Success(OffsetPage(rows(offset, limit))) else awaitCancellation()
                        }
                    }.collectAsPagedItems()
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    pagedItems(items = items) { row -> ListItem(headline = row) }
                    appendStateItem(items = items)
                }
            }
            awaitText("item-0")
            awaitTag(APPEND_LOADING_TAG)
        }

    @Test
    fun `refresh failure over shown items reports the fault once`() =
        runComposeUiTest {
            var firstPageCalls = 0
            val reported = mutableListOf<Fault?>()
            setPagedColumn(refreshable = true, onRefreshError = { reported += it }) { offset, limit ->
                if (offset == 0) firstPageCalls++
                if (firstPageCalls >
                    1
                ) {
                    Outcome.Failure(ListFault)
                } else {
                    Outcome.Success(OffsetPage(rows(offset, limit), total = 6))
                }
            }
            awaitText("item-0")
            onNodeWithTag("paged").performTouchInput { swipeDown() }
            waitUntil(timeoutMillis = 5_000) { reported.isNotEmpty() }
            waitForIdle()
            assertThat(reported).containsExactly(ListFault)
            onNodeWithText("item-0").assertExists()
        }

    @Test
    fun `refresh failure with nothing shown stays silent`() =
        runComposeUiTest {
            val reported = mutableListOf<Fault?>()
            setPagedColumn(onRefreshError = { reported += it }) { _, _ -> Outcome.Failure(ListFault) }
            awaitText("Something went wrong")
            assertThat(reported).isEmpty()
        }

    @Test
    fun `items arriving behind an in-flight append start at the top`() =
        runComposeUiTest {
            val appendGate = CompletableDeferred<Unit>()
            setContent {
                val items =
                    remember {
                        Pager(PagingConfig(pageSize = 20, enablePlaceholders = false)) {
                            object : PagingSource<Int, String>() {
                                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, String> =
                                    when (params.key) {
                                        null -> {
                                            LoadResult.Page(emptyList(), prevKey = null, nextKey = 0)
                                        }

                                        else -> {
                                            appendGate.await()
                                            LoadResult.Page(rows(0, 60), prevKey = null, nextKey = null)
                                        }
                                    }

                                override fun getRefreshKey(state: PagingState<Int, String>): Int? = null
                            }
                        }.flow
                    }.collectAsPagedItems()
                PagedColumn(items = items, modifier = Modifier.fillMaxSize()) { row -> ListItem(headline = row) }
            }
            awaitTag(REFRESH_LOADING_TAG)
            appendGate.complete(Unit)
            awaitText("item-0")
            onNodeWithText("item-0").assertIsDisplayed()
        }
}
