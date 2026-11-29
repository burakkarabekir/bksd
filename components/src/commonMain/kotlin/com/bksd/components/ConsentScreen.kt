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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.bksd.components.generated.resources.Res
import com.bksd.components.generated.resources.accept
import com.bksd.components.generated.resources.decline
import com.bksd.components.generated.resources.next
import com.bksd.design.tokens.Tokens
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/** One consent page: a titled, scrollable section of terms text. */
@Immutable
public class ConsentPage(
    public val title: String,
    public val body: String,
)

/**
 * Multi-page consent template. Accept enables only after every page has been
 * visited; visited progress survives configuration changes and process death.
 */
@Composable
public fun ConsentScreen(
    pages: ImmutableList<ConsentPage>,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
    acceptLabel: String? = null,
    declineLabel: String? = null,
) {
    val pagerState = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    var maxVisitedPage by rememberSaveable { mutableStateOf(0) }
    LaunchedEffect(pagerState.currentPage) {
        maxVisitedPage = maxOf(maxVisitedPage, pagerState.currentPage)
    }
    val allVisited = maxVisitedPage >= pages.lastIndex
    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(Tokens.colors.background)
                .padding(Tokens.spacing.space4),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { index ->
            val page = pages[index]
            Column(modifier = Modifier.fillMaxSize().padding(Tokens.spacing.space2)) {
                BasicText(
                    text = page.title,
                    style = Tokens.typography.titleLarge.copy(color = Tokens.colors.onBackground),
                )
                Spacer(modifier = Modifier.height(Tokens.spacing.space3))
                BasicText(
                    text = page.body,
                    style = Tokens.typography.bodyMedium.copy(color = Tokens.colors.onSurfaceVariant),
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                )
            }
        }
        PageIndicator(pageCount = pages.size, currentPage = pagerState.currentPage)
        Spacer(modifier = Modifier.height(Tokens.spacing.space4))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Tokens.spacing.space2),
        ) {
            Button(
                text = declineLabel ?: stringResource(Res.string.decline),
                onClick = onDecline,
                style = ButtonStyle.Ghost,
                modifier = Modifier.weight(1f),
            )
            if (pagerState.currentPage < pages.lastIndex) {
                Button(
                    text = stringResource(Res.string.next),
                    onClick = {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    },
                    modifier = Modifier.weight(1f),
                )
            } else {
                Button(
                    text = acceptLabel ?: stringResource(Res.string.accept),
                    onClick = onAccept,
                    enabled = allVisited,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Preview
@Composable
private fun ConsentScreenPreview() {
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
