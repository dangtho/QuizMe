package com.dangtho.quizeme.presentation.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.preview.VibePreview
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.features.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dangtho.quizeme.core.designsystem.component.ErrorState
import com.dangtho.quizeme.core.designsystem.component.LoadingMode
import com.dangtho.quizeme.core.designsystem.component.LoadingState
import com.dangtho.quizeme.domain.usecase.GetFavoriteCountUseCase
import com.dangtho.quizeme.domain.usecase.GetPlayedQuizCountUseCase
import com.dangtho.quizeme.domain.usecase.GetResultCountUseCase

@Composable
fun ProfileRoute(
    getPlayedQuizCount: GetPlayedQuizCountUseCase,
    getResultCount: GetResultCountUseCase,
    getFavoriteCount: GetFavoriteCountUseCase,
    onHistory: () -> Unit,
    onFavorites: () -> Unit,
    onSettings: () -> Unit,
    onProgress: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModel.factory(
            getPlayedQuizCount,
            getResultCount,
            getFavoriteCount,
        ),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileScreen(
        state = state,
        onHistory = onHistory,
        onFavorites = onFavorites,
        onSettings = onSettings,
        onProgress = onProgress,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onHistory: () -> Unit,
    onFavorites: () -> Unit,
    onSettings: () -> Unit,
    onProgress: () -> Unit = {},
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(VibeSpacing.lg),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(VibeSpacing.lg),
        ) {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.headlineLarge,
            )
            when (state) {
                ProfileUiState.Loading -> LoadingState(
                    contentDescription = stringResource(R.string.loading),
                    message = stringResource(R.string.profile_loading),
                    mode = LoadingMode.Screen,
                )
                ProfileUiState.Error -> ErrorState(
                    title = stringResource(R.string.error_title),
                    message = stringResource(R.string.profile_load_failed),
                    retryLabel = stringResource(R.string.retry),
                    onRetry = onRetry,
                )
                is ProfileUiState.Content -> {
                    Text(
                        text = stringResource(R.string.profile_activity),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(VibeSpacing.md),
                    ) {
                        ActivityCard(
                            label = stringResource(R.string.quizzes_played),
                            value = state.quizzesPlayed,
                            modifier = Modifier.weight(1f),
                        )
                        ActivityCard(
                            label = stringResource(R.string.results_count),
                            value = state.results,
                            modifier = Modifier.weight(1f),
                        )
                        ActivityCard(
                            label = stringResource(R.string.favorites_count),
                            value = state.favorites,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    ProfileDestinationCard(
                        icon = VibeIcons.Featured,
                        title = stringResource(R.string.profile_progress),
                        subtitle = stringResource(R.string.profile_progress_subtitle),
                        onClick = onProgress,
                    )
                    ProfileDestinationCard(
                        icon = VibeIcons.History,
                        title = stringResource(R.string.profile_history),
                        onClick = onHistory,
                    )
                    ProfileDestinationCard(
                        icon = VibeIcons.Favorite,
                        title = stringResource(R.string.profile_favorites),
                        onClick = onFavorites,
                    )
                    ProfileDestinationCard(
                        icon = VibeIcons.Settings,
                        title = stringResource(R.string.settings),
                        subtitle = stringResource(R.string.settings_language_subtitle),
                        onClick = onSettings,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileDestinationCard(
    icon: ImageVector,
    title: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(VibeSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(VibeSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActivityCard(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(VibeSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(value.toString(), style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@VibePreview
@Composable
private fun ProfileScreenPreview() {
    VibeCheckTheme {
        ProfileScreen(
            state = ProfileUiState.Content(2, 3, 1),
            onHistory = {},
            onFavorites = {},
            onSettings = {},
            onProgress = {},
            onRetry = {},
        )
    }
}
