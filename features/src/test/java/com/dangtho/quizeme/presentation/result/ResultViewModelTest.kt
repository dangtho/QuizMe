package com.dangtho.quizeme.presentation.result

import com.dangtho.quizeme.domain.model.OptionId
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizCompleted
import com.dangtho.quizeme.domain.model.UserAnswer
import com.dangtho.quizeme.domain.usecase.GeneratePersonalityResultUseCase
import com.dangtho.quizeme.testing.FakeQuizRepository
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.quizDetailFixture
import com.dangtho.quizeme.testing.quizScoringFixture
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ResultViewModelTest {
    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun successfulCompletion_exposesPersonalityResult() = runTest(dispatcherRule.dispatcher) {
        val detail = quizDetailFixture(questionCount = 1)
        val repository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Success(detail),
            scoringResult = QuizCatalogResult.Success(quizScoringFixture(detail)),
        )
        val viewModel = ResultViewModel(completion(detail), GeneratePersonalityResultUseCase(repository))

        assertEquals(ResultUiState.Loading, viewModel.uiState.value)
        testScheduler.advanceUntilIdle()

        val success = viewModel.uiState.value as ResultUiState.Success
        assertEquals("Người Bạn Quốc Dân", success.result.profile.name)
        assertEquals(100, success.result.dimensionScores.single().percentage)
    }

    @Test
    fun invalidQuiz_exposesError() = runTest(dispatcherRule.dispatcher) {
        val detail = quizDetailFixture(questionCount = 1)
        val repository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(detail.quiz.id)),
        )
        val viewModel = ResultViewModel(completion(detail), GeneratePersonalityResultUseCase(repository))

        testScheduler.advanceUntilIdle()

        assertEquals(ResultUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun retry_afterContentFailure_canSucceed() = runTest(dispatcherRule.dispatcher) {
        val detail = quizDetailFixture(questionCount = 1)
        val repository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Failure(QuizCatalogError.ContentUnavailable),
        )
        val viewModel = ResultViewModel(completion(detail), GeneratePersonalityResultUseCase(repository))
        testScheduler.advanceUntilIdle()
        assertEquals(ResultUiState.Error, viewModel.uiState.value)

        repository.detailResult = QuizCatalogResult.Success(detail)
        repository.scoringResult = QuizCatalogResult.Success(quizScoringFixture(detail))
        viewModel.retry()
        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value is ResultUiState.Success)
    }

    private fun completion(detail: com.dangtho.quizeme.domain.model.QuizDetail) = QuizCompleted(
        quizId = detail.quiz.id,
        answers = detail.questions.map { question ->
            UserAnswer(question.id, OptionId("${question.id.value}.a"))
        },
        completedAt = Instant.parse("2026-08-23T00:00:00Z"),
    )
}
