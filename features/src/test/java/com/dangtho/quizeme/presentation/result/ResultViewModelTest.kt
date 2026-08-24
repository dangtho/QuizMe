package com.dangtho.quizeme.presentation.result

import com.dangtho.quizeme.domain.model.OptionId
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizCompleted
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.model.UserAnswer
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.DeleteQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.GeneratePersonalityResultUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizResultByIdUseCase
import com.dangtho.quizeme.domain.usecase.IsQuizFavoriteUseCase
import com.dangtho.quizeme.domain.usecase.GetSimilarQuizzesUseCase
import com.dangtho.quizeme.domain.engine.RecommendationEngine
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.SaveQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.CacheTransientShareResultUseCase
import com.dangtho.quizeme.testing.FakeFavoriteRepository
import com.dangtho.quizeme.testing.FakeQuizRepository
import com.dangtho.quizeme.testing.FakeQuizResultRepository
import com.dangtho.quizeme.testing.FakeTransientShareResultRepository
import com.dangtho.quizeme.testing.MainDispatcherRule
import com.dangtho.quizeme.testing.FakeGamificationRepository
import com.dangtho.quizeme.domain.usecase.AwardQuizCompletionRewardUseCase
import com.dangtho.quizeme.domain.usecase.CurrentDateProvider
import java.time.LocalDate
import com.dangtho.quizeme.testing.quizDetailFixture
import com.dangtho.quizeme.testing.quizScoringFixture
import java.time.Instant
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ResultViewModelTest {
    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    @Test
    fun newResult_isGeneratedPersistedAndObservesFavoriteState() =
        runTest(dispatcherRule.dispatcher) {
            val detail = quizDetailFixture(questionCount = 1)
            val quizRepository = FakeQuizRepository(
                detailResult = QuizCatalogResult.Success(detail),
                scoringResult = QuizCatalogResult.Success(quizScoringFixture(detail)),
            )
            val results = FakeQuizResultRepository()
            val favorites = FakeFavoriteRepository()
            val viewModel = viewModel(detail, quizRepository, results, favorites)

            testScheduler.advanceUntilIdle()

            val success = viewModel.uiState.value as ResultUiState.Success
            assertEquals(ResultId("result-fixed"), success.resultId)
            assertEquals(ResultId("result-fixed"), success.shareResultId)
            assertEquals("Quiz title", success.quizTitle)
            assertFalse(success.isFavorite!!)
            assertEquals(1, results.results.value.size)

            viewModel.toggleFavorite()
            testScheduler.advanceUntilIdle()
            assertTrue((viewModel.uiState.value as ResultUiState.Success).isFavorite!!)
        }

    @Test
    fun saveFailure_stillShowsResultAndEmitsWarning() = runTest(dispatcherRule.dispatcher) {
        val detail = quizDetailFixture(questionCount = 1)
        val quizRepository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Success(detail),
            scoringResult = QuizCatalogResult.Success(quizScoringFixture(detail)),
        )
        val results = FakeQuizResultRepository(writeResult = PersistenceOperationResult.Failure)
        val transient = FakeTransientShareResultRepository()
        val viewModel = viewModel(
            detail, quizRepository, results, FakeFavoriteRepository(), transient,
        )

        testScheduler.advanceUntilIdle()

        val success = viewModel.uiState.value as ResultUiState.Success
        assertNull(success.resultId)
        assertEquals(ResultId("result-fixed"), success.shareResultId)
        assertEquals("Quiz title", transient.results[success.shareResultId]?.quizTitle)
        assertEquals(ResultEffect.SaveFailed, viewModel.effects.first())
    }

    @Test
    fun newResult_awardsGamificationOnceAndPublishesReward() = runTest(dispatcherRule.dispatcher) {
        val detail = quizDetailFixture(questionCount = 1)
        val quizRepository = FakeQuizRepository(
            detailResult = QuizCatalogResult.Success(detail),
            scoringResult = QuizCatalogResult.Success(quizScoringFixture(detail)),
        )
        val gamification = FakeGamificationRepository()
        val viewModel = viewModel(
            detail,
            quizRepository,
            FakeQuizResultRepository(),
            FakeFavoriteRepository(),
            awardReward = AwardQuizCompletionRewardUseCase(
                gamification,
                FakeFavoriteRepository(),
                CurrentDateProvider { LocalDate.of(2026, 8, 24) },
            ),
        )

        testScheduler.advanceUntilIdle()

        assertEquals(1, gamification.awardCalls)
        assertEquals(125, (viewModel.uiState.value as ResultUiState.Success).reward?.xpAwarded?.value)
    }

    @Test
    fun historicalResult_loadsSnapshotWithoutGeneratingAgain_andDeletes() =
        runTest(dispatcherRule.dispatcher) {
            val detail = quizDetailFixture(questionCount = 1)
            val generatorRepository = FakeQuizRepository(
                detailResult = QuizCatalogResult.Success(detail),
                scoringResult = QuizCatalogResult.Success(quizScoringFixture(detail)),
            )
            val results = FakeQuizResultRepository()
            val generated = GeneratePersonalityResultUseCase(generatorRepository)(completion(detail))
                as com.dangtho.quizeme.domain.model.PersonalityResultGenerationResult.Success
            val history = (SaveQuizResultUseCase(results)(
                ResultId("history-1"), "Saved title", generated.value,
            ) as com.dangtho.quizeme.domain.model.SaveQuizResultResult.Saved).history
            val unavailableGenerator = FakeQuizRepository(
                detailResult = QuizCatalogResult.Failure(QuizCatalogError.ContentUnavailable),
            )
            val favorites = FakeFavoriteRepository()
            val viewModel = historicalViewModel(history.resultId, unavailableGenerator, results, favorites)

            testScheduler.advanceUntilIdle()

            val success = viewModel.uiState.value as ResultUiState.Success
            assertEquals("Saved title", success.quizTitle)
            assertTrue(success.isHistorical)
            viewModel.delete()
            testScheduler.advanceUntilIdle()
            assertEquals(ResultEffect.Deleted, viewModel.effects.first())
            assertTrue(results.results.value.isEmpty())
        }

    @Test
    fun deletedHistoricalResult_isNotFound() = runTest(dispatcherRule.dispatcher) {
        val viewModel = historicalViewModel(
            ResultId("missing"),
            FakeQuizRepository(),
            FakeQuizResultRepository(),
            FakeFavoriteRepository(),
        )
        testScheduler.advanceUntilIdle()
        assertEquals(ResultUiState.NotFound, viewModel.uiState.value)
    }

    private fun viewModel(
        detail: com.dangtho.quizeme.domain.model.QuizDetail,
        quizRepository: FakeQuizRepository,
        resultRepository: FakeQuizResultRepository,
        favoriteRepository: FakeFavoriteRepository,
        transientRepository: FakeTransientShareResultRepository = FakeTransientShareResultRepository(),
        awardReward: AwardQuizCompletionRewardUseCase? = null,
    ) = ResultViewModel(
        source = ResultSource.New(completion(detail), "Quiz title"),
        generateResult = GeneratePersonalityResultUseCase(quizRepository),
        saveResult = SaveQuizResultUseCase(resultRepository),
        cacheTransientShareResult = CacheTransientShareResultUseCase(transientRepository),
        getResultById = GetQuizResultByIdUseCase(resultRepository),
        deleteResult = DeleteQuizResultUseCase(resultRepository),
        addFavorite = AddFavoriteQuizUseCase(favoriteRepository),
        removeFavorite = RemoveFavoriteQuizUseCase(favoriteRepository),
        isFavorite = IsQuizFavoriteUseCase(favoriteRepository),
        getSimilarQuizzes = GetSimilarQuizzesUseCase(quizRepository, RecommendationEngine()),
        awardReward = awardReward,
        resultIdFactory = { ResultId("result-fixed") },
    )

    private fun historicalViewModel(
        resultId: ResultId,
        quizRepository: FakeQuizRepository,
        resultRepository: FakeQuizResultRepository,
        favoriteRepository: FakeFavoriteRepository,
    ) = ResultViewModel(
        source = ResultSource.Historical(resultId),
        generateResult = GeneratePersonalityResultUseCase(quizRepository),
        saveResult = SaveQuizResultUseCase(resultRepository),
        cacheTransientShareResult = CacheTransientShareResultUseCase(
            FakeTransientShareResultRepository(),
        ),
        getResultById = GetQuizResultByIdUseCase(resultRepository),
        deleteResult = DeleteQuizResultUseCase(resultRepository),
        addFavorite = AddFavoriteQuizUseCase(favoriteRepository),
        removeFavorite = RemoveFavoriteQuizUseCase(favoriteRepository),
        isFavorite = IsQuizFavoriteUseCase(favoriteRepository),
        getSimilarQuizzes = GetSimilarQuizzesUseCase(quizRepository, RecommendationEngine()),
        resultIdFactory = { ResultId("unused") },
    )

    private fun completion(detail: com.dangtho.quizeme.domain.model.QuizDetail) = QuizCompleted(
        quizId = detail.quiz.id,
        answers = detail.questions.map { question ->
            UserAnswer(question.id, OptionId("${question.id.value}.a"))
        },
        completedAt = Instant.parse("2026-08-23T00:00:00Z"),
    )
}
