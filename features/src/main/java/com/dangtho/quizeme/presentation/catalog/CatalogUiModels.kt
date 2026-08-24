package com.dangtho.quizeme.presentation.catalog

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizStatus
import com.dangtho.quizeme.features.R
import kotlin.math.ceil

@Immutable
data class CategoryUiModel(
    val category: QuizCategory?,
    val id: String,
    val emoji: UiText,
    val label: UiText,
)

@Immutable
data class QuizPreviewUiModel(
    val id: String,
    val emoji: UiText,
    val category: UiText,
    val title: String,
    val description: String,
    val questionCount: Int,
    val estimatedMinutes: Int,
    val isFeatured: Boolean,
    val popularityScore: Int = 0,
    val trendingScore: Int = 0,
    val isFavorite: Boolean = false,
)

@Immutable
data class QuizDetailUiModel(
    val id: String,
    val emoji: UiText,
    val category: UiText,
    val title: String,
    val description: String,
    val questionCount: Int,
    val estimatedMinutes: Int,
    val tags: List<String>,
)

fun Quiz.toPreviewUiModel(isFavorite: Boolean = false): QuizPreviewUiModel {
    val categoryPresentation = category.toPresentation()
    return QuizPreviewUiModel(
        id = id.value,
        emoji = categoryPresentation.emoji,
        category = categoryPresentation.label,
        title = title,
        description = description,
        questionCount = questionCount,
        estimatedMinutes = estimatedMinutes(),
        isFeatured = status == QuizStatus.Featured,
        popularityScore = popularityScore,
        trendingScore = trendingScore,
        isFavorite = isFavorite,
    )
}

fun QuizDetail.toUiModel(): QuizDetailUiModel {
    val categoryPresentation = quiz.category.toPresentation()
    return QuizDetailUiModel(
        id = quiz.id.value,
        emoji = categoryPresentation.emoji,
        category = categoryPresentation.label,
        title = quiz.title,
        description = quiz.description,
        questionCount = quiz.questionCount,
        estimatedMinutes = quiz.estimatedMinutes(),
        tags = quiz.tags.sorted(),
    )
}

fun catalogCategories(includeAll: Boolean = false): List<CategoryUiModel> = buildList {
    if (includeAll) {
        add(
            CategoryUiModel(
                category = null,
                id = "all",
                emoji = UiText.Resource(R.string.emoji_sparkles),
                label = UiText.Resource(R.string.category_all),
            ),
        )
    }
    QuizCategory.entries.forEach { add(it.toPresentation()) }
}

fun QuizCategory.toPresentation(): CategoryUiModel = when (this) {
    QuizCategory.Personality -> categoryUi(this, "personality", R.string.emoji_brain, R.string.category_personality)
    QuizCategory.Love -> categoryUi(this, "love", R.string.emoji_heart, R.string.category_love)
    QuizCategory.Lifestyle -> categoryUi(this, "lifestyle", R.string.emoji_lifestyle, R.string.category_lifestyle)
    QuizCategory.Food -> categoryUi(this, "food", R.string.emoji_food, R.string.category_food)
    QuizCategory.Developer -> categoryUi(this, "developer", R.string.emoji_laptop, R.string.category_developer)
    QuizCategory.Anime -> categoryUi(this, "anime", R.string.emoji_anime, R.string.category_anime)
    QuizCategory.Survival -> categoryUi(this, "survival", R.string.emoji_zombie, R.string.category_survival)
    QuizCategory.Money -> categoryUi(this, "money", R.string.emoji_money, R.string.category_money)
    QuizCategory.Social -> categoryUi(this, "social", R.string.emoji_social, R.string.category_social)
    QuizCategory.Funny -> categoryUi(this, "funny", R.string.emoji_laugh, R.string.category_funny)
}

private fun categoryUi(
    category: QuizCategory,
    id: String,
    emojiRes: Int,
    labelRes: Int,
): CategoryUiModel = CategoryUiModel(
    category = category,
    id = id,
    emoji = UiText.Resource(emojiRes),
    label = UiText.Resource(labelRes),
)

private fun Quiz.estimatedMinutes(): Int =
    ceil(estimatedTime.inWholeSeconds / 60.0).toInt().coerceAtLeast(1)
