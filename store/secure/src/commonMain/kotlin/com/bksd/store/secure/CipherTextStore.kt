package com.bksd.store.secure

import com.bksd.foundation.EmptyOutcome
import com.bksd.foundation.Outcome

internal interface CipherTextStore {
    fun read(key: String): Outcome<String?, SecureStoreFault>

    fun write(
        key: String,
        value: String,
    ): EmptyOutcome<SecureStoreFault>

    fun remove(key: String): EmptyOutcome<SecureStoreFault>
}
