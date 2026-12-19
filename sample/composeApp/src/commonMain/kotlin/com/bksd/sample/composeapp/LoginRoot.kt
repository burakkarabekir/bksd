package com.bksd.sample.composeapp

import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable

private const val GUEST_NAME = "guest"

@Composable
internal fun LoginRoot(onLogIn: (name: String) -> Unit) {
    val name = rememberTextFieldState()
    LoginScreen(
        name = name,
        onLogIn = {
            onLogIn(
                name.text
                    .trim()
                    .toString()
                    .ifEmpty { GUEST_NAME },
            )
        },
    )
}
