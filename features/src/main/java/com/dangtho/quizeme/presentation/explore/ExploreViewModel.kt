package com.dangtho.quizeme.presentation.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.usecase.FilterQuizzesByCategoryUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.SearchQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GetFavoriteQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.QuizId
import java.time.Instant
import kotlinx.coroutines.flow.catch
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.catalog.catalogCategories
import com.dangtho.quizeme.presentation.catalog.toPreviewUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExploreViewModel(
    private val getQuizzes: GetQuizzesUseCase,
    private val filterByCategory: FilterQuizzesByCategoryUseCase,
    private val searchQuizzes: SearchQuizzesUseCase,
    private val getFavorites: GetFavoriteQuizzesUseCase,
    private val addFavorite: AddFavoriteQuizUseCase,
    private val removeFavorite: RemoveFavoriteQuizUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ExploreUiState>(ExploreUiState.Loading)
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()
    private var catalog: List<Quiz> = emptyList()
    private var selectedCategory: QuizCategory? = null
    private var query: String = ""
    private var loadJob: Job? = null
    private var favoriteIds: Set<QuizId> = emptySet()

    init {
        load()
    }

    fun selectCategory(category: QuizCategory?) {
        selectedCategory = category
        publishContent()
    }

    fun updateQuery(value: String) {
        query = value
        publishContent()
    }

    fun retry() = load()
    fun toggleFavorite(id: String, favorite: Boolean) = viewModelScope.launch {
        val quizId = QuizId(id)
        if (favorite) removeFavorite(quizId) else addFavorite(FavoriteQuiz(quizId, Instant.now()))
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = ExploreUiState.Loading
            when (val result = getQuizzes()) {
                is QuizCatalogResult.Failure -> _uiState.value = ExploreUiState.Error(
                    UiText.Resource(R.string.catalog_error_message),
                )
                is QuizCatalogResult.Success -> {
                    catalog = result.value
                    if (catalog.isEmpty()) _uiState.value = ExploreUiState.Empty else {
                        publishContent()
                        getFavorites().catch { _uiState.value = ExploreUiState.Error(UiText.Resource(R.string.catalog_error_message)) }
                            .collect { favorites -> favoriteIds = favorites.map { it.quizId }.toSet(); publishContent() }
                    }
                }
            }
        }
    }

    private fun publishContent() {
        if (catalog.isEmpty()) return
        val categoryMatches = filterByCategory(catalog, selectedCategory)
        val searchMatches = searchQuizzes(categoryMatches, query)
        _uiState.value = ExploreUiState.Content(
            categories = catalogCategories(includeAll = true),
            selectedCategory = selectedCategory,
            query = query,
            visibleQuizzes = searchMatches.map { it.toPreviewUiModel(it.id in favoriteIds) },
        )
    }

    companion object {
        fun factory(
            getQuizzes: GetQuizzesUseCase,
            filterByCategory: FilterQuizzesByCategoryUseCase,
            searchQuizzes: SearchQuizzesUseCase,
            getFavorites: GetFavoriteQuizzesUseCase,
            addFavorite: AddFavoriteQuizUseCase,
            removeFavorite: RemoveFavoriteQuizUseCase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(ExploreViewModel::class.java))
                return ExploreViewModel(getQuizzes, filterByCategory, searchQuizzes, getFavorites, addFavorite, removeFavorite) as T
            }
        }
    }
}
