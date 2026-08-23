package com.dangtho.quizeme.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dangtho.quizeme.data.local.database.entity.RecentSearchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentSearchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(search: RecentSearchEntity)

    @Query("SELECT * FROM recent_searches ORDER BY searchedAtEpochMillis DESC")
    fun getRecentSearches(): Flow<List<RecentSearchEntity>>

    @Query("DELETE FROM recent_searches WHERE normalizedQuery = :normalizedQuery")
    suspend fun remove(normalizedQuery: String)

    @Query("DELETE FROM recent_searches")
    suspend fun clear()

    @Query("DELETE FROM recent_searches WHERE normalizedQuery NOT IN (SELECT normalizedQuery FROM recent_searches ORDER BY searchedAtEpochMillis DESC LIMIT :maximumSize)")
    suspend fun trimToSize(maximumSize: Int)
}
