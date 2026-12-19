package com.bksd.sample.composeapp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bksd.components.AlertDialog
import com.bksd.components.BarScrollMode
import com.bksd.components.Button
import com.bksd.components.ButtonStyle
import com.bksd.components.Card
import com.bksd.components.ConsentPage
import com.bksd.components.ConsentScreen
import com.bksd.components.EmptyView
import com.bksd.components.ErrorView
import com.bksd.components.GlassSurface
import com.bksd.components.ListItem
import com.bksd.components.LoadingView
import com.bksd.components.OnboardingPage
import com.bksd.components.OnboardingScreen
import com.bksd.components.Screen
import com.bksd.components.SegmentedControl
import com.bksd.components.SettingsRow
import com.bksd.components.SheetSurface
import com.bksd.components.SnackbarHost
import com.bksd.components.SnackbarHostState
import com.bksd.components.SplashScreen
import com.bksd.components.SuccessView
import com.bksd.components.TextField
import com.bksd.components.TopBar
import com.bksd.components.barScroll
import com.bksd.components.rememberBarScrollState
import com.bksd.design.tokens.Tokens
import kotlinx.collections.immutable.persistentListOf

@Composable
internal fun CatalogScreen(
    themeIndex: Int,
    onThemeSelect: (Int) -> Unit,
    darkIndex: Int,
    onDarkSelect: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val snackbarState = remember { SnackbarHostState() }
    var dialogShown by remember { mutableStateOf(false) }
    val emailField = rememberTextFieldState()
    val passwordField = rememberTextFieldState("secret")

    val barScroll = rememberBarScrollState(mode = BarScrollMode.ExpandAtTop)
    Screen(
        modifier = Modifier.barScroll(barScroll),
        topBar = {
            TopBar(
                title = "Component catalog",
                navigation = { Button(text = "Back", onClick = onBack, style = ButtonStyle.Ghost) },
                scrollState = barScroll,
            )
        },
        snackbarHost = { SnackbarHost(state = snackbarState) },
    ) { padding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(padding)
                    .padding(Tokens.spacing.space4),
            verticalArrangement = Arrangement.spacedBy(Tokens.spacing.space4),
        ) {
            SectionTitle(text = "Theme")
            SegmentedControl(
                options = persistentListOf("Theme A", "Theme B"),
                selectedIndex = themeIndex,
                onSelect = onThemeSelect,
            )
            SegmentedControl(
                options = persistentListOf("Light", "Dark"),
                selectedIndex = darkIndex,
                onSelect = onDarkSelect,
            )

            SectionTitle(text = "Buttons")
            Button(text = "Primary", onClick = { snackbarState.show("Primary clicked") })
            Button(text = "Secondary", onClick = {}, style = ButtonStyle.Secondary)
            Button(text = "Ghost", onClick = {}, style = ButtonStyle.Ghost)
            Button(text = "Disabled", onClick = {}, enabled = false)
            Button(text = "Loading", onClick = {}, loading = true)

            SectionTitle(text = "Text fields")
            TextField(
                state = emailField,
                label = "Email",
                placeholder = "you@example.com",
            )
            TextField(
                state = passwordField,
                label = "Password",
                password = true,
                errorText = "Too short",
            )

            SectionTitle(text = "Rows and cards")
            ListItem(headline = "List item", supportingText = "Supporting text", onClick = {})
            SettingsRow(title = "Settings row", supportingText = "Value", onClick = {})
            Card {
                BasicText(
                    text = "Card content",
                    style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurface),
                )
            }
            GlassSurface {
                BasicText(
                    text = "Glass surface",
                    style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurface),
                    modifier = Modifier.padding(Tokens.spacing.space4),
                )
            }
            OwnGlassSample()

            SectionTitle(text = "Status views")
            LoadingView()
            EmptyView(title = "Nothing here", description = "Add something first.")
            ErrorView(title = "Something failed", onAction = {})
            SuccessView(title = "All done", description = "Saved successfully.")

            SectionTitle(text = "Dialog and snackbar")
            Button(text = "Show dialog", onClick = { dialogShown = true }, style = ButtonStyle.Secondary)
            Button(
                text = "Show snackbar",
                onClick = { snackbarState.show("Hello from the catalog", actionLabel = "Undo", onAction = {}) },
                style = ButtonStyle.Secondary,
            )

            SectionTitle(text = "Sheet surface")
            SheetSurface {
                BasicText(
                    text = "Sheet content",
                    style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurface),
                )
            }

            SectionTitle(text = "Templates")
            TemplateBox {
                SplashScreen(title = "bksd")
            }
            TemplateBox {
                OnboardingScreen(
                    pages =
                        persistentListOf(
                            OnboardingPage(title = "Welcome", description = "A quick tour."),
                            OnboardingPage(title = "Organize", description = "Keep things tidy."),
                        ),
                    onDone = {},
                    onSkip = {},
                )
            }
            TemplateBox {
                ConsentScreen(
                    pages =
                        persistentListOf(
                            ConsentPage(title = "Terms of Service", body = "The terms."),
                            ConsentPage(title = "Privacy Policy", body = "The policy."),
                        ),
                    onAccept = {},
                    onDecline = {},
                )
            }
        }
    }

    if (dialogShown) {
        AlertDialog(
            title = "Catalog dialog",
            message = "Dialogs are token-styled too.",
            confirmLabel = "OK",
            onConfirm = { dialogShown = false },
            onDismissRequest = { dialogShown = false },
            dismissLabel = "Cancel",
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    BasicText(
        text = text,
        style = Tokens.typography.titleMedium.copy(color = Tokens.colors.onBackground),
    )
}

@Composable
private fun TemplateBox(content: @Composable () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(360.dp)) {
        content()
    }
}

@Preview
@Composable
private fun CatalogScreenPreview() {
    CatalogScreen(
        themeIndex = 0,
        onThemeSelect = {},
        darkIndex = 0,
        onDarkSelect = {},
        onBack = {},
    )
}

@Preview
@Composable
private fun SectionTitlePreview() {
    SectionTitle(text = "Section")
}

@Preview
@Composable
private fun TemplateBoxPreview() {
    TemplateBox {
        SplashScreen(title = "bksd")
    }
}
