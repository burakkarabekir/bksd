package com.bksd.state

import kotlinx.serialization.Serializable

/**
 * A consumer's authentication state. Carries non-secret identity only; tokens
 * live in store:secure.
 */
@Serializable
public sealed interface Session {
    @Serializable
    public data object LoggedOut : Session

    @Serializable
    public data class LoggedIn(
        public val userId: String,
    ) : Session
}
