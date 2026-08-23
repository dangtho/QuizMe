package com.dangtho.quizeme

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class VibeCheckNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appStartsAtHome() {
        composeRule.onNodeWithText("Ready to discover your vibe?").assertIsDisplayed()
        composeRule.onNodeWithText("Home").assertIsDisplayed()
    }

    @Test
    fun bottomNavigation_switchesTopLevelDestinations() {
        composeRule.onNodeWithText("Explore").performClick()
        composeRule.onNodeWithText("More quizzes are coming 👀").assertIsDisplayed()

        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Your personality journey starts here 😂").assertIsDisplayed()

        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("Ready to discover your vibe?").assertIsDisplayed()
    }
}
