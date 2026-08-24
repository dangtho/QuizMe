package com.dangtho.quizeme.presentation.home

import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.*
import com.dangtho.quizeme.testing.FakeQuizRepository
import com.dangtho.quizeme.testing.FakeFavoriteRepository
import com.dangtho.quizeme.testing.FakeQuizResultRepository
import com.dangtho.quizeme.testing.historyFixture
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.quizFixture
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun catalogSuccess_exposesRealQuizContent() = runTest(dispatcherRule.dispatcher) {
        val repository = FakeQuizRepository(
            quizzesResult = QuizCatalogResult.Success(listOf(quizFixture())),
        )
        val viewModel = viewModel(repository)
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as HomeUiState.Content
        assertEquals("quiz.developer.001", state.content.featuredQuiz.id)
        assertEquals(10, state.content.categories.size)
        assertEquals(
            listOf("quiz.developer.001"),
            state.content.recentlyPlayedQuizzes.map { it.id },
        )
    }

    @Test
    fun emptyAndFailure_areExplicitStatesAndRetryReloads() = runTest(dispatcherRule.dispatcher) {
        val repository = FakeQuizRepository()
        val viewModel = viewModel(repository)
        testScheduler.advanceUntilIdle()
        assertEquals(HomeUiState.Empty, viewModel.uiState.value)

        repository.quizzesResult = QuizCatalogResult.Failure(QuizCatalogError.ContentUnavailable)
        viewModel.retry()
        testScheduler.advanceUntilIdle()

        assertTrue(viewModel.uiState.value is HomeUiState.Error)
        assertEquals(2, repository.catalogCalls)
    }

    private fun viewModel(repository: FakeQuizRepository): HomeViewModel {
        val favorites = FakeFavoriteRepository()
        val history = FakeQuizResultRepository(
            initialResults = listOf(historyFixture()),
        )
        return HomeViewModel(
            GetQuizzesUseCase(repository), GetFeaturedQuizzesUseCase(), GetTrendingQuizzesUseCase(),
            GetPopularQuizzesUseCase(), GetNewQuizzesUseCase(), GetFavoriteQuizzesUseCase(favorites),
            GetQuizHistoryUseCase(history),
            AddFavoriteQuizUseCase(favorites), RemoveFavoriteQuizUseCase(favorites),
        )
    }
}
