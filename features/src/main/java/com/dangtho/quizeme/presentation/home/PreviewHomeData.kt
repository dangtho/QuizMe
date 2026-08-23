package com.dangtho.quizeme.presentation.home

import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.features.R

/** Presentation-only sample content for Phase 1. It is not a quiz data source. */
internal object PreviewHomeData {
    val content = HomeContentUiModel(
        featuredQuiz = QuizPreviewUiModel(
            id = "todays-vibe",
            emoji = UiText.Resource(R.string.emoji_fire),
            category = UiText.Resource(R.string.category_personality),
            title = UiText.Resource(R.string.quiz_featured_title),
            description = UiText.Resource(R.string.quiz_featured_description),
            questionCount = 12,
            estimatedMinutes = 1,
            popularity = UiText.Resource(R.string.quiz_popularity_hot),
        ),
        categories = listOf(
            CategoryUiModel("personality", UiText.Resource(R.string.emoji_brain), UiText.Resource(R.string.category_personality)),
            CategoryUiModel("love", UiText.Resource(R.string.emoji_heart), UiText.Resource(R.string.category_love)),
            CategoryUiModel("developer", UiText.Resource(R.string.emoji_laptop), UiText.Resource(R.string.category_developer)),
            CategoryUiModel("funny", UiText.Resource(R.string.emoji_laugh), UiText.Resource(R.string.category_funny)),
            CategoryUiModel("money", UiText.Resource(R.string.emoji_money), UiText.Resource(R.string.category_money)),
        ),
        popularQuizzes = listOf(
            QuizPreviewUiModel(
                id = "developer-type",
                emoji = UiText.Resource(R.string.emoji_laptop),
                category = UiText.Resource(R.string.category_developer),
                title = UiText.Resource(R.string.quiz_developer_title),
                description = UiText.Resource(R.string.quiz_developer_description),
                questionCount = 15,
                estimatedMinutes = 2,
                popularity = UiText.Resource(R.string.quiz_popularity_12k),
            ),
            QuizPreviewUiModel(
                id = "love-language",
                emoji = UiText.Resource(R.string.emoji_love_letter),
                category = UiText.Resource(R.string.category_love),
                title = UiText.Resource(R.string.quiz_love_title),
                description = UiText.Resource(R.string.quiz_love_description),
                questionCount = 10,
                estimatedMinutes = 1,
                popularity = UiText.Resource(R.string.quiz_popularity_8k),
            ),
        ),
    )
}
