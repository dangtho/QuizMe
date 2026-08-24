package com.dangtho.quizeme.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.dangtho.quizeme.data.local.database.entity.DailyChallengeEntity
import com.dangtho.quizeme.data.local.database.entity.GamificationAchievementEntity
import com.dangtho.quizeme.data.local.database.entity.GamificationCompletionEntity
import com.dangtho.quizeme.data.local.database.entity.GamificationProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GamificationDao {
    @Query("SELECT * FROM gamification_profile WHERE id = 1")
    fun observeProfile(): Flow<GamificationProfileEntity?>

    @Query("SELECT * FROM gamification_profile WHERE id = 1")
    suspend fun getProfile(): GamificationProfileEntity?

    @Upsert
    suspend fun upsertProfile(profile: GamificationProfileEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM gamification_completions WHERE completionId = :completionId)")
    suspend fun hasCompletion(completionId: String): Boolean

    @Query("SELECT * FROM gamification_completions ORDER BY completedAtEpochMillis DESC")
    fun observeCompletions(): Flow<List<GamificationCompletionEntity>>

    @Query("SELECT * FROM gamification_completions")
    suspend fun getCompletions(): List<GamificationCompletionEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertCompletion(completion: GamificationCompletionEntity)

    @Query("SELECT * FROM gamification_achievements ORDER BY unlockedAtEpochMillis")
    fun observeUnlockedAchievements(): Flow<List<GamificationAchievementEntity>>

    @Query("SELECT * FROM gamification_achievements")
    suspend fun getUnlockedAchievements(): List<GamificationAchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievements(achievements: List<GamificationAchievementEntity>)

    @Query("SELECT * FROM daily_challenges WHERE dateEpochDay = :dateEpochDay LIMIT 1")
    fun observeDailyChallenge(dateEpochDay: Long): Flow<DailyChallengeEntity?>

    @Query("SELECT * FROM daily_challenges WHERE dateEpochDay = :dateEpochDay LIMIT 1")
    suspend fun getDailyChallenge(dateEpochDay: Long): DailyChallengeEntity?

    @Query("SELECT COUNT(*) FROM daily_challenges WHERE completedAtEpochMillis IS NOT NULL")
    suspend fun getCompletedDailyChallengeCount(): Int

    @Upsert
    suspend fun upsertDailyChallenge(challenge: DailyChallengeEntity)

    @Query("DELETE FROM daily_challenges WHERE dateEpochDay < :oldestEpochDay")
    suspend fun deleteChallengesBefore(oldestEpochDay: Long)
}
