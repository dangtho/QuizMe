package com.dangtho.quizeme.presentation.history

import androidx.compose.runtime.Immutable

sealed interface HistoryUiState {
    data object Loading : HistoryUiState
    data object Empty : HistoryUiState
    data object Error : HistoryUiState

    @Immutable
    data class Content(
        val sections: List<HistorySectionUiModel>,
        val showClearDialog: Boolean = false,
    ) : HistoryUiState
}

@Immutable
data class HistorySectionUiModel(
    val period: HistoryPeriod,
    val results: List<HistoryResultUiModel>,
)

enum class HistoryPeriod { Today, Yesterday, Earlier }

@Immutable
data class HistoryResultUiModel(
    val resultId: String,
    val profileEmoji: String,
    val profileName: String,
    val quizTitle: String,
    val matchPercentage: Int,
    val completedAtLabel: String,
)

enum class HistoryEffect { DeleteFailed, ClearFailed }
