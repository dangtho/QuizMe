package com.dangtho.quizeme.presentation.search

import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizSort
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel

sealed interface SearchUiState {
    data object Loading : SearchUiState
    data class Idle(val recentSearches: List<String>) : SearchUiState
    data class Success(
        val query: String,
        val results: List<QuizPreviewUiModel>,
        val category: QuizCategory?,
        val sort: QuizSort,
    ) : SearchUiState
    data class Empty(val query: String, val category: QuizCategory?, val sort: QuizSort) : SearchUiState
    data object Error : SearchUiState
}
