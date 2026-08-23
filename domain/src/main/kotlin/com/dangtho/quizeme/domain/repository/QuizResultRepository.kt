package com.dangtho.quizeme.domain.repository

import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import kotlinx.coroutines.flow.Flow

interface QuizResultRepository {
    suspend fun saveResult(result: QuizResultHistory): PersistenceOperationResult
    fun getResults(): Flow<List<QuizResultHistory>>
    fun getResult(resultId: ResultId): Flow<QuizResultHistory?>
    suspend fun deleteResult(resultId: ResultId): PersistenceOperationResult
    suspend fun clearResults(): PersistenceOperationResult
    fun getResultCount(): Flow<Int>
    fun getPlayedQuizCount(): Flow<Int>
}
