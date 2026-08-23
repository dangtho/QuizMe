package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizStatus

class GetFeaturedQuizzesUseCase {
    operator fun invoke(quizzes: List<Quiz>) = quizzes.filter { it.status == QuizStatus.Featured }
}

class GetTrendingQuizzesUseCase {
    operator fun invoke(quizzes: List<Quiz>) =
        quizzes.sortedWith(compareByDescending<Quiz> { it.trendingScore }.thenBy { it.id.value })
}

class GetPopularQuizzesUseCase {
    operator fun invoke(quizzes: List<Quiz>) =
        quizzes.sortedWith(compareByDescending<Quiz> { it.popularityScore }.thenBy { it.id.value })
}

class GetNewQuizzesUseCase {
    operator fun invoke(quizzes: List<Quiz>) =
        quizzes.sortedWith(compareByDescending<Quiz> { it.createdAt }.thenBy { it.id.value })
}

class GetQuizzesByCategoryUseCase {
    operator fun invoke(quizzes: List<Quiz>, category: QuizCategory) =
        quizzes.filter { it.category == category }
}
