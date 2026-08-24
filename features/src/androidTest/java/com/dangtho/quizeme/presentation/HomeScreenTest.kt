package com.dangtho.quizeme.presentation

import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.presentation.catalog.PreviewCatalogData
import com.dangtho.quizeme.presentation.catalog.catalogCategories
import com.dangtho.quizeme.presentation.home.HomeContentUiModel
import com.dangtho.quizeme.presentation.home.HomeScreen
import com.dangtho.quizeme.presentation.home.HomeUiState
import com.dangtho.quizeme.presentation.home.HomeDiscoverySectionUiModel
import com.dangtho.quizeme.presentation.home.RecommendationQuizUiModel
import com.dangtho.quizeme.domain.model.DiscoverySectionType
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.features.R
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun home_rendersCatalogSections() {
        composeRule.setContent {
            VibeCheckTheme {
                HomeScreen(
                    uiState = HomeUiState.Content(
                        HomeContentUiModel(
                            featuredQuiz = PreviewCatalogData.quiz,
                            categories = catalogCategories(),
                            sections = listOf(
                                HomeDiscoverySectionUiModel(
                                    "for_you", DiscoverySectionType.FOR_YOU,
                                    UiText.Resource(R.string.discovery_for_you),
                                    items = listOf(
                                        RecommendationQuizUiModel(
                                            PreviewCatalogData.quiz,
                                            UiText.Resource(R.string.reason_discover_more),
                                        ),
                                    ),
                                ),
                                HomeDiscoverySectionUiModel(
                                    "trending", DiscoverySectionType.TRENDING,
                                    UiText.Resource(R.string.discovery_trending),
                                    items = listOf(RecommendationQuizUiModel(PreviewCatalogData.quiz, null)),
                                ),
                            ),
                        ),
                    ),
                    onCategoryClick = {},
                    onQuizClick = {},
                    onSearchClick = {},
                    onToggleFavorite = { _, _ -> },
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("TODAY’S VIBE").assertExists()
        composeRule.onAllNodes(hasScrollAction())[0]
            .performScrollToNode(hasText("Categories"))
        composeRule.onNodeWithText("Categories").assertExists()
        composeRule.onAllNodes(hasScrollAction())[0]
            .performScrollToNode(hasText("✨ For You"))
        composeRule.onNodeWithText("✨ For You").assertExists()
        composeRule.onAllNodes(hasScrollAction())[0]
            .performScrollToNode(hasText("Popular on this device"))
        composeRule.onNodeWithText("Popular on this device").assertExists()
    }
}
