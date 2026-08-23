package com.dangtho.quizeme.domain.repository

import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizId

interface QuizRepository {
    suspend fun getQuizzes(): QuizCatalogResult<List<Quiz>>
    suspend fun getQuizById(id: QuizId): QuizCatalogResult<QuizDetail>
}
