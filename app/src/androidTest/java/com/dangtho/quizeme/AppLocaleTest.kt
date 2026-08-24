package com.dangtho.quizeme

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.dangtho.quizeme.locale.AppLocaleManager
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppLocaleTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun settingsSwitchesBetweenVietnameseAndEnglish() {
        finishOnboardingIfNeeded()
        clickFirstExisting("Profile", "Cá nhân")
        clickFirstExisting("Settings", "Cài đặt")

        composeRule.onNodeWithText("Tiếng Việt").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Ngôn ngữ").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.activityRule.scenario.onActivity { activity ->
            assertEquals("vi", AppLocaleManager.currentLanguageTag(activity))
        }

        composeRule.onNodeWithText("English").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Language").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.activityRule.scenario.onActivity { activity ->
            assertEquals("en", AppLocaleManager.currentLanguageTag(activity))
        }
    }

    private fun finishOnboardingIfNeeded() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            listOf("Skip", "Bỏ qua", "Ready to discover your vibe?", "Sẵn sàng khám phá vibe của bạn chưa?")
                .any { composeRule.onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }
        }
        when {
            composeRule.onAllNodesWithText("Skip").fetchSemanticsNodes().isNotEmpty() ->
                composeRule.onNodeWithText("Skip").performClick()
            composeRule.onAllNodesWithText("Bỏ qua").fetchSemanticsNodes().isNotEmpty() ->
                composeRule.onNodeWithText("Bỏ qua").performClick()
        }
        composeRule.waitUntil(timeoutMillis = 10_000) {
            listOf("Profile", "Cá nhân")
                .any { composeRule.onAllNodesWithText(it).fetchSemanticsNodes().isNotEmpty() }
        }
    }

    private fun clickFirstExisting(vararg labels: String) {
        val label = labels.first { value ->
            composeRule.onAllNodesWithText(value).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(label).performClick()
    }
}
