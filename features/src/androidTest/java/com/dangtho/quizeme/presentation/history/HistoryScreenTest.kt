package com.dangtho.quizeme.presentation.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.dangtho.quizeme.core.designsystem.theme.ThemeMode
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import org.junit.Rule
import org.junit.Test

class HistoryScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun contentShowsGroupedAccessibleResultCardInDarkTheme() {
        composeRule.setContent {
            VibeCheckTheme(ThemeMode.Dark) {
                HistoryScreen(
                    state = HistoryUiState.Content(
                        listOf(
                            HistorySectionUiModel(
                                HistoryPeriod.Today,
                                listOf(
                                    HistoryResultUiModel(
                                        "result-1", "😂", "Profile", "Quiz title", 92, "23 Aug 2026, 18:20",
                                    ),
                                ),
                            ),
                        ),
                    ),
                    onBack = {}, onRetry = {}, onOpenResult = {}, onDelete = {},
                    onExplore = {}, onRequestClear = {}, onDismissClear = {}, onConfirmClear = {},
                )
            }
        }
        composeRule.onNodeWithText("Today").assertIsDisplayed()
        composeRule.onNodeWithText("Profile").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Delete result").assertIsDisplayed()
    }

    @Test
    fun emptyShowsExploreAction() {
        composeRule.setContent {
            VibeCheckTheme {
                HistoryScreen(
                    state = HistoryUiState.Empty,
                    onBack = {}, onRetry = {}, onOpenResult = {}, onDelete = {},
                    onExplore = {}, onRequestClear = {}, onDismissClear = {}, onConfirmClear = {},
                )
            }
        }
        composeRule.onNodeWithText("🎯 No results yet").assertIsDisplayed()
        composeRule.onNodeWithText("Explore Quizzes").assertIsDisplayed()
    }
}
