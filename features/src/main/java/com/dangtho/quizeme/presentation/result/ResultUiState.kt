package com.dangtho.quizeme.presentation.result

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.domain.model.PersonalityResult

sealed interface ResultUiState {
    data object Loading : ResultUiState

    @Immutable
    data class Success(val result: PersonalityResult) : ResultUiState

    data object Error : ResultUiState
}
