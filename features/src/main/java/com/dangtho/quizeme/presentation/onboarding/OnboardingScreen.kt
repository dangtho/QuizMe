package com.dangtho.quizeme.presentation.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dangtho.quizeme.core.designsystem.component.PrimaryButton
import com.dangtho.quizeme.core.designsystem.component.VibeTextButton
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.features.R

private const val ONBOARDING_PAGE_COUNT = 3

@Composable
fun OnboardingScreen(
    isCompleting: Boolean,
    completionFailed: Boolean,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    val pages = listOf(
        OnboardingPage("✨", R.string.onboarding_discover_title, R.string.onboarding_discover_body),
        OnboardingPage("😂", R.string.onboarding_result_title, R.string.onboarding_result_body),
        OnboardingPage("🚀", R.string.onboarding_share_title, R.string.onboarding_share_body),
    )
    val indicatorDescription = stringResource(
        R.string.onboarding_page_indicator,
        page + 1,
        ONBOARDING_PAGE_COUNT,
    )

    Box(
        modifier = modifier.fillMaxSize().padding(VibeSpacing.xl),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(VibeSpacing.xl),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                VibeTextButton(
                    text = stringResource(R.string.onboarding_skip),
                    onClick = onComplete,
                    enabled = !isCompleting,
                )
            }
            AnimatedContent(
                targetState = pages[page],
                label = "onboardingPage",
                modifier = Modifier.weight(1f),
            ) { content ->
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(text = content.emoji, style = MaterialTheme.typography.displayLarge)
                    Text(
                        text = stringResource(content.title),
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = VibeSpacing.xl),
                    )
                    Text(
                        text = stringResource(content.body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = VibeSpacing.md),
                    )
                }
            }
            Row(
                modifier = Modifier.semantics { contentDescription = indicatorDescription },
                horizontalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
            ) {
                repeat(ONBOARDING_PAGE_COUNT) { index ->
                    Box(
                        Modifier.size(if (index == page) 12.dp else 8.dp)
                            .background(
                                if (index == page) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                                CircleShape,
                            ),
                    )
                }
            }
            if (completionFailed) {
                Text(
                    text = stringResource(R.string.onboarding_save_failed),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
            PrimaryButton(
                text = stringResource(
                    if (page == pages.lastIndex) R.string.onboarding_lets_go
                    else R.string.onboarding_next,
                ),
                onClick = {
                    if (page == pages.lastIndex) onComplete() else page += 1
                },
                isLoading = isCompleting,
                loadingContentDescription = stringResource(R.string.onboarding_finishing),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private data class OnboardingPage(
    val emoji: String,
    val title: Int,
    val body: Int,
)
