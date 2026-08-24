package com.dangtho.quizeme.presentation.result.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.dangtho.quizeme.core.designsystem.component.PrimaryButton
import com.dangtho.quizeme.core.designsystem.component.SecondaryButton
import com.dangtho.quizeme.core.designsystem.component.VibeTextButton
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.domain.model.DimensionScore
import com.dangtho.quizeme.domain.model.PersonalityProfile

@Composable
fun ResultHeader(
    profile: PersonalityProfile,
    matchPercentage: Int,
    resultLabel: String,
    matchLabel: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        shape = MaterialTheme.shapes.extraLarge,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(VibeSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(VibeSpacing.md),
        ) {
            Text(
                text = resultLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(text = profile.emoji, style = MaterialTheme.typography.displayLarge)
            Text(
                text = profile.name.uppercase(),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
            )
            Text(
                text = profile.shortDescription,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
            )
            Text(
                text = matchLabel,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = "$matchPercentage%",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun DimensionScoreCard(
    scores: List<DimensionScore>,
    title: String,
    scoreDescription: @Composable (DimensionScore) -> String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(VibeSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(VibeSpacing.lg),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            scores.forEach { score ->
                DimensionScoreRow(score, scoreDescription(score))
            }
        }
    }
}

@Composable
fun DimensionScoreRow(
    score: DimensionScore,
    accessibilityDescription: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().semantics {
            contentDescription = accessibilityDescription
        },
        verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${score.dimension.emoji} ${score.dimension.name}",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "${score.percentage}%",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        LinearProgressIndicator(
            progress = { score.normalizedScore.toFloat() },
            modifier = Modifier.fillMaxWidth().semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = score.percentage.toFloat(),
                    range = 0f..100f,
                )
            },
        )
    }
}

@Composable
fun ProfileDescription(
    description: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = description,
        modifier = modifier.fillMaxWidth(),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
fun StrengthList(title: String, items: List<String>, modifier: Modifier = Modifier) {
    ProfileList(title, items, "✓", modifier)
}

@Composable
fun WeaknessList(title: String, items: List<String>, modifier: Modifier = Modifier) {
    ProfileList(title, items, "•", modifier)
}

@Composable
private fun ProfileList(title: String, items: List<String>, marker: String, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        items.forEach { item ->
            Text(text = "$marker $item", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Composable
fun ResultActionButtons(
    shareLabel: String,
    playAgainLabel: String,
    historyLabel: String,
    onShare: () -> Unit,
    onPlayAgain: () -> Unit,
    onViewHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(VibeSpacing.md),
    ) {
        PrimaryButton(
            text = shareLabel,
            onClick = onShare,
            modifier = Modifier.fillMaxWidth(),
        )
        SecondaryButton(
            text = playAgainLabel,
            onClick = onPlayAgain,
            modifier = Modifier.fillMaxWidth(),
        )
        VibeTextButton(
            text = historyLabel,
            onClick = onViewHistory,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
