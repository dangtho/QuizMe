package com.dangtho.quizeme.presentation.explore

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.presentation.catalog.CategoryUiModel
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel

sealed interface ExploreUiState {
    data object Loading : ExploreUiState

    @Immutable
    data class Content(
        val categories: List<CategoryUiModel>,
        val selectedCategory: QuizCategory?,
        val query: String,
        val visibleQuizzes: List<QuizPreviewUiModel>,
    ) : ExploreUiState

    data object Empty : ExploreUiState
    data class Error(val message: UiText) : ExploreUiState
}
