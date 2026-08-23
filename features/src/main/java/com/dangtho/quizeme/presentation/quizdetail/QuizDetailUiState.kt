package com.dangtho.quizeme.presentation.quizdetail

import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.presentation.catalog.QuizDetailUiModel

sealed interface QuizDetailUiState {
    data object Loading : QuizDetailUiState
    data class Content(val quiz: QuizDetailUiModel) : QuizDetailUiState
    data class Error(val message: UiText) : QuizDetailUiState
    data object NotFound : QuizDetailUiState
}
