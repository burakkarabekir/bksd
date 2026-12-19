package com.bksd.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isNotEqualTo
import com.bksd.design.tokens.GlassTokens
import com.bksd.design.tokens.Tokens
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class GlassUiTest {
    @Test
    fun `content renders over a marked backdrop`() =
        runComposeUiTest {
            setContent {
                val backdrop = rememberGlassBackdropState()
                Box(modifier = Modifier.fillMaxSize()) {
                    BasicText(text = "Behind", modifier = Modifier.fillMaxSize().glassBackdrop(backdrop))
                    GlassSurface(backdrop = backdrop) { BasicText(text = "On glass") }
                }
            }
            onNodeWithText("On glass").assertIsDisplayed()
        }

    @Test
    fun `content renders without a backdrop`() =
        runComposeUiTest {
            setContent {
                GlassSurface { BasicText(text = "On tint") }
            }
            onNodeWithText("On tint").assertIsDisplayed()
        }

    @Test
    fun `backdrop provided through the composition is used`() =
        runComposeUiTest {
            setContent {
                val backdrop = rememberGlassBackdropState()
                Box(modifier = Modifier.fillMaxSize()) {
                    BasicText(text = "Behind", modifier = Modifier.fillMaxSize().glassBackdrop(backdrop))
                    CompositionLocalProvider(LocalGlassBackdrop provides backdrop) {
                        GlassSurface { BasicText(text = "Provided") }
                    }
                }
            }
            onNodeWithText("Provided").assertIsDisplayed()
        }

    @Test
    fun `own glass tokens style one surface and leave the other on the theme`() =
        runComposeUiTest {
            val ownTint = Color(0xFFFF0000)
            setContent {
                val theme = Tokens.glass
                val own =
                    GlassTokens(
                        tint = ownTint,
                        blurRadius = theme.blurRadius,
                        edgeHighlight = theme.edgeHighlight,
                        edgeShade = theme.edgeShade,
                    )
                Column {
                    GlassSurface(modifier = Modifier.size(40.dp).testTag("own"), rim = false, glass = own) {}
                    GlassSurface(modifier = Modifier.size(40.dp).testTag("theme"), rim = false) {}
                }
            }
            val own = onNodeWithTag("own").captureToImage().toPixelMap()
            val theme = onNodeWithTag("theme").captureToImage().toPixelMap()
            assertThat(own[own.width / 2, own.height / 2]).isEqualTo(ownTint)
            assertThat(theme[theme.width / 2, theme.height / 2]).isNotEqualTo(ownTint)
        }
}
