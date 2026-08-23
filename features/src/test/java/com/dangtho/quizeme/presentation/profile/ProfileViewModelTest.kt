package com.dangtho.quizeme.presentation.profile

import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.usecase.GetFavoriteCountUseCase
import com.dangtho.quizeme.domain.usecase.GetPlayedQuizCountUseCase
import com.dangtho.quizeme.domain.usecase.GetResultCountUseCase
import com.dangtho.quizeme.testing.FakeFavoriteRepository
import com.dangtho.quizeme.testing.FakeQuizResultRepository
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.historyFixture
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {
    @get:Rule val dispatcherRule = MainDispatcherRule()

    @Test
    fun counts_areDerivedFromRepositories() = runTest(dispatcherRule.dispatcher) {
        val history = FakeQuizResultRepository(
            listOf(historyFixture("one"), historyFixture("two")),
        )
        val favorites = FakeFavoriteRepository(
            listOf(FavoriteQuiz(historyFixture().quizId, Instant.EPOCH)),
        )
        val viewModel = ProfileViewModel(
            GetPlayedQuizCountUseCase(history),
            GetResultCountUseCase(history),
            GetFavoriteCountUseCase(favorites),
        )
        testScheduler.advanceUntilIdle()
        assertEquals(ProfileUiState.Content(1, 2, 1), viewModel.uiState.value)
    }
}
