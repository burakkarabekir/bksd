package com.bksd.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens

/** Splash template: centered logo and title slots, no timing logic. */
@Composable
public fun SplashScreen(
    modifier: Modifier = Modifier,
    logo: (@Composable () -> Unit)? = null,
    title: String? = null,
) {
    Column(
        modifier = modifier.fillMaxSize().background(Tokens.colors.background),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
    ) {
        logo?.invoke()
        if (title != null) {
            if (logo != null) {
                Spacer(modifier = Modifier.height(Tokens.spacing.space4))
            }
            BasicText(
                text = title,
                style = Tokens.typography.displaySmall.copy(color = Tokens.colors.onBackground),
            )
        }
    }
}

@Preview
@Composable
private fun SplashScreenPreview() {
    SplashScreen(title = "bksd")
}
