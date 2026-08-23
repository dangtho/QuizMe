package com.dangtho.quizeme.presentation.home

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.core.ui.UiText

@Immutable
data class CategoryUiModel(
    val id: String,
    val emoji: UiText,
    val label: UiText,
)

@Immutable
data class QuizPreviewUiModel(
    val id: String,
    val emoji: UiText,
    val category: UiText,
    val title: UiText,
    val description: UiText,
    val questionCount: Int,
    val estimatedMinutes: Int,
    val popularity: UiText? = null,
)

@Immutable
data class HomeContentUiModel(
    val featuredQuiz: QuizPreviewUiModel,
    val categories: List<CategoryUiModel>,
    val popularQuizzes: List<QuizPreviewUiModel>,
)

sealed interface HomeUiState {
    data object Loading : HomeUiState

    data class Content(
        val content: HomeContentUiModel,
        val selectedCategoryId: String?,
    ) : HomeUiState

    data object Empty : HomeUiState
    data class Error(val message: UiText) : HomeUiState
}
