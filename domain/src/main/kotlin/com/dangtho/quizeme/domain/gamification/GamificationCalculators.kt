package com.dangtho.quizeme.domain.gamification

import com.dangtho.quizeme.domain.model.AchievementDefinition
import com.dangtho.quizeme.domain.model.AchievementRequirementType
import com.dangtho.quizeme.domain.model.CategoryProgress
import com.dangtho.quizeme.domain.model.LevelProgress
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizStatus
import com.dangtho.quizeme.domain.model.RewardBonus
import com.dangtho.quizeme.domain.model.Xp
import java.time.LocalDate

class LevelProgression {
    fun levelFor(totalXp: Xp): Int {
        var level = 1
        while (xpRequiredForLevel(level + 1) <= totalXp.value && level < MAX_LEVEL) level++
        return level
    }

    fun progress(totalXp: Xp): LevelProgress {
        val level = levelFor(totalXp)
        val floor = xpRequiredForLevel(level)
        val ceiling = xpRequiredForLevel(level + 1)
        val within = totalXp.value - floor
        val span = (ceiling - floor).coerceAtLeast(1)
        return LevelProgress(
            level = level,
            totalXp = totalXp,
            currentLevelXp = Xp(within),
            xpToNextLevel = Xp((ceiling - totalXp.value).coerceAtLeast(0)),
            progress = (within.toFloat() / span).coerceIn(0f, 1f),
        )
    }

    fun xpRequiredForLevel(level: Int): Int {
        require(level >= 1)
        if (level == 1) return 0
        return (25L * (level - 1L) * (level + 2L)).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }

    private companion object { const val MAX_LEVEL = 9_000 }
}

data class StreakState(
    val currentStreak: Int,
    val longestStreak: Int,
    val activeToday: Boolean,
)

class StreakCalculator {
    fun calculate(
        lastActiveDate: LocalDate?,
        currentDate: LocalDate,
        currentStreak: Int,
        longestStreak: Int,
    ): StreakState {
        require(currentStreak >= 0)
        require(longestStreak >= currentStreak)
        val next = when {
            lastActiveDate == currentDate -> currentStreak
            lastActiveDate == currentDate.minusDays(1) -> currentStreak + 1
            else -> 1
        }
        return StreakState(next, maxOf(longestStreak, next), lastActiveDate == currentDate)
    }
}

data class CalculatedReward(val xp: Xp, val bonuses: Set<RewardBonus>)

class XpRewardCalculator {
    fun calculate(firstQuizOfDay: Boolean, dailyChallenge: Boolean): CalculatedReward {
        var value = GamificationConfig.quizCompletionXp.value
        val bonuses = buildSet {
            if (firstQuizOfDay) {
                value += GamificationConfig.firstQuizOfDayBonusXp.value
                add(RewardBonus.FIRST_QUIZ_OF_DAY)
            }
            if (dailyChallenge) {
                value += GamificationConfig.dailyChallengeBonusXp.value
                add(RewardBonus.DAILY_CHALLENGE)
            }
        }
        return CalculatedReward(Xp(value), bonuses)
    }
}

data class AchievementEvaluationInput(
    val totalCompletions: Int,
    val level: Int,
    val streak: Int,
    val categoriesExplored: Int,
    val favoriteCount: Int,
    val categoryCompletions: Map<QuizCategory, Int>,
    val dailyChallengesCompleted: Int,
)

class AchievementEvaluator(
    private val definitions: List<AchievementDefinition> = AchievementDefinitions.all,
) {
    fun newlyUnlocked(
        input: AchievementEvaluationInput,
        unlockedIds: Set<String>,
    ): List<AchievementDefinition> = definitions.filter { definition ->
        definition.id !in unlockedIds && progress(definition, input) >= definition.target
    }

    fun progress(definition: AchievementDefinition, input: AchievementEvaluationInput): Int = when (
        definition.requirementType
    ) {
        AchievementRequirementType.COMPLETIONS -> input.totalCompletions
        AchievementRequirementType.LEVEL -> input.level
        AchievementRequirementType.STREAK -> input.streak
        AchievementRequirementType.CATEGORIES -> input.categoriesExplored
        AchievementRequirementType.FAVORITES -> input.favoriteCount
        AchievementRequirementType.CATEGORY_COMPLETIONS -> input.categoryCompletions[definition.category] ?: 0
        AchievementRequirementType.DAILY_CHALLENGES -> input.dailyChallengesCompleted
    }
}

class DailyChallengeSelector {
    fun select(date: LocalDate, quizzes: List<Quiz>): QuizId? {
        val playable = quizzes.filter { it.status != QuizStatus.Hidden && it.questionCount > 0 }
            .sortedBy { it.id.value }
        if (playable.isEmpty()) return null
        return playable[Math.floorMod(date.toEpochDay(), playable.size.toLong()).toInt()].id
    }
}

class CategoryProgressCalculator {
    fun calculate(quizzes: List<Quiz>, completedQuizIds: Set<QuizId>): List<CategoryProgress> {
        val available = quizzes.filter { it.status != QuizStatus.Hidden }.groupBy { it.category }
        return available.entries.sortedBy { it.key.name }.map { (category, categoryQuizzes) ->
            CategoryProgress(
                category = category,
                completed = categoryQuizzes.count { it.id in completedQuizIds },
                available = categoryQuizzes.size,
            )
        }
    }
}
