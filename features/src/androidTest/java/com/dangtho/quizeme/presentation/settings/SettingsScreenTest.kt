package com.dangtho.quizeme.presentation.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun languageRowsExposeSelectionAndUpdateFromUserAction() {
        var selectedLanguage by mutableStateOf(SupportedLanguage.Vietnamese)
        composeRule.setContent {
            VibeCheckTheme {
                SettingsScreen(
                    selectedLanguage = selectedLanguage,
                    onLanguageSelected = { selectedLanguage = it },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Tiếng Việt").assertIsDisplayed().assertIsSelected()
        composeRule.onNodeWithText("English").performClick().assertIsSelected()
    }
}
