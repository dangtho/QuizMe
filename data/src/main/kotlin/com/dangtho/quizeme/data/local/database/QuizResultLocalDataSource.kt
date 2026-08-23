package com.dangtho.quizeme.data.local.database

import com.dangtho.quizeme.data.local.database.dao.QuizResultDao
import com.dangtho.quizeme.data.local.database.entity.QuizResultEntity
import kotlinx.coroutines.flow.Flow

interface QuizResultLocalDataSource {
    suspend fun insertResult(result: QuizResultEntity)
    fun getAllResults(): Flow<List<QuizResultEntity>>
    fun getResultById(resultId: String): Flow<QuizResultEntity?>
    suspend fun deleteResult(resultId: String)
    suspend fun deleteAllResults()
    fun getResultCount(): Flow<Int>
    fun getPlayedQuizCount(): Flow<Int>
}

class RoomQuizResultLocalDataSource(
    private val dao: QuizResultDao,
) : QuizResultLocalDataSource {
    override suspend fun insertResult(result: QuizResultEntity) = dao.insertResult(result)
    override fun getAllResults() = dao.getAllResults()
    override fun getResultById(resultId: String) = dao.getResultById(resultId)
    override suspend fun deleteResult(resultId: String) = dao.deleteResult(resultId)
    override suspend fun deleteAllResults() = dao.deleteAllResults()
    override fun getResultCount() = dao.getResultCount()
    override fun getPlayedQuizCount() = dao.getPlayedQuizCount()
}
