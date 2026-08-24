package com.dangtho.quizeme.presentation.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizFilter
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizSort
import com.dangtho.quizeme.domain.usecase.*
import com.dangtho.quizeme.presentation.catalog.toPreviewUiModel
import java.time.Instant
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

@OptIn(FlowPreview::class)
class SearchViewModel(
    private val getQuizzes: GetQuizzesUseCase,
    private val searchQuizzes: SearchQuizzesUseCase,
    private val getRecentSearches: GetRecentSearchesUseCase,
    private val saveRecentSearch: SaveRecentSearchUseCase,
    private val removeRecentSearch: RemoveRecentSearchUseCase,
    private val clearRecentSearches: ClearRecentSearchesUseCase,
    private val getFavorites: GetFavoriteQuizzesUseCase,
    private val addFavorite: AddFavoriteQuizUseCase,
    private val removeFavorite: RemoveFavoriteQuizUseCase,
    private val recordSearchInteraction: RecordSearchInteractionUseCase,
) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query = _query.asStateFlow()
    private val category = MutableStateFlow<QuizCategory?>(null)
    private val sort = MutableStateFlow(QuizSort.Relevance)
    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Loading)
    val uiState = _uiState.asStateFlow()
    private var catalog: List<Quiz> = emptyList()
    private var loadJob: Job? = null

    init { load() }

    fun updateQuery(value: String) { _query.value = value }
    fun clearQuery() { _query.value = "" }
    fun selectCategory(value: QuizCategory?) { category.value = value }
    fun selectSort(value: QuizSort) { sort.value = value }
    fun retry() = load()
    fun submitSearch() {
        viewModelScope.launch {
            val submittedQuery = _query.value
            saveRecentSearch(submittedQuery)
            if (submittedQuery.isBlank() && category.value == null) return@launch
            val topMatch = searchQuizzes(catalog, submittedQuery, QuizFilter(category.value), QuizSort.Relevance).firstOrNull()
            if (topMatch != null) recordSearchInteraction(topMatch)
        }
    }
    fun useRecent(value: String) { _query.value = value; submitSearch() }
    fun removeRecent(value: String) { viewModelScope.launch { removeRecentSearch(value) } }
    fun clearRecent() { viewModelScope.launch { clearRecentSearches() } }
    fun toggleFavorite(quizId: String, favorite: Boolean) {
        viewModelScope.launch {
            val id = QuizId(quizId)
            if (favorite) removeFavorite(id) else addFavorite(FavoriteQuiz(id, Instant.now()))
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            when (val result = getQuizzes()) {
                is QuizCatalogResult.Failure -> _uiState.value = SearchUiState.Error
                is QuizCatalogResult.Success -> {
                    catalog = result.value
                    combine(
                        _query.debounce(300), category, sort,
                        getRecentSearches(), getFavorites(),
                    ) { queryValue, categoryValue, sortValue, recent, favorites ->
                        if (queryValue.isBlank() && categoryValue == null) {
                            SearchUiState.Idle(recent.map { it.query })
                        } else {
                            val favoriteIds = favorites.map { it.quizId }.toSet()
                            val matches = searchQuizzes(
                                catalog, queryValue, QuizFilter(categoryValue), sortValue,
                            ).map { it.toPreviewUiModel(it.id in favoriteIds) }
                            if (matches.isEmpty()) SearchUiState.Empty(queryValue, categoryValue, sortValue)
                            else SearchUiState.Success(queryValue, matches, categoryValue, sortValue)
                        }
                    }.catch { _uiState.value = SearchUiState.Error }
                        .collect { _uiState.value = it }
                }
            }
        }
    }

    companion object {
        fun factory(
            getQuizzes: GetQuizzesUseCase, searchQuizzes: SearchQuizzesUseCase,
            getRecentSearches: GetRecentSearchesUseCase, saveRecentSearch: SaveRecentSearchUseCase,
            removeRecentSearch: RemoveRecentSearchUseCase, clearRecentSearches: ClearRecentSearchesUseCase,
            getFavorites: GetFavoriteQuizzesUseCase, addFavorite: AddFavoriteQuizUseCase,
            removeFavorite: RemoveFavoriteQuizUseCase,
            recordSearchInteraction: RecordSearchInteractionUseCase,
        ) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = SearchViewModel(
                getQuizzes, searchQuizzes, getRecentSearches, saveRecentSearch,
                removeRecentSearch, clearRecentSearches, getFavorites, addFavorite, removeFavorite,
                recordSearchInteraction,
            ) as T
        }
    }
}
