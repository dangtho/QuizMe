package com.dangtho.quizeme.data.local

import com.dangtho.quizeme.data.local.model.QuizCatalogDto
import com.dangtho.quizeme.data.local.model.QuizDto
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizStatus

class QuizContentValidator {
    fun isValid(catalog: QuizCatalogDto): Boolean {
        if (catalog.quizzes.map { it.id }.hasDuplicates()) return false
        if (catalog.quizzes.flatMap { it.questions }.map { it.id }.hasDuplicates()) return false
        return catalog.quizzes.all(::isValidQuiz)
    }

    private fun isValidQuiz(quiz: QuizDto): Boolean {
        if (quiz.id.isBlank() || quiz.title.isBlank() || quiz.description.isBlank()) return false
        if (quiz.thumbnailKey.isBlank() || quiz.estimatedTimeSeconds <= 0) return false
        if (quiz.tags.any(String::isBlank)) return false
        if (quiz.category.toQuizCategory() == null || quiz.status.toQuizStatus() == null) return false
        if (quiz.questions.isEmpty() || quiz.questions.map { it.id }.hasDuplicates()) return false

        val orders = quiz.questions.map { it.order }
        if (orders.any { it <= 0 } || orders.hasDuplicates()) return false
        if (orders.sorted() != (1..orders.size).toList()) return false

        return quiz.questions.all { question ->
            question.id.isNotBlank() &&
                question.text.isNotBlank() &&
                question.options.size >= 2 &&
                !question.options.map { it.id }.hasDuplicates() &&
                question.options.all { it.id.isNotBlank() && it.text.isNotBlank() }
        }
    }
}

internal fun String.toQuizCategory(): QuizCategory? = when (uppercase()) {
    "PERSONALITY" -> QuizCategory.Personality
    "LOVE" -> QuizCategory.Love
    "DEVELOPER" -> QuizCategory.Developer
    "SURVIVAL" -> QuizCategory.Survival
    "MONEY" -> QuizCategory.Money
    "FUNNY" -> QuizCategory.Funny
    else -> null
}

internal fun String.toQuizStatus(): QuizStatus? = when (uppercase()) {
    "FEATURED" -> QuizStatus.Featured
    "PUBLISHED" -> QuizStatus.Published
    "HIDDEN" -> QuizStatus.Hidden
    else -> null
}

private fun <T> List<T>.hasDuplicates(): Boolean = size != toSet().size
