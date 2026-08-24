package com.dangtho.quizeme.presentation.share

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import com.dangtho.quizeme.core.designsystem.theme.ThemeMode
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.model.ShareCardData
import com.dangtho.quizeme.domain.model.ShareDimensionScore
import org.junit.Rule
import org.junit.Test

class ShareResultScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun preview_exposesResultDimensionsAndActionsInDarkTheme() {
        val data = ShareCardData(
            ResultId("result"), QuizId("quiz"), "Quiz title", PersonalityProfileId("profile"),
            "Người Tối Ưu Cuộc Sống", "😂", 92,
            listOf(ShareDimensionScore(PersonalityDimensionId("D"), "Ăn uống", "🍔", 94)),
            "Mô tả", "VibeCheck", "CTA", null,
        )
        val card = ShareCardUiModelMapper("✨", "{matchPercentage}% MATCH", "{percentage}%").map(data)
        composeRule.setContent {
            VibeCheckTheme(themeMode = ThemeMode.Dark) {
                ShareResultScreen(
                    state = ShareResultUiState.Success(
                        data,
                        card,
                        GeneratedShareCard("content://missing", "image/png", 1080, 1350),
                        "Share text",
                    ),
                    onBack = {},
                    onRetry = {},
                    onShare = {},
                    onSave = {},
                )
            }
        }

        composeRule.onNodeWithText("Share your result").assertIsDisplayed()
        composeRule.onNodeWithText("😂 Người Tối Ưu Cuộc Sống").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("🍔 Ăn uống: 94%").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Share").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Save Image").performScrollTo().assertIsDisplayed()
    }
}
