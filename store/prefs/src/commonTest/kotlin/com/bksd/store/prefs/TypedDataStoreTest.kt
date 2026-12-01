package com.bksd.store.prefs

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.okio.OkioSerializer
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isSameInstanceAs
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okio.BufferedSink
import okio.BufferedSource
import okio.Path
import kotlin.test.AfterTest
import kotlin.test.Test

private data class Counter(
    val value: Int,
)

private object CounterSerializer : OkioSerializer<Counter> {
    override val defaultValue: Counter = Counter(0)

    override suspend fun readFrom(source: BufferedSource): Counter {
        val text = source.readUtf8()
        val value = text.trim().toIntOrNull() ?: throw CorruptionException("not a counter: $text")
        return Counter(value)
    }

    override suspend fun writeTo(
        t: Counter,
        sink: BufferedSink,
    ) {
        sink.writeUtf8(t.value.toString())
    }
}

class TypedDataStoreTest {
    private val tempDir = testTempDirectory()

    private fun newPath(name: String): Path = tempDir / "$name.counter"

    @AfterTest
    fun tearDown() =
        runTest {
            closePreferencesStores()
        }

    @Test
    fun `typed value round trips`() =
        runTest {
            val store = dataStore(newPath("roundtrip"), CounterSerializer)

            store.updateData { Counter(it.value + 41) }

            assertThat(store.data.first()).isEqualTo(Counter(41))
        }

    @Test
    fun `one typed instance per path`() {
        val path = newPath("cached")
        assertThat(dataStore(path, CounterSerializer)).isSameInstanceAs(dataStore(path, CounterSerializer))
    }

    @Test
    fun `corrupted typed file resets to the serializer default`() =
        runTest {
            val path = newPath("corrupt")
            testFileSystem.write(path) { writeUtf8("not a number") }
            val store = dataStore(path, CounterSerializer)

            assertThat(store.data.first()).isEqualTo(Counter(0))
        }
}
