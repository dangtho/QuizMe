package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.data.local.database.FavoriteQuizLocalDataSource
import com.dangtho.quizeme.data.local.database.QuizResultLocalDataSource
import com.dangtho.quizeme.data.local.database.entity.FavoriteQuizEntity
import com.dangtho.quizeme.data.local.database.entity.QuizResultEntity
import com.dangtho.quizeme.data.mapper.historyFixture
import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.ResultId
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersistenceRepositoryTest {
    @Test
    fun resultRepository_savesReadsDeletesAndClears() = runTest {
        val source = FakeResultSource()
        val repository = QuizResultRepositoryImpl(source)
        val first = historyFixture()
        val second = historyFixture("result-2", completedAt = Instant.ofEpochSecond(2))

        assertEquals(PersistenceOperationResult.Success, repository.saveResult(first))
        assertEquals(PersistenceOperationResult.Success, repository.saveResult(second))
        assertEquals(listOf(first, second), repository.getResults().first())
        assertEquals(first, repository.getResult(first.resultId).first())
        repository.deleteResult(first.resultId)
        assertEquals(listOf(second), repository.getResults().first())
        repository.clearResults()
        assertTrue(repository.getResults().first().isEmpty())
    }

    @Test
    fun resultRepository_mapsWriteFailure() = runTest {
        val repository = QuizResultRepositoryImpl(FakeResultSource(failWrites = true))
        assertEquals(PersistenceOperationResult.Failure, repository.saveResult(historyFixture()))
    }

    @Test
    fun favoriteRepository_addsObservesAndRemoves() = runTest {
        val repository = FavoriteRepositoryImpl(FakeFavoriteSource())
        val quizId = QuizId("quiz.test.001")

        repository.addFavorite(FavoriteQuiz(quizId, Instant.EPOCH))
        assertTrue(repository.isFavorite(quizId).first())
        assertEquals(1, repository.getFavorites().first().size)
        repository.removeFavorite(quizId)
        assertFalse(repository.isFavorite(quizId).first())
    }
}

private class FakeResultSource(private val failWrites: Boolean = false) : QuizResultLocalDataSource {
    private val values = MutableStateFlow<List<QuizResultEntity>>(emptyList())
    override suspend fun insertResult(result: QuizResultEntity) {
        if (failWrites) error("write failed")
        values.value = values.value + result
    }
    override fun getAllResults(): Flow<List<QuizResultEntity>> = values
    override fun getResultById(resultId: String): Flow<QuizResultEntity?> =
        MutableStateFlow(values.value.firstOrNull { it.resultId == resultId })
    override suspend fun deleteResult(resultId: String) {
        values.value = values.value.filterNot { it.resultId == resultId }
    }
    override suspend fun deleteAllResults() { values.value = emptyList() }
    override fun getResultCount(): Flow<Int> = MutableStateFlow(values.value.size)
    override fun getPlayedQuizCount(): Flow<Int> =
        MutableStateFlow(values.value.map { it.quizId }.distinct().size)
}

private class FakeFavoriteSource : FavoriteQuizLocalDataSource {
    private val values = MutableStateFlow<List<FavoriteQuizEntity>>(emptyList())
    override suspend fun addFavorite(favorite: FavoriteQuizEntity) {
        values.value = values.value.filterNot { it.quizId == favorite.quizId } + favorite
    }
    override suspend fun removeFavorite(quizId: String) {
        values.value = values.value.filterNot { it.quizId == quizId }
    }
    override fun isFavorite(quizId: String): Flow<Boolean> =
        values.map { list -> list.any { it.quizId == quizId } }
    override fun getFavorites(): Flow<List<FavoriteQuizEntity>> = values
    override fun getFavoriteCount(): Flow<Int> =
        values.map { it.size }
}
