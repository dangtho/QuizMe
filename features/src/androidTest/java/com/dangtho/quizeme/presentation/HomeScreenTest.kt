package com.dangtho.quizeme.presentation

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.presentation.home.HomeScreen
import com.dangtho.quizeme.presentation.home.HomeUiState
import com.dangtho.quizeme.presentation.home.PreviewHomeData
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun home_rendersExpectedMajorSections() {
        composeRule.setContent {
            VibeCheckTheme {
                HomeScreen(
                    uiState = HomeUiState.Content(
                        content = PreviewHomeData.content,
                        selectedCategoryId = "personality",
                    ),
                    onCategorySelected = {},
                    onQuizClick = {},
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("TODAY’S VIBE").assertExists()
        composeRule.onNodeWithText("Categories").assertExists()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Popular Quizzes"))
        composeRule.onNodeWithText("Popular Quizzes").assertExists()
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText("Recently Played"))
        composeRule.onNodeWithText("Recently Played").assertExists()
    }
}
