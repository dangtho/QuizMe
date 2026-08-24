package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.data.local.ContentLoadResult
import com.dangtho.quizeme.data.local.ContentValidator
import com.dangtho.quizeme.data.local.LocalContentDataSource
import com.dangtho.quizeme.data.local.ValidationResult
import com.dangtho.quizeme.data.mapper.toDomain
import com.dangtho.quizeme.data.mapper.toScoringConfigurations
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizScoringConfiguration
import com.dangtho.quizeme.domain.model.QuizStatus
import com.dangtho.quizeme.domain.model.ContentVersion
import com.dangtho.quizeme.domain.repository.ContentVersionProvider
import com.dangtho.quizeme.domain.repository.QuizRepository
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class QuizRepositoryImpl(
    private val localDataSource: LocalContentDataSource,
    private val validator: ContentValidator = ContentValidator(),
) : QuizRepository, ContentVersionProvider {
    private val cacheMutex = Mutex()
    private var cachedContent: CachedQuizContent? = null

    override suspend fun getContentVersion(): ContentVersion? = when (val result = loadContent()) {
        is QuizCatalogResult.Failure -> null
        is QuizCatalogResult.Success -> result.value.version
    }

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
                .firstOrNull { it.quiz.id == id && it.quiz.status != QuizStatus.Hidden }
                ?.let { QuizCatalogResult.Success(it) }
                ?: QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(id))
        }

    override suspend fun getScoringConfigurationByQuizId(
        id: QuizId,
    ): QuizCatalogResult<QuizScoringConfiguration> = when (val result = loadContent()) {
        is QuizCatalogResult.Failure -> result
        is QuizCatalogResult.Success -> result.value.configurations
            .firstOrNull { configuration ->
                configuration.quizId == id && result.value.details.any {
                    it.quiz.id == id && it.quiz.status != QuizStatus.Hidden
                }
            }
            ?.let { QuizCatalogResult.Success(it) }
            ?: QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(id))
    }

    private suspend fun loadContent(): QuizCatalogResult<CachedQuizContent> = cacheMutex.withLock {
        cachedContent?.let { return@withLock QuizCatalogResult.Success(it) }

        when (val localResult = localDataSource.load()) {
            ContentLoadResult.Unavailable ->
                QuizCatalogResult.Failure(QuizCatalogError.ContentUnavailable)

            ContentLoadResult.ParseError ->
                QuizCatalogResult.Failure(QuizCatalogError.ContentParseError)

            ContentLoadResult.Unknown ->
                QuizCatalogResult.Failure(QuizCatalogError.Unknown)

            is ContentLoadResult.Success -> {
                if (validator.validate(localResult.value) !is ValidationResult.Valid) {
                    QuizCatalogResult.Failure(QuizCatalogError.InvalidQuizData)
                } else {
                    try {
                        val orderedQuizzes = localResult.value.quizzes.sortedBy { it.displayOrder }
                        val content = CachedQuizContent(
                            details = orderedQuizzes.map { it.toDomain() },
                            configurations = localResult.value.toCatalog()
                                .copy(quizzes = orderedQuizzes)
                                .toScoringConfigurations(),
                            version = ContentVersion(
                                schemaVersion = localResult.value.manifest.schemaVersion,
                                contentVersion = localResult.value.manifest.contentVersion,
                            ),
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
        val version: ContentVersion,
    )
}
