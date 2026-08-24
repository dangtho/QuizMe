package com.dangtho.quizeme.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "gamification_profile")
data class GamificationProfileEntity(
    @PrimaryKey val id: Int = 1,
    val totalXp: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastActiveEpochDay: Long? = null,
    val favoriteCountSnapshot: Int = 0,
)

@Entity(
    tableName = "gamification_completions",
    indices = [Index("quizId"), Index("category"), Index("activeEpochDay")],
)
data class GamificationCompletionEntity(
    @PrimaryKey val completionId: String,
    val quizId: String,
    val category: String,
    val completedAtEpochMillis: Long,
    val activeEpochDay: Long,
    val wasDailyChallenge: Boolean,
)

@Entity(tableName = "gamification_achievements")
data class GamificationAchievementEntity(
    @PrimaryKey val achievementId: String,
    val unlockedAtEpochMillis: Long,
)

@Entity(tableName = "daily_challenges", indices = [Index("quizId")])
data class DailyChallengeEntity(
    @PrimaryKey val dateEpochDay: Long,
    val quizId: String,
    val completedAtEpochMillis: Long? = null,
    val resultId: String? = null,
)
