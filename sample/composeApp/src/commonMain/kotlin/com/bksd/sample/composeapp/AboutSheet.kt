package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.Button
import com.bksd.components.ButtonStyle
import com.bksd.design.tokens.Tokens

@Composable
internal fun AboutSheet(onClose: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(Tokens.spacing.space3),
    ) {
        BasicText(
            text = "About bksd",
            style = Tokens.typography.titleLarge.copy(color = Tokens.colors.onSurface),
        )
        BasicText(
            text = "Kotlin Multiplatform SDKs for Android and iOS. This sample uses every module.",
            style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurfaceVariant),
        )
        Button(text = "Close", onClick = onClose, style = ButtonStyle.Secondary, modifier = Modifier.fillMaxWidth())
    }
}

@Preview
@Composable
private fun AboutSheetPreview() {
    AboutSheet(onClose = {})
}
