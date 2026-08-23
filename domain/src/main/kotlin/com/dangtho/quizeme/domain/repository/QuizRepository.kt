package com.dangtho.quizeme.domain.repository

import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizScoringConfiguration

interface QuizRepository {
    suspend fun getQuizzes(): QuizCatalogResult<List<Quiz>>
    suspend fun getQuizById(id: QuizId): QuizCatalogResult<QuizDetail>
    suspend fun getScoringConfigurationByQuizId(
        id: QuizId,
    ): QuizCatalogResult<QuizScoringConfiguration>
}
