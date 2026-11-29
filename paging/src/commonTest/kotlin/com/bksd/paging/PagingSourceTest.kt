package com.bksd.paging

import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import com.bksd.foundation.Fault
import com.bksd.foundation.FaultException
import com.bksd.foundation.Outcome
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

private data object ListFault : Fault

class PagingSourceTest {

    private fun items(from: Int, count: Int): List<String> = (from until from + count).map { "item-$it" }

    @Test
    fun `offset pages advance by received items`() =
        runTest {
            var lastOffset = -1
            val source =
                offsetPagingSource { offset, limit ->
                    lastOffset = offset
                    Outcome.Success(OffsetPage(items(offset, limit)))
                }

            val first = source.load(LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false)) as LoadResult.Page
            assertThat(lastOffset).isEqualTo(0)
            assertThat(first.nextKey).isEqualTo(20)

            val second = source.load(LoadParams.Append(key = 20, loadSize = 20, placeholdersEnabled = false)) as LoadResult.Page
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

            val last = source.load(LoadParams.Append(key = 20, loadSize = 20, placeholdersEnabled = false)) as LoadResult.Page
            assertThat(last.nextKey).isNull()
        }

    @Test
    fun `short page ends pagination without a total`() =
        runTest {
            val source =
                offsetPagingSource { offset, _ ->
                    Outcome.Success(OffsetPage(items(offset, 5)))
                }

            val page = source.load(LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false)) as LoadResult.Page
            assertThat(page.nextKey).isNull()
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

            val first = source.load(LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false)) as LoadResult.Page
            assertThat(lastCursor).isNull()
            assertThat(first.nextKey).isEqualTo("page-2")

            val second = source.load(LoadParams.Append(key = "page-2", loadSize = 20, placeholdersEnabled = false)) as LoadResult.Page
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
