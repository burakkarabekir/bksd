package com.bksd.paging

import androidx.paging.PagingConfig
import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import androidx.paging.PagingState
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import com.bksd.foundation.Fault
import com.bksd.foundation.FaultException
import com.bksd.foundation.Outcome
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

private data object ListFault : Fault

class PagingSourceTest {
    private fun items(
        from: Int,
        count: Int,
    ): List<String> = (from until from + count).map { "item-$it" }

    @Test
    fun `offset pages advance by received items`() =
        runTest {
            var lastOffset = -1
            val source =
                offsetPagingSource { offset, limit ->
                    lastOffset = offset
                    Outcome.Success(OffsetPage(items(offset, limit)))
                }

            val first =
                source.load(
                    LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false),
                ) as LoadResult.Page
            assertThat(lastOffset).isEqualTo(0)
            assertThat(first.nextKey).isEqualTo(20)

            val second =
                source.load(
                    LoadParams.Append(key = 20, loadSize = 20, placeholdersEnabled = false),
                ) as LoadResult.Page
            assertThat(lastOffset).isEqualTo(20)
            assertThat(second.nextKey).isEqualTo(40)
        }

    @Test
    fun `total ends pagination exactly even on a full page`() =
        runTest {
            val source =
                offsetPagingSource { offset, limit ->
                    Outcome.Success(OffsetPage(items(offset, limit), total = 40))
                }

            val last =
                source.load(
                    LoadParams.Append(key = 20, loadSize = 20, placeholdersEnabled = false),
                ) as LoadResult.Page
            assertThat(last.nextKey).isNull()
        }

    @Test
    fun `short page ends pagination without a total`() =
        runTest {
            val source =
                offsetPagingSource { offset, _ ->
                    Outcome.Success(OffsetPage(items(offset, 5)))
                }

            val page =
                source.load(
                    LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false),
                ) as LoadResult.Page
            assertThat(page.nextKey).isNull()
        }

    @Test
    fun `prepend loads the window ending at its key`() =
        runTest {
            var fetched = -1 to -1
            val source =
                offsetPagingSource { offset, limit ->
                    fetched = offset to limit
                    Outcome.Success(OffsetPage(items(offset, limit)))
                }

            val page =
                source.load(
                    LoadParams.Prepend(key = 60, loadSize = 20, placeholdersEnabled = false),
                ) as LoadResult.Page
            assertThat(fetched).isEqualTo(40 to 20)
            assertThat(page.prevKey).isEqualTo(40)
            assertThat(page.nextKey).isEqualTo(60)

            val first =
                source.load(
                    LoadParams.Prepend(key = 10, loadSize = 20, placeholdersEnabled = false),
                ) as LoadResult.Page
            assertThat(fetched).isEqualTo(0 to 10)
            assertThat(first.prevKey).isNull()
        }

    @Test
    fun `refresh key restarts at the anchored page start`() =
        runTest {
            val source =
                offsetPagingSource { offset, limit ->
                    Outcome.Success(OffsetPage(items(offset, limit), total = 200))
                }
            val config = PagingConfig(pageSize = 20, enablePlaceholders = false)
            val first =
                source.load(
                    LoadParams.Refresh(key = null, loadSize = 60, placeholdersEnabled = false),
                ) as LoadResult.Page
            val second =
                source.load(
                    LoadParams.Append(key = 60, loadSize = 20, placeholdersEnabled = false),
                ) as LoadResult.Page
            val pages = listOf(first, second)

            val atTop = PagingState(pages = pages, anchorPosition = 0, config = config, leadingPlaceholderCount = 0)
            assertThat(source.getRefreshKey(atTop)).isEqualTo(0)

            val inSecond = PagingState(pages = pages, anchorPosition = 70, config = config, leadingPlaceholderCount = 0)
            assertThat(source.getRefreshKey(inSecond)).isEqualTo(60)
        }

    @Test
    fun `offset fetch fault surfaces through the bridge`() =
        runTest {
            val source = offsetPagingSource<String> { _, _ -> Outcome.Failure(ListFault) }

            val result = source.load(LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))

            val error = (result as LoadResult.Error).throwable as FaultException
            assertThat(error.fault).isSameInstanceAs(ListFault)
        }

    @Test
    fun `cursor chains and null cursor ends pagination`() =
        runTest {
            var lastCursor: String? = "unset"
            val source =
                cursorPagingSource { cursor ->
                    lastCursor = cursor
                    when (cursor) {
                        null -> Outcome.Success(CursorPage(items(0, 20), nextCursor = "page-2"))
                        else -> Outcome.Success(CursorPage(items(20, 5), nextCursor = null))
                    }
                }

            val first =
                source.load(
                    LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false),
                ) as LoadResult.Page
            assertThat(lastCursor).isNull()
            assertThat(first.nextKey).isEqualTo("page-2")

            val second =
                source.load(
                    LoadParams.Append(key = "page-2", loadSize = 20, placeholdersEnabled = false),
                ) as LoadResult.Page
            assertThat(lastCursor).isEqualTo("page-2")
            assertThat(second.nextKey).isNull()
        }

    @Test
    fun `cursor fetch fault surfaces through the bridge`() =
        runTest {
            val source = cursorPagingSource<String> { _ -> Outcome.Failure(ListFault) }

            val result = source.load(LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))

            val error = (result as LoadResult.Error).throwable as FaultException
            assertThat(error.fault).isSameInstanceAs(ListFault)
        }
}
