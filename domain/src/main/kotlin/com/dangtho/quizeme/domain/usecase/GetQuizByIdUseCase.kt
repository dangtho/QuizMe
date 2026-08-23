package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.repository.QuizRepository

class GetQuizByIdUseCase(
    private val repository: QuizRepository,
) {
    suspend operator fun invoke(id: QuizId): QuizCatalogResult<QuizDetail> =
        repository.getQuizById(id)
}
