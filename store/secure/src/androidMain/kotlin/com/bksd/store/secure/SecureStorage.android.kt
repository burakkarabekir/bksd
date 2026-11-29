package com.bksd.store.secure

import android.content.Context
import com.bksd.foundation.coroutines.DispatcherProvider

/**
 * Creates the secure store named [name]: an AES-GCM key in AndroidKeyStore
 * (alias `bksd.secure.<name>`) encrypts each value; ciphertext lives in the
 * private SharedPreferences file `bksd.secure.<name>`. Work runs on
 * [dispatcherProvider]'s io dispatcher.
 */
public fun secureStorage(
    context: Context,
    name: String,
    dispatcherProvider: DispatcherProvider = DispatcherProvider(),
): SecureStorage =
    CipherSecureStorage(
        textStore =
            SharedPreferencesTextStore(
                context.getSharedPreferences(secureStoreNamespace(name), Context.MODE_PRIVATE),
            ),
        cipher = KeystoreValueCipher(secureStoreNamespace(name)),
        dispatcherProvider = dispatcherProvider,
    )

internal fun secureStoreNamespace(name: String): String = "bksd.secure.$name"
