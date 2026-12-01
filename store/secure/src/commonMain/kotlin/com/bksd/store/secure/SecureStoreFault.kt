package com.bksd.store.secure

import com.bksd.foundation.Fault

/** Failures of the platform secure-storage facility. */
public sealed interface SecureStoreFault : Fault {
    /** The platform key facility is unavailable or locked. */
    public data object Unavailable : SecureStoreFault

    /** The stored entry can no longer be decrypted or parsed; it has been removed. */
    public data object Corrupted : SecureStoreFault

    /** An unmapped platform error, carrying the platform's [code] when it has one. */
    public data class Unknown(
        public val code: Int?,
    ) : SecureStoreFault
}
