package com.bksd.state

import androidx.appstate.statestore.StateStore
import assertk.assertThat
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import kotlinx.serialization.json.Json
import kotlin.test.Test

class StateKeysTest {
    @Test
    fun `fresh store reads every default`() {
        val store = StateStore()

        assertThat(store.getState(SessionKey).value).isEqualTo(Session.LoggedOut)
        assertThat(store.getState(ThemeModeKey).value).isEqualTo(ThemeMode.Auto)
        assertThat(store.getState(LocaleKey).value).isEmpty()
        assertThat(store.getState(OnboardingCompletedKey).value).isFalse()
        assertThat(store.getState(PendingDeepLinkKey).value).isEmpty()
    }

    @Test
    fun `a write updates an existing observer`() {
        val store = StateStore()
        val observed = store.getState(ThemeModeKey)

        store.setState(ThemeModeKey, ThemeMode.Dark)

        assertThat(observed.value).isEqualTo(ThemeMode.Dark)
    }

    @Test
    fun `stored names are the contract`() {
        assertThat(SessionKey.name).isEqualTo("session")
        assertThat(ThemeModeKey.name).isEqualTo("theme_mode")
        assertThat(LocaleKey.name).isEqualTo("locale")
        assertThat(OnboardingCompletedKey.name).isEqualTo("onboarding_completed")
        assertThat(PendingDeepLinkKey.name).isEqualTo("pending_deep_link")
    }

    @Test
    fun `every key value type round trips through its serializer`() {
        val json = Json

        val session: Session = Session.LoggedIn(userId = "user-1")
        assertThat(
            json.decodeFromString(SessionKey.serializer, json.encodeToString(SessionKey.serializer, session)),
        ).isEqualTo(session)
        assertThat(
            json.decodeFromString(SessionKey.serializer, json.encodeToString(SessionKey.serializer, Session.LoggedOut)),
        ).isEqualTo(Session.LoggedOut)
        assertThat(
            json.decodeFromString(
                ThemeModeKey.serializer,
                json.encodeToString(ThemeModeKey.serializer, ThemeMode.Dark),
            ),
        ).isEqualTo(ThemeMode.Dark)
        assertThat(
            json.decodeFromString(LocaleKey.serializer, json.encodeToString(LocaleKey.serializer, "tr-TR")),
        ).isEqualTo("tr-TR")
        assertThat(
            json.decodeFromString(LocaleKey.serializer, json.encodeToString(LocaleKey.serializer, "")),
        ).isEmpty()
        assertThat(
            json.decodeFromString(
                OnboardingCompletedKey.serializer,
                json.encodeToString(OnboardingCompletedKey.serializer, true),
            ),
        ).isEqualTo(true)
        assertThat(
            json.decodeFromString(
                PendingDeepLinkKey.serializer,
                json.encodeToString(PendingDeepLinkKey.serializer, "bksd://detail/7"),
            ),
        ).isEqualTo("bksd://detail/7")
    }
}
