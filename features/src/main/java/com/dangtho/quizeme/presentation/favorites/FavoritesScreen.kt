package com.dangtho.quizeme.presentation.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dangtho.quizeme.core.designsystem.component.EmptyState
import com.dangtho.quizeme.core.designsystem.component.ErrorState
import com.dangtho.quizeme.core.designsystem.component.LoadingMode
import com.dangtho.quizeme.core.designsystem.component.LoadingState
import com.dangtho.quizeme.core.designsystem.component.VibeIconButton
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.domain.usecase.GetFavoriteQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.favorites.component.FavoriteQuizCard

@Composable
fun FavoritesRoute(
    getFavorites: GetFavoriteQuizzesUseCase,
    getQuizzes: GetQuizzesUseCase,
    removeFavorite: RemoveFavoriteQuizUseCase,
    onBack: () -> Unit,
    onQuizClick: (String) -> Unit,
    onExplore: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritesViewModel = viewModel(
        factory = FavoritesViewModel.factory(getFavorites, getQuizzes, removeFavorite),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val removeFailed = stringResource(R.string.favorite_update_failed)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { onShowMessage(removeFailed) }
    }
    FavoritesScreen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onQuizClick = onQuizClick,
        onRemove = viewModel::remove,
        onExplore = onExplore,
        modifier = modifier,
    )
}

@Composable
fun FavoritesScreen(
    state: FavoritesUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onQuizClick: (String) -> Unit,
    onRemove: (String) -> Unit,
    onExplore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(VibeSpacing.lg),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(VibeSpacing.md),
            ) {
                VibeIconButton(VibeIcons.Back, stringResource(R.string.back), onBack)
                Text(stringResource(R.string.favorites_title), style = MaterialTheme.typography.headlineMedium)
            }
            when (state) {
                FavoritesUiState.Loading -> LoadingState(
                    contentDescription = stringResource(R.string.loading),
                    message = stringResource(R.string.favorites_loading),
                    mode = LoadingMode.Screen,
                )
                FavoritesUiState.Empty -> EmptyState(
                    icon = VibeIcons.Favorite,
                    title = stringResource(R.string.favorites_empty_title),
                    description = stringResource(R.string.favorites_empty_description),
                    actionLabel = stringResource(R.string.explore_quizzes),
                    onAction = onExplore,
                )
                FavoritesUiState.Error -> ErrorState(
                    stringResource(R.string.error_title),
                    stringResource(R.string.favorites_load_failed),
                    stringResource(R.string.retry),
                    onRetry,
                )
                is FavoritesUiState.Content -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(VibeSpacing.md),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(state.quizzes, key = { it.id }) { quiz ->
                        FavoriteQuizCard(
                            quiz = quiz,
                            openDescription = stringResource(R.string.open_quiz),
                            removeDescription = stringResource(R.string.remove_from_favorites),
                            onOpen = { onQuizClick(quiz.id) },
                            onRemove = { onRemove(quiz.id) },
                        )
                    }
                }
            }
        }
    }
}
