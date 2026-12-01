package com.bksd.store.secure

import com.bksd.foundation.EmptyOutcome
import com.bksd.foundation.Outcome
import com.bksd.foundation.coroutines.DispatcherProvider
import com.bksd.foundation.flatMap
import com.bksd.foundation.map
import kotlinx.coroutines.withContext
import kotlin.io.encoding.Base64

internal class CipherSecureStorage(
    private val textStore: CipherTextStore,
    private val cipher: ValueCipher,
    private val dispatcherProvider: DispatcherProvider,
) : SecureStorage {
    override suspend fun get(key: String): Outcome<String?, SecureStoreFault> =
        withContext(dispatcherProvider.io) {
            textStore.read(key).flatMap { encoded ->
                if (encoded == null) {
                    Outcome.Success(null)
                } else {
                    decode(key, encoded)
                }
            }
        }

    override suspend fun put(
        key: String,
        value: String,
    ): EmptyOutcome<SecureStoreFault> =
        withContext(dispatcherProvider.io) {
            cipher.encrypt(value.encodeToByteArray()).flatMap { bytes ->
                textStore.write(key, Base64.encode(bytes))
            }
        }

    override suspend fun remove(key: String): EmptyOutcome<SecureStoreFault> =
        withContext(dispatcherProvider.io) {
            textStore.remove(key)
        }

    private fun decode(
        key: String,
        encoded: String,
    ): Outcome<String?, SecureStoreFault> {
        val bytes =
            try {
                Base64.decode(encoded)
            } catch (_: IllegalArgumentException) {
                return corrupted(key)
            }
        return when (val decrypted = cipher.decrypt(bytes)) {
            is Outcome.Success -> {
                Outcome.Success(decrypted.value.decodeToString())
            }

            is Outcome.Failure -> {
                if (decrypted.error == SecureStoreFault.Corrupted) {
                    corrupted(key)
                } else {
                    decrypted
                }
            }
        }
    }

    private fun corrupted(key: String): Outcome<String?, SecureStoreFault> {
        textStore.remove(key)
        return Outcome.Failure(SecureStoreFault.Corrupted)
    }
}
