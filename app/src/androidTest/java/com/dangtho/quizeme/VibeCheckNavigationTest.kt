package com.dangtho.quizeme

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class VibeCheckNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appStartsAtHomeAndDisplaysLocalQuizContent() {
        composeRule.onNodeWithText("Ready to discover your vibe?").assertIsDisplayed()
        composeRule.onNodeWithText("Bạn là người lên kế hoạch hay tùy cơ ứng biến?")
            .assertIsDisplayed()
    }

    @Test
    fun exploreDisplaysCategoriesAndFiltersCatalog() {
        composeRule.onNodeWithText("Explore").performClick()
        composeRule.onAllNodesWithText("Personality")[0].assertIsDisplayed()
        composeRule.onAllNodesWithText("Developer")[0].performClick()
        composeRule.onAllNodesWithText("Bạn thuộc kiểu Developer nào?")[0].assertIsDisplayed()
    }

    @Test
    fun homeQuizOpensDetailAndBackReturnsHome() {
        composeRule.onNodeWithText("View Quiz").performClick()
        composeRule.onNodeWithText("Start Quiz").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("Ready to discover your vibe?").assertIsDisplayed()
    }

    @Test
    fun bottomNavigationStillSwitchesTopLevelDestinations() {
        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Your personality journey starts here 😂").assertIsDisplayed()
        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("Ready to discover your vibe?").assertIsDisplayed()
    }
}
