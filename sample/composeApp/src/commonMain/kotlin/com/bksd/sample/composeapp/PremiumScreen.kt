package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.Button
import com.bksd.components.ButtonStyle
import com.bksd.components.Card
import com.bksd.components.Screen
import com.bksd.components.TopBar
import com.bksd.design.tokens.Tokens
import com.bksd.monetization.Product

@Composable
internal fun PremiumScreen(
    state: PremiumState,
    onBuy: (Product) -> Unit,
    onRestore: () -> Unit,
    onCheckPlatformStore: () -> Unit,
    onBack: () -> Unit,
) {
    Screen(
        topBar = {
            TopBar(
                title = "Premium",
                navigation = { Button(text = "Back", onClick = onBack, style = ButtonStyle.Ghost) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(Tokens.spacing.space4),
            verticalArrangement = Arrangement.spacedBy(Tokens.spacing.space3),
        ) {
            BasicText(
                text = if (state.premiumActive) "Premium is active" else "Premium is not active",
                style = Tokens.typography.titleLarge.copy(color = Tokens.colors.onBackground),
            )
            BasicText(
                text = "Demo store: purchases are simulated. The platform check below talks to the real store.",
                style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurfaceVariant),
            )
            state.product?.let { product ->
                Card {
                    Column(
                        modifier = Modifier.padding(Tokens.spacing.space4),
                        verticalArrangement = Arrangement.spacedBy(Tokens.spacing.space2),
                    ) {
                        BasicText(
                            text = product.title,
                            style = Tokens.typography.titleMedium.copy(color = Tokens.colors.onSurface),
                        )
                        BasicText(
                            text = product.description,
                            style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurfaceVariant),
                        )
                        Button(
                            text = if (state.premiumActive) "Owned" else "Buy for ${product.price}",
                            onClick = { onBuy(product) },
                            enabled = !state.premiumActive,
                            loading = state.busy,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
            Button(
                text = "Restore purchases",
                onClick = onRestore,
                style = ButtonStyle.Secondary,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                text = "Check platform store",
                onClick = onCheckPlatformStore,
                style = ButtonStyle.Ghost,
                modifier = Modifier.fillMaxWidth(),
            )
            state.message?.let { message ->
                BasicText(text = message, style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onBackground))
            }
        }
    }
}

@Preview
@Composable
private fun PremiumScreenPreview() {
    PremiumScreen(
        state = PremiumState(product = premiumProduct, premiumActive = false, busy = false, message = null),
        onBuy = {},
        onRestore = {},
        onCheckPlatformStore = {},
        onBack = {},
    )
}
