package com.dangtho.quizeme.presentation.home.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dangtho.quizeme.core.designsystem.preview.VibePreview
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing

@Composable
fun CategoryChip(
    emoji: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "categoryContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        label = "categoryContent",
    )

    Surface(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .semantics { this.selected = selected }
            .clickable(role = Role.Tab, onClick = onClick),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = VibeSpacing.md, vertical = VibeSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(VibeSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = emoji)
            Text(text = label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@VibePreview
@Composable
private fun CategoryChipPreview() {
    VibeCheckTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(VibeSpacing.sm)) {
            CategoryChip(emoji = "🧠", label = "Personality", selected = true, onClick = {})
            CategoryChip(emoji = "💻", label = "Developer", selected = false, onClick = {})
        }
    }
}
