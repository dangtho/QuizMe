package com.dangtho.quizeme.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.domain.usecase.GetFavoriteCountUseCase
import com.dangtho.quizeme.domain.usecase.GetPlayedQuizCountUseCase
import com.dangtho.quizeme.domain.usecase.GetResultCountUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

class ProfileViewModel(
    private val getPlayedQuizCount: GetPlayedQuizCountUseCase,
    private val getResultCount: GetResultCountUseCase,
    private val getFavoriteCount: GetFavoriteCountUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = ProfileUiState.Loading
            combine(
                getPlayedQuizCount(),
                getResultCount(),
                getFavoriteCount(),
            ) { played, results, favorites ->
                ProfileUiState.Content(played, results, favorites)
            }.catch {
                _uiState.value = ProfileUiState.Error
            }.collect { _uiState.value = it }
        }
    }

    companion object {
        fun factory(
            getPlayedQuizCount: GetPlayedQuizCountUseCase,
            getResultCount: GetResultCountUseCase,
            getFavoriteCount: GetFavoriteCountUseCase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(ProfileViewModel::class.java))
                return ProfileViewModel(
                    getPlayedQuizCount,
                    getResultCount,
                    getFavoriteCount,
                ) as T
            }
        }
    }
}
