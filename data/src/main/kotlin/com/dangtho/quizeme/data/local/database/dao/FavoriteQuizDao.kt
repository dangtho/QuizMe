package com.dangtho.quizeme.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dangtho.quizeme.data.local.database.entity.FavoriteQuizEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteQuizDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteQuizEntity)

    @Query("DELETE FROM favorite_quizzes WHERE quizId = :quizId")
    suspend fun removeFavorite(quizId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_quizzes WHERE quizId = :quizId)")
    fun isFavorite(quizId: String): Flow<Boolean>

    @Query("SELECT * FROM favorite_quizzes ORDER BY createdAtEpochMillis DESC")
    fun getFavorites(): Flow<List<FavoriteQuizEntity>>

    @Query("SELECT COUNT(*) FROM favorite_quizzes")
    fun getFavoriteCount(): Flow<Int>
}
