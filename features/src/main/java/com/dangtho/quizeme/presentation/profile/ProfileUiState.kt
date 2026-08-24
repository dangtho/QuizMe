package com.dangtho.quizeme.presentation.profile

import androidx.compose.runtime.Immutable

sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data object Error : ProfileUiState

    @Immutable
    data class Content(
        val quizzesPlayed: Int,
        val results: Int,
        val favorites: Int,
    ) : ProfileUiState
}
