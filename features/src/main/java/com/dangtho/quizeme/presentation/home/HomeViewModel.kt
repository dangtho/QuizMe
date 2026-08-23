package com.dangtho.quizeme.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizStatus
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.catalog.catalogCategories
import com.dangtho.quizeme.presentation.catalog.toPreviewUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getQuizzes: GetQuizzesUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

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
                        val featured = quizzes.firstOrNull { it.status == QuizStatus.Featured }
                            ?: quizzes.first()
                        HomeUiState.Content(
                            HomeContentUiModel(
                                featuredQuiz = featured.toPreviewUiModel(),
                                categories = catalogCategories(),
                                recommendedQuizzes = quizzes
                                    .filterNot { it.id == featured.id }
                                    .take(4)
                                    .map { it.toPreviewUiModel() },
                            ),
                        )
                    }
                }
            }
        }
    }

    companion object {
        fun factory(getQuizzes: GetQuizzesUseCase): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(HomeViewModel::class.java))
                    return HomeViewModel(getQuizzes) as T
                }
            }
    }
}
