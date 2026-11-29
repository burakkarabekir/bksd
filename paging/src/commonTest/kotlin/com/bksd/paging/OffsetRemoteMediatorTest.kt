@file:OptIn(ExperimentalPagingApi::class)

package com.bksd.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingConfig
import androidx.paging.PagingState
import androidx.paging.RemoteMediator.InitializeAction
import androidx.paging.RemoteMediator.MediatorResult
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isInstanceOf
import assertk.assertions.isSameInstanceAs
import assertk.assertions.isTrue
import com.bksd.foundation.Fault
import com.bksd.foundation.FaultException
import com.bksd.foundation.Outcome
import kotlinx.coroutines.test.runTest
import kotlin.test.Test

private data object Offline : Fault

private class FakeCache {
    val rows = mutableListOf<String>()

    fun write(
        items: List<String>,
        replaceAll: Boolean,
    ) {
        if (replaceAll) rows.clear()
        rows += items
    }
}

class OffsetRemoteMediatorTest {
    private val state =
        PagingState<Int, String>(
            pages = emptyList(),
            anchorPosition = null,
            config = PagingConfig(pageSize = 20, initialLoadSize = 60, enablePlaceholders = false),
            leadingPlaceholderCount = 0,
        )

    private fun rows(
        from: Int,
        count: Int,
    ): List<String> = (from until from + count).map { "row-$it" }

    private fun mediator(
        cache: FakeCache,
        total: Int? = null,
        onFetch: (offset: Int, limit: Int) -> Unit = { _, _ -> },
        fail: Boolean = false,
    ): OffsetRemoteMediator<String> =
        OffsetRemoteMediator(
            fetch = { offset, limit ->
                onFetch(offset, limit)
                if (fail) Outcome.Failure(Offline) else Outcome.Success(OffsetPage(rows(offset, limit), total))
            },
            cachedCount = { cache.rows.size },
            writePage = cache::write,
        )

    @Test
    fun `opening launches a refresh`() =
        runTest {
            assertThat(mediator(FakeCache()).initialize()).isEqualTo(InitializeAction.LAUNCH_INITIAL_REFRESH)
        }

    @Test
    fun `refresh replaces the cache with the first page`() =
        runTest {
            val cache = FakeCache().apply { rows += listOf("stale-1", "stale-2") }
            var fetched = -1 to -1
            val result =
                mediator(cache, onFetch = {
                    offset,
                    limit,
                    ->
                    fetched = offset to limit
                }).load(LoadType.REFRESH, state)

            assertThat(fetched).isEqualTo(0 to 60)
            assertThat(cache.rows).isEqualTo(rows(0, 60))
            assertThat((result as MediatorResult.Success).endOfPaginationReached).isFalse()
        }

    @Test
    fun `append continues from the cached count`() =
        runTest {
            val cache = FakeCache().apply { rows += rows(0, 60) }
            var fetched = -1 to -1
            mediator(cache, onFetch = { offset, limit -> fetched = offset to limit }).load(LoadType.APPEND, state)

            assertThat(fetched).isEqualTo(60 to 20)
            assertThat(cache.rows.size).isEqualTo(80)
        }

    @Test
    fun `reaching the total ends pagination`() =
        runTest {
            val cache = FakeCache().apply { rows += rows(0, 60) }
            val result = mediator(cache, total = 80).load(LoadType.APPEND, state)

            assertThat((result as MediatorResult.Success).endOfPaginationReached).isTrue()
        }

    @Test
    fun `failure carries the fault and keeps the cache`() =
        runTest {
            val cache = FakeCache().apply { rows += listOf("kept") }
            val result = mediator(cache, fail = true).load(LoadType.REFRESH, state)

            assertThat(result).isInstanceOf<MediatorResult.Error>()
            val error = (result as MediatorResult.Error).throwable as FaultException
            assertThat(error.fault).isSameInstanceAs(Offline)
            assertThat(cache.rows).containsExactly("kept")
        }

    @Test
    fun `prepend ends without fetching`() =
        runTest {
            val fetches = mutableListOf<Int>()
            val cache = FakeCache()
            val result = mediator(cache, onFetch = { offset, _ -> fetches += offset }).load(LoadType.PREPEND, state)

            assertThat((result as MediatorResult.Success).endOfPaginationReached).isTrue()
            assertThat(fetches).isEmpty()
        }
}
