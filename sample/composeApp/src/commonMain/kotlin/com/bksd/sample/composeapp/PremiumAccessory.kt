package com.bksd.sample.composeapp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens

@Composable
internal fun PremiumAccessory(
    premiumActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxSize().clickable(onClick = onClick).padding(horizontal = Tokens.spacing.space4),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Tokens.spacing.space2),
    ) {
        BasicText(
            text = if (premiumActive) "Premium is active" else "Try bksd Premium",
            style = Tokens.typography.titleSmall.copy(color = Tokens.colors.onSurface),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        BasicText(text = "Open", style = Tokens.typography.labelLarge.copy(color = Tokens.colors.accent), maxLines = 1)
    }
}

@Preview
@Composable
private fun PremiumAccessoryPreview() {
    PremiumAccessory(premiumActive = false, onClick = {})
}
