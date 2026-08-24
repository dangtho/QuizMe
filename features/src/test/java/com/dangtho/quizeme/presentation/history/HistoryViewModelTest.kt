package com.dangtho.quizeme.presentation.history

import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.usecase.ClearQuizHistoryUseCase
import com.dangtho.quizeme.domain.usecase.DeleteQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizHistoryUseCase
import com.dangtho.quizeme.testing.FakeQuizResultRepository
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.historyFixture
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {
    @get:Rule val dispatcherRule = MainDispatcherRule()
    private val zone = ZoneId.of("UTC")

    @Test
    fun results_areNewestFirstAndGroupedByLocalDate() = runTest(dispatcherRule.dispatcher) {
        val repository = FakeQuizResultRepository(
            listOf(
                historyFixture("today", completedAt = Instant.parse("2026-08-23T10:00:00Z")),
                historyFixture("yesterday", completedAt = Instant.parse("2026-08-22T10:00:00Z")),
            ),
        )
        val viewModel = viewModel(repository)
        assertEquals(HistoryUiState.Loading, viewModel.uiState.value)
        testScheduler.advanceUntilIdle()

        val content = viewModel.uiState.value as HistoryUiState.Content
        assertEquals(listOf(HistoryPeriod.Today, HistoryPeriod.Yesterday), content.sections.map { it.period })
    }

    @Test
    fun readFailure_showsError() = runTest(dispatcherRule.dispatcher) {
        val viewModel = viewModel(FakeQuizResultRepository(readFailure = true))
        testScheduler.advanceUntilIdle()
        assertEquals(HistoryUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun emptyAndDeleteStates_followRepository() = runTest(dispatcherRule.dispatcher) {
        val repository = FakeQuizResultRepository(listOf(historyFixture()))
        val viewModel = viewModel(repository)
        testScheduler.advanceUntilIdle()
        viewModel.delete("result-1")
        testScheduler.advanceUntilIdle()
        assertEquals(HistoryUiState.Empty, viewModel.uiState.value)
    }

    @Test
    fun failedDelete_keepsContent() = runTest(dispatcherRule.dispatcher) {
        val repository = FakeQuizResultRepository(
            listOf(historyFixture()),
            PersistenceOperationResult.Failure,
        )
        val viewModel = viewModel(repository)
        testScheduler.advanceUntilIdle()
        viewModel.delete("result-1")
        testScheduler.advanceUntilIdle()
        assertTrue(viewModel.uiState.value is HistoryUiState.Content)
    }

    private fun viewModel(repository: FakeQuizResultRepository) = HistoryViewModel(
        GetQuizHistoryUseCase(repository),
        DeleteQuizResultUseCase(repository),
        ClearQuizHistoryUseCase(repository),
        zone,
        today = { LocalDate.of(2026, 8, 23) },
    )
}
