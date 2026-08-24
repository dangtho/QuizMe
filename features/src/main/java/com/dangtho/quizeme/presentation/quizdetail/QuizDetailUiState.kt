package com.dangtho.quizeme.presentation.quizdetail

import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.presentation.catalog.QuizDetailUiModel
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel

sealed interface QuizDetailUiState {
    data object Loading : QuizDetailUiState
    data class Content(
        val quiz: QuizDetailUiModel,
        val isFavorite: Boolean? = null,
        val similarQuizzes: List<QuizPreviewUiModel> = emptyList(),
    ) : QuizDetailUiState
    data class Error(val message: UiText) : QuizDetailUiState
    data object NotFound : QuizDetailUiState
}

enum class QuizDetailEffect { FavoriteUpdateFailed }
