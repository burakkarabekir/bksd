package com.bksd.store.secure

import android.content.SharedPreferences
import com.bksd.foundation.EmptyOutcome
import com.bksd.foundation.Outcome

internal class SharedPreferencesTextStore(
    private val preferences: SharedPreferences,
) : CipherTextStore {
    override fun read(key: String): Outcome<String?, SecureStoreFault> =
        Outcome.Success(preferences.getString(key, null))

    override fun write(
        key: String,
        value: String,
    ): EmptyOutcome<SecureStoreFault> =
        if (preferences.edit().putString(key, value).commit()) {
            Outcome.Success(Unit)
        } else {
            Outcome.Failure(SecureStoreFault.Unknown(code = null))
        }

    override fun remove(key: String): EmptyOutcome<SecureStoreFault> =
        if (preferences.edit().remove(key).commit()) {
            Outcome.Success(Unit)
        } else {
            Outcome.Failure(SecureStoreFault.Unknown(code = null))
        }
}
