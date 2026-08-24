package com.dangtho.quizeme.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dangtho.quizeme.core.designsystem.component.VibeIconButton
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons

@Composable
fun FavoriteButton(
    isFavorite: Boolean,
    enabled: Boolean,
    addDescription: String,
    removeDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    VibeIconButton(
        icon = if (isFavorite) VibeIcons.Favorite else VibeIcons.FavoriteBorder,
        contentDescription = if (isFavorite) removeDescription else addDescription,
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
    )
}
