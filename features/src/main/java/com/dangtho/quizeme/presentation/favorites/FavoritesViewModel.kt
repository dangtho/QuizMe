package com.dangtho.quizeme.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.usecase.GetFavoriteQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.presentation.catalog.toPreviewUiModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

class FavoritesViewModel(
    private val getFavorites: GetFavoriteQuizzesUseCase,
    private val getQuizzes: GetQuizzesUseCase,
    private val removeFavorite: RemoveFavoriteQuizUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()
    private val effectChannel = Channel<FavoritesEffect>(Channel.BUFFERED)
    val effects: Flow<FavoritesEffect> = effectChannel.receiveAsFlow()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    fun remove(quizId: String) {
        if (quizId.isBlank()) return
        viewModelScope.launch {
            if (removeFavorite(QuizId(quizId)) == PersistenceOperationResult.Failure) {
                effectChannel.send(FavoritesEffect.RemoveFailed)
            }
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = FavoritesUiState.Loading
            val catalog = when (val result = getQuizzes()) {
                is QuizCatalogResult.Failure -> {
                    _uiState.value = FavoritesUiState.Error
                    return@launch
                }
                is QuizCatalogResult.Success -> result.value.associateBy { it.id }
            }
            getFavorites()
                .catch { _uiState.value = FavoritesUiState.Error }
                .collect { favorites ->
                    val quizzes = favorites.mapNotNull { catalog[it.quizId] }.map { it.toPreviewUiModel() }
                    _uiState.value = if (quizzes.isEmpty()) {
                        FavoritesUiState.Empty
                    } else {
                        FavoritesUiState.Content(quizzes)
                    }
                }
        }
    }

    companion object {
        fun factory(
            getFavorites: GetFavoriteQuizzesUseCase,
            getQuizzes: GetQuizzesUseCase,
            removeFavorite: RemoveFavoriteQuizUseCase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(FavoritesViewModel::class.java))
                return FavoritesViewModel(getFavorites, getQuizzes, removeFavorite) as T
            }
        }
    }
}
