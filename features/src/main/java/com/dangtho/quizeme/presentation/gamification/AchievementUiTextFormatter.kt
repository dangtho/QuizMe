package com.dangtho.quizeme.presentation.gamification

import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.AchievementDefinition
import com.dangtho.quizeme.features.R

class AchievementUiTextFormatter {
    fun title(definition: AchievementDefinition): UiText = UiText.Resource(
        when (definition.titleKey) {
            "first_quiz" -> R.string.achievement_first_quiz
            "quiz_explorer" -> R.string.achievement_quiz_explorer
            "quiz_adventurer" -> R.string.achievement_quiz_adventurer
            "vibe_collector" -> R.string.achievement_vibe_collector
            "vibe_legend" -> R.string.achievement_vibe_legend
            "level_five" -> R.string.achievement_level_five
            "level_ten" -> R.string.achievement_level_ten
            "daily_debut" -> R.string.achievement_daily_debut
            "three_day_streak" -> R.string.achievement_streak_three
            "seven_day_streak" -> R.string.achievement_streak_seven
            "thirty_day_streak" -> R.string.achievement_streak_thirty
            "category_roamer" -> R.string.achievement_category_roamer
            "vibe_curator" -> R.string.achievement_vibe_curator
            "developer_streak" -> R.string.achievement_developer
            else -> R.string.achievement_unknown
        },
    )

    fun description(definition: AchievementDefinition): UiText = UiText.Resource(
        R.string.achievement_requirement,
        listOf(definition.target),
    )
}
