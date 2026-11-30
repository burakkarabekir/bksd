package com.bksd.state

import androidx.appstate.datastore.PersistToDataStore
import androidx.appstate.statestore.StateStoreKey
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer

/** Session key, persisted under the contract name "session". Default [Session.LoggedOut]. */
@Serializable
public data object SessionKey :
    StateStoreKey<Session>(defaultValue = Session.LoggedOut),
    PersistToDataStore<Session> {
    override val name: String get() = "session"
    override val serializer: KSerializer<Session> get() = Session.serializer()
}

/** Theme key, persisted under "theme_mode". Default [ThemeMode.Auto]. */
@Serializable
public data object ThemeModeKey :
    StateStoreKey<ThemeMode>(defaultValue = ThemeMode.Auto),
    PersistToDataStore<ThemeMode> {
    override val name: String get() = "theme_mode"
    override val serializer: KSerializer<ThemeMode> get() = ThemeMode.serializer()
}

/**
 * BCP-47 locale override, persisted under "locale". Empty means the system locale; the
 * default. Non-null because AppState never persists a null value, so clearing must write "".
 */
@Serializable
public data object LocaleKey :
    StateStoreKey<String>(defaultValue = ""),
    PersistToDataStore<String> {
    override val name: String get() = "locale"
    override val serializer: KSerializer<String> get() = String.serializer()
}

/** Whether onboarding finished, persisted under "onboarding_completed". Default false. */
@Serializable
public data object OnboardingCompletedKey :
    StateStoreKey<Boolean>(defaultValue = false),
    PersistToDataStore<Boolean> {
    override val name: String get() = "onboarding_completed"
    override val serializer: KSerializer<Boolean> get() = Boolean.serializer()
}

/**
 * A deep link awaiting replay after login, persisted under "pending_deep_link". Empty means
 * none; the default. Non-null because AppState never persists a null value, so clearing must write "".
 */
@Serializable
public data object PendingDeepLinkKey :
    StateStoreKey<String>(defaultValue = ""),
    PersistToDataStore<String> {
    override val name: String get() = "pending_deep_link"
    override val serializer: KSerializer<String> get() = String.serializer()
}
