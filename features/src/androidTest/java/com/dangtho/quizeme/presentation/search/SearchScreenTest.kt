package com.dangtho.quizeme.presentation.search

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.domain.model.QuizSort
import org.junit.Rule
import org.junit.Test

class SearchScreenTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun idleShowsRecentSearches() {
        composeRule.setContent {
            VibeCheckTheme {
                SearchScreen(
                    SearchUiState.Idle(listOf("Developer", "Ăn uống")), "", {}, {}, {}, {}, {}, {},
                    {}, {}, { _, _ -> }, {}, {}, {},
                )
            }
        }
        composeRule.onNodeWithText("Recent Searches").assertExists()
        composeRule.onNodeWithText("Developer").assertExists()
    }

    @Test fun emptyShowsGuidance() {
        composeRule.setContent {
            VibeCheckTheme {
                SearchScreen(
                    SearchUiState.Empty("missing", null, QuizSort.Relevance), "missing", {}, {}, {}, {}, {}, {},
                    {}, {}, { _, _ -> }, {}, {}, {},
                )
            }
        }
        composeRule.onNodeWithText("Không tìm thấy quiz phù hợp").assertExists()
    }
}
