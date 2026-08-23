package com.dangtho.quizeme.presentation.explore

import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.usecase.FilterQuizzesByCategoryUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.SearchQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GetFavoriteQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.testing.FakeFavoriteRepository
import com.dangtho.quizeme.testing.FakeQuizRepository
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.quizFixture
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExploreViewModelTest {
    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun categoryAndSearch_updateVisibleCatalog() = runTest(dispatcherRule.dispatcher) {
        val quizzes = listOf(
            quizFixture(),
            quizFixture(id = "quiz.love.001", category = QuizCategory.Love),
        )
        val favorites = FakeFavoriteRepository()
        val viewModel = ExploreViewModel(
            getQuizzes = GetQuizzesUseCase(
                FakeQuizRepository(QuizCatalogResult.Success(quizzes)),
            ),
            filterByCategory = FilterQuizzesByCategoryUseCase(),
            searchQuizzes = SearchQuizzesUseCase(),
            getFavorites = GetFavoriteQuizzesUseCase(favorites),
            addFavorite = AddFavoriteQuizUseCase(favorites),
            removeFavorite = RemoveFavoriteQuizUseCase(favorites),
        )
        testScheduler.advanceUntilIdle()

        viewModel.selectCategory(QuizCategory.Developer)
        var state = viewModel.uiState.value as ExploreUiState.Content
        assertEquals(listOf("quiz.developer.001"), state.visibleQuizzes.map { it.id })

        viewModel.selectCategory(null)
        viewModel.updateQuery("LOVE")
        state = viewModel.uiState.value as ExploreUiState.Content
        assertEquals(listOf("quiz.love.001"), state.visibleQuizzes.map { it.id })

        viewModel.updateQuery("missing")
        state = viewModel.uiState.value as ExploreUiState.Content
        assertTrue(state.visibleQuizzes.isEmpty())
    }
}
