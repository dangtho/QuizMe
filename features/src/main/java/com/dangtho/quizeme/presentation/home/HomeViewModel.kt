package com.dangtho.quizeme.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.*
import com.dangtho.quizeme.domain.usecase.*
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.catalog.catalogCategories
import com.dangtho.quizeme.presentation.catalog.toPreviewUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import java.time.Instant

class HomeViewModel(
    private val getQuizzes: GetQuizzesUseCase,
    private val getFeatured: GetFeaturedQuizzesUseCase,
    private val getTrending: GetTrendingQuizzesUseCase,
    private val getPopular: GetPopularQuizzesUseCase,
    private val getNew: GetNewQuizzesUseCase,
    private val getFavorites: GetFavoriteQuizzesUseCase,
    private val getHistory: GetQuizHistoryUseCase,
    private val addFavorite: AddFavoriteQuizUseCase,
    private val removeFavorite: RemoveFavoriteQuizUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() = load()
    fun toggleFavorite(quizId: String, favorite: Boolean) = viewModelScope.launch {
        val id = QuizId(quizId)
        if (favorite) removeFavorite(id) else addFavorite(FavoriteQuiz(id, Instant.now()))
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            _uiState.value = when (val result = getQuizzes()) {
                is QuizCatalogResult.Failure -> HomeUiState.Error(
                    UiText.Resource(R.string.catalog_error_message),
                )

                is QuizCatalogResult.Success -> {
                    val quizzes = result.value
                    if (quizzes.isEmpty()) {
                        HomeUiState.Empty
                    } else {
                        val featured = getFeatured(quizzes).firstOrNull()
                            ?: quizzes.first()
                        combine(getFavorites(), getHistory()) { favorites, history -> favorites to history }
                            .catch { _uiState.value = HomeUiState.Error(UiText.Resource(R.string.catalog_error_message)) }
                            .collect { (favorites, history) ->
                                val favoriteIds = favorites.map { it.quizId }.toSet()
                                fun List<Quiz>.cards(limit: Int = 4) = take(limit).map { it.toPreviewUiModel(it.id in favoriteIds) }
                                val quizzesById = quizzes.associateBy(Quiz::id)
                                val recent = history.sortedByDescending { it.completedAt }
                                    .distinctBy { it.quizId }
                                    .mapNotNull { quizzesById[it.quizId] }
                                    .cards(limit = 3)
                                _uiState.value = HomeUiState.Content(HomeContentUiModel(
                                    featuredQuiz = featured.toPreviewUiModel(featured.id in favoriteIds),
                                    categories = catalogCategories(),
                                    trendingQuizzes = getTrending(quizzes).cards(),
                                    popularQuizzes = getPopular(quizzes).cards(),
                                    newQuizzes = getNew(quizzes).cards(),
                                    favoriteQuizzes = quizzes.filter { it.id in favoriteIds }.cards(),
                                    recentlyPlayedQuizzes = recent,
                                ))
                            }
                        return@launch
                    }
                }
            }
        }
    }

    companion object {
        fun factory(getQuizzes: GetQuizzesUseCase, getFeatured: GetFeaturedQuizzesUseCase,
            getTrending: GetTrendingQuizzesUseCase, getPopular: GetPopularQuizzesUseCase,
            getNew: GetNewQuizzesUseCase, getFavorites: GetFavoriteQuizzesUseCase,
            getHistory: GetQuizHistoryUseCase,
            addFavorite: AddFavoriteQuizUseCase, removeFavorite: RemoveFavoriteQuizUseCase): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(HomeViewModel::class.java))
                    return HomeViewModel(
                        getQuizzes, getFeatured, getTrending, getPopular, getNew, getFavorites,
                        getHistory, addFavorite, removeFavorite,
                    ) as T
                }
            }
    }
}
