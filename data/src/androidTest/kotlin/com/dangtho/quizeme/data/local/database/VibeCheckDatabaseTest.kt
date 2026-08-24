package com.dangtho.quizeme.data.local.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dangtho.quizeme.data.local.database.entity.FavoriteQuizEntity
import com.dangtho.quizeme.data.local.database.entity.QuizResultEntity
import com.dangtho.quizeme.data.local.database.entity.RecentSearchEntity
import com.dangtho.quizeme.data.repository.RoomGamificationRepository
import com.dangtho.quizeme.domain.model.DailyChallenge
import com.dangtho.quizeme.domain.model.GamificationOperationResult
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizCompletionRewardContext
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.ResultId
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VibeCheckDatabaseTest {
    private lateinit var database: VibeCheckDatabase

    @Before
    fun createDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            VibeCheckDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun closeDatabase() = database.close()

    @Test
    fun results_insertReadOrderDeleteAndClear() = runTest {
        val dao = database.quizResultDao()
        val old = result("old", "quiz.same", 1)
        val newest = result("new", "quiz.same", 2)
        dao.insertResult(old)
        dao.insertResult(newest)

        assertEquals(listOf(newest, old), dao.getAllResults().first())
        assertEquals(old, dao.getResultById("old").first())
        assertEquals(2, dao.getResultCount().first())
        assertEquals(1, dao.getPlayedQuizCount().first())

        dao.deleteResult("old")
        assertEquals(listOf(newest), dao.getAllResults().first())
        dao.deleteAllResults()
        assertTrue(dao.getAllResults().first().isEmpty())
    }

    @Test
    fun duplicateResultId_isRejected_butRepeatedQuizAttemptsAreAllowed() = runTest {
        val dao = database.quizResultDao()
        dao.insertResult(result("attempt-1", "quiz.same", 1))
        dao.insertResult(result("attempt-2", "quiz.same", 2))
        var failed = false
        try {
            dao.insertResult(result("attempt-1", "quiz.same", 3))
        } catch (_: Exception) {
            failed = true
        }
        assertTrue(failed)
        assertEquals(2, dao.getAllResults().first().size)
    }

    @Test
    fun favorites_addCheckListAndRemove() = runTest {
        val dao = database.favoriteQuizDao()
        dao.addFavorite(FavoriteQuizEntity("quiz.one", 1))
        dao.addFavorite(FavoriteQuizEntity("quiz.two", 2))
        assertTrue(dao.isFavorite("quiz.one").first())
        assertEquals(
            listOf(FavoriteQuizEntity("quiz.two", 2), FavoriteQuizEntity("quiz.one", 1)),
            dao.getFavorites().first(),
        )
        assertEquals(2, dao.getFavoriteCount().first())
        dao.removeFavorite("quiz.one")
        assertFalse(dao.isFavorite("quiz.one").first())
        assertEquals(listOf(FavoriteQuizEntity("quiz.two", 2)), dao.getFavorites().first())
    }

    @Test
    fun recentSearches_replaceOrderTrimRemoveAndClear() = runTest {
        val dao = database.recentSearchDao()
        dao.save(RecentSearchEntity("developer", "Developer", 1))
        dao.save(RecentSearchEntity("an uong", "Ăn uống", 2))
        dao.save(RecentSearchEntity("developer", "DEVELOPER", 3))
        assertEquals(listOf("DEVELOPER", "Ăn uống"), dao.getRecentSearches().first().map { it.displayQuery })
        dao.trimToSize(1)
        assertEquals(listOf("developer"), dao.getRecentSearches().first().map { it.normalizedQuery })
        dao.remove("developer")
        assertTrue(dao.getRecentSearches().first().isEmpty())
        dao.save(RecentSearchEntity("anime", "Anime", 4))
        dao.clear()
        assertTrue(dao.getRecentSearches().first().isEmpty())
    }

    @Test
    fun gamification_completionIsAtomicAndIdempotent() = runTest {
        val repository = RoomGamificationRepository(database)
        val date = LocalDate.of(2026, 8, 24)
        repository.saveDailyChallenge(DailyChallenge(date, QuizId("quiz.daily")))
        val context = QuizCompletionRewardContext(
            ResultId("result-1"),
            QuizId("quiz.daily"),
            QuizCategory.Developer,
            Instant.parse("2026-08-24T08:00:00Z"),
            date,
            favoriteCount = 0,
        )

        val first = repository.awardQuizCompletion(context) as GamificationOperationResult.Success
        val duplicate = repository.awardQuizCompletion(context) as GamificationOperationResult.Success

        assertEquals(275, first.value.xpAwarded.value)
        assertTrue(first.value.dailyChallengeCompleted)
        assertEquals(2, first.value.newlyUnlockedAchievements.size)
        assertTrue(duplicate.value.alreadyProcessed)
        assertEquals(0, duplicate.value.xpAwarded.value)
        assertEquals(275, repository.observeProfile().first().totalXp.value)
        assertEquals(1, repository.observeProfile().first().currentStreak)
        assertTrue(repository.observeDailyChallenge(date).first()!!.isCompleted)
    }

    private fun result(id: String, quizId: String, completedAt: Long) = QuizResultEntity(
        resultId = id,
        quizId = quizId,
        profileId = "profile.test",
        quizTitle = "Quiz",
        matchPercentage = 90,
        completedAtEpochMillis = completedAt,
        scoringVersion = 1,
        profileSnapshotJson = "{}",
        dimensionScoresJson = "[]",
    )
}
