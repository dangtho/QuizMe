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
                            trendingQuizzes = listOf(PreviewCatalogData.quiz),
                            popularQuizzes = listOf(PreviewCatalogData.quiz),
                            newQuizzes = listOf(PreviewCatalogData.quiz),
                            favoriteQuizzes = emptyList(),
                            recentlyPlayedQuizzes = emptyList(),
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
        composeRule.onNodeWithText("Categories").assertExists()
        composeRule.onAllNodes(hasScrollAction())[0]
            .performScrollToNode(hasText("Trending in VibeCheck"))
        composeRule.onNodeWithText("Trending in VibeCheck").assertExists()
    }
}
