package com.dangtho.quizeme.presentation.quizdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizByIdUseCase
import com.dangtho.quizeme.domain.usecase.IsQuizFavoriteUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.GetSimilarQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.RecordQuizOpenedUseCase
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.catalog.toUiModel
import com.dangtho.quizeme.presentation.catalog.toPreviewUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.time.Instant

class QuizDetailViewModel(
    private val quizId: String,
    private val getQuizById: GetQuizByIdUseCase,
    private val addFavorite: AddFavoriteQuizUseCase,
    private val removeFavorite: RemoveFavoriteQuizUseCase,
    private val isFavorite: IsQuizFavoriteUseCase,
    private val getSimilarQuizzes: GetSimilarQuizzesUseCase,
    private val recordQuizOpened: RecordQuizOpenedUseCase,
    private val now: () -> Instant = Instant::now,
) : ViewModel() {
    private val _uiState = MutableStateFlow<QuizDetailUiState>(QuizDetailUiState.Loading)
    val uiState: StateFlow<QuizDetailUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null
    private var favoriteJob: Job? = null
    private var hasRecordedOpen = false
    private val effectChannel = Channel<QuizDetailEffect>(Channel.BUFFERED)
    val effects: Flow<QuizDetailEffect> = effectChannel.receiveAsFlow()

    init {
        load()
    }

    fun retry() = load()

    fun toggleFavorite() {
        val content = _uiState.value as? QuizDetailUiState.Content ?: return
        val favorite = content.isFavorite ?: return
        viewModelScope.launch {
            val result = if (favorite) {
                removeFavorite(QuizId(content.quiz.id))
            } else {
                addFavorite(FavoriteQuiz(QuizId(content.quiz.id), now()))
            }
            if (result == PersistenceOperationResult.Failure) {
                effectChannel.send(QuizDetailEffect.FavoriteUpdateFailed)
            }
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = QuizDetailUiState.Loading
            favoriteJob?.cancel()
            if (quizId.isBlank()) {
                _uiState.value = QuizDetailUiState.NotFound
                return@launch
            }
            when (val result = getQuizById(QuizId(quizId))) {
                is QuizCatalogResult.Success -> {
                    if (!hasRecordedOpen) {
                        recordQuizOpened(result.value.quiz, now())
                        hasRecordedOpen = true
                    }
                    val similar = when (val recommendations = getSimilarQuizzes(result.value.quiz.id)) {
                        is QuizCatalogResult.Success -> recommendations.value.map { it.toPreviewUiModel() }
                        is QuizCatalogResult.Failure -> emptyList()
                    }
                    _uiState.value = QuizDetailUiState.Content(
                        result.value.toUiModel(),
                        similarQuizzes = similar,
                    )
                    observeFavorite(result.value.quiz.id)
                }
                is QuizCatalogResult.Failure -> _uiState.value = when (result.error) {
                    is QuizCatalogError.QuizNotFound -> QuizDetailUiState.NotFound
                    else -> QuizDetailUiState.Error(
                        UiText.Resource(R.string.catalog_error_message),
                    )
                }
            }
        }
    }

    private fun observeFavorite(id: QuizId) {
        favoriteJob = viewModelScope.launch {
            isFavorite(id).catch {
                effectChannel.send(QuizDetailEffect.FavoriteUpdateFailed)
            }.collect { favorite ->
                val content = _uiState.value as? QuizDetailUiState.Content ?: return@collect
                _uiState.value = content.copy(isFavorite = favorite)
            }
        }
    }

    companion object {
        fun factory(
            quizId: String,
            getQuizById: GetQuizByIdUseCase,
            addFavorite: AddFavoriteQuizUseCase,
            removeFavorite: RemoveFavoriteQuizUseCase,
            isFavorite: IsQuizFavoriteUseCase,
            getSimilarQuizzes: GetSimilarQuizzesUseCase,
            recordQuizOpened: RecordQuizOpenedUseCase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(QuizDetailViewModel::class.java))
                return QuizDetailViewModel(
                    quizId,
                    getQuizById,
                    addFavorite,
                    removeFavorite,
                    isFavorite,
                    getSimilarQuizzes,
                    recordQuizOpened,
                ) as T
            }
        }
    }
}
