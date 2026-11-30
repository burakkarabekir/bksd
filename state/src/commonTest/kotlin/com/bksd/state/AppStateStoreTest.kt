package com.bksd.state

import androidx.appstate.datastore.StateStorePreferences
import androidx.appstate.datastore.StateStoreSerializer
import androidx.appstate.statestore.StateStore
import androidx.compose.runtime.snapshots.Snapshot
import androidx.datastore.core.DataStore
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import com.bksd.store.prefs.dataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okio.Path
import kotlin.test.Test

class AppStateStoreTest {
    private val tempDir = testTempDirectory()

    private class Wired(
        val store: StateStore,
        val scope: CoroutineScope,
    )

    private fun wire(fileStore: DataStore<StateStorePreferences>): Wired {
        val scope = CoroutineScope(SupervisorJob())
        return Wired(appStateStore(fileStore, scope), scope)
    }

    private fun fileText(path: Path): String =
        if (testFileSystem.exists(path)) testFileSystem.read(path) { readUtf8() } else ""

    private suspend fun awaitTrue(
        what: String,
        condition: () -> Boolean,
    ) = withContext(Dispatchers.Default) {
        withTimeout(20_000) {
            while (!condition()) {
                Snapshot.sendApplyNotifications()
                delay(50)
            }
        }
    }

    @Test
    fun `shared state survives rewiring on the same file`() =
        blockingTest {
            val path = tempDir / "statestore.preferences_pb"
            val fileStore = dataStore(path, StateStoreSerializer)
            val first = wire(fileStore)

            first.store.setState(ThemeModeKey, ThemeMode.Dark)
            first.store.setState(SessionKey, Session.LoggedIn(userId = "user-1"))
            Snapshot.sendApplyNotifications()
            awaitTrue("values persisted") { fileText(path).contains("Dark") && fileText(path).contains("user-1") }
            first.scope.cancel()

            val second = wire(fileStore)
            val theme = second.store.getState(ThemeModeKey)
            val session = second.store.getState(SessionKey)
            awaitTrue("values restored") {
                theme.value == ThemeMode.Dark && session.value == Session.LoggedIn(userId = "user-1")
            }

            assertThat(theme.value).isEqualTo(ThemeMode.Dark)
            assertThat(session.value).isEqualTo(Session.LoggedIn(userId = "user-1"))
            second.scope.cancel()
        }

    @Test
    fun `a cleared pending deep link stays cleared after rewiring`() =
        blockingTest {
            val path = tempDir / "statestore.preferences_pb"
            val fileStore = dataStore(path, StateStoreSerializer)
            val first = wire(fileStore)

            first.store.setState(PendingDeepLinkKey, "bksd://product/7")
            Snapshot.sendApplyNotifications()
            awaitTrue("link persisted") { fileText(path).contains("bksd://product/7") }
            first.store.setState(PendingDeepLinkKey, "")
            Snapshot.sendApplyNotifications()
            awaitTrue("clear persisted") {
                fileText(path).let { !it.contains("bksd://product/7") && it.contains("pending_deep_link") }
            }
            first.scope.cancel()

            val second = wire(fileStore)
            second.store.awaitRestored(fileStore)
            assertThat(second.store.getState(PendingDeepLinkKey).value).isEqualTo("")
            second.scope.cancel()
        }

    @Test
    fun `restoration can be awaited on a rewired store`() =
        blockingTest {
            val path = tempDir / "statestore.preferences_pb"
            val fileStore = dataStore(path, StateStoreSerializer)
            val first = wire(fileStore)
            first.store.setState(OnboardingCompletedKey, true)
            first.store.setState(SessionKey, Session.LoggedIn(userId = "user-9"))
            Snapshot.sendApplyNotifications()
            awaitTrue("values persisted") { fileText(path).contains("user-9") }
            first.scope.cancel()

            val second = wire(fileStore)
            second.store.awaitRestored(fileStore)

            assertThat(second.store.getState(SessionKey).value).isEqualTo(Session.LoggedIn(userId = "user-9"))
            assertThat(second.store.getState(OnboardingCompletedKey).value).isEqualTo(true)
            second.scope.cancel()
        }

    @Test
    fun `a value written after the wiring scope is cancelled is not persisted`() =
        blockingTest {
            val path = tempDir / "cancelled.preferences_pb"
            val fileStore = dataStore(path, StateStoreSerializer)
            val first = wire(fileStore)

            first.store.setState(ThemeModeKey, ThemeMode.Dark)
            Snapshot.sendApplyNotifications()
            awaitTrue("theme persisted") { fileText(path).contains("Dark") }

            first.scope.cancel()
            withContext(Dispatchers.Default) { delay(200) }
            first.store.setState(OnboardingCompletedKey, true)
            Snapshot.sendApplyNotifications()
            withContext(Dispatchers.Default) { delay(500) }

            assertThat(fileText(path).contains("onboarding_completed")).isFalse()

            val second = wire(fileStore)
            val theme = second.store.getState(ThemeModeKey)
            val onboarding = second.store.getState(OnboardingCompletedKey)
            awaitTrue("theme restored") { theme.value == ThemeMode.Dark }

            assertThat(onboarding.value).isFalse()
            second.scope.cancel()
        }
}
