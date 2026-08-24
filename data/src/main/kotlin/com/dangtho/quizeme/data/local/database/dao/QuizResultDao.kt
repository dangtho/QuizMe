package com.dangtho.quizeme.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dangtho.quizeme.data.local.database.entity.QuizResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizResultDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertResult(result: QuizResultEntity)

    @Query("SELECT * FROM quiz_results ORDER BY completedAtEpochMillis DESC")
    fun getAllResults(): Flow<List<QuizResultEntity>>

    @Query("SELECT * FROM quiz_results WHERE resultId = :resultId LIMIT 1")
    fun getResultById(resultId: String): Flow<QuizResultEntity?>

    @Query("DELETE FROM quiz_results WHERE resultId = :resultId")
    suspend fun deleteResult(resultId: String)

    @Query("DELETE FROM quiz_results")
    suspend fun deleteAllResults()

    @Query("SELECT COUNT(*) FROM quiz_results")
    fun getResultCount(): Flow<Int>

    @Query("SELECT COUNT(DISTINCT quizId) FROM quiz_results")
    fun getPlayedQuizCount(): Flow<Int>
}
