package com.dangtho.quizeme.startup

import androidx.lifecycle.SavedStateHandle
import com.dangtho.quizeme.domain.deeplink.DeepLinkParser
import com.dangtho.quizeme.domain.repository.OnboardingRepository
import com.dangtho.quizeme.domain.usecase.CompleteOnboardingUseCase
import com.dangtho.quizeme.domain.usecase.ObserveOnboardingCompletedUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StartupViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun firstLaunchDeepLink_waitsForOnboardingThenOpensQuiz() = runTest(dispatcher) {
        val repository = FakeOnboardingRepository(false)
        val viewModel = viewModel(repository)
        viewModel.handleDeepLink("vibecheck://quiz/quiz_001")
        testScheduler.advanceUntilIdle()

        assertEquals(StartupUiState.NeedsOnboarding(), viewModel.uiState.value)
        viewModel.completeOnboarding()
        testScheduler.advanceUntilIdle()

        val ready = viewModel.uiState.value as StartupUiState.Ready
        assertEquals("quiz_001", (ready.pendingAction as PendingDeepLinkAction.OpenQuiz).quizId)
    }

    @Test
    fun warmLinks_keepLatestValidActionAndConsumeOnce() = runTest(dispatcher) {
        val viewModel = viewModel(FakeOnboardingRepository(true))
        testScheduler.advanceUntilIdle()
        viewModel.handleDeepLink("vibecheck://quiz/quiz_001")
        viewModel.handleDeepLink("vibecheck://quiz/quiz_002")

        val ready = viewModel.uiState.value as StartupUiState.Ready
        val action = ready.pendingAction as PendingDeepLinkAction.OpenQuiz
        assertEquals("quiz_002", action.quizId)
        viewModel.consumePendingAction(action.token)
        assertNull((viewModel.uiState.value as StartupUiState.Ready).pendingAction)
    }

    @Test
    fun invalidWarmLink_exposesOneShotFriendlyFallbackAction() = runTest(dispatcher) {
        val viewModel = viewModel(FakeOnboardingRepository(true))
        testScheduler.advanceUntilIdle()

        viewModel.handleDeepLink("vibecheck://quiz/")

        val action = (viewModel.uiState.value as StartupUiState.Ready).pendingAction
            as PendingDeepLinkAction.Invalid
        viewModel.consumePendingAction(action.token)
        assertNull((viewModel.uiState.value as StartupUiState.Ready).pendingAction)
    }

    @Test
    fun pendingLink_isRestoredFromSavedState() = runTest(dispatcher) {
        val repository = FakeOnboardingRepository(true)
        val state = SavedStateHandle()
        val first = viewModel(repository, state)
        testScheduler.advanceUntilIdle()
        first.handleDeepLink("vibecheck://quiz/quiz_001")

        val restored = viewModel(repository, state)
        testScheduler.advanceUntilIdle()

        val action = (restored.uiState.value as StartupUiState.Ready).pendingAction
            as PendingDeepLinkAction.OpenQuiz
        assertEquals("quiz_001", action.quizId)
    }

    private fun viewModel(
        repository: FakeOnboardingRepository,
        state: SavedStateHandle = SavedStateHandle(),
    ) = StartupViewModel(
        ObserveOnboardingCompletedUseCase(repository),
        CompleteOnboardingUseCase(repository),
        DeepLinkParser(),
        state,
    )
}

private class FakeOnboardingRepository(initial: Boolean) : OnboardingRepository {
    private val completed = MutableStateFlow(initial)
    override fun observeCompleted(): Flow<Boolean> = completed
    override suspend fun setCompleted() {
        completed.value = true
    }
}
