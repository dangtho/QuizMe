package com.dangtho.quizeme.data.local.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dangtho.quizeme.data.local.database.entity.FavoriteQuizEntity
import com.dangtho.quizeme.data.local.database.entity.QuizResultEntity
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
