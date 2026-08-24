package com.dangtho.quizeme.startup

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.dangtho.quizeme.domain.deeplink.DeepLinkParser
import com.dangtho.quizeme.domain.model.DeepLinkDestination
import com.dangtho.quizeme.domain.usecase.CompleteOnboardingUseCase
import com.dangtho.quizeme.domain.usecase.ObserveOnboardingCompletedUseCase
import java.util.concurrent.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface StartupUiState {
    data object Loading : StartupUiState
    data class NeedsOnboarding(
        val isSaving: Boolean = false,
        val completionFailed: Boolean = false,
    ) : StartupUiState
    data class Ready(val pendingAction: PendingDeepLinkAction?) : StartupUiState
}

sealed interface PendingDeepLinkAction {
    val token: Long

    data class OpenQuiz(
        val quizId: String,
        override val token: Long,
    ) : PendingDeepLinkAction

    data class Invalid(override val token: Long) : PendingDeepLinkAction
}

class StartupViewModel(
    private val observeOnboardingCompleted: ObserveOnboardingCompletedUseCase,
    private val completeOnboarding: CompleteOnboardingUseCase,
    private val deepLinkParser: DeepLinkParser,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _uiState = MutableStateFlow<StartupUiState>(StartupUiState.Loading)
    val uiState: StateFlow<StartupUiState> = _uiState.asStateFlow()
    private var onboardingCompleted: Boolean? = null

    init {
        viewModelScope.launch {
            observeOnboardingCompleted().collect { completed ->
                onboardingCompleted = completed
                publishState()
            }
        }
    }

    fun handleDeepLink(rawLink: String?) {
        if (rawLink.isNullOrBlank()) return
        val destination = deepLinkParser.parse(rawLink)
        val current = pendingAction()
        if (destination == null && onboardingCompleted != true && current is PendingDeepLinkAction.OpenQuiz) {
            return
        }
        val nextToken = (savedStateHandle.get<Long>(TOKEN_KEY) ?: 0L) + 1L
        savedStateHandle[TOKEN_KEY] = nextToken
        when (destination) {
            is DeepLinkDestination.Quiz -> {
                savedStateHandle[PENDING_TYPE_KEY] = PENDING_QUIZ
                savedStateHandle[PENDING_VALUE_KEY] = destination.quizId.value
            }
            null -> {
                savedStateHandle[PENDING_TYPE_KEY] = PENDING_INVALID
                savedStateHandle[PENDING_VALUE_KEY] = null
            }
        }
        publishState()
    }

    fun completeOnboarding() {
        if (_uiState.value !is StartupUiState.NeedsOnboarding) return
        _uiState.value = StartupUiState.NeedsOnboarding(isSaving = true)
        viewModelScope.launch {
            try {
                completeOnboarding.invoke()
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = StartupUiState.NeedsOnboarding(completionFailed = true)
            }
        }
    }

    fun consumePendingAction(token: Long) {
        if (pendingAction()?.token != token) return
        savedStateHandle[PENDING_TYPE_KEY] = null
        savedStateHandle[PENDING_VALUE_KEY] = null
        publishState()
    }

    private fun publishState() {
        _uiState.value = when (onboardingCompleted) {
            null -> StartupUiState.Loading
            false -> StartupUiState.NeedsOnboarding()
            true -> StartupUiState.Ready(pendingAction())
        }
    }

    private fun pendingAction(): PendingDeepLinkAction? {
        val token = savedStateHandle.get<Long>(TOKEN_KEY) ?: return null
        return when (savedStateHandle.get<String>(PENDING_TYPE_KEY)) {
            PENDING_QUIZ -> savedStateHandle.get<String>(PENDING_VALUE_KEY)
                ?.let { PendingDeepLinkAction.OpenQuiz(it, token) }
            PENDING_INVALID -> PendingDeepLinkAction.Invalid(token)
            else -> null
        }
    }

    companion object {
        private const val TOKEN_KEY = "deep_link_token"
        private const val PENDING_TYPE_KEY = "pending_deep_link_type"
        private const val PENDING_VALUE_KEY = "pending_deep_link_value"
        private const val PENDING_QUIZ = "quiz"
        private const val PENDING_INVALID = "invalid"

        fun factory(
            observeOnboardingCompleted: ObserveOnboardingCompletedUseCase,
            completeOnboarding: CompleteOnboardingUseCase,
            deepLinkParser: DeepLinkParser,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>,
                extras: CreationExtras,
            ): T {
                require(modelClass.isAssignableFrom(StartupViewModel::class.java))
                return StartupViewModel(
                    observeOnboardingCompleted,
                    completeOnboarding,
                    deepLinkParser,
                    extras.createSavedStateHandle(),
                ) as T
            }
        }
    }
}
