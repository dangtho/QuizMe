package com.dangtho.quizeme.testing

import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.repository.FavoriteRepository
import com.dangtho.quizeme.domain.repository.QuizResultRepository
import com.dangtho.quizeme.domain.repository.TransientShareResultRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import com.dangtho.quizeme.domain.model.HistoricalDimensionScore
import com.dangtho.quizeme.domain.model.HistoricalProfileSnapshot
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import java.time.Instant
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.UserDiscoverySignal
import com.dangtho.quizeme.domain.repository.DiscoveryRepository
import com.dangtho.quizeme.domain.repository.GamificationRepository
import com.dangtho.quizeme.domain.model.AchievementState
import com.dangtho.quizeme.domain.model.DailyChallenge
import com.dangtho.quizeme.domain.model.GamificationCompletion
import com.dangtho.quizeme.domain.model.GamificationOperationResult
import com.dangtho.quizeme.domain.model.GamificationProfile
import com.dangtho.quizeme.domain.model.GamificationRewardResult
import com.dangtho.quizeme.domain.model.LevelProgress
import com.dangtho.quizeme.domain.model.QuizCompletionRewardContext
import com.dangtho.quizeme.domain.model.Xp
import java.time.LocalDate

fun historyFixture(
    resultId: String = "result-1",
    quizId: String = "quiz.developer.001",
    completedAt: Instant = Instant.EPOCH,
) = QuizResultHistory(
    resultId = ResultId(resultId),
    quizId = QuizId(quizId),
    quizTitle = "Quiz title",
    profile = HistoricalProfileSnapshot(
        PersonalityProfileId("profile.test"), "Profile", "😂", "Short", "Long",
        listOf("Good"), listOf("Busy"), emptySet(),
    ),
    matchPercentage = 90,
    dimensionScores = listOf(
        HistoricalDimensionScore(
            PersonalityDimensionId("SOCIAL"), "Social", "📱", 4, 0.7, 70,
        ),
    ),
    completedAt = completedAt,
    scoringVersion = 1,
)

class FakeQuizResultRepository(
    initialResults: List<QuizResultHistory> = emptyList(),
    var writeResult: PersistenceOperationResult = PersistenceOperationResult.Success,
    private val readFailure: Boolean = false,
) : QuizResultRepository {
    val results = MutableStateFlow(initialResults)

    override suspend fun saveResult(result: QuizResultHistory): PersistenceOperationResult {
        if (writeResult == PersistenceOperationResult.Success) {
            results.value = results.value + result
        }
        return writeResult
    }

    override fun getResults(): Flow<List<QuizResultHistory>> = if (readFailure) {
        kotlinx.coroutines.flow.flow { error("read failed") }
    } else {
        results
    }
    override fun getResult(resultId: ResultId): Flow<QuizResultHistory?> =
        results.map { values -> values.firstOrNull { it.resultId == resultId } }
    override suspend fun deleteResult(resultId: ResultId): PersistenceOperationResult {
        if (writeResult == PersistenceOperationResult.Success) {
            results.value = results.value.filterNot { it.resultId == resultId }
        }
        return writeResult
    }
    override suspend fun clearResults(): PersistenceOperationResult {
        if (writeResult == PersistenceOperationResult.Success) results.value = emptyList()
        return writeResult
    }
    override fun getResultCount(): Flow<Int> = results.map { it.size }
    override fun getPlayedQuizCount(): Flow<Int> =
        results.map { values -> values.map { it.quizId }.distinct().size }
}

