package com.dangtho.quizeme.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.domain.model.PersonalityResultGenerationResult
import com.dangtho.quizeme.domain.model.QuizCompleted
import com.dangtho.quizeme.domain.usecase.GeneratePersonalityResultUseCase
import java.util.concurrent.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ResultViewModel(
    private val completion: QuizCompleted,
    private val generateResult: GeneratePersonalityResultUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ResultUiState>(ResultUiState.Loading)
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = ResultUiState.Loading
            try {
                _uiState.value = when (val result = generateResult(completion)) {
                    is PersonalityResultGenerationResult.Success ->
                        ResultUiState.Success(result.value)
                    is PersonalityResultGenerationResult.Failure -> ResultUiState.Error
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = ResultUiState.Error
            }
        }
    }

    companion object {
        fun factory(
            completion: QuizCompleted,
            generateResult: GeneratePersonalityResultUseCase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(ResultViewModel::class.java))
                return ResultViewModel(completion, generateResult) as T
            }
        }
    }
}
