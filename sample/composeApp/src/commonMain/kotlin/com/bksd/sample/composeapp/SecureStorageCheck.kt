package com.bksd.sample.composeapp

import com.bksd.foundation.Outcome
import com.bksd.store.secure.SecureStorage

private const val CHECK_KEY = "bksd_sample_check"

internal suspend fun secureStorageCheck(
    storage: SecureStorage,
    secret: String,
): String {
    val written = storage.put(CHECK_KEY, secret)
    if (written is Outcome.Failure) return "Failed to write: ${written.error}"
    val read = storage.get(CHECK_KEY)
    if (read is Outcome.Failure) return "Failed to read: ${read.error}"
    if ((read as Outcome.Success).value != secret) return "Failed: read back a different value"
    val removed = storage.remove(CHECK_KEY)
    if (removed is Outcome.Failure) return "Failed to remove: ${removed.error}"
    val after = storage.get(CHECK_KEY)
    if (after is Outcome.Failure) return "Failed to read after removing: ${after.error}"
    if ((after as Outcome.Success).value != null) return "Failed: the secret is still there after removing"
    return "Passed: wrote, read back and removed a secret"
}
