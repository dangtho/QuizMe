package com.dangtho.quizeme.presentation.home

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.presentation.catalog.CategoryUiModel
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel

@Immutable
data class HomeContentUiModel(
    val featuredQuiz: QuizPreviewUiModel,
    val categories: List<CategoryUiModel>,
    val trendingQuizzes: List<QuizPreviewUiModel>,
    val popularQuizzes: List<QuizPreviewUiModel>,
    val newQuizzes: List<QuizPreviewUiModel>,
    val favoriteQuizzes: List<QuizPreviewUiModel>,
    val recentlyPlayedQuizzes: List<QuizPreviewUiModel>,
)

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Content(val content: HomeContentUiModel) : HomeUiState
    data object Empty : HomeUiState
    data class Error(val message: UiText) : HomeUiState
}
