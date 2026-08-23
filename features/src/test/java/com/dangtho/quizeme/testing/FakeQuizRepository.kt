package com.dangtho.quizeme.testing

import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizScoringConfiguration
import com.dangtho.quizeme.domain.repository.QuizRepository

class FakeQuizRepository(
    var quizzesResult: QuizCatalogResult<List<Quiz>> = QuizCatalogResult.Success(emptyList()),
    var detailResult: QuizCatalogResult<QuizDetail> = QuizCatalogResult.Failure(
        QuizCatalogError.Unknown,
    ),
    var scoringResult: QuizCatalogResult<QuizScoringConfiguration> = QuizCatalogResult.Failure(
        QuizCatalogError.Unknown,
    ),
) : QuizRepository {
    var catalogCalls = 0

    override suspend fun getQuizzes(): QuizCatalogResult<List<Quiz>> {
        catalogCalls += 1
        return quizzesResult
    }

    override suspend fun getQuizById(id: QuizId): QuizCatalogResult<QuizDetail> = detailResult

    override suspend fun getScoringConfigurationByQuizId(
        id: QuizId,
    ): QuizCatalogResult<QuizScoringConfiguration> = scoringResult
}
