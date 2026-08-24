package com.dangtho.quizeme.presentation.quizplayer

import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.usecase.GetQuizByIdUseCase
import com.dangtho.quizeme.domain.usecase.RecordQuizCompletedUseCase
import com.dangtho.quizeme.testing.FakeDiscoveryRepository
import com.dangtho.quizeme.testing.FakeQuizRepository
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.quizDetailFixture
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuizPlayerViewModelTest {
    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val fixedTime = Instant.parse("2026-08-23T00:00:00Z")

    @Test
    fun load_startsAtFirstQuestion() = runTest(dispatcherRule.dispatcher) {
        val viewModel = createViewModel()
        assertEquals(QuizPlayerUiState.Loading, viewModel.uiState.value)

        testScheduler.advanceUntilIdle()

        val playing = viewModel.uiState.value as QuizPlayerUiState.Playing
        assertEquals(0, playing.currentQuestionIndex)
        assertEquals(3, playing.totalQuestions)
        assertFalse(playing.canGoPrevious)
    }

    @Test
    fun load_unknownQuiz_exposesNotFound() = runTest(dispatcherRule.dispatcher) {
        val id = QuizId("missing")
        val repository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(id)),
        )
        val viewModel = createViewModel(id.value, repository)

        testScheduler.advanceUntilIdle()

        assertEquals(QuizPlayerUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun load_repositoryFailure_exposesRetryableError() = runTest(dispatcherRule.dispatcher) {
        val repository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Failure(QuizCatalogError.ContentUnavailable),
        )
        val viewModel = createViewModel(repository = repository)

        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value is QuizPlayerUiState.Error)
    }

    @Test
    fun retry_afterFailure_startsFreshSession() = runTest(dispatcherRule.dispatcher) {
        val repository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Failure(QuizCatalogError.ContentUnavailable),
        )
        val viewModel = createViewModel(repository = repository)
        testScheduler.advanceUntilIdle()
        repository.detailResult = QuizCatalogResult.Success(quizDetailFixture(questionCount = 3))

        viewModel.retry()
        testScheduler.advanceUntilIdle()

        val playing = viewModel.uiState.value as QuizPlayerUiState.Playing
        assertEquals(0, playing.currentQuestionIndex)
        assertTrue(playing.answers.isEmpty())
    }

    @Test
    fun load_emptyQuiz_exposesEmptyState() = runTest(dispatcherRule.dispatcher) {
        val repository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Success(quizDetailFixture(questionCount = 0)),
        )
        val viewModel = createViewModel(repository = repository)

        testScheduler.advanceUntilIdle()

        assertEquals(QuizPlayerUiState.EmptyQuiz, viewModel.uiState.value)
    }

    @Test
    fun selectAnswer_updatesAndCanChangeCurrentSelection() = runTest(dispatcherRule.dispatcher) {
        val viewModel = createAndLoad()
        val initial = viewModel.uiState.value as QuizPlayerUiState.Playing

        viewModel.selectAnswer(initial.currentQuestion.options[0].id)
        var playing = viewModel.uiState.value as QuizPlayerUiState.Playing
        assertEquals(playing.currentQuestion.options[0].id, playing.currentQuestion.selectedOptionId)

        viewModel.selectAnswer(playing.currentQuestion.options[1].id)
        playing = viewModel.uiState.value as QuizPlayerUiState.Playing
        assertEquals(playing.currentQuestion.options[1].id, playing.currentQuestion.selectedOptionId)
        assertEquals(1, playing.answers.size)
    }

    @Test
    fun next_withoutAnswer_staysPutAndShowsFeedback() = runTest(dispatcherRule.dispatcher) {
        val viewModel = createAndLoad()

        viewModel.next()

        val playing = viewModel.uiState.value as QuizPlayerUiState.Playing
        assertEquals(0, playing.currentQuestionIndex)
        assertTrue(playing.answerRequired)
    }

    @Test
    fun previous_restoresStableAnswer() = runTest(dispatcherRule.dispatcher) {
        val viewModel = createAndLoad()
        val first = viewModel.uiState.value as QuizPlayerUiState.Playing
        val selectedId = first.currentQuestion.options[1].id
        viewModel.selectAnswer(selectedId)
        viewModel.next()

        viewModel.previous()

        val restored = viewModel.uiState.value as QuizPlayerUiState.Playing
        assertEquals(0, restored.currentQuestionIndex)
        assertEquals(selectedId, restored.currentQuestion.selectedOptionId)
    }

    @Test
    fun invalidOption_isRejectedWithoutChangingAnswer() = runTest(dispatcherRule.dispatcher) {
        val viewModel = createAndLoad()

        viewModel.selectAnswer("missing.option")

        val playing = viewModel.uiState.value as QuizPlayerUiState.Playing
        assertTrue(playing.answers.isEmpty())
        assertEquals(null, playing.currentQuestion.selectedOptionId)
    }

    @Test
    fun finish_emitsCleanCompletionPayload() = runTest(dispatcherRule.dispatcher) {
        val viewModel = createAndLoad()
        repeat(2) {
            selectFirstAnswer(viewModel)
            viewModel.next()
        }
        selectFirstAnswer(viewModel)

        viewModel.finish()

        val completed = viewModel.uiState.value as QuizPlayerUiState.Completed
        assertEquals(3, completed.answeredQuestions)
        assertEquals(3, completed.completion.answers.size)
        assertEquals(fixedTime, completed.completion.completedAt)
    }

    @Test
    fun quitDialog_canBeDismissedWithoutLosingSession() = runTest(dispatcherRule.dispatcher) {
        val viewModel = createAndLoad()
        selectFirstAnswer(viewModel)

        viewModel.requestQuit()
        assertTrue((viewModel.uiState.value as QuizPlayerUiState.Playing).showQuitDialog)

        viewModel.keepPlaying()
        val playing = viewModel.uiState.value as QuizPlayerUiState.Playing
        assertFalse(playing.showQuitDialog)
        assertEquals(1, playing.answers.size)
    }

    private suspend fun createAndLoad(): QuizPlayerViewModel {
        val viewModel = createViewModel()
        dispatcherRule.dispatcher.scheduler.advanceUntilIdle()
        return viewModel
    }

    private fun createViewModel(
        id: String = "quiz.developer.001",
        repository: FakeQuizRepository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Success(quizDetailFixture(questionCount = 3)),
        ),
    ): QuizPlayerViewModel = QuizPlayerViewModel(
        quizId = id,
        getQuizById = GetQuizByIdUseCase(repository),
        recordQuizCompleted = RecordQuizCompletedUseCase(FakeDiscoveryRepository()),
        now = { fixedTime },
    )

    private fun selectFirstAnswer(viewModel: QuizPlayerViewModel) {
        val playing = viewModel.uiState.value as QuizPlayerUiState.Playing
        viewModel.selectAnswer(playing.currentQuestion.options.first().id)
    }
}
