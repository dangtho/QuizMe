package com.dangtho.quizeme.presentation.search

import com.dangtho.quizeme.domain.model.*
import com.dangtho.quizeme.domain.repository.RecentSearchRepository
import com.dangtho.quizeme.domain.usecase.*
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel
import com.dangtho.quizeme.testing.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    @get:Rule val dispatcherRule = MainDispatcherRule()

    @Test fun idleSearchSuccessEmptyAndRecentSearchAreReactive() = runTest(dispatcherRule.dispatcher) {
        val recent = FakeRecentRepository()
        val favorites = FakeFavoriteRepository()
        val discovery = FakeDiscoveryRepository()
        val viewModel = SearchViewModel(
            GetQuizzesUseCase(FakeQuizRepository(QuizCatalogResult.Success(listOf(quizFixture())))),
            SearchQuizzesUseCase(), GetRecentSearchesUseCase(recent), SaveRecentSearchUseCase(recent),
            RemoveRecentSearchUseCase(recent), ClearRecentSearchesUseCase(recent),
            GetFavoriteQuizzesUseCase(favorites), AddFavoriteQuizUseCase(favorites), RemoveFavoriteQuizUseCase(favorites),
            RecordSearchInteractionUseCase(discovery),
        )
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value is SearchUiState.Idle)
        viewModel.updateQuery("  developer ")
        testScheduler.advanceTimeBy(301); testScheduler.runCurrent()
        assertEquals("quiz.developer.001", (viewModel.uiState.value as SearchUiState.Success).results.single().id)
        viewModel.submitSearch(); testScheduler.advanceUntilIdle()
        assertEquals("developer", recent.values.value.single().normalizedQuery)
        assertEquals(1, discovery.signals.value.single().searchCount)
        viewModel.updateQuery("missing"); testScheduler.advanceTimeBy(301); testScheduler.runCurrent()
        assertTrue(viewModel.uiState.value is SearchUiState.Empty)
    }
}

private class FakeRecentRepository : RecentSearchRepository {
    val values = MutableStateFlow<List<RecentSearch>>(emptyList())
    override fun getRecentSearches() = values
    override suspend fun save(search: RecentSearch): PersistenceOperationResult {
        values.value = listOf(search) + values.value.filterNot { it.normalizedQuery == search.normalizedQuery }
        return PersistenceOperationResult.Success
    }
    override suspend fun remove(normalizedQuery: String): PersistenceOperationResult { values.value = values.value.filterNot { it.normalizedQuery == normalizedQuery }; return PersistenceOperationResult.Success }
    override suspend fun clear(): PersistenceOperationResult { values.value = emptyList(); return PersistenceOperationResult.Success }
    override suspend fun trimToSize(maximumSize: Int): PersistenceOperationResult { values.value = values.value.take(maximumSize); return PersistenceOperationResult.Success }
}
