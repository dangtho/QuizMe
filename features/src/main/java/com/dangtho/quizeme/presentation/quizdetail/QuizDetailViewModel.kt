package com.dangtho.quizeme.presentation.quizdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.usecase.GetQuizByIdUseCase
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.catalog.toUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuizDetailViewModel(
    private val quizId: String,
    private val getQuizById: GetQuizByIdUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<QuizDetailUiState>(QuizDetailUiState.Loading)
    val uiState: StateFlow<QuizDetailUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = QuizDetailUiState.Loading
            if (quizId.isBlank()) {
                _uiState.value = QuizDetailUiState.NotFound
                return@launch
            }
            _uiState.value = when (val result = getQuizById(QuizId(quizId))) {
                is QuizCatalogResult.Success -> QuizDetailUiState.Content(result.value.toUiModel())
                is QuizCatalogResult.Failure -> when (result.error) {
                    is QuizCatalogError.QuizNotFound -> QuizDetailUiState.NotFound
                    else -> QuizDetailUiState.Error(
                        UiText.Resource(R.string.catalog_error_message),
                    )
                }
            }
        }
    }

    companion object {
        fun factory(
            quizId: String,
            getQuizById: GetQuizByIdUseCase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(QuizDetailViewModel::class.java))
                return QuizDetailViewModel(quizId, getQuizById) as T
            }
        }
    }
}
