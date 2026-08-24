package com.dangtho.quizeme.presentation.quizdetail

import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.usecase.GetQuizByIdUseCase
import com.dangtho.quizeme.testing.FakeQuizRepository
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.quizDetailFixture
import com.dangtho.quizeme.testing.FakeFavoriteRepository
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.IsQuizFavoriteUseCase
import com.dangtho.quizeme.domain.usecase.GetSimilarQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.RecordQuizOpenedUseCase
import com.dangtho.quizeme.domain.engine.RecommendationEngine
import com.dangtho.quizeme.testing.FakeDiscoveryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class QuizDetailViewModelTest {
    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun validQuiz_exposesDetailContent() = runTest(dispatcherRule.dispatcher) {
        val repository = FakeQuizRepository(
            quizzesResult = QuizCatalogResult.Success(listOf(quizDetailFixture().quiz)),
            detailResult = QuizCatalogResult.Success(quizDetailFixture()),
        )
        val discovery = FakeDiscoveryRepository()
        val favorites = FakeFavoriteRepository()
        val viewModel = QuizDetailViewModel(
            "quiz.developer.001",
            GetQuizByIdUseCase(repository),
            AddFavoriteQuizUseCase(favorites),
            RemoveFavoriteQuizUseCase(favorites),
            IsQuizFavoriteUseCase(favorites),
            GetSimilarQuizzesUseCase(repository, RecommendationEngine()),
            RecordQuizOpenedUseCase(discovery),
        )
        testScheduler.advanceUntilIdle()

        assertEquals(false, (viewModel.uiState.value as QuizDetailUiState.Content).isFavorite)
        viewModel.toggleFavorite()
        testScheduler.advanceUntilIdle()
        assertEquals(true, (viewModel.uiState.value as QuizDetailUiState.Content).isFavorite)
        viewModel.retry()
        testScheduler.advanceUntilIdle()
        assertEquals(1, discovery.signals.value.single().openedCount)
    }

    @Test
    fun invalidId_exposesNotFound() = runTest(dispatcherRule.dispatcher) {
        val id = QuizId("missing")
        val repository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(id)),
        )
        val favorites = FakeFavoriteRepository()
        val viewModel = QuizDetailViewModel(
            id.value,
            GetQuizByIdUseCase(repository),
            AddFavoriteQuizUseCase(favorites),
            RemoveFavoriteQuizUseCase(favorites),
            IsQuizFavoriteUseCase(favorites),
            GetSimilarQuizzesUseCase(repository, RecommendationEngine()),
            RecordQuizOpenedUseCase(FakeDiscoveryRepository()),
        )
        testScheduler.advanceUntilIdle()

        assertEquals(QuizDetailUiState.NotFound, viewModel.uiState.value)
    }

    @Test
    fun blankNavigationArgument_exposesNotFoundWithoutCallingDomain() =
        runTest(dispatcherRule.dispatcher) {
            val repository = FakeQuizRepository()
            val viewModel = QuizDetailViewModel(
                " ",
                GetQuizByIdUseCase(repository),
                AddFavoriteQuizUseCase(FakeFavoriteRepository()),
                RemoveFavoriteQuizUseCase(FakeFavoriteRepository()),
                IsQuizFavoriteUseCase(FakeFavoriteRepository()),
                GetSimilarQuizzesUseCase(repository, RecommendationEngine()),
                RecordQuizOpenedUseCase(FakeDiscoveryRepository()),
            )
            testScheduler.advanceUntilIdle()

            assertEquals(QuizDetailUiState.NotFound, viewModel.uiState.value)
        }
}
