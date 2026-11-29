package com.bksd.store.secure

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNull
import com.bksd.foundation.Outcome
import com.bksd.foundation.getOrNull
import kotlin.test.Test
import kotlinx.coroutines.test.runTest

/**
 * The simulator test executable has no app identity, so the Keychain may be
 * entirely unavailable (errSecNotAvailable). Behavioral scenarios run when a
 * probe write succeeds; otherwise these tests pin the typed-fault contract.
 * The real-keychain round trip is covered by the pre-0.1 device pass
 * (decisions.md, Deferred).
 */
class IosSecureStorageTest {

    private val storage = secureStorage(name = "bksd-test")

    private suspend fun keychainAvailable(): Boolean = storage.put("probe", "x") is Outcome.Success

    @Test
    fun `service name derives from the store name`() {
        assertThat(secureStoreService("bksd-test")).isEqualTo("com.bksd.bksd-test")
    }

    @Test
    fun `round trip and overwrite when the keychain is available`() =
        runTest {
            if (!keychainAvailable()) {
                assertThat(storage.put("token", "secret")).isEqualTo(Outcome.Failure(SecureStoreFault.Unavailable))
                return@runTest
            }
            storage.put("token", "first")
            storage.put("token", "second")
            assertThat(storage.get("token").getOrNull()).isEqualTo("second")
            storage.remove("token")
            storage.remove("probe")
        }

    @Test
    fun `absent key and idempotent remove follow the contract`() =
        runTest {
            if (!keychainAvailable()) {
                assertThat(storage.get("never-written")).isEqualTo(Outcome.Failure(SecureStoreFault.Unavailable))
                assertThat(storage.remove("never-written")).isEqualTo(Outcome.Failure(SecureStoreFault.Unavailable))
                return@runTest
            }
            assertThat(storage.get("never-written")).isEqualTo(Outcome.Success(null))
            assertThat(storage.remove("never-written")).isEqualTo(Outcome.Success(Unit))
            storage.remove("probe")
        }

    @Test
    fun `named stores are independent when the keychain is available`() =
        runTest {
            if (!keychainAvailable()) return@runTest
            val other = secureStorage(name = "bksd-test-b")
            storage.put("token", "a-secret")

            assertThat(other.get("token").getOrNull()).isNull()
            storage.remove("token")
            storage.remove("probe")
        }
}
