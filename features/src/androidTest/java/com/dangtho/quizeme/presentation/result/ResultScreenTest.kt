package com.dangtho.quizeme.presentation.result

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.ThemeMode
import com.dangtho.quizeme.domain.model.DimensionScore
import com.dangtho.quizeme.domain.model.PersonalityDimension
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfile
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.PersonalityResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.presentation.catalog.PreviewCatalogData
import java.time.Instant
import org.junit.Rule
import org.junit.Test

class ResultScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun result_exposesProfileDimensionsAndActions() {
        composeRule.setContent {
            VibeCheckTheme {
                ResultScreen(
                    uiState = successState(),
                    onBack = {},
                    onRetry = {},
                    onPlayAgain = {},
                    onViewHistory = {},
                    onShare = {},
                    onToggleFavorite = {},
                    onDelete = {},
                    onRecommendedQuiz = {},
                )
            }
        }

        composeRule.onNodeWithText("NGƯỜI BẠN QUỐC DÂN").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Kết nối, 82 percent")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Play Again").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Share your vibe").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("View History").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Thử thêm một quiz khác").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun result_rendersInDarkTheme() {
        composeRule.setContent {
            VibeCheckTheme(themeMode = ThemeMode.Dark) {
                ResultScreen(
                    uiState = successState(),
                    onBack = {},
                    onRetry = {},
                    onPlayAgain = {},
                    onViewHistory = {},
                    onShare = {},
                    onToggleFavorite = {},
                    onDelete = {},
                    onRecommendedQuiz = {},
                )
            }
        }

        composeRule.onNodeWithText("NGƯỜI BẠN QUỐC DÂN").assertIsDisplayed()
    }

    @Test
    fun missingHistoricalResult_showsHelpfulBackState() {
        composeRule.setContent {
            VibeCheckTheme {
                ResultScreen(
                    uiState = ResultUiState.NotFound,
                    onBack = {},
                    onRetry = {},
                    onPlayAgain = {},
                    onViewHistory = {},
                    onShare = {},
                    onToggleFavorite = {},
                    onDelete = {},
                    onRecommendedQuiz = {},
                )
            }
        }
        composeRule.onNodeWithText("Result not found").assertIsDisplayed()
        composeRule.onNodeWithText("Maybe this result was deleted.").assertIsDisplayed()
    }

    private fun result(): PersonalityResult {
        val dimension = PersonalityDimension(
            PersonalityDimensionId("SOCIAL"), "Kết nối", "📱", 0, 10,
        )
        val profile = PersonalityProfile(
            PersonalityProfileId("friend"), "Người Bạn Quốc Dân", "📱",
            "Friendly", "A friendly profile", listOf("Connects"), listOf("Busy"),
            emptySet(), emptyList(), 1, false,
        )
        return PersonalityResult(
            QuizId("quiz.test"), profile,
            listOf(DimensionScore(dimension, 8, 0.82, 82)), 82,
            Instant.parse("2026-08-23T00:00:00Z"),
        )
    }

    private fun successState() = ResultUiState.Success(
        result = result(),
        quizTitle = "Test quiz",
        resultId = null,
        shareResultId = com.dangtho.quizeme.domain.model.ResultId("share-result"),
        isFavorite = false,
        isHistorical = false,
        recommendations = listOf(PreviewCatalogData.quiz),
    )
}
