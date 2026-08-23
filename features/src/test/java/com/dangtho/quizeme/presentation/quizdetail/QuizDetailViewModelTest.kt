package com.dangtho.quizeme.presentation.quizdetail

import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.usecase.GetQuizByIdUseCase
import com.dangtho.quizeme.testing.FakeQuizRepository
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.quizDetailFixture
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuizDetailViewModelTest {
    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun validQuiz_exposesDetailContent() = runTest(dispatcherRule.dispatcher) {
        val repository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Success(quizDetailFixture()),
        )
        val viewModel = QuizDetailViewModel(
            "quiz.developer.001",
            GetQuizByIdUseCase(repository),
        )
        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value is QuizDetailUiState.Content)
    }

    @Test
    fun invalidId_exposesNotFound() = runTest(dispatcherRule.dispatcher) {
        val id = QuizId("missing")
        val repository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(id)),
        )
        val viewModel = QuizDetailViewModel(id.value, GetQuizByIdUseCase(repository))
        testScheduler.advanceUntilIdle()

        assertEquals(QuizDetailUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun blankNavigationArgument_exposesNotFoundWithoutCallingDomain() =
        runTest(dispatcherRule.dispatcher) {
            val viewModel = QuizDetailViewModel(
                " ",
                GetQuizByIdUseCase(FakeQuizRepository()),
            )
            testScheduler.advanceUntilIdle()

            assertEquals(QuizDetailUiState.NotFound, viewModel.uiState.value)
        }
}
