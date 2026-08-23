package com.dangtho.quizeme.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.preview.VibePreview
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing

enum class LoadingMode {
    Inline,
    Screen,
}

@Composable
fun LoadingState(
    contentDescription: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    mode: LoadingMode = LoadingMode.Inline,
) {
    if (mode == LoadingMode.Inline) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(
                modifier = Modifier
                    .size(24.dp)
                    .semantics { this.contentDescription = contentDescription },
                strokeWidth = 2.dp,
            )
            if (message != null) {
                Text(text = message, style = MaterialTheme.typography.bodyMedium)
            }
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(VibeSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(VibeSpacing.md),
        ) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { this.contentDescription = contentDescription },
            )
            if (message != null) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    StateMessage(
        icon = icon,
        title = title,
        description = description,
        modifier = modifier,
        actionLabel = actionLabel,
        onAction = onAction,
    )
}

@Composable
fun ErrorState(
    title: String,
    message: String,
    retryLabel: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StateMessage(
        icon = VibeIcons.Info,
        title = title,
        description = message,
        modifier = modifier,
        actionLabel = retryLabel,
        onAction = onRetry,
        isError = true,
    )
}

@Composable
private fun StateMessage(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    isError: Boolean = false,
) {
    Column(
        modifier = modifier.padding(VibeSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(40.dp),
            tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            VibeTextButton(text = actionLabel, onClick = onAction)
        }
    }
}

@VibePreview
@Composable
private fun EmptyStatePreview() {
    VibeCheckTheme {
        EmptyState(
            icon = VibeIcons.History,
            title = "No quizzes yet",
            description = "Your completed quizzes will appear here.",
        )
    }
}

@VibePreview
@Composable
private fun ErrorStatePreview() {
    VibeCheckTheme {
        ErrorState(
            title = "Something went wrong",
            message = "Please try again.",
            retryLabel = "Retry",
            onRetry = {},
        )
    }
}
