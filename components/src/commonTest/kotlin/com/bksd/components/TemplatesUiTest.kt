package com.bksd.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import assertk.assertThat
import assertk.assertions.isTrue
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class TemplatesUiTest {
    private val onboardingPages =
        persistentListOf(
            OnboardingPage(title = "Welcome", description = "First page"),
            OnboardingPage(title = "Organize", description = "Second page"),
        )

    private val consentPages =
        persistentListOf(
            ConsentPage(title = "Terms", body = "The terms."),
            ConsentPage(title = "Privacy", body = "The policy."),
        )

    @Test
    fun `onboarding done fires after the last page`() =
        runComposeUiTest {
            var done = false
            setContent {
                OnboardingScreen(pages = onboardingPages, onDone = { done = true })
            }
            onNodeWithText("Next").performClick()
            waitForIdle()
            onNodeWithText("Done").performClick()
            assertThat(done).isTrue()
        }

    @Test
    fun `onboarding skip fires`() =
        runComposeUiTest {
            var skipped = false
            setContent {
                OnboardingScreen(pages = onboardingPages, onDone = {}, onSkip = { skipped = true })
            }
            onNodeWithText("Skip").performClick()
            assertThat(skipped).isTrue()
        }

    @Test
    fun `consent accept stays disabled until every page was visited`() =
        runComposeUiTest {
            var accepted = false
            setContent {
                ConsentScreen(pages = consentPages, onAccept = { accepted = true }, onDecline = {})
            }
            onNodeWithText("Accept").assertDoesNotExist()

            onNodeWithText("Next").performClick()
            waitForIdle()
            onNodeWithText("Privacy").assertExists()

            onNodeWithText("Accept").performClick()
            assertThat(accepted).isTrue()
        }

    @Test
    fun `consent decline fires immediately`() =
        runComposeUiTest {
            var declined = false
            setContent {
                ConsentScreen(pages = consentPages, onAccept = {}, onDecline = { declined = true })
            }
            onNodeWithText("Decline").performClick()
            assertThat(declined).isTrue()
        }

    @Test
    fun `splash renders title`() =
        runComposeUiTest {
            setContent {
                SplashScreen(title = "bksd")
            }
            onNodeWithText("bksd").assertExists()
        }
}
