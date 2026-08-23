package com.dangtho.quizeme.presentation.quizplayer.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing

@Composable
fun QuizProgress(
    currentQuestion: Int,
    totalQuestions: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    val progress = if (totalQuestions > 0) {
        currentQuestion.toFloat() / totalQuestions.toFloat()
    } else {
        0f
    }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .semantics { contentDescription = label },
        )
    }
}
