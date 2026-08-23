package com.dangtho.quizeme.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.preview.VibePreview
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loadingContentDescription: String? = null,
    leadingIcon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 52.dp),
        enabled = enabled && !isLoading,
        shape = MaterialTheme.shapes.medium,
    ) {
        ButtonContent(
            text = text,
            isLoading = isLoading,
            loadingContentDescription = loadingContentDescription,
            leadingIcon = leadingIcon,
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loadingContentDescription: String? = null,
    leadingIcon: ImageVector? = null,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 52.dp),
        enabled = enabled && !isLoading,
        shape = MaterialTheme.shapes.medium,
    ) {
        ButtonContent(
            text = text,
            isLoading = isLoading,
            loadingContentDescription = loadingContentDescription,
            leadingIcon = leadingIcon,
        )
    }
}

@Composable
fun VibeTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
        enabled = enabled,
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun VibeIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .semantics { this.contentDescription = contentDescription },
        enabled = enabled,
    ) {
        Icon(imageVector = icon, contentDescription = null)
    }
}

@Composable
private fun ButtonContent(
    text: String,
    isLoading: Boolean,
    loadingContentDescription: String?,
    leadingIcon: ImageVector?,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when {
            isLoading -> CircularProgressIndicator(
                modifier = Modifier
                    .size(18.dp)
                    .then(
                        if (loadingContentDescription != null) {
                            Modifier.semantics {
                                contentDescription = loadingContentDescription
                            }
                        } else {
                            Modifier
                        },
                    ),
                color = ButtonDefaults.buttonColors().contentColor,
                strokeWidth = 2.dp,
            )
            leadingIcon != null -> Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@VibePreview
@Composable
private fun VibeButtonsPreview() {
    VibeCheckTheme {
        Row(horizontalArrangement = Arrangement.spacedBy(VibeSpacing.sm)) {
            PrimaryButton(text = "Play now", onClick = {}, leadingIcon = VibeIcons.Play)
            SecondaryButton(text = "Later", onClick = {})
        }
    }
}
