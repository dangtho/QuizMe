package com.dangtho.quizeme.domain.gamification

import com.dangtho.quizeme.domain.model.AchievementDefinition
import com.dangtho.quizeme.domain.model.AchievementRequirementType
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.Xp

object GamificationConfig {
    val quizCompletionXp = Xp(100)
    val dailyChallengeBonusXp = Xp(50)
    val firstQuizOfDayBonusXp = Xp(25)
    val standardAchievementXp = Xp(50)
}

object AchievementDefinitions {
    val all: List<AchievementDefinition> = listOf(
        definition("first_quiz", "first_quiz", AchievementRequirementType.COMPLETIONS, 1, "🎉"),
        definition("complete_5", "quiz_explorer", AchievementRequirementType.COMPLETIONS, 5, "🧭"),
        definition("complete_10", "quiz_adventurer", AchievementRequirementType.COMPLETIONS, 10, "🚀"),
        definition("complete_25", "vibe_collector", AchievementRequirementType.COMPLETIONS, 25, "✨"),
        definition("complete_50", "vibe_legend", AchievementRequirementType.COMPLETIONS, 50, "👑"),
        definition("level_5", "level_five", AchievementRequirementType.LEVEL, 5, "⭐"),
        definition("level_10", "level_ten", AchievementRequirementType.LEVEL, 10, "🌟"),
        definition("first_daily", "daily_debut", AchievementRequirementType.DAILY_CHALLENGES, 1, "☀️"),
        definition("streak_3", "three_day_streak", AchievementRequirementType.STREAK, 3, "🔥"),
        definition("streak_7", "seven_day_streak", AchievementRequirementType.STREAK, 7, "🔥"),
        definition("streak_30", "thirty_day_streak", AchievementRequirementType.STREAK, 30, "💫"),
        definition("explore_5_categories", "category_roamer", AchievementRequirementType.CATEGORIES, 5, "🗺️"),
        definition("favorite_5", "vibe_curator", AchievementRequirementType.FAVORITES, 5, "❤️"),
        definition(
            id = "developer_5",
            key = "developer_streak",
            type = AchievementRequirementType.CATEGORY_COMPLETIONS,
            target = 5,
            icon = "💻",
            category = QuizCategory.Developer,
        ),
    )

    private fun definition(
        id: String,
        key: String,
        type: AchievementRequirementType,
        target: Int,
        icon: String,
        category: QuizCategory? = null,
    ) = AchievementDefinition(
        id = id,
        titleKey = key,
        descriptionKey = key,
        icon = icon,
        requirementType = type,
        target = target,
        category = category,
        rewardXp = GamificationConfig.standardAchievementXp,
    )
}
