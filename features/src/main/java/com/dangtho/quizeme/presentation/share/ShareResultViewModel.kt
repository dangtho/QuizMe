package com.dangtho.quizeme.presentation.share

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.usecase.GetShareableResultByIdUseCase
import com.dangtho.quizeme.domain.usecase.ShareCardDataMapper
import com.dangtho.quizeme.domain.usecase.ShareTextGenerator
import java.util.concurrent.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class ShareResultViewModel(
    private val resultId: ResultId,
    private val getResult: GetShareableResultByIdUseCase,
    private val dataMapper: ShareCardDataMapper,
    private val uiMapper: ShareCardUiModelMapper,
    private val textGenerator: ShareTextGenerator,
    private val cardGenerator: ShareCardGenerator,
    private val cardSharer: ShareCardSharer,
    private val cardSaver: ShareCardSaver,
) : ViewModel() {
    private val _uiState = MutableStateFlow<ShareResultUiState>(ShareResultUiState.Loading)
    val uiState: StateFlow<ShareResultUiState> = _uiState.asStateFlow()
    private val effectChannel = Channel<ShareResultEffect>(Channel.BUFFERED)
    val effects: Flow<ShareResultEffect> = effectChannel.receiveAsFlow()
    private var loadJob: Job? = null
    private var actionJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    fun share() {
        val success = _uiState.value as? ShareResultUiState.Success ?: return
        if (success.action != ShareActionState.Idle) return
        actionJob = viewModelScope.launch {
            _uiState.value = success.copy(action = ShareActionState.Sharing)
            val result = runAction { cardSharer.share(success.generatedCard, success.shareText) }
            _uiState.value = success
            if (result == ShareActionResult.Failure) effectChannel.send(ShareResultEffect.ShareFailed)
        }
    }

    fun save() {
        val success = _uiState.value as? ShareResultUiState.Success ?: return
        if (success.action != ShareActionState.Idle) return
        actionJob = viewModelScope.launch {
            _uiState.value = success.copy(action = ShareActionState.Saving)
            val result = runAction { cardSaver.save(success.generatedCard) }
            _uiState.value = success
            effectChannel.send(
                if (result == ShareActionResult.Success) {
                    ShareResultEffect.ImageSaved
                } else {
                    ShareResultEffect.SaveFailed
                },
            )
        }
    }

    private fun load() {
        loadJob?.cancel()
        actionJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = ShareResultUiState.Loading
            try {
                val result = getResult(resultId) ?: run {
                    _uiState.value = ShareResultUiState.Error
                    return@launch
                }
                val data = dataMapper.map(result)
                when (val generated = cardGenerator.generate(data)) {
                    ShareCardGenerationResult.Failure -> _uiState.value = ShareResultUiState.Error
                    is ShareCardGenerationResult.Success -> _uiState.value = ShareResultUiState.Success(
                        data = data,
                        card = uiMapper.map(data),
                        generatedCard = generated.card,
                        shareText = textGenerator.generate(data),
                    )
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = ShareResultUiState.Error
            }
        }
    }

    private suspend fun runAction(action: suspend () -> ShareActionResult): ShareActionResult = try {
        action()
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        ShareActionResult.Failure
    }

    companion object {
        fun factory(
            resultId: ResultId,
            getResult: GetShareableResultByIdUseCase,
            dataMapper: ShareCardDataMapper,
            uiMapper: ShareCardUiModelMapper,
            textGenerator: ShareTextGenerator,
            cardGenerator: ShareCardGenerator,
            cardSharer: ShareCardSharer,
            cardSaver: ShareCardSaver,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(ShareResultViewModel::class.java))
                return ShareResultViewModel(
                    resultId, getResult, dataMapper, uiMapper, textGenerator,
                    cardGenerator, cardSharer, cardSaver,
                ) as T
            }
        }
    }
}
