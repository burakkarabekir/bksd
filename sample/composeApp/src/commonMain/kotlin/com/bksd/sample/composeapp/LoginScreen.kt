package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.Button
import com.bksd.components.Screen
import com.bksd.components.TextField
import com.bksd.design.tokens.Tokens

@Composable
internal fun LoginScreen(
    name: TextFieldState,
    onLogIn: () -> Unit,
) {
    Screen { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(Tokens.spacing.space6),
            verticalArrangement =
                Arrangement.spacedBy(
                    Tokens.spacing.space4,
                    androidx.compose.ui.Alignment.CenterVertically,
                ),
        ) {
            BasicText(
                text = "Log in",
                style = Tokens.typography.headlineMedium.copy(color = Tokens.colors.onBackground),
            )
            BasicText(
                text = "This sample uses a fake login: any name works.",
                style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurfaceVariant),
            )
            TextField(state = name, label = "Name", modifier = Modifier.fillMaxWidth())
            Button(text = "Log in", onClick = onLogIn, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Preview
@Composable
private fun LoginScreenPreview() {
    LoginScreen(name = rememberTextFieldState("Ada"), onLogIn = {})
}
