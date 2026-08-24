package com.dangtho.quizeme.data.local

import com.dangtho.quizeme.data.local.model.ContentBundleDto
import com.dangtho.quizeme.data.mapper.toDomain
import com.dangtho.quizeme.data.repository.QuizRepositoryImpl
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.usecase.SearchQuizzesUseCase
import kotlin.system.measureNanoTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentPerformanceTest {
    @Test
    fun expandedCatalogLoadLookupAndSearchSmokeMeasurement() = runBlocking {
        lateinit var content: ContentBundleDto
        val loadNanos = measureNanoTime {
            val loaded = ManifestContentLoader(
                ClasspathContentReader(),
                ioDispatcher = Dispatchers.Unconfined,
            ).load()
            require(loaded is ContentLoadResult.Success)
            content = loaded.value
        }
        val validationNanos = measureNanoTime {
            assertEquals(ValidationResult.Valid, ContentValidator().validate(content))
        }
        val source = object : LocalContentDataSource {
            override suspend fun load() = ContentLoadResult.Success(content)
        }
        val repository = QuizRepositoryImpl(source)
        val firstRepositoryLoadNanos = measureNanoTime {
            assertTrue(repository.getQuizzes() is QuizCatalogResult.Success)
        }
        val lookupNanos = measureNanoTime {
            repeat(1_000) { repository.getQuizById(QuizId("quiz.anime.001")) }
        }
        val quizzes = content.quizzes.map { it.toDomain().quiz }
        val search = SearchQuizzesUseCase()
        val searchNanos = measureNanoTime {
            repeat(1_000) { assertTrue(search(quizzes, "anime").isNotEmpty()) }
        }

        println(
            "content-performance loadMs=${loadNanos.ms()} validateMs=${validationNanos.ms()} " +
                "firstRepositoryMs=${firstRepositoryLoadNanos.ms()} " +
                "cachedLookupAverageUs=${lookupNanos / 1_000.0 / 1_000.0} " +
                "searchAverageUs=${searchNanos / 1_000.0 / 1_000.0}",
        )
    }

    private fun Long.ms() = this / 1_000_000.0
}
