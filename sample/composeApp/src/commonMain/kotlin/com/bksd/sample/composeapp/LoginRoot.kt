package com.bksd.sample.composeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

private const val GUEST_NAME = "guest"

@Composable
internal fun LoginRoot(onLogIn: (name: String) -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    LoginScreen(
        name = name,
        onNameChange = { name = it },
        onLogIn = { onLogIn(name.trim().ifEmpty { GUEST_NAME }) },
    )
}
