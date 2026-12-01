package com.bksd.store.secure

import com.bksd.foundation.EmptyOutcome
import com.bksd.foundation.Outcome

/**
 * Stores string secrets under keys, protected by the platform's key facility.
 * Operations are one-shot suspend calls running on the store's io dispatcher;
 * cancellation propagates and leaves no partial writes observable per key.
 * Reading or removing an absent key is not an error.
 */
public interface SecureStorage {
    /** The secret for [key], Success(null) when absent, or a [SecureStoreFault]. */
    public suspend fun get(key: String): Outcome<String?, SecureStoreFault>

    /** Stores [value] under [key], replacing any previous value. */
    public suspend fun put(
        key: String,
        value: String,
    ): EmptyOutcome<SecureStoreFault>

    /** Removes [key]; succeeds when the key is absent. */
    public suspend fun remove(key: String): EmptyOutcome<SecureStoreFault>
}
