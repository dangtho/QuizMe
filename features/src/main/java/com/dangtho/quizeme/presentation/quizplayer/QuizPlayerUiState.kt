package com.dangtho.quizeme.presentation.quizplayer

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.QuizCompleted
import com.dangtho.quizeme.domain.model.QuizCategory

sealed interface QuizPlayerUiState {
    data object Loading : QuizPlayerUiState

    @Immutable
    data class Playing(
        val quizId: String,
        val quizTitle: String,
        val currentQuestion: QuizQuestionUiModel,
        val currentQuestionIndex: Int,
        val totalQuestions: Int,
        val answers: Map<String, String>,
        val canGoPrevious: Boolean,
        val canGoNext: Boolean,
        val isLastQuestion: Boolean,
        val answerRequired: Boolean = false,
        val showQuitDialog: Boolean = false,
    ) : QuizPlayerUiState

    data class Completed(
        val quizTitle: String,
        val category: QuizCategory,
        val answeredQuestions: Int,
        val totalQuestions: Int,
        val completion: QuizCompleted,
    ) : QuizPlayerUiState

    data class Error(val message: UiText) : QuizPlayerUiState
    data object NotFound : QuizPlayerUiState
    data object EmptyQuiz : QuizPlayerUiState
}

@Immutable
data class QuizQuestionUiModel(
    val id: String,
    val text: String,
    val options: List<QuizOptionUiModel>,
    val selectedOptionId: String?,
)

@Immutable
data class QuizOptionUiModel(
    val id: String,
    val label: String,
    val text: String,
)
