package com.bksd.store.secure

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.bksd.foundation.EmptyOutcome
import com.bksd.foundation.Outcome
import com.bksd.foundation.coroutines.DispatcherProvider
import com.bksd.foundation.getOrNull
import com.bksd.foundation.testing.TestDispatcherProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.io.encoding.Base64
import kotlin.test.Test

private class FakeCipher : ValueCipher {
    var nextFault: SecureStoreFault? = null

    override fun encrypt(plaintext: ByteArray): Outcome<ByteArray, SecureStoreFault> =
        takeFault() ?: Outcome.Success(plaintext.reversedArray())

    override fun decrypt(ciphertext: ByteArray): Outcome<ByteArray, SecureStoreFault> =
        takeFault() ?: Outcome.Success(ciphertext.reversedArray())

    private fun takeFault(): Outcome.Failure<SecureStoreFault>? =
        nextFault?.let {
            nextFault = null
            Outcome.Failure(it)
        }
}

private class InMemoryTextStore : CipherTextStore {
    val entries = mutableMapOf<String, String>()

    override fun read(key: String): Outcome<String?, SecureStoreFault> = Outcome.Success(entries[key])

    override fun write(
        key: String,
        value: String,
    ): EmptyOutcome<SecureStoreFault> {
        entries[key] = value
        return Outcome.Success(Unit)
    }

    override fun remove(key: String): EmptyOutcome<SecureStoreFault> {
        entries.remove(key)
        return Outcome.Success(Unit)
    }
}

private object UnconfinedProvider : DispatcherProvider {
    override val main: CoroutineDispatcher get() = Dispatchers.Unconfined
    override val io: CoroutineDispatcher get() = Dispatchers.Unconfined
    override val default: CoroutineDispatcher get() = Dispatchers.Unconfined
}

class CipherSecureStorageTest {
    private val cipher = FakeCipher()
    private val textStore = InMemoryTextStore()
    private val storage = CipherSecureStorage(textStore, cipher, UnconfinedProvider)

    @Test
    fun `round trips a secret`() =
        runTest {
            storage.put("token", "secret")
            assertThat(storage.get("token").getOrNull()).isEqualTo("secret")
        }

    @Test
    fun `overwrite replaces the previous value`() =
        runTest {
            storage.put("token", "first")
            storage.put("token", "second")
            assertThat(storage.get("token").getOrNull()).isEqualTo("second")
        }

    @Test
    fun `stored value is not plaintext`() =
        runTest {
            storage.put("token", "secret")
            assertThat(textStore.entries["token"]!!.contains("secret")).isFalse()
        }

    @Test
    fun `absent key reads as success with null`() =
        runTest {
            val result = storage.get("missing")
            assertThat(result).isEqualTo(Outcome.Success(null))
        }

    @Test
    fun `removing an absent key succeeds`() =
        runTest {
            assertThat(storage.remove("missing")).isEqualTo(Outcome.Success(Unit))
        }

    @Test
    fun `remove then read yields null`() =
        runTest {
            storage.put("token", "secret")
            storage.remove("token")
            assertThat(storage.get("token").getOrNull()).isNull()
        }

    @Test
    fun `undecodable base64 is reported once then entry removed`() =
        runTest {
            textStore.entries["token"] = "%%% not base64 %%%"

            assertThat(storage.get("token")).isEqualTo(Outcome.Failure(SecureStoreFault.Corrupted))
            assertThat(storage.get("token")).isEqualTo(Outcome.Success(null))
        }

    @Test
    fun `corrupted decrypt is reported once then entry removed`() =
        runTest {
            textStore.entries["token"] = Base64.encode("whatever".encodeToByteArray())
            cipher.nextFault = SecureStoreFault.Corrupted

            assertThat(storage.get("token")).isEqualTo(Outcome.Failure(SecureStoreFault.Corrupted))
            assertThat(storage.get("token")).isEqualTo(Outcome.Success(null))
        }

    @Test
    fun `unavailable cipher fault passes through and keeps the entry`() =
        runTest {
            storage.put("token", "secret")
            cipher.nextFault = SecureStoreFault.Unavailable

            assertThat(storage.get("token")).isEqualTo(Outcome.Failure(SecureStoreFault.Unavailable))
            assertThat(storage.get("token").getOrNull()).isEqualTo("secret")
        }

    @Test
    fun `unknown cipher fault carries the platform code`() =
        runTest {
            cipher.nextFault = SecureStoreFault.Unknown(code = -25300)

            assertThat(
                storage.put("token", "secret"),
            ).isEqualTo(Outcome.Failure(SecureStoreFault.Unknown(code = -25300)))
        }

    @Test
    fun `a test dispatcher provider controls when operations run`() =
        runTest {
            val provider = TestDispatcherProvider(StandardTestDispatcher(testScheduler))
            val gated = CipherSecureStorage(textStore, cipher, provider)

            var done = false
            val job =
                launch(Dispatchers.Unconfined) {
                    gated.put("token", "secret")
                    done = true
                }

            assertThat(done).isFalse()
            testScheduler.advanceUntilIdle()
            job.join()
            assertThat(done).isTrue()
        }
}
