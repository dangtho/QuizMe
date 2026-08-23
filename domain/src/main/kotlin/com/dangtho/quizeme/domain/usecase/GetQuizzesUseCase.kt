package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizStatus
import com.dangtho.quizeme.domain.repository.QuizRepository

class GetQuizzesUseCase(
    private val repository: QuizRepository,
) {
    suspend operator fun invoke(): QuizCatalogResult<List<Quiz>> =
        when (val result = repository.getQuizzes()) {
            is QuizCatalogResult.Failure -> result
            is QuizCatalogResult.Success -> QuizCatalogResult.Success(
                result.value.filterNot { it.status == QuizStatus.Hidden },
            )
        }
}
