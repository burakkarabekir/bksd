package com.bksd.store.secure

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.bksd.foundation.Outcome
import com.bksd.foundation.getOrNull
import kotlin.test.Test

class AndroidSecureStorageTest {

    @Test
    fun `namespace derives file name and key alias from the store name`() {
        assertThat(secureStoreNamespace("session")).isEqualTo("bksd.secure.session")
    }

    @Test
    fun `text store round trips through shared preferences`() {
        val prefs = FakeSharedPreferences()
        val store = SharedPreferencesTextStore(prefs)

        store.write("token", "encoded")

        assertThat(store.read("token").getOrNull()).isEqualTo("encoded")
        store.remove("token")
        assertThat(store.read("token").getOrNull()).isNull()
    }

    @Test
    fun `failed commit surfaces as unknown fault`() {
        val prefs = FakeSharedPreferences().apply { commitResult = false }
        val store = SharedPreferencesTextStore(prefs)

        assertThat(store.write("token", "encoded")).isEqualTo(Outcome.Failure(SecureStoreFault.Unknown(code = null)))
        assertThat(store.remove("token")).isEqualTo(Outcome.Failure(SecureStoreFault.Unknown(code = null)))
    }
}
