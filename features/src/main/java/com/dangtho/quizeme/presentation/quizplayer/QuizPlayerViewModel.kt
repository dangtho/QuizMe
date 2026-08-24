package com.dangtho.quizeme.presentation.quizplayer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.OptionId
import com.dangtho.quizeme.domain.model.Question
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizSession
import com.dangtho.quizeme.domain.model.QuizSessionRejection
import com.dangtho.quizeme.domain.model.QuizSessionStartResult
import com.dangtho.quizeme.domain.model.QuizSessionTransition
import com.dangtho.quizeme.domain.usecase.GetQuizByIdUseCase
import com.dangtho.quizeme.domain.usecase.RecordQuizCompletedUseCase
import com.dangtho.quizeme.features.R
import java.time.Instant
import java.util.concurrent.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuizPlayerViewModel(
    private val quizId: String,
    private val getQuizById: GetQuizByIdUseCase,
    private val recordQuizCompleted: RecordQuizCompletedUseCase,
    private val now: () -> Instant = Instant::now,
) : ViewModel() {
    private val _uiState = MutableStateFlow<QuizPlayerUiState>(QuizPlayerUiState.Loading)
    val uiState: StateFlow<QuizPlayerUiState> = _uiState.asStateFlow()

    private var quizDetail: QuizDetail? = null
    private var session: QuizSession? = null
    private var loadJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    fun selectAnswer(optionId: String) {
        if (optionId.isBlank()) return
        val currentSession = session ?: return
        val currentQuestion = currentQuestion(currentSession) ?: return
        when (val transition = currentSession.selectAnswer(currentQuestion, OptionId(optionId))) {
            is QuizSessionTransition.Updated -> {
                session = transition.session
                publishPlaying(answerRequired = false)
            }
            is QuizSessionTransition.Completed -> Unit
            is QuizSessionTransition.Rejected -> Unit
        }
    }

    fun next() {
        val currentSession = session ?: return
        when (val transition = currentSession.next()) {
            is QuizSessionTransition.Updated -> {
                session = transition.session
                publishPlaying()
            }
            is QuizSessionTransition.Rejected -> {
                if (transition.reason == QuizSessionRejection.AnswerRequired) {
                    publishPlaying(answerRequired = true)
                }
            }
            is QuizSessionTransition.Completed -> Unit
        }
    }

    fun previous() {
        val currentSession = session ?: return
        when (val transition = currentSession.previous()) {
            is QuizSessionTransition.Updated -> {
                session = transition.session
                publishPlaying()
            }
            is QuizSessionTransition.Completed,
            is QuizSessionTransition.Rejected,
            -> Unit
        }
    }

    fun finish() {
        if (_uiState.value is QuizPlayerUiState.Completed) return
        val currentSession = session ?: return
        when (val transition = currentSession.complete(now())) {
            is QuizSessionTransition.Completed -> {
                session = transition.session
                val detail = requireNotNull(quizDetail)
                _uiState.value = QuizPlayerUiState.Completed(
                    quizTitle = detail.quiz.title,
                    category = detail.quiz.category,
                    answeredQuestions = transition.completion.answers.size,
                    totalQuestions = transition.session.totalQuestions,
                    completion = transition.completion,
                )
                viewModelScope.launch { recordQuizCompleted(detail.quiz, transition.completion.completedAt) }
            }
            is QuizSessionTransition.Rejected -> {
                if (transition.reason == QuizSessionRejection.AnswerRequired) {
                    publishPlaying(answerRequired = true)
                }
            }
            is QuizSessionTransition.Updated -> Unit
        }
    }

    fun requestQuit() {
        val playing = _uiState.value as? QuizPlayerUiState.Playing ?: return
        _uiState.value = playing.copy(showQuitDialog = true)
    }

    fun keepPlaying() {
        val playing = _uiState.value as? QuizPlayerUiState.Playing ?: return
        _uiState.value = playing.copy(showQuitDialog = false)
    }

    fun confirmQuit() {
        loadJob?.cancel()
        quizDetail = null
        session = null
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = QuizPlayerUiState.Loading
            quizDetail = null
            session = null
            if (quizId.isBlank()) {
                _uiState.value = QuizPlayerUiState.NotFound
                return@launch
            }

            try {
                when (val result = getQuizById(QuizId(quizId))) {
                    is QuizCatalogResult.Failure -> {
                        _uiState.value = when (result.error) {
                            is QuizCatalogError.QuizNotFound -> QuizPlayerUiState.NotFound
                            else -> QuizPlayerUiState.Error(
                                UiText.Resource(R.string.quiz_player_error),
                            )
                        }
                    }
                    is QuizCatalogResult.Success -> initialize(result.value)
                }
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                _uiState.value = QuizPlayerUiState.Error(
                    UiText.Resource(R.string.quiz_player_error),
                )
            }
        }
    }

    private fun initialize(detail: QuizDetail) {
        val orderedDetail = detail.copy(questions = detail.questions.sortedBy(Question::order))
        when (val result = QuizSession.start(orderedDetail, now())) {
            QuizSessionStartResult.EmptyQuiz -> _uiState.value = QuizPlayerUiState.EmptyQuiz
            QuizSessionStartResult.InvalidQuiz -> _uiState.value = QuizPlayerUiState.Error(
                UiText.Resource(R.string.quiz_player_error),
            )
            is QuizSessionStartResult.Started -> {
                quizDetail = orderedDetail
                session = result.session
                publishPlaying()
            }
        }
    }

    private fun publishPlaying(answerRequired: Boolean = false) {
        val detail = quizDetail ?: return
        val currentSession = session ?: return
        val question = currentQuestion(currentSession) ?: run {
            _uiState.value = QuizPlayerUiState.Error(UiText.Resource(R.string.quiz_player_error))
            return
        }
        val selectedOptionId = currentSession.answers[question.id]?.selectedOptionId
        _uiState.value = QuizPlayerUiState.Playing(
            quizId = detail.quiz.id.value,
            quizTitle = detail.quiz.title,
            currentQuestion = QuizQuestionUiModel(
                id = question.id.value,
                text = question.text,
                options = question.options.mapIndexed { index, option ->
                    QuizOptionUiModel(
                        id = option.id.value,
                        label = optionLabel(index),
                        text = option.text,
                    )
                },
                selectedOptionId = selectedOptionId?.value,
            ),
            currentQuestionIndex = currentSession.currentQuestionIndex,
            totalQuestions = currentSession.totalQuestions,
            answers = currentSession.answers.mapKeys { it.key.value }
                .mapValues { it.value.selectedOptionId.value },
            canGoPrevious = currentSession.canGoPrevious,
            canGoNext = selectedOptionId != null,
            isLastQuestion = currentSession.isLastQuestion,
            answerRequired = answerRequired,
        )
    }

    private fun currentQuestion(currentSession: QuizSession): Question? =
        quizDetail?.questions?.getOrNull(currentSession.currentQuestionIndex)

    private fun optionLabel(index: Int): String =
        if (index in 0..25) ('A'.code + index).toChar().toString() else (index + 1).toString()

    companion object {
        fun factory(
            quizId: String,
            getQuizById: GetQuizByIdUseCase,
            recordQuizCompleted: RecordQuizCompletedUseCase,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(QuizPlayerViewModel::class.java))
                return QuizPlayerViewModel(quizId, getQuizById, recordQuizCompleted) as T
            }
        }
    }
}
