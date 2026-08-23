package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.Quiz

class SearchQuizzesUseCase {
    operator fun invoke(
        quizzes: List<Quiz>,
        query: String,
    ): List<Quiz> {
        val normalizedQuery = query.trim().lowercase()
        if (normalizedQuery.isEmpty()) return quizzes

        return quizzes.filter { quiz ->
            quiz.title.contains(normalizedQuery, ignoreCase = true) ||
                quiz.description.contains(normalizedQuery, ignoreCase = true) ||
                quiz.tags.any { it.contains(normalizedQuery, ignoreCase = true) }
        }
    }
}
