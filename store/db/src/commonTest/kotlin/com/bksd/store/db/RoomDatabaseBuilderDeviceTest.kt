package com.bksd.store.db

import assertk.assertFailure
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isGreaterThan
import assertk.assertions.messageContains
import com.bksd.foundation.coroutines.DispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.CoroutineContext
import kotlin.test.Test

private class RecordingDispatcher(
    private val delegate: CoroutineDispatcher,
) : CoroutineDispatcher() {
    var dispatches = 0

    override fun dispatch(
        context: CoroutineContext,
        block: Runnable,
    ) {
        dispatches++
        delegate.dispatch(context, block)
    }
}

private class RecordingProvider(
    override val io: RecordingDispatcher,
) : DispatcherProvider {
    override val main: CoroutineDispatcher get() = Dispatchers.Default
    override val default: CoroutineDispatcher get() = Dispatchers.Default
}

class RoomDatabaseBuilderDeviceTest {
    @Test
    fun `rows survive closing and rebuilding on the same path`() =
        runTest {
            val path = testDatabasePath()
            val first = roomDatabaseBuilder(path, NotesV1Constructor::initialize).build()
            first.notes().insert(Note(id = 1, text = "kept"))
            first.close()

            val second = roomDatabaseBuilder(path, NotesV1Constructor::initialize).build()
            assertThat(second.notes().all()).containsExactly(Note(id = 1, text = "kept"))
            second.close()
        }

    @Test
    fun `missing migration fails and keeps the old rows`() =
        runTest {
            val path = testDatabasePath()
            val v1 = roomDatabaseBuilder(path, NotesV1Constructor::initialize).build()
            v1.notes().insert(Note(id = 7, text = "precious"))
            v1.close()

            val v2 = roomDatabaseBuilder(path, NotesV2Constructor::initialize).build()
            assertFailure { v2.notes().all() }.messageContains("migration")
            v2.close()

            val reopened = roomDatabaseBuilder(path, NotesV1Constructor::initialize).build()
            assertThat(reopened.notes().all()).containsExactly(Note(id = 7, text = "precious"))
            reopened.close()
        }

    @Test
    fun `queries run on the injected io dispatcher`() =
        runTest {
            val io = RecordingDispatcher(Dispatchers.IO)
            val database =
                roomDatabaseBuilder(
                    path = testDatabasePath(),
                    factory = NotesV1Constructor::initialize,
                    dispatcherProvider = RecordingProvider(io),
                ).build()
            database.notes().all()
            assertThat(io.dispatches).isGreaterThan(0)
            database.close()
        }
}
