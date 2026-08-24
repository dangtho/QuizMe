package com.dangtho.quizeme.presentation.onboarding

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OnboardingScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun pagesHaveAccessibleControlsAndCompleteInThreeSteps() {
        var completed = 0
        composeRule.setContent {
            VibeCheckTheme(themeMode = ThemeMode.Dark) {
                OnboardingScreen(false, false, { completed += 1 })
            }
        }

        composeRule.onNodeWithText("Discover your vibe").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Page 1 of 3").assertIsDisplayed()
        composeRule.onNodeWithText("Next").performClick()
        composeRule.onNodeWithText("Meet your fun result").assertIsDisplayed()
        composeRule.onNodeWithText("Next").performClick()
        composeRule.onNodeWithText("Share the chaos").assertIsDisplayed()
        composeRule.onNodeWithText("Let’s go").performClick()

        assertEquals(1, completed)
    }

    @Test
    fun skipCompletesImmediately() {
        var completed = false
        composeRule.setContent {
            VibeCheckTheme {
                OnboardingScreen(false, false, { completed = true })
            }
        }
        composeRule.onNodeWithText("Skip").performClick()
        assertEquals(true, completed)
    }
}
