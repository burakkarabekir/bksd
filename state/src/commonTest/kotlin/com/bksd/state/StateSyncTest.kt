package com.bksd.state

import androidx.compose.runtime.snapshots.Snapshot
import assertk.assertThat
import assertk.assertions.isEqualTo
import com.bksd.store.prefs.dataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import okio.Path
import kotlin.test.Test
import kotlin.time.Duration.Companion.milliseconds

class StateSyncTest {
    private val tempDir = testTempDirectory()
    private val path: Path = tempDir / "statestore.preferences_pb"

    private fun persist(vararg entries: Pair<String, String>): String {
        val text = Json.encodeToString(entries.toMap())
        testFileSystem.write(path) { writeUtf8(text) }
        return text
    }

    private fun fileText(): String = testFileSystem.read(path) { readUtf8() }

    private suspend fun awaitTrue(condition: () -> Boolean) =
        withContext(Dispatchers.Default) {
            withTimeout(20_000.milliseconds) {
                while (!condition()) {
                    Snapshot.sendApplyNotifications()
                    delay(50.milliseconds)
                }
            }
        }

    @Test
    fun `restoration never writes to storage`() =
        blockingTest {
            val original = persist("onboarding_completed" to "true", "theme_mode" to "\"Dark\"")
            val fileStore = dataStore(path, PersistedStateSerializer)
            val scope = CoroutineScope(SupervisorJob())
            val store = appStateStore(fileStore, scope)

            store.awaitRestored()
            delay(300.milliseconds)

            assertThat(store.getState(ThemeModeKey).value).isEqualTo(ThemeMode.Dark)
            assertThat(store.getState(OnboardingCompletedKey).value).isEqualTo(true)
            assertThat(fileText()).isEqualTo(original)
            scope.cancel()
        }

    @Test
    fun `a value set before restoration wins`() =
        blockingTest {
            persist("theme_mode" to "\"Dark\"")
            val fileStore = dataStore(path, PersistedStateSerializer)
            val scope = CoroutineScope(SupervisorJob())
            val store = appStateStore(fileStore, scope)
            store.setState(ThemeModeKey, ThemeMode.Light)

            store.awaitRestored()

            assertThat(store.getState(ThemeModeKey).value).isEqualTo(ThemeMode.Light)
            awaitTrue { fileText().contains("Light") }
            scope.cancel()
        }

    @Test
    fun `a corrupt value is skipped while the rest restore`() =
        blockingTest {
            persist("onboarding_completed" to "true", "theme_mode" to "\"Purple\"")
            val fileStore = dataStore(path, PersistedStateSerializer)
            val scope = CoroutineScope(SupervisorJob())
            val store = appStateStore(fileStore, scope)

            store.awaitRestored()

            assertThat(store.getState(OnboardingCompletedKey).value).isEqualTo(true)
            assertThat(store.getState(ThemeModeKey).value).isEqualTo(ThemeMode.Auto)
            scope.cancel()
        }
}
