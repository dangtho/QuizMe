package com.dangtho.quizeme

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso.pressBack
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

    @Test
    fun quizPlayer_selectNextPrevious_restoresAnswer() {
        openFeaturedQuizPlayer()

        composeRule.onNodeWithText("Đi luôn, thay đồ trên đường tính tiếp").performClick()
        composeRule.onNodeWithText("Đi luôn, thay đồ trên đường tính tiếp").assertIsSelected()
        composeRule.onNodeWithText("Next").performScrollTo().performClick()
        composeRule.onNodeWithText("Cuối tuần lý tưởng của bạn trông thế nào?")
            .assertIsDisplayed()

        composeRule.onNodeWithText("Previous").performScrollTo().performClick()
        composeRule.onNodeWithText("Đi luôn, thay đồ trên đường tính tiếp").assertIsSelected()
    }

    @Test
    fun quizPlayer_finishesAllQuestions_withoutCreatingResult() {
        openFeaturedQuizPlayer()
        val answers = listOf(
            "Đi luôn, thay đồ trên đường tính tiếp",
            "Lịch kín từ sáng đến tối",
            "Mở ngay phương án B",
            "Checklist đầy đủ, túi nào ra túi đó",
            "Hôm nay, chia nhỏ việc luôn",
        )
        answers.forEachIndexed { index, answer ->
            composeRule.onNodeWithText(answer).performClick()
            val action = if (index == answers.lastIndex) "Finish Quiz" else "Next"
            composeRule.onNodeWithText(action).performScrollTo().performClick()
        }

        composeRule.onNodeWithText("Quiz Complete!").assertIsDisplayed()
        composeRule.onNodeWithText("5 / 5 questions").assertIsDisplayed()
        composeRule.onNodeWithText("See My Result").performClick()
        composeRule.onNodeWithText("Your result reveal arrives in Phase 4 👀")
            .assertIsDisplayed()
    }

    @Test
    fun quizPlayer_systemBack_confirmsBeforeDiscardingSession() {
        openFeaturedQuizPlayer()
        composeRule.onNodeWithText("Đi luôn, thay đồ trên đường tính tiếp").performClick()

        pressBack()
        composeRule.onNodeWithText("Quit quiz?").assertIsDisplayed()
        composeRule.onNodeWithText("Keep Playing").performClick()
        composeRule.onNodeWithText("Đi luôn, thay đồ trên đường tính tiếp").assertIsSelected()

        pressBack()
        composeRule.onNodeWithText("Quit").performClick()
        composeRule.onNodeWithText("Start Quiz").assertIsDisplayed()
    }

    @Test
    fun quizPlayer_configurationChange_preservesQuestionAndAnswers() {
        openFeaturedQuizPlayer()
        composeRule.onNodeWithText("Đi luôn, thay đồ trên đường tính tiếp").performClick()
        composeRule.onNodeWithText("Next").performScrollTo().performClick()
        composeRule.onNodeWithText("Cuối tuần lý tưởng của bạn trông thế nào?")
            .assertIsDisplayed()

        composeRule.activityRule.scenario.recreate()

        composeRule.onNodeWithText("Cuối tuần lý tưởng của bạn trông thế nào?")
            .assertIsDisplayed()
        composeRule.onNodeWithText("Previous").performScrollTo().performClick()
        composeRule.onNodeWithText("Đi luôn, thay đồ trên đường tính tiếp").assertIsSelected()
    }

    private fun openFeaturedQuizPlayer() {
        composeRule.onNodeWithText("View Quiz").performClick()
        composeRule.onNodeWithText("Start Quiz").performClick()
        composeRule.onNodeWithText("Nhóm chat rủ đi ăn sau 15 phút, bạn làm gì?")
            .assertIsDisplayed()
    }
}
