package com.bksd.store.secure

import com.bksd.foundation.Outcome

internal interface ValueCipher {
    fun encrypt(plaintext: ByteArray): Outcome<ByteArray, SecureStoreFault>

    fun decrypt(ciphertext: ByteArray): Outcome<ByteArray, SecureStoreFault>
}
