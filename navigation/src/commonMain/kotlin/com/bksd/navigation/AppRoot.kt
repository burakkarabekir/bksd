package com.bksd.navigation

import com.bksd.state.Session

/** The app's root trees. The active one is always derived with [appRoot], never set. */
public enum class AppRoot { Onboarding, Auth, Main }

/** Onboarding until it is completed, then auth while logged out, then main. */
public fun appRoot(
    onboardingCompleted: Boolean,
    session: Session,
): AppRoot =
    when {
        !onboardingCompleted -> AppRoot.Onboarding
        session is Session.LoggedOut -> AppRoot.Auth
        else -> AppRoot.Main
    }
