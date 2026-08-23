package com.dangtho.quizeme.presentation.favorites

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel
import org.junit.Rule
import org.junit.Test

class FavoritesScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test
    fun contentShowsQuizAndAccessibleRemoveAction() {
        composeRule.setContent {
            VibeCheckTheme {
                FavoritesScreen(
                    state = FavoritesUiState.Content(
                        listOf(
                            QuizPreviewUiModel(
                                "quiz.test", UiText.Dynamic("💻"), UiText.Dynamic("Developer"),
                                "Developer quiz", "Description", 5, 2, false,
                            ),
                        ),
                    ),
                    onBack = {}, onRetry = {}, onQuizClick = {}, onRemove = {}, onExplore = {},
                )
            }
        }
        composeRule.onNodeWithText("Developer quiz").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Remove from favorites").assertIsDisplayed()
    }

    @Test
    fun emptyShowsExploreAction() {
        composeRule.setContent {
            VibeCheckTheme {
                FavoritesScreen(
                    state = FavoritesUiState.Empty,
                    onBack = {}, onRetry = {}, onQuizClick = {}, onRemove = {}, onExplore = {},
                )
            }
        }
        composeRule.onNodeWithText("❤️ No favorites yet").assertIsDisplayed()
    }
}
