package com.dangtho.quizeme.presentation.share

import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.usecase.GetShareableResultByIdUseCase
import com.dangtho.quizeme.domain.usecase.ShareCardCopy
import com.dangtho.quizeme.domain.usecase.ShareCardDataMapper
import com.dangtho.quizeme.domain.usecase.ShareLinkProvider
import com.dangtho.quizeme.domain.usecase.ShareTextGenerator
import com.dangtho.quizeme.domain.usecase.ShareTextTemplate
import com.dangtho.quizeme.testing.FakeQuizResultRepository
import com.dangtho.quizeme.testing.FakeTransientShareResultRepository
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.historyFixture
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ShareResultViewModelTest {
    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun load_successGeneratesPreviewAndDynamicText() = runTest(dispatcherRule.dispatcher) {
        val viewModel = viewModel(results = listOf(historyFixture()), generatorSuccess = true)
        assertEquals(ShareResultUiState.Loading, viewModel.uiState.value)
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value as ShareResultUiState.Success
        assertEquals("Profile", state.card.profileName)
        assertTrue(state.shareText.contains("90% match!"))
        assertEquals(1080, state.generatedCard.widthPixels)
    }

    @Test
    fun missingResult_andGenerationFailureBecomeError() = runTest(dispatcherRule.dispatcher) {
        val missing = viewModel(results = emptyList(), generatorSuccess = true)
        testScheduler.advanceUntilIdle()
        assertEquals(ShareResultUiState.Error, missing.uiState.value)

        val failed = viewModel(results = listOf(historyFixture()), generatorSuccess = false)
        testScheduler.advanceUntilIdle()
        assertEquals(ShareResultUiState.Error, failed.uiState.value)
    }

    @Test
    fun shareAndSave_emitFriendlyEffects() = runTest(dispatcherRule.dispatcher) {
        val viewModel = viewModel(
            results = listOf(historyFixture()),
            generatorSuccess = true,
            shareResult = ShareActionResult.Failure,
            saveResult = ShareActionResult.Success,
        )
        testScheduler.advanceUntilIdle()

        viewModel.share()
        testScheduler.advanceUntilIdle()
        assertEquals(ShareResultEffect.ShareFailed, viewModel.effects.first())
        viewModel.save()
        testScheduler.advanceUntilIdle()
        assertEquals(ShareResultEffect.ImageSaved, viewModel.effects.first())
    }

    private fun viewModel(
        results: List<com.dangtho.quizeme.domain.model.QuizResultHistory>,
        generatorSuccess: Boolean,
        shareResult: ShareActionResult = ShareActionResult.Success,
        saveResult: ShareActionResult = ShareActionResult.Success,
    ): ShareResultViewModel {
        val repository = FakeQuizResultRepository(results)
        val transient = FakeTransientShareResultRepository()
        return ShareResultViewModel(
            resultId = ResultId("result-1"),
            getResult = GetShareableResultByIdUseCase(repository, transient),
            dataMapper = ShareCardDataMapper(
                ShareCardCopy("VibeCheck", "CTA"), ShareLinkProvider { null },
            ),
            uiMapper = ShareCardUiModelMapper("✨", "{matchPercentage}% MATCH", "{percentage}%"),
            textGenerator = ShareTextGenerator(
                ShareTextTemplate("{emoji} {quizTitle}", "{matchPercentage}% match!", "CTA", "✨"),
            ),
            cardGenerator = ShareCardGenerator {
                if (generatorSuccess) {
                    ShareCardGenerationResult.Success(
                        GeneratedShareCard("content://card", "image/png", 1080, 1350),
                    )
                } else {
                    ShareCardGenerationResult.Failure
                }
            },
            cardSharer = ShareCardSharer { _, _ -> shareResult },
            cardSaver = ShareCardSaver { saveResult },
        )
    }
}