class FakeFavoriteRepository(
    initialFavorites: List<FavoriteQuiz> = emptyList(),
    var writeResult: PersistenceOperationResult = PersistenceOperationResult.Success,
) : FavoriteRepository {
    val favorites = MutableStateFlow(initialFavorites)

    override suspend fun addFavorite(favorite: FavoriteQuiz): PersistenceOperationResult {
        if (writeResult == PersistenceOperationResult.Success) {
            favorites.value = favorites.value.filterNot { it.quizId == favorite.quizId } + favorite
        }
        return writeResult
    }
    override suspend fun removeFavorite(quizId: QuizId): PersistenceOperationResult {
        if (writeResult == PersistenceOperationResult.Success) {
            favorites.value = favorites.value.filterNot { it.quizId == quizId }
        }
        return writeResult
    }
    override fun isFavorite(quizId: QuizId): Flow<Boolean> =
        favorites.map { values -> values.any { it.quizId == quizId } }
    override fun getFavorites(): Flow<List<FavoriteQuiz>> = favorites
    override fun getFavoriteCount(): Flow<Int> = favorites.map { it.size }
}

class FakeTransientShareResultRepository : TransientShareResultRepository {
    val results = mutableMapOf<ResultId, QuizResultHistory>()

    override suspend fun put(result: QuizResultHistory) {
        results[result.resultId] = result
    }

    override suspend fun get(resultId: ResultId): QuizResultHistory? = results[resultId]
}

class FakeDiscoveryRepository(
    initialSignals: List<UserDiscoverySignal> = emptyList(),
) : DiscoveryRepository {
    val signals = MutableStateFlow(initialSignals)

    override fun observeSignals(): Flow<List<UserDiscoverySignal>> = signals

    override suspend fun recordQuizOpened(quizId: QuizId, category: QuizCategory, at: Instant) {
        update(quizId, category) { it.copy(openedCount = it.openedCount + 1, lastOpenedAt = at) }
    }

    override suspend fun recordQuizCompleted(quizId: QuizId, category: QuizCategory, at: Instant) {
        update(quizId, category) { it.copy(completedCount = it.completedCount + 1, lastCompletedAt = at) }
    }

    override suspend fun setFavorite(quizId: QuizId, category: QuizCategory, favorite: Boolean, at: Instant) {
        update(quizId, category) { it.copy(isFavorite = favorite, favoriteChangedAt = at) }
    }

    override suspend fun recordSearchInteraction(quizId: QuizId, category: QuizCategory, at: Instant) {
        update(quizId, category) { it.copy(searchCount = it.searchCount + 1, lastSearchedAt = at) }
    }

    private fun update(
        id: QuizId,
        category: QuizCategory,
        transform: (UserDiscoverySignal) -> UserDiscoverySignal,
    ) {
        val current = signals.value.associateBy(UserDiscoverySignal::quizId).toMutableMap()
        current[id] = transform(current[id] ?: UserDiscoverySignal(id, category))
        signals.value = current.values.toList()
    }
}

class FakeGamificationRepository : GamificationRepository {
    var awardCalls = 0
    val profile = MutableStateFlow(
        GamificationProfile(Xp(0), LevelProgress(1, Xp(0), Xp(0), Xp(100), 0f), 0, 0, null, 0, 0, 0),
    )
    private val achievements = MutableStateFlow<List<AchievementState>>(emptyList())
    private val completions = MutableStateFlow<List<GamificationCompletion>>(emptyList())
    private val daily = MutableStateFlow<DailyChallenge?>(null)

    override fun observeProfile() = profile
    override fun observeAchievements(): Flow<List<AchievementState>> = achievements
    override fun observeCompletions(): Flow<List<GamificationCompletion>> = completions
    override fun observeDailyChallenge(date: LocalDate): Flow<DailyChallenge?> = daily
    override suspend fun saveDailyChallenge(challenge: DailyChallenge): GamificationOperationResult<DailyChallenge> {
        daily.value = challenge
        return GamificationOperationResult.Success(challenge)
    }
    override suspend fun awardQuizCompletion(
        context: QuizCompletionRewardContext,
    ): GamificationOperationResult<GamificationRewardResult> {
        awardCalls++
        return GamificationOperationResult.Success(
            GamificationRewardResult(
                context.completionId,
                Xp(125),
                emptySet(),
                1,
                2,
                1,
                emptyList(),
                false,
            ),
        )
    }
}
