package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.data.local.LocalQuizContentResult
import com.dangtho.quizeme.data.local.QuizLocalDataSource
import com.dangtho.quizeme.data.local.VALID_JSON
import com.dangtho.quizeme.data.local.model.QuizCatalogDto
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizId
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizRepositoryImplTest {
    @Test
    fun validCatalog_isMappedAndCached() = runBlocking {
        val source = FakeDataSource(LocalQuizContentResult.Success(validCatalog()))
        val repository = QuizRepositoryImpl(source)

        val catalog = repository.getQuizzes()
        val detail = repository.getQuizById(QuizId("quiz.developer.001"))
        val scoring = repository.getScoringConfigurationByQuizId(QuizId("quiz.developer.001"))

        assertTrue(catalog is QuizCatalogResult.Success)
        assertTrue(detail is QuizCatalogResult.Success)
        assertTrue(scoring is QuizCatalogResult.Success)
        assertEquals(1, source.loadCount)
    }

    @Test
    fun unknownQuizId_returnsTypedNotFound() = runBlocking {
        val repository = QuizRepositoryImpl(
            FakeDataSource(LocalQuizContentResult.Success(validCatalog())),
        )

        val result = repository.getQuizById(QuizId("missing"))

        assertEquals(
            QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(QuizId("missing"))),
            result,
        )
    }

    @Test
    fun malformedAndInvalidContent_areMappedWithoutRawExceptions() = runBlocking {
        val parseRepository = QuizRepositoryImpl(FakeDataSource(LocalQuizContentResult.ParseError))
        val invalidCatalog = validCatalog().let { catalog ->
            catalog.copy(quizzes = listOf(catalog.quizzes.single().copy(category = "UNKNOWN")))
        }
        val invalidRepository = QuizRepositoryImpl(
            FakeDataSource(LocalQuizContentResult.Success(invalidCatalog)),
        )

        assertEquals(
            QuizCatalogResult.Failure(QuizCatalogError.ContentParseError),
            parseRepository.getQuizzes(),
        )
        assertEquals(
            QuizCatalogResult.Failure(QuizCatalogError.InvalidQuizData),
            invalidRepository.getQuizzes(),
        )
    }

    private fun validCatalog(): QuizCatalogDto = Json.decodeFromString(VALID_JSON)

    private class FakeDataSource(
        private val result: LocalQuizContentResult<QuizCatalogDto>,
    ) : QuizLocalDataSource {
        var loadCount = 0

        override suspend fun loadCatalog(): LocalQuizContentResult<QuizCatalogDto> {
            loadCount += 1
            return result
        }
    }
}
