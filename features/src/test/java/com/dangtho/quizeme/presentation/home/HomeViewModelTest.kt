package com.dangtho.quizeme.presentation.home

import com.dangtho.quizeme.domain.engine.RecommendationEngine
import com.dangtho.quizeme.domain.model.DiscoverySectionType
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.GetDiscoveryHomeUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.testing.FakeDiscoveryRepository
import com.dangtho.quizeme.testing.FakeFavoriteRepository
import com.dangtho.quizeme.testing.FakeQuizRepository
import com.dangtho.quizeme.testing.FakeQuizResultRepository
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.historyFixture
import com.dangtho.quizeme.testing.quizFixture
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.UserDiscoverySignal
import com.dangtho.quizeme.domain.model.QuizId
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    @get:Rule val dispatcherRule = MainDispatcherRule()

    @Test
    fun catalogSuccess_exposesSectionsFromDomainDiscovery() = runTest(dispatcherRule.dispatcher) {
        val repository = FakeQuizRepository(QuizCatalogResult.Success(listOf(quizFixture())))
        val viewModel = viewModel(repository)
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as HomeUiState.Content
        assertEquals("quiz.developer.001", state.content.featuredQuiz.id)
        assertEquals(10, state.content.categories.size)
        assertTrue(state.content.sections.any { it.type == DiscoverySectionType.RECENTLY_PLAYED })
        assertTrue(state.content.sections.none { it.type == DiscoverySectionType.FOR_YOU })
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

    @Test
    fun meaningfulSignals_exposeForYouAndBecauseYouLiked() = runTest(dispatcherRule.dispatcher) {
        val first = quizFixture()
        val second = quizFixture(id = "quiz.developer.002", status = com.dangtho.quizeme.domain.model.QuizStatus.Published)
        val repository = FakeQuizRepository(QuizCatalogResult.Success(listOf(first, second)))
        val favorites = FakeFavoriteRepository()
        val history = FakeQuizResultRepository(listOf(historyFixture()))
        val discovery = FakeDiscoveryRepository(
            listOf(
                UserDiscoverySignal(
                    QuizId(first.id.value), QuizCategory.Developer,
                    openedCount = 1, completedCount = 1,
                    lastOpenedAt = Instant.parse("2026-08-24T00:00:00Z"),
                    lastCompletedAt = Instant.parse("2026-08-24T00:00:00Z"),
                ),
            ),
        )
        val viewModel = HomeViewModel(
            GetDiscoveryHomeUseCase(repository, discovery, favorites, history, RecommendationEngine()),
            AddFavoriteQuizUseCase(favorites), RemoveFavoriteQuizUseCase(favorites),
        )
        testScheduler.advanceUntilIdle()

        val sections = (viewModel.uiState.value as HomeUiState.Content).content.sections.map { it.type }
        assertTrue(DiscoverySectionType.FOR_YOU in sections)
        assertTrue(DiscoverySectionType.BECAUSE_YOU_LIKED in sections)
    }

    private fun viewModel(repository: FakeQuizRepository): HomeViewModel {
        val favorites = FakeFavoriteRepository()
        val history = FakeQuizResultRepository(listOf(historyFixture()))
        val discovery = FakeDiscoveryRepository()
        return HomeViewModel(
            GetDiscoveryHomeUseCase(repository, discovery, favorites, history, RecommendationEngine()),
            AddFavoriteQuizUseCase(favorites),
            RemoveFavoriteQuizUseCase(favorites),
        )
    }
}
