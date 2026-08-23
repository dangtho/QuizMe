package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.data.local.LocalQuizContentResult
import com.dangtho.quizeme.data.local.QuizContentValidator
import com.dangtho.quizeme.data.local.QuizLocalDataSource
import com.dangtho.quizeme.data.mapper.toDomain
import com.dangtho.quizeme.data.mapper.toScoringConfigurations
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizScoringConfiguration
import com.dangtho.quizeme.domain.repository.QuizRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class QuizRepositoryImpl(
    private val localDataSource: QuizLocalDataSource,
    private val validator: QuizContentValidator = QuizContentValidator(),
) : QuizRepository {
    private val cacheMutex = Mutex()
    private var cachedContent: CachedQuizContent? = null

    override suspend fun getQuizzes(): QuizCatalogResult<List<Quiz>> =
        when (val result = loadContent()) {
            is QuizCatalogResult.Failure -> result
            is QuizCatalogResult.Success -> QuizCatalogResult.Success(
                result.value.details.map(QuizDetail::quiz),
            )
        }

    override suspend fun getQuizById(id: QuizId): QuizCatalogResult<QuizDetail> =
        when (val result = loadContent()) {
            is QuizCatalogResult.Failure -> result
            is QuizCatalogResult.Success -> result.value.details
                .firstOrNull { it.quiz.id == id }
                ?.let { QuizCatalogResult.Success(it) }
                ?: QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(id))
        }

    override suspend fun getScoringConfigurationByQuizId(
        id: QuizId,
    ): QuizCatalogResult<QuizScoringConfiguration> = when (val result = loadContent()) {
        is QuizCatalogResult.Failure -> result
        is QuizCatalogResult.Success -> result.value.configurations
            .firstOrNull { it.quizId == id }
            ?.let { QuizCatalogResult.Success(it) }
            ?: QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(id))
    }

    private suspend fun loadContent(): QuizCatalogResult<CachedQuizContent> = cacheMutex.withLock {
        cachedContent?.let { return@withLock QuizCatalogResult.Success(it) }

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
                        val content = CachedQuizContent(
                            details = localResult.value.quizzes.map { it.toDomain() },
                            configurations = localResult.value.toScoringConfigurations(),
                        )
                        cachedContent = content
                        QuizCatalogResult.Success(content)
                    } catch (_: IllegalArgumentException) {
                        QuizCatalogResult.Failure(QuizCatalogError.InvalidQuizData)
                    }
                }
            }
        }
    }

    private data class CachedQuizContent(
        val details: List<QuizDetail>,
        val configurations: List<QuizScoringConfiguration>,
    )
}
