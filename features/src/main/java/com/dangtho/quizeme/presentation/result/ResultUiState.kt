package com.dangtho.quizeme.presentation.result

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.domain.model.PersonalityResult
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel
import com.dangtho.quizeme.domain.model.GamificationRewardResult

sealed interface ResultUiState {
    data object Loading : ResultUiState

    @Immutable
    data class Success(
        val result: PersonalityResult,
        val quizTitle: String,
        val resultId: ResultId?,
        val shareResultId: ResultId,
        val isFavorite: Boolean?,
        val isHistorical: Boolean,
        val recommendations: List<QuizPreviewUiModel> = emptyList(),
        val reward: GamificationRewardResult? = null,
    ) : ResultUiState

    data object Error : ResultUiState
    data object NotFound : ResultUiState
}

enum class ResultEffect {
    SaveFailed,
    FavoriteUpdateFailed,
    DeleteFailed,
    Deleted,
}
