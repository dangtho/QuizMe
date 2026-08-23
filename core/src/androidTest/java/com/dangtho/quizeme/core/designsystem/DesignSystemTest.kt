package com.dangtho.quizeme.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.dangtho.quizeme.core.designsystem.component.EmptyState
import com.dangtho.quizeme.core.designsystem.component.ErrorState
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.theme.ThemeMode
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test

class DesignSystemTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun theme_rendersLightAndDarkColorSchemes() {
        var lightBackground = Color.Unspecified
        var darkBackground = Color.Unspecified

        composeRule.setContent {
            Column {
                VibeCheckTheme(themeMode = ThemeMode.Light) {
                    lightBackground = MaterialTheme.colorScheme.background
                    Text("Light theme")
                }
                VibeCheckTheme(themeMode = ThemeMode.Dark) {
                    darkBackground = MaterialTheme.colorScheme.background
                    Text("Dark theme")
                }
            }
        }
        composeRule.onNodeWithText("Light theme").assertIsDisplayed()
        composeRule.onNodeWithText("Dark theme").assertIsDisplayed()
        composeRule.runOnIdle { assertNotEquals(lightBackground, darkBackground) }
    }

    @Test
    fun emptyAndErrorStates_renderHelpfulActions() {
        composeRule.setContent {
            Column {
                VibeCheckTheme {
                    EmptyState(
                        icon = VibeIcons.History,
                        title = "No quizzes yet",
                        description = "Completed quizzes appear here.",
                    )
                }
                VibeCheckTheme {
                    ErrorState(
                        title = "Something went wrong",
                        message = "Please try again.",
                        retryLabel = "Retry",
                        onRetry = {},
                    )
                }
            }
        }
        composeRule.onNodeWithText("No quizzes yet").assertIsDisplayed()
        composeRule.onNodeWithText("Something went wrong").assertIsDisplayed()
        composeRule.onNodeWithText("Retry").assertIsDisplayed()
    }
}
