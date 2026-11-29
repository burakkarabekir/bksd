package com.bksd.network

/** Supplies and refreshes the bearer token. Implementations read store:secure. */
public interface AuthTokenProvider {

    /** The current access token, or null when logged out. Called per request. */
    public suspend fun accessToken(): String?

    /**
     * Refreshes after a 401 and returns the new token, or null when refresh is
     * impossible. Called at most once per request; a second 401 surfaces as
     * [NetworkFault.Unauthorized].
     */
    public suspend fun refreshToken(): String?
}
