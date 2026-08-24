package com.dangtho.quizeme.presentation.home

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.DiscoverySectionType
import com.dangtho.quizeme.presentation.catalog.CategoryUiModel
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel

@Immutable
data class RecommendationQuizUiModel(val quiz: QuizPreviewUiModel, val reason: UiText?)

@Immutable
data class HomeDiscoverySectionUiModel(
    val id: String,
    val type: DiscoverySectionType,
    val title: UiText,
    val subtitle: UiText? = null,
    val anchorCategory: UiText? = null,
    val items: List<RecommendationQuizUiModel>,
)

@Immutable
data class HomeContentUiModel(
    val featuredQuiz: QuizPreviewUiModel,
    val categories: List<CategoryUiModel>,
    val sections: List<HomeDiscoverySectionUiModel>,
)

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Content(val content: HomeContentUiModel) : HomeUiState
    data object Empty : HomeUiState
    data class Error(val message: UiText) : HomeUiState
}
