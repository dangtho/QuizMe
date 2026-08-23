package com.dangtho.quizeme.presentation.home.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dangtho.quizeme.core.designsystem.component.PrimaryButton
import com.dangtho.quizeme.core.designsystem.preview.VibePreview
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing

@Composable
fun FeaturedQuizCard(
    eyebrow: String,
    emoji: String,
    title: String,
    description: String,
    metadata: String,
    actionLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(VibeSpacing.xl)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = eyebrow, style = MaterialTheme.typography.labelLarge)
                Text(text = emoji, style = MaterialTheme.typography.displayMedium)
            }
            Spacer(modifier = Modifier.height(VibeSpacing.md))
            Text(text = title, style = MaterialTheme.typography.headlineMedium)
            Spacer(modifier = Modifier.height(VibeSpacing.xs))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
            )
            Spacer(modifier = Modifier.height(VibeSpacing.md))
            Text(text = metadata, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(VibeSpacing.lg))
            PrimaryButton(
                text = actionLabel,
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@VibePreview
@Composable
private fun FeaturedQuizCardPreview() {
    VibeCheckTheme {
        FeaturedQuizCard(
            eyebrow = "TODAY'S VIBE",
            emoji = "🔥",
            title = "Bạn là kiểu người nào? 😂",
            description = "Một phút để xem hôm nay vibe của bạn có gì thú vị.",
            metadata = "12 questions · 1 min",
            actionLabel = "Play Now",
            onClick = {},
            modifier = Modifier.padding(VibeSpacing.lg),
        )
    }
}
