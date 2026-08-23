package com.dangtho.quizeme.presentation.catalog

import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.features.R

/** Preview-only models. Production screens receive content through use cases. */
internal object PreviewCatalogData {
    val quiz = QuizPreviewUiModel(
        id = "preview.quiz",
        emoji = UiText.Resource(R.string.emoji_laptop),
        category = UiText.Resource(R.string.category_developer),
        title = "Bạn thuộc kiểu Developer nào?",
        description = "Bạn code bằng logic, cảm xúc hay cà phê?",
        questionCount = 5,
        estimatedMinutes = 2,
        isFeatured = true,
    )

    val detail = QuizDetailUiModel(
        id = quiz.id,
        emoji = quiz.emoji,
        category = quiz.category,
        title = quiz.title,
        description = quiz.description,
        questionCount = quiz.questionCount,
        estimatedMinutes = quiz.estimatedMinutes,
        tags = listOf("coding", "developer", "funny"),
    )
}
