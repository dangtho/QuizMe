package com.dangtho.quizeme.presentation.gamification

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.ui.UiText
import org.junit.Rule
import org.junit.Test

class ProgressScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun progress_showsLevelStreakCategoryAndAchievementEntry() {
        composeRule.setContent {
            VibeCheckTheme {
                ProgressScreen(
                    state = ProgressUiState.Content(content()),
                    onBack = {},
                    onAchievements = {},
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("Level 3").assertExists()
        composeRule.onNodeWithText("150 / 200 XP").assertExists()
        composeRule.onNodeWithText("View achievements").assertExists()
    }

    @Test
    fun achievements_showLockedAndUnlockedBadges() {
        composeRule.setContent {
            VibeCheckTheme {
                AchievementsScreen(
                    state = AchievementsUiState.Content(listOf(
                        achievement("first", true, "🎉"),
                        achievement("five", false, "🧭"),
                    )),
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("First Quiz").assertExists()
        composeRule.onNodeWithText("Quiz Explorer").assertExists()
        composeRule.onNodeWithText("🔒").assertExists()

        composeRule.onNodeWithText("First Quiz").performClick()
        composeRule.onNodeWithText("Unlocked on", substring = true).assertExists()
    }

    private fun content() = ProgressContentUiModel(
        level = 3,
        totalXp = 400,
        currentLevelXp = 150,
        nextLevelXp = 200,
        levelProgress = .75f,
        currentStreak = 2,
        longestStreak = 4,
        totalCompletions = 5,
        uniqueCompletions = 4,
        categoriesExplored = 2,
        unlockedAchievements = 1,
        totalAchievements = 2,
        categories = listOf(CategoryProgressUiModel(UiText.Dynamic("Developer"), 2, 5, .4f)),
        achievements = emptyList(),
    )

    private fun achievement(id: String, unlocked: Boolean, icon: String) = AchievementUiModel(
        id,
        icon,
        UiText.Dynamic(if (id == "first") "First Quiz" else "Quiz Explorer"),
        UiText.Dynamic("Goal"),
        if (unlocked) 1 else 2,
        if (unlocked) 1 else 5,
        unlocked,
        if (unlocked) 1L else null,
    )
}
