package com.dangtho.quizeme.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.DiscoveryHome
import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.GetDiscoveryHomeUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.catalog.catalogCategories
import com.dangtho.quizeme.presentation.catalog.toPreviewUiModel
import com.dangtho.quizeme.presentation.catalog.toPresentation
import java.time.Instant
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getDiscoveryHome: GetDiscoveryHomeUseCase,
    private val addFavorite: AddFavoriteQuizUseCase,
    private val removeFavorite: RemoveFavoriteQuizUseCase,
    private val reasonFormatter: RecommendationReasonFormatter = RecommendationReasonFormatter(),
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init { load() }
    fun retry() = load()

    fun toggleFavorite(quizId: String, favorite: Boolean) = viewModelScope.launch {
        val id = QuizId(quizId)
        if (favorite) removeFavorite(id) else addFavorite(FavoriteQuiz(id, Instant.now()))
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            getDiscoveryHome().collect { result ->
                _uiState.value = when (result) {
                    is QuizCatalogResult.Failure -> HomeUiState.Error(UiText.Resource(R.string.catalog_error_message))
                    is QuizCatalogResult.Success -> result.value.toUiState()
                }
            }
        }
    }

    private fun DiscoveryHome.toUiState(): HomeUiState {
        if (quizzes.isEmpty() || featuredQuizId == null) return HomeUiState.Empty
        val quizzesById = quizzes.associateBy(Quiz::id)
        val featured = quizzesById[featuredQuizId] ?: return HomeUiState.Empty
        return HomeUiState.Content(
            HomeContentUiModel(
                featuredQuiz = featured.toPreviewUiModel(featured.id in favoriteQuizIds),
                categories = catalogCategories(),
                sections = sections.mapNotNull { section ->
                    val items = section.items.mapNotNull { recommendation ->
                        quizzesById[recommendation.quizId]?.let { quiz ->
                            val card = quiz.toPreviewUiModel(quiz.id in favoriteQuizIds)
                            RecommendationQuizUiModel(card, reasonFormatter.reason(recommendation.reason))
                        }
                    }
                    items.takeIf { it.isNotEmpty() }?.let {
                        HomeDiscoverySectionUiModel(
                            section.id,
                            section.type,
                            reasonFormatter.sectionTitle(section),
                            anchorCategory = section.anchorCategory?.toPresentation()?.label,
                            items = it,
                        )
                    }
                },
            ),
        )
    }

    companion object {
        fun factory(
            getDiscoveryHome: GetDiscoveryHomeUseCase,
            addFavorite: AddFavoriteQuizUseCase,
            removeFavorite: RemoveFavoriteQuizUseCase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(HomeViewModel::class.java))
                return HomeViewModel(getDiscoveryHome, addFavorite, removeFavorite) as T
            }
        }
    }
}
