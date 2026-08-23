package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCategory

class FilterQuizzesByCategoryUseCase {
    operator fun invoke(
        quizzes: List<Quiz>,
        category: QuizCategory?,
    ): List<Quiz> = if (category == null) {
        quizzes
    } else {
        quizzes.filter { it.category == category }
    }
}
