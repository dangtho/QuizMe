package com.dangtho.quizeme.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.usecase.ClearQuizHistoryUseCase
import com.dangtho.quizeme.domain.usecase.DeleteQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizHistoryUseCase
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

class HistoryViewModel(
    private val getHistory: GetQuizHistoryUseCase,
    private val deleteResult: DeleteQuizResultUseCase,
    private val clearHistory: ClearQuizHistoryUseCase,
    private val zoneId: ZoneId = ZoneId.systemDefault(),
    private val today: () -> LocalDate = { LocalDate.now(zoneId) },
) : ViewModel() {
    private val _uiState = MutableStateFlow<HistoryUiState>(HistoryUiState.Loading)
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()
    private val effectChannel = Channel<HistoryEffect>(Channel.BUFFERED)
    val effects: Flow<HistoryEffect> = effectChannel.receiveAsFlow()
    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    fun delete(resultId: String) {
        if (resultId.isBlank()) return
        viewModelScope.launch {
            if (deleteResult(ResultId(resultId)) == PersistenceOperationResult.Failure) {
                effectChannel.send(HistoryEffect.DeleteFailed)
            }
        }
    }

    fun requestClear() {
        val content = _uiState.value as? HistoryUiState.Content ?: return
        _uiState.value = content.copy(showClearDialog = true)
    }

    fun dismissClear() {
        val content = _uiState.value as? HistoryUiState.Content ?: return
        _uiState.value = content.copy(showClearDialog = false)
    }

    fun confirmClear() {
        dismissClear()
        viewModelScope.launch {
            if (clearHistory() == PersistenceOperationResult.Failure) {
                effectChannel.send(HistoryEffect.ClearFailed)
            }
        }
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = HistoryUiState.Loading
            getHistory()
                .catch { _uiState.value = HistoryUiState.Error }
                .collect { results ->
                    _uiState.value = if (results.isEmpty()) {
                        HistoryUiState.Empty
                    } else {
                        HistoryUiState.Content(group(results))
                    }
                }
        }
    }

    private fun group(results: List<QuizResultHistory>): List<HistorySectionUiModel> {
        val currentDate = today()
        val formatter = DateTimeFormatter.ofLocalizedDateTime(
            FormatStyle.MEDIUM,
            FormatStyle.SHORT,
        )
        return results
            .groupBy { result ->
                when (result.completedAt.atZone(zoneId).toLocalDate()) {
                    currentDate -> HistoryPeriod.Today
                    currentDate.minusDays(1) -> HistoryPeriod.Yesterday
                    else -> HistoryPeriod.Earlier
                }
            }
            .toSortedMap(compareBy(HistoryPeriod::ordinal))
            .map { (period, values) ->
                HistorySectionUiModel(
                    period = period,
                    results = values.map { result ->
                        HistoryResultUiModel(
                            resultId = result.resultId.value,
                            profileEmoji = result.profile.emoji,
                            profileName = result.profile.name,
                            quizTitle = result.quizTitle,
                            matchPercentage = result.matchPercentage,
                            completedAtLabel = formatter.format(result.completedAt.atZone(zoneId)),
                        )
                    },
                )
            }
    }

    companion object {
        fun factory(
            getHistory: GetQuizHistoryUseCase,
            deleteResult: DeleteQuizResultUseCase,
            clearHistory: ClearQuizHistoryUseCase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(HistoryViewModel::class.java))
                return HistoryViewModel(getHistory, deleteResult, clearHistory) as T
            }
        }
    }
}
