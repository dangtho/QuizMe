package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.data.local.ContentLoadResult
import com.dangtho.quizeme.data.local.LocalContentDataSource
import com.dangtho.quizeme.data.local.model.ContentBundleDto
import com.dangtho.quizeme.data.local.productionContent
import com.dangtho.quizeme.domain.model.ContentVersion
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizRepositoryImplTest {
    @Test
    fun validContentIsMappedAndCachedForEveryRepositoryQuery() = runBlocking {
        val source = FakeDataSource(ContentLoadResult.Success(productionContent()))
        val repository = QuizRepositoryImpl(source)
        val catalog = repository.getQuizzes()
        val detail = repository.getQuizById(QuizId("quiz.developer.001"))
        val scoring = repository.getScoringConfigurationByQuizId(QuizId("quiz.developer.001"))
        assertTrue(catalog is QuizCatalogResult.Success && catalog.value.size == 20)
        assertTrue(detail is QuizCatalogResult.Success)
        assertTrue(scoring is QuizCatalogResult.Success)
        assertEquals(ContentVersion(1, "1.1.0"), repository.getContentVersion())
        assertEquals(1, source.loadCount)
    }

    @Test
    fun unknownQuizIdReturnsTypedNotFound() = runBlocking {
        val repository = QuizRepositoryImpl(FakeDataSource(ContentLoadResult.Success(productionContent())))
        assertEquals(
            QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(QuizId("missing"))),
            repository.getQuizById(QuizId("missing")),
        )
    }

    @Test
    fun malformedAndInvalidContentAreMappedWithoutRawExceptions() = runBlocking {
        val parseRepository = QuizRepositoryImpl(FakeDataSource(ContentLoadResult.ParseError))
        val content = productionContent()
        val invalidRepository = QuizRepositoryImpl(
            FakeDataSource(ContentLoadResult.Success(content.copy(categories = content.categories + content.categories.first()))),
        )
        assertEquals(QuizCatalogResult.Failure(QuizCatalogError.ContentParseError), parseRepository.getQuizzes())
        assertEquals(QuizCatalogResult.Failure(QuizCatalogError.InvalidQuizData), invalidRepository.getQuizzes())
    }

    @Test
    fun draftContentIsValidatedButHiddenFromNormalCatalogAndLookup() = runBlocking {
        val content = productionContent()
        val quiz = content.quizzes.first().copy(status = "DRAFT")
        val manifestEntry = content.manifest.quizzes.first().copy(status = "DRAFT")
        val draftContent = content.copy(
            manifest = content.manifest.copy(quizzes = listOf(manifestEntry) + content.manifest.quizzes.drop(1)),
            quizzes = listOf(quiz) + content.quizzes.drop(1),
        )
        val repository = QuizRepositoryImpl(FakeDataSource(ContentLoadResult.Success(draftContent)))
        val visible = GetQuizzesUseCase(repository)()
        assertTrue(visible is QuizCatalogResult.Success && visible.value.none { it.id == QuizId(quiz.id) })
        assertEquals(
            QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(QuizId(quiz.id))),
            repository.getQuizById(QuizId(quiz.id)),
        )
    }

    private class FakeDataSource(private val result: ContentLoadResult<ContentBundleDto>) : LocalContentDataSource {
        var loadCount = 0
        override suspend fun load(): ContentLoadResult<ContentBundleDto> {
            loadCount += 1
            return result
        }
    }
}
