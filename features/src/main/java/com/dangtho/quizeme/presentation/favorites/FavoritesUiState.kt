package com.dangtho.quizeme.presentation.favorites

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel

sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState
    data object Empty : FavoritesUiState
    data object Error : FavoritesUiState

    @Immutable
    data class Content(val quizzes: List<QuizPreviewUiModel>) : FavoritesUiState
}

enum class FavoritesEffect { RemoveFailed }
