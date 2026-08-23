package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.DimensionScore
import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.PersonalityDimension
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfile
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.PersonalityResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.model.SaveQuizResultResult
import com.dangtho.quizeme.domain.repository.FavoriteRepository
import com.dangtho.quizeme.domain.repository.QuizResultRepository
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PersistenceUseCasesTest {
    private val quizId = QuizId("quiz.test.001")
    private val resultId = ResultId("result-1")

    @Test
    fun saveResult_createsImmutableDisplaySnapshot() = runTest {
        val repository = FakeResultRepository()
        val result = personalityResult()

        val saved = SaveQuizResultUseCase(repository)(resultId, "Quiz title", result)

        assertTrue(saved is SaveQuizResultResult.Saved)
        val history = repository.results.value.single()
        assertEquals("Quiz title", history.quizTitle)
        assertEquals(result.profile.name, history.profile.name)
        assertEquals(result.dimensionScores.single().percentage, history.dimensionScores.single().percentage)
        assertEquals(1, history.scoringVersion)
    }

    @Test
    fun resultUseCases_readDeleteAndClear() = runTest {
        val repository = FakeResultRepository()
        val history = (SaveQuizResultUseCase(repository)(resultId, "Quiz", personalityResult()) as
            SaveQuizResultResult.Saved).history

        assertEquals(listOf(history), GetQuizHistoryUseCase(repository)().first())
        assertEquals(history, GetQuizResultByIdUseCase(repository)(resultId).first())
        assertEquals(1, GetResultCountUseCase(repository)().first())
        assertEquals(1, GetPlayedQuizCountUseCase(repository)().first())
        assertEquals(PersistenceOperationResult.Success, DeleteQuizResultUseCase(repository)(resultId))
        assertTrue(GetQuizHistoryUseCase(repository)().first().isEmpty())

        repository.saveResult(history)
        assertEquals(PersistenceOperationResult.Success, ClearQuizHistoryUseCase(repository)())
        assertTrue(repository.results.value.isEmpty())
    }

    @Test
    fun favoriteUseCases_addObserveRemoveAndCount() = runTest {
        val repository = FakeFavoriteRepository()
        val favorite = FavoriteQuiz(quizId, Instant.EPOCH)

        assertEquals(PersistenceOperationResult.Success, AddFavoriteQuizUseCase(repository)(favorite))
        assertEquals(listOf(favorite), GetFavoriteQuizzesUseCase(repository)().first())
        assertTrue(IsQuizFavoriteUseCase(repository)(quizId).first())
        assertEquals(1, GetFavoriteCountUseCase(repository)().first())
        assertEquals(PersistenceOperationResult.Success, RemoveFavoriteQuizUseCase(repository)(quizId))
        assertTrue(GetFavoriteQuizzesUseCase(repository)().first().isEmpty())
    }

    private fun personalityResult(): PersonalityResult {
        val dimension = PersonalityDimension(
            PersonalityDimensionId("SOCIAL"), "Social", "📱", -10, 10,
        )
        return PersonalityResult(
            quizId = quizId,
            profile = PersonalityProfile(
                id = PersonalityProfileId("profile.test"),
                name = "Friendly",
                emoji = "😂",
                shortDescription = "Short",
                longDescription = "Long",
                strengths = listOf("Kind"),
                weaknesses = listOf("Busy"),
                tags = setOf("fun"),
                matchRules = emptyList(),
                priority = 1,
                isFallback = false,
            ),
            dimensionScores = listOf(DimensionScore(dimension, 5, 0.75, 75)),
            matchPercentage = 92,
            completedAt = Instant.EPOCH,
        )
    }
}

private class FakeResultRepository : QuizResultRepository {
    val results = MutableStateFlow<List<QuizResultHistory>>(emptyList())
    override suspend fun saveResult(result: QuizResultHistory): PersistenceOperationResult {
        results.value = results.value + result
        return PersistenceOperationResult.Success
    }
    override fun getResults(): Flow<List<QuizResultHistory>> = results
    override fun getResult(resultId: ResultId): Flow<QuizResultHistory?> =
        MutableStateFlow(results.value.firstOrNull { it.resultId == resultId })
    override suspend fun deleteResult(resultId: ResultId): PersistenceOperationResult {
        results.value = results.value.filterNot { it.resultId == resultId }
        return PersistenceOperationResult.Success
    }
    override suspend fun clearResults(): PersistenceOperationResult {
        results.value = emptyList()
        return PersistenceOperationResult.Success
    }
    override fun getResultCount(): Flow<Int> = MutableStateFlow(results.value.size)
    override fun getPlayedQuizCount(): Flow<Int> =
        MutableStateFlow(results.value.map { it.quizId }.distinct().size)
}

private class FakeFavoriteRepository : FavoriteRepository {
    private val favorites = MutableStateFlow<List<FavoriteQuiz>>(emptyList())
    override suspend fun addFavorite(favorite: FavoriteQuiz): PersistenceOperationResult {
        favorites.value = favorites.value.filterNot { it.quizId == favorite.quizId } + favorite
        return PersistenceOperationResult.Success
    }
    override suspend fun removeFavorite(quizId: QuizId): PersistenceOperationResult {
        favorites.value = favorites.value.filterNot { it.quizId == quizId }
        return PersistenceOperationResult.Success
    }
    override fun isFavorite(quizId: QuizId): Flow<Boolean> =
        MutableStateFlow(favorites.value.any { it.quizId == quizId })
    override fun getFavorites(): Flow<List<FavoriteQuiz>> = favorites
    override fun getFavoriteCount(): Flow<Int> = MutableStateFlow(favorites.value.size)
}
