package com.dangtho.quizeme.presentation.quizdetail

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.ThemeMode
import com.dangtho.quizeme.domain.model.QuizEntryPoint
import com.dangtho.quizeme.presentation.catalog.PreviewCatalogData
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
                    entryPoint = QuizEntryPoint.NORMAL,
                    onBack = {},
                    onExplore = {},
                    onRetry = {},
                    onStartQuiz = {},
                    onToggleFavorite = {},
                    onQuizClick = {},
                )
            }
        }

        composeRule.onNodeWithText("Quiz not found").assertIsDisplayed()
        composeRule.onNodeWithText("Go back").assertIsDisplayed()
    }

    @Test
    fun deepLinkedQuiz_showsSocialContext() {
        composeRule.setContent {
            VibeCheckTheme(themeMode = ThemeMode.Dark) {
                QuizDetailScreen(
                    uiState = QuizDetailUiState.Content(PreviewCatalogData.detail),
                    entryPoint = QuizEntryPoint.DEEP_LINK,
                    onBack = {},
                    onExplore = {},
                    onRetry = {},
                    onStartQuiz = {},
                    onToggleFavorite = {},
                    onQuizClick = {},
                )
            }
        }
        composeRule.onNodeWithText("😂 Someone shared this quiz with you").assertIsDisplayed()
    }

    @Test
    fun missingDeepLinkedQuiz_showsOfflineFriendlyAction() {
        composeRule.setContent {
            VibeCheckTheme {
                QuizDetailScreen(
                    uiState = QuizDetailUiState.NotFound,
                    entryPoint = QuizEntryPoint.DEEP_LINK,
                    onBack = {},
                    onExplore = {},
                    onRetry = {},
                    onStartQuiz = {},
                    onToggleFavorite = {},
                    onQuizClick = {},
                )
            }
        }
        composeRule.onNodeWithText("This quiz is not available on this device.").assertIsDisplayed()
        composeRule.onNodeWithText("Explore Quizzes").assertIsDisplayed()
    }

    @Test
    fun quizDetail_showsSimilarQuizSection() {
        composeRule.setContent {
            VibeCheckTheme {
                QuizDetailScreen(
                    uiState = QuizDetailUiState.Content(
                        PreviewCatalogData.detail,
                        similarQuizzes = listOf(PreviewCatalogData.quiz.copy(id = "similar.quiz")),
                    ),
                    entryPoint = QuizEntryPoint.NORMAL,
                    onBack = {}, onExplore = {}, onRetry = {}, onStartQuiz = {},
                    onToggleFavorite = {}, onQuizClick = {},
                )
            }
        }
        composeRule.onNodeWithText("You Might Like").assertExists()
    }
}
