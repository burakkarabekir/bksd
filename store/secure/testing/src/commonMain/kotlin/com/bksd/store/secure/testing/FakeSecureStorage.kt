package com.bksd.store.secure.testing

import com.bksd.foundation.EmptyOutcome
import com.bksd.foundation.Outcome
import com.bksd.store.secure.SecureStorage
import com.bksd.store.secure.SecureStoreFault

/**
 * An in-memory [SecureStorage] honoring the full contract. Not thread-safe;
 * intended for single-threaded test bodies.
 */
public class FakeSecureStorage : SecureStorage {
    private val secrets = mutableMapOf<String, String>()
    private var nextFault: SecureStoreFault? = null

    /** The stored secrets, for assertions. */
    public val stored: Map<String, String> get() = secrets

    /** Makes exactly the next operation fail with [fault]; later calls succeed. */
    public fun failNextWith(fault: SecureStoreFault) {
        nextFault = fault
    }

    override suspend fun get(key: String): Outcome<String?, SecureStoreFault> =
        takeFault() ?: Outcome.Success(secrets[key])

    override suspend fun put(
        key: String,
        value: String,
    ): EmptyOutcome<SecureStoreFault> =
        takeFault() ?: run {
            secrets[key] = value
            Outcome.Success(Unit)
        }

    override suspend fun remove(key: String): EmptyOutcome<SecureStoreFault> =
        takeFault() ?: run {
            secrets.remove(key)
            Outcome.Success(Unit)
        }

    private fun takeFault(): Outcome.Failure<SecureStoreFault>? =
        nextFault?.let { fault ->
            nextFault = null
            Outcome.Failure(fault)
        }
}
