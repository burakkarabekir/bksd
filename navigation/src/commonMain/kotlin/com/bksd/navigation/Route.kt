package com.bksd.navigation

import androidx.compose.runtime.Immutable
import androidx.navigation3.runtime.NavKey

/**
 * A destination. Implement it with immutable `@Serializable` data classes or data objects
 * and register each one in a [routeRegistry]. Override [requiresAuth] with a getter
 * (`override val requiresAuth get() = true`) so the flag is not serialized.
 */
@Immutable
public interface Route : NavKey {
    /** Whether pushing this route requires a logged-in session. */
    public val requiresAuth: Boolean get() = false
}
