package com.dangtho.quizeme.presentation.quizplayer

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import org.junit.Rule
import org.junit.Test

class QuizPlayerScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun playingState_exposesProgressAndSelectedAnswerSemantics() {
        composeRule.setContent {
            VibeCheckTheme {
                QuizPlayerScreen(
                    uiState = playingState(selectedOptionId = "option.a"),
                    onBack = {},
                    onSelectAnswer = {},
                    onNext = {},
                    onPrevious = {},
                    onFinish = {},
                    onRetry = {},
                    onKeepPlaying = {},
                    onConfirmQuit = {},
                    onResultComingSoon = {},
                )
            }
        }

        composeRule.onNodeWithContentDescription("Question 2 / 3").assertIsDisplayed()
        composeRule.onNodeWithText("Answer A").assertIsSelected()
        composeRule.onNodeWithText("Previous").assertIsDisplayed()
        composeRule.onNodeWithText("Next").assertIsDisplayed()
    }

    @Test
    fun invalidQuizState_isHelpfulAndDoesNotCrash() {
        composeRule.setContent {
            VibeCheckTheme {
                QuizPlayerScreen(
                    uiState = QuizPlayerUiState.NotFound,
                    onBack = {},
                    onSelectAnswer = {},
                    onNext = {},
                    onPrevious = {},
                    onFinish = {},
                    onRetry = {},
                    onKeepPlaying = {},
                    onConfirmQuit = {},
                    onResultComingSoon = {},
                )
            }
        }

        composeRule.onNodeWithText("Quiz not found").assertIsDisplayed()
        composeRule.onNodeWithText("Go back").assertIsDisplayed()
    }

    private fun playingState(selectedOptionId: String?) = QuizPlayerUiState.Playing(
        quizId = "quiz.generic.001",
        quizTitle = "Generic quiz",
        currentQuestion = QuizQuestionUiModel(
            id = "question.2",
            text = "What is your vibe?",
            options = listOf(
                QuizOptionUiModel("option.a", "A", "Answer A"),
                QuizOptionUiModel("option.b", "B", "Answer B"),
            ),
            selectedOptionId = selectedOptionId,
        ),
        currentQuestionIndex = 1,
        totalQuestions = 3,
        answers = if (selectedOptionId == null) emptyMap() else mapOf("question.2" to selectedOptionId),
        canGoPrevious = true,
        canGoNext = selectedOptionId != null,
        isLastQuestion = false,
    )
}
