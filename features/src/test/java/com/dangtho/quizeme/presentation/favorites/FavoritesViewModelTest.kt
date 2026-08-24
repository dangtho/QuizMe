package com.dangtho.quizeme.presentation.favorites

import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.usecase.GetFavoriteQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.testing.FakeFavoriteRepository
import com.dangtho.quizeme.testing.FakeQuizRepository
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.quizDetailFixture
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {
    @get:Rule val dispatcherRule = MainDispatcherRule()

    @Test
    fun favoriteQuiz_loadsAndRemovalShowsEmpty() = runTest(dispatcherRule.dispatcher) {
        val quiz = quizDetailFixture().quiz
        val favorites = FakeFavoriteRepository(listOf(FavoriteQuiz(quiz.id, Instant.EPOCH)))
        val quizzes = FakeQuizRepository(quizzesResult = QuizCatalogResult.Success(listOf(quiz)))
        val viewModel = FavoritesViewModel(
            GetFavoriteQuizzesUseCase(favorites),
            GetQuizzesUseCase(quizzes),
            RemoveFavoriteQuizUseCase(favorites),
        )
        testScheduler.advanceUntilIdle()
        assertEquals(quiz.title, (viewModel.uiState.value as FavoritesUiState.Content).quizzes.single().title)

        viewModel.remove(quiz.id.value)
        testScheduler.advanceUntilIdle()
        assertEquals(FavoritesUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun noFavorites_showsEmpty() = runTest(dispatcherRule.dispatcher) {
        val viewModel = FavoritesViewModel(
            GetFavoriteQuizzesUseCase(FakeFavoriteRepository()),
            GetQuizzesUseCase(FakeQuizRepository()),
            RemoveFavoriteQuizUseCase(FakeFavoriteRepository()),
        )
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value is FavoritesUiState.Empty)
    }

    @Test
    fun catalogFailure_showsError() = runTest(dispatcherRule.dispatcher) {
        val viewModel = FavoritesViewModel(
            GetFavoriteQuizzesUseCase(FakeFavoriteRepository()),
            GetQuizzesUseCase(
                FakeQuizRepository(
                    quizzesResult = QuizCatalogResult.Failure(QuizCatalogError.ContentUnavailable),
                ),
            ),
            RemoveFavoriteQuizUseCase(FakeFavoriteRepository()),
        )
        testScheduler.advanceUntilIdle()
        assertEquals(FavoritesUiState.Error, viewModel.uiState.value)
    }
}
