package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.data.local.LocalQuizContentResult
import com.dangtho.quizeme.data.local.QuizContentValidator
import com.dangtho.quizeme.data.local.QuizLocalDataSource
import com.dangtho.quizeme.data.mapper.toDomain
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.repository.QuizRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class QuizRepositoryImpl(
    private val localDataSource: QuizLocalDataSource,
    private val validator: QuizContentValidator = QuizContentValidator(),
) : QuizRepository {
    private val cacheMutex = Mutex()
    private var cachedDetails: List<QuizDetail>? = null

    override suspend fun getQuizzes(): QuizCatalogResult<List<Quiz>> =
        when (val result = loadDetails()) {
            is QuizCatalogResult.Failure -> result
            is QuizCatalogResult.Success -> QuizCatalogResult.Success(
                result.value.map(QuizDetail::quiz),
            )
        }

    override suspend fun getQuizById(id: QuizId): QuizCatalogResult<QuizDetail> =
        when (val result = loadDetails()) {
            is QuizCatalogResult.Failure -> result
            is QuizCatalogResult.Success -> result.value
                .firstOrNull { it.quiz.id == id }
                ?.let { QuizCatalogResult.Success(it) }
                ?: QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(id))
        }

    private suspend fun loadDetails(): QuizCatalogResult<List<QuizDetail>> = cacheMutex.withLock {
        cachedDetails?.let { return@withLock QuizCatalogResult.Success(it) }

        when (val localResult = localDataSource.loadCatalog()) {
            LocalQuizContentResult.Unavailable ->
                QuizCatalogResult.Failure(QuizCatalogError.ContentUnavailable)

            LocalQuizContentResult.ParseError ->
                QuizCatalogResult.Failure(QuizCatalogError.ContentParseError)

            LocalQuizContentResult.Unknown ->
                QuizCatalogResult.Failure(QuizCatalogError.Unknown)

            is LocalQuizContentResult.Success -> {
                if (!validator.isValid(localResult.value)) {
                    QuizCatalogResult.Failure(QuizCatalogError.InvalidQuizData)
                } else {
                    try {
                        localResult.value.quizzes.map { it.toDomain() }.let { details ->
                            cachedDetails = details
                            QuizCatalogResult.Success(details)
                        }
                    } catch (_: IllegalArgumentException) {
                        QuizCatalogResult.Failure(QuizCatalogError.InvalidQuizData)
                    }
                }
            }
        }
    }
}
