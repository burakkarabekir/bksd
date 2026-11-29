package com.bksd.store.secure

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import android.security.keystore.UserNotAuthenticatedException
import com.bksd.foundation.Outcome
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.KeyStoreException
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private const val KEYSTORE = "AndroidKeyStore"
private const val TRANSFORMATION = "AES/GCM/NoPadding"
private const val IV_LENGTH_BYTES = 12
private const val TAG_LENGTH_BITS = 128

internal class KeystoreValueCipher(
    private val alias: String,
) : ValueCipher {

    override fun encrypt(plaintext: ByteArray): Outcome<ByteArray, SecureStoreFault> =
        runMapping {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key())
            cipher.iv + cipher.doFinal(plaintext)
        }

    override fun decrypt(ciphertext: ByteArray): Outcome<ByteArray, SecureStoreFault> {
        if (ciphertext.size <= IV_LENGTH_BYTES) return Outcome.Failure(SecureStoreFault.Corrupted)
        return runMapping {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(TAG_LENGTH_BITS, ciphertext, 0, IV_LENGTH_BYTES)
            cipher.init(Cipher.DECRYPT_MODE, key(), spec)
            cipher.doFinal(ciphertext, IV_LENGTH_BYTES, ciphertext.size - IV_LENGTH_BYTES)
        }
    }

    private fun key(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(
            KeyGenParameterSpec
                .Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build(),
        )
        return generator.generateKey()
    }

    private inline fun runMapping(block: () -> ByteArray): Outcome<ByteArray, SecureStoreFault> =
        try {
            Outcome.Success(block())
        } catch (_: KeyPermanentlyInvalidatedException) {
            Outcome.Failure(SecureStoreFault.Corrupted)
        } catch (_: AEADBadTagException) {
            Outcome.Failure(SecureStoreFault.Corrupted)
        } catch (_: UserNotAuthenticatedException) {
            Outcome.Failure(SecureStoreFault.Unavailable)
        } catch (_: KeyStoreException) {
            Outcome.Failure(SecureStoreFault.Unavailable)
        } catch (_: GeneralSecurityException) {
            Outcome.Failure(SecureStoreFault.Unknown(code = null))
        }
}
