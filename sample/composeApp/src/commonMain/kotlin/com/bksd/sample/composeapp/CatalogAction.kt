package com.bksd.sample.composeapp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.design.tokens.Tokens

@Composable
internal fun CatalogAction(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        SampleIcon(
            vector = catalogIcon,
            tint = Tokens.colors.onSurface,
            modifier = Modifier.size(Tokens.spacing.space6),
            contentDescription = "Component catalog",
        )
    }
}

@Preview
@Composable
private fun CatalogActionPreview() {
    CatalogAction(onClick = {})
}
