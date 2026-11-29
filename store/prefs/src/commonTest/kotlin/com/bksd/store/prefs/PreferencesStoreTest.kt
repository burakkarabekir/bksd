package com.bksd.store.prefs

import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotSameInstanceAs
import assertk.assertions.isNull
import assertk.assertions.isSameInstanceAs
import com.bksd.foundation.testing.TestDispatcherProvider
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import okio.Path

private val themeKey = stringPreferencesKey("theme")

class PreferencesStoreTest {

    private val tempDir = testTempDirectory()

    private fun newPath(name: String): Path = tempDir / "$name.preferences_pb"

    @AfterTest
    fun tearDown() =
        runTest {
            closePreferencesStores()
        }

    @Test
    fun `common factory creates a working store on an explicit path`() =
        runTest {
            val store = preferencesStore(newPath("explicit"))

            store.edit { it[themeKey] = "dark" }

            assertThat(store.data.first()[themeKey]).isEqualTo("dark")
        }

    @Test
    fun `repeated creation for the same path returns the cached instance`() {
        val path = newPath("cached")
        assertThat(preferencesStore(path)).isSameInstanceAs(preferencesStore(path))
    }

    @Test
    fun `different paths get independent instances`() {
        assertThat(preferencesStore(newPath("a"))).isNotSameInstanceAs(preferencesStore(newPath("b")))
    }

    @Test
    fun `fresh store serves no value for an unwritten key`() =
        runTest {
            val store = preferencesStore(newPath("fresh"))

            assertThat(store.data.first()[themeKey]).isNull()
        }

    @Test
    fun `values survive re-creation on the same path`() =
        runTest {
            val path = newPath("roundtrip")
            preferencesStore(path).edit { it[themeKey] = "dark" }

            closePreferencesStores()
            val reopened = preferencesStore(path)

            assertThat(reopened.data.first()[themeKey]).isEqualTo("dark")
        }

    @Test
    fun `corrupted file resets to empty preferences and accepts writes`() =
        runTest {
            val path = newPath("corrupt")
            testFileSystem.write(path) { writeUtf8("not a preferences file") }
            val store = preferencesStore(path)

            assertThat(store.data.first()[themeKey]).isNull()

            store.edit { it[themeKey] = "light" }
            assertThat(store.data.first()[themeKey]).isEqualTo("light")
        }

    @Test
    fun `a test dispatcher provider controls when store work runs`() =
        runTest {
            val provider = TestDispatcherProvider(StandardTestDispatcher(testScheduler))
            val store = preferencesStore(newPath("gated"), provider)

            var read = false
            val job =
                launch(Dispatchers.Unconfined) {
                    store.data.first()
                    read = true
                }

            assertThat(read).isEqualTo(false)
            testScheduler.advanceUntilIdle()
            job.join()
            assertThat(read).isEqualTo(true)
        }
}
