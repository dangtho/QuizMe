package com.dangtho.quizeme.presentation.share

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.domain.model.ShareCardData

sealed interface ShareResultUiState {
    data object Loading : ShareResultUiState

    @Immutable
    data class Success(
        val data: ShareCardData,
        val card: ShareCardUiModel,
        val generatedCard: GeneratedShareCard,
        val shareText: String,
        val action: ShareActionState = ShareActionState.Idle,
    ) : ShareResultUiState

    data object Error : ShareResultUiState
}

enum class ShareActionState { Idle, Sharing, Saving }

enum class ShareResultEffect {
    ShareFailed,
    SaveFailed,
    ImageSaved,
}
