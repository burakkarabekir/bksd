package com.bksd.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.generated.resources.Res
import com.bksd.components.generated.resources.done
import com.bksd.components.generated.resources.next
import com.bksd.components.generated.resources.skip
import com.bksd.design.tokens.Tokens
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/** One onboarding page: title, description, optional illustration slot. */
@Immutable
public class OnboardingPage(
    public val title: String,
    public val description: String,
    public val illustration: (@Composable () -> Unit)? = null,
)

/**
 * Onboarding template: pager with an indicator, skip, and next/done. Done
 * fires on the last page's action.
 */
@Composable
public fun OnboardingScreen(
    pages: ImmutableList<OnboardingPage>,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
    onSkip: (() -> Unit)? = null,
    skipLabel: String? = null,
    nextLabel: String? = null,
    doneLabel: String? = null,
) {
    val pagerState = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == pages.lastIndex
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(Tokens.colors.background)
                .padding(Tokens.spacing.space4),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (onSkip != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Button(
                    text = skipLabel ?: stringResource(Res.string.skip),
                    onClick = onSkip,
                    style = ButtonStyle.Ghost,
                )
            }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { index ->
            val page = pages[index]
            Column(
                modifier = Modifier.fillMaxSize().padding(Tokens.spacing.space4),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                page.illustration?.let {
                    it()
                    Spacer(modifier = Modifier.height(Tokens.spacing.space6))
                }
                BasicText(
                    text = page.title,
                    style =
                        Tokens.typography.headlineMedium.copy(
                            color = Tokens.colors.onBackground,
                            textAlign = TextAlign.Center,
                        ),
                )
                Spacer(modifier = Modifier.height(Tokens.spacing.space3))
                BasicText(
                    text = page.description,
                    style =
                        Tokens.typography.bodyLarge.copy(
                            color = Tokens.colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        ),
                )
            }
        }
        PageIndicator(pageCount = pages.size, currentPage = pagerState.currentPage)
        Spacer(modifier = Modifier.height(Tokens.spacing.space4))
        Button(
            text =
                if (isLast) {
                    doneLabel ?: stringResource(Res.string.done)
                } else {
                    nextLabel ?: stringResource(Res.string.next)
                },
            onClick = {
                if (isLast) {
                    onDone()
                } else {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview
@Composable
private fun OnboardingScreenPreview() {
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
