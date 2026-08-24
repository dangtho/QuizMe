package com.dangtho.quizeme

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.espresso.Espresso.pressBack
import org.junit.Rule
import org.junit.Test
import org.junit.Before

class VibeCheckNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun completeOnboardingWhenNeeded() {
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Skip").fetchSemanticsNodes().isNotEmpty() ||
                composeRule.onAllNodesWithText("Ready to discover your vibe?")
                    .fetchSemanticsNodes().isNotEmpty()
        }
        if (composeRule.onAllNodesWithText("Skip").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithText("Skip").performClick()
            composeRule.waitUntil(timeoutMillis = 10_000) {
                composeRule.onAllNodesWithText("Ready to discover your vibe?")
                    .fetchSemanticsNodes().isNotEmpty()
            }
        }
    }

    @Test
    fun appStartsAtHomeAndDisplaysLocalQuizContent() {
        composeRule.onNodeWithText("Ready to discover your vibe?").assertIsDisplayed()
        composeRule.onAllNodesWithText("Bạn là người lên kế hoạch hay tùy cơ ứng biến?")[0]
            .assertIsDisplayed()
    }

    @Test
    fun exploreDisplaysCategoriesAndFiltersCatalog() {
        composeRule.onNodeWithText("Explore").performClick()
        composeRule.onAllNodesWithText("Personality")[0].assertIsDisplayed()
        composeRule.onAllNodes(hasScrollAction())[1].performScrollToNode(hasText("Developer"))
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
        composeRule.onNodeWithText("Your Activity").assertIsDisplayed()
        composeRule.onNodeWithText("Home").performClick()
        composeRule.onNodeWithText("Ready to discover your vibe?").assertIsDisplayed()
    }

    @Test
    fun profileSettings_opensLanguageSelectionAndBackReturnsToProfile() {
        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onNodeWithText("Settings").performClick()

        composeRule.onNodeWithText("Language").assertIsDisplayed()
        composeRule.onNodeWithText("Tiếng Việt").assertIsDisplayed()
        composeRule.onNodeWithText("English").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("Your Activity").assertIsDisplayed()
    }

    @Test
    fun warmDeepLink_opensSharedQuizOnce() {
        composeRule.activityRule.scenario.onActivity { activity ->
            activity.forwardDeepLink(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("vibecheck://quiz/quiz.developer.001"),
                ),
            )
        }

        composeRule.onNodeWithText("😂 Someone shared this quiz with you").assertIsDisplayed()
        composeRule.onNodeWithText("Bạn thuộc kiểu Developer nào?").assertIsDisplayed()
        composeRule.onNodeWithText("Start Quiz").assertIsDisplayed()
    }

    @Test
    fun expandedCatalogQuizOpensThroughCanonicalDeepLink() {
        composeRule.activityRule.scenario.onActivity { activity ->
            activity.forwardDeepLink(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("vibecheck://quiz/quiz.anime.001"),
                ),
            )
        }

        composeRule.onNodeWithText("😂 Someone shared this quiz with you").assertIsDisplayed()
        composeRule.onNodeWithText("Bạn mang archetype anime nguyên bản nào?").assertIsDisplayed()
        composeRule.onNodeWithText("Start Quiz").assertIsDisplayed()
    }

    @Test
    fun warmInvalidDeepLink_returnsToHomeSafely() {
        composeRule.onNodeWithText("View Quiz").performClick()
        composeRule.onNodeWithText("Start Quiz").assertIsDisplayed()

        composeRule.activityRule.scenario.onActivity { activity ->
            activity.forwardDeepLink(Intent(Intent.ACTION_VIEW, Uri.parse("vibecheck://quiz/")))
        }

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
    fun quizPlayer_finishesAllQuestions_andDisplaysDataDrivenResult() {
        openFeaturedQuizPlayer()
        val answers = listOf(
            "Đi luôn, thay đồ trên đường tính tiếp",
            "Lịch kín từ sáng đến tối",
            "Mở ngay phương án B",
            "Checklist đầy đủ, túi nào ra túi đó",
            "Hôm nay, chia nhỏ việc luôn",
            "Đọc đánh giá và thử ngay tính năng hữu ích",
            "Xử lý việc nhỏ đã để dành",
            "Gửi ba lựa chọn và mở bình chọn",
            "Tìm nguồn đáng tin và ghi lại ý chính",
            "Mình đã hoàn thành điều quan trọng",
        )
        answers.forEachIndexed { index, answer ->
            composeRule.onNodeWithText(answer).performClick()
            val action = if (index == answers.lastIndex) "Finish Quiz" else "Next"
            composeRule.onNodeWithText(action).performScrollTo().performClick()
        }

        composeRule.onNodeWithText("MÁY QUÉT TÒ MÒ").assertIsDisplayed()
        composeRule.onNodeWithText("Your Vibe").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Share your vibe").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText("Your share card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Your share card").assertIsDisplayed()
        composeRule.onNodeWithText("Share").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Save Image").performScrollTo().assertIsDisplayed()
        pressBack()
        composeRule.onNodeWithText("MÁY QUÉT TÒ MÒ").performScrollTo().assertIsDisplayed()
        composeRule.activityRule.scenario.recreate()
        composeRule.onNodeWithText("View History").performScrollTo().performClick()
        composeRule.onNodeWithText("Today").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Open result").performClick()
        composeRule.onNodeWithText("MÁY QUÉT TÒ MÒ").assertIsDisplayed()
        composeRule.onNodeWithText("Play Again").performScrollTo().performClick()
        composeRule.onNodeWithText("Start Quiz").assertIsDisplayed()
    }

    @Test
    fun favoriteQuiz_persistsInFavorites_andCanBeRemoved() {
        composeRule.onNodeWithText("View Quiz").performClick()
        composeRule.onNodeWithContentDescription("Add to favorites").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithContentDescription("Remove from favorites")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("Remove from favorites").assertIsDisplayed()
        pressBack()

        composeRule.onNodeWithText("Profile").performClick()
        composeRule.onAllNodesWithText("Favorites")[1].performClick()
        composeRule.onNodeWithText("Bạn là người lên kế hoạch hay tùy cơ ứng biến?")
            .performClick()
        composeRule.onNodeWithContentDescription("Remove from favorites").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithContentDescription("Add to favorites")
                .fetchSemanticsNodes().isNotEmpty()
        }
        pressBack()
        composeRule.onNodeWithText("❤️ No favorites yet").assertIsDisplayed()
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
