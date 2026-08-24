package com.dangtho.quizeme.domain.model

import java.time.Instant
import java.time.LocalDate

@JvmInline
value class Xp(val value: Int) {
    init { require(value >= 0) }

    operator fun plus(other: Xp): Xp = Xp(Math.addExact(value, other.value))
}

data class LevelProgress(
    val level: Int,
    val totalXp: Xp,
    val currentLevelXp: Xp,
    val xpToNextLevel: Xp,
    val progress: Float,
) {
    init {
        require(level >= 1)
        require(progress in 0f..1f)
    }
}

data class GamificationProfile(
    val totalXp: Xp,
    val levelProgress: LevelProgress,
    val currentStreak: Int,
    val longestStreak: Int,
    val lastActiveDate: LocalDate?,
    val totalQuizCompletions: Int,
    val uniqueQuizCompletions: Int,
    val achievementCount: Int,
) {
    init {
        require(currentStreak >= 0)
        require(longestStreak >= currentStreak)
        require(totalQuizCompletions >= uniqueQuizCompletions)
        require(uniqueQuizCompletions >= 0)
        require(achievementCount >= 0)
    }
}

enum class AchievementRequirementType {
    COMPLETIONS,
    LEVEL,
    STREAK,
    CATEGORIES,
    FAVORITES,
    CATEGORY_COMPLETIONS,
    DAILY_CHALLENGES,
}

data class AchievementDefinition(
    val id: String,
    val titleKey: String,
    val descriptionKey: String,
    val icon: String,
    val requirementType: AchievementRequirementType,
    val target: Int,
    val category: QuizCategory? = null,
    val rewardXp: Xp,
) {
    init {
        require(id.isNotBlank())
        require(titleKey.isNotBlank())
        require(descriptionKey.isNotBlank())
        require(icon.isNotBlank())
        require(target > 0)
        require(requirementType == AchievementRequirementType.CATEGORY_COMPLETIONS || category == null)
        require(requirementType != AchievementRequirementType.CATEGORY_COMPLETIONS || category != null)
    }
}

data class AchievementState(
    val definition: AchievementDefinition,
    val progress: Int,
    val unlockedAt: Instant?,
) {
    val isUnlocked: Boolean get() = unlockedAt != null
    val boundedProgress: Int get() = progress.coerceIn(0, definition.target)
}

data class GamificationCompletion(
    val completionId: ResultId,
    val quizId: QuizId,
    val category: QuizCategory,
    val completedAt: Instant,
    val activeDate: LocalDate,
    val wasDailyChallenge: Boolean,
)

data class DailyChallenge(
    val date: LocalDate,
    val quizId: QuizId,
    val completedAt: Instant? = null,
    val resultId: ResultId? = null,
) {
    val isCompleted: Boolean get() = completedAt != null
}

data class CategoryProgress(
    val category: QuizCategory,
    val completed: Int,
    val available: Int,
) {
    init {
        require(completed >= 0)
        require(available >= 0)
        require(completed <= available)
    }

    val progress: Float get() = if (available == 0) 0f else completed.toFloat() / available
}

data class UserStatistics(
    val profile: GamificationProfile,
    val categoriesExplored: Int,
    val favoriteCount: Int,
    val categoryProgress: List<CategoryProgress>,
    val achievements: List<AchievementState>,
)

data class GamificationHome(
    val profile: GamificationProfile,
    val dailyChallenge: DailyChallenge?,
    val dailyQuiz: Quiz?,
)

enum class RewardBonus {
    FIRST_QUIZ_OF_DAY,
    DAILY_CHALLENGE,
    ACHIEVEMENT,
}

data class GamificationRewardResult(
    val completionId: ResultId,
    val xpAwarded: Xp,
    val bonuses: Set<RewardBonus>,
    val previousLevel: Int,
    val newLevel: Int,
    val currentStreak: Int,
    val newlyUnlockedAchievements: List<AchievementDefinition>,
    val dailyChallengeCompleted: Boolean,
    val alreadyProcessed: Boolean = false,
) {
    val levelUp: Boolean get() = newLevel > previousLevel
}

data class QuizCompletionRewardContext(
    val completionId: ResultId,
    val quizId: QuizId,
    val category: QuizCategory,
    val completedAt: Instant,
    val activeDate: LocalDate,
    val favoriteCount: Int,
)

sealed interface GamificationOperationResult<out T> {
    data class Success<T>(val value: T) : GamificationOperationResult<T>
    data object Failure : GamificationOperationResult<Nothing>
}
