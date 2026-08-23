package com.dangtho.quizeme.presentation.quizdetail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import org.junit.Rule
import org.junit.Test

class QuizDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun notFoundState_isHelpfulAndDoesNotCrash() {
        composeRule.setContent {
            VibeCheckTheme {
                QuizDetailScreen(
                    uiState = QuizDetailUiState.NotFound,
                    onBack = {},
                    onRetry = {},
                    onStartQuiz = {},
                    onToggleFavorite = {},
                )
            }
        }

        composeRule.onNodeWithText("Quiz not found").assertIsDisplayed()
        composeRule.onNodeWithText("Go back").assertIsDisplayed()
    }
}
