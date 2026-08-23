package com.dangtho.quizeme.presentation.category

import androidx.lifecycle.*
import com.dangtho.quizeme.domain.model.*
import com.dangtho.quizeme.domain.usecase.*
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel
import com.dangtho.quizeme.presentation.catalog.toPreviewUiModel
import java.time.Instant
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

sealed interface CategoryQuizUiState {
    data object Loading : CategoryQuizUiState
    data class Success(val category: QuizCategory, val quizzes: List<QuizPreviewUiModel>, val sort: QuizSort) : CategoryQuizUiState
    data class Empty(val category: QuizCategory, val sort: QuizSort) : CategoryQuizUiState
    data object Error : CategoryQuizUiState
}

class CategoryQuizViewModel(
    private val category: QuizCategory,
    private val getQuizzes: GetQuizzesUseCase,
    private val searchQuizzes: SearchQuizzesUseCase,
    private val getFavorites: GetFavoriteQuizzesUseCase,
    private val addFavorite: AddFavoriteQuizUseCase,
    private val removeFavorite: RemoveFavoriteQuizUseCase,
) : ViewModel() {
    private val sort = MutableStateFlow(QuizSort.Relevance)
    private val _uiState = MutableStateFlow<CategoryQuizUiState>(CategoryQuizUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var catalog = emptyList<Quiz>()
    private var loadJob: Job? = null
    init { load() }
    fun selectSort(value: QuizSort) { sort.value = value }
    fun retry() = load()
    fun toggleFavorite(id: String, favorite: Boolean) = viewModelScope.launch {
        val quizId = QuizId(id)
        if (favorite) removeFavorite(quizId) else addFavorite(FavoriteQuiz(quizId, Instant.now()))
    }
    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
        _uiState.value = CategoryQuizUiState.Loading
        when (val result = getQuizzes()) {
            is QuizCatalogResult.Failure -> _uiState.value = CategoryQuizUiState.Error
            is QuizCatalogResult.Success -> {
                catalog = result.value
                combine(sort, getFavorites()) { selectedSort, favorites ->
                    val ids = favorites.map { it.quizId }.toSet()
                    val quizzes = searchQuizzes(catalog, "", QuizFilter(category), selectedSort)
                        .map { it.toPreviewUiModel(it.id in ids) }
                    if (quizzes.isEmpty()) CategoryQuizUiState.Empty(category, selectedSort)
                    else CategoryQuizUiState.Success(category, quizzes, selectedSort)
                }.catch { _uiState.value = CategoryQuizUiState.Error }.collect { _uiState.value = it }
            }
        }
        }
    }
    companion object {
        fun factory(category: QuizCategory, getQuizzes: GetQuizzesUseCase, searchQuizzes: SearchQuizzesUseCase,
            getFavorites: GetFavoriteQuizzesUseCase, addFavorite: AddFavoriteQuizUseCase,
            removeFavorite: RemoveFavoriteQuizUseCase) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST") override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CategoryQuizViewModel(category, getQuizzes, searchQuizzes, getFavorites, addFavorite, removeFavorite) as T
        }
    }
}
