package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizStatus
import com.dangtho.quizeme.domain.model.QuizFilter
import com.dangtho.quizeme.domain.model.QuizSort
import com.dangtho.quizeme.domain.model.QuizScoringConfiguration
import com.dangtho.quizeme.domain.model.ThumbnailKey
import com.dangtho.quizeme.domain.repository.QuizRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration.Companion.minutes
import java.time.Instant

class QuizUseCasesTest {
    private val developerQuiz = quiz(
        id = "quiz.developer.001",
        category = QuizCategory.Developer,
        title = "Bạn thuộc kiểu Developer nào?",
        tags = setOf("coding", "funny"),
    )
    private val loveQuiz = quiz(
        id = "quiz.love.001",
        category = QuizCategory.Love,
        title = "Vibe tình yêu",
        tags = setOf("love"),
    )

    @Test
    fun getQuizzes_excludesHiddenContent() = runBlocking {
        val hidden = developerQuiz.copy(
            id = QuizId("quiz.hidden.001"),
            status = QuizStatus.Hidden,
        )
        val useCase = GetQuizzesUseCase(FakeQuizRepository(listOf(developerQuiz, hidden)))

        val result = useCase()

        assertEquals(
            listOf(developerQuiz),
            (result as QuizCatalogResult.Success).value,
        )
    }

    @Test
    fun getQuizById_returnsRepositoryResult() = runBlocking {
        val expected = QuizCatalogResult.Failure(
            QuizCatalogError.QuizNotFound(QuizId("missing")),
        )
        val useCase = GetQuizByIdUseCase(FakeQuizRepository(emptyList(), expected))

        assertEquals(expected, useCase(QuizId("missing")))
    }

    @Test
    fun categoryFilter_supportsAllAndSpecificCategory() {
        val useCase = FilterQuizzesByCategoryUseCase()
        val quizzes = listOf(developerQuiz, loveQuiz)

        assertEquals(quizzes, useCase(quizzes, null))
        assertEquals(listOf(developerQuiz), useCase(quizzes, QuizCategory.Developer))
    }

    @Test
    fun search_isTrimmedCaseInsensitiveAndSearchesTags() {
        val useCase = SearchQuizzesUseCase()
        val quizzes = listOf(developerQuiz, loveQuiz)

        assertEquals(listOf(developerQuiz), useCase(quizzes, "  DEVELOPER "))
        assertEquals(listOf(developerQuiz), useCase(quizzes, "coding"))
        assertEquals(quizzes, useCase(quizzes, "   "))
        assertTrue(useCase(quizzes, "zombie").isEmpty())
    }

    @Test
    fun search_normalizesVietnameseWhitespaceAndRanksTitleBeforeTag() {
        val titleMatch = developerQuiz.copy(title = "Bạn thuộc kiểu người ăn uống nào?", popularityScore = 1)
        val tagMatch = loveQuiz.copy(tags = setOf("an uong"), popularityScore = 99)

        assertEquals("an uong", SearchNormalizer.normalize("  Ăn   uống "))
        assertEquals(listOf(titleMatch, tagMatch), SearchQuizzesUseCase()(listOf(tagMatch, titleMatch), "an uong"))
    }

    @Test
    fun search_combinesCategoryAndPopularSort() {
        val lessPopular = developerQuiz.copy(id = QuizId("developer.less"), popularityScore = 3)
        val popular = developerQuiz.copy(id = QuizId("developer.popular"), popularityScore = 9)
        val result = SearchQuizzesUseCase()(
            listOf(lessPopular, loveQuiz, popular), "", QuizFilter(QuizCategory.Developer), QuizSort.Popular,
        )
        assertEquals(listOf(popular, lessPopular), result)
    }

    @Test
    fun discoveryMetadataProducesDeterministicSections() {
        val oldPopular = developerQuiz.copy(popularityScore = 10, trendingScore = 2, createdAt = Instant.parse("2026-01-01T00:00:00Z"))
        val newTrending = loveQuiz.copy(popularityScore = 2, trendingScore = 10, createdAt = Instant.parse("2026-08-01T00:00:00Z"))
        assertEquals(oldPopular, GetPopularQuizzesUseCase()(listOf(newTrending, oldPopular)).first())
        assertEquals(newTrending, GetTrendingQuizzesUseCase()(listOf(oldPopular, newTrending)).first())
        assertEquals(newTrending, GetNewQuizzesUseCase()(listOf(oldPopular, newTrending)).first())
    }

    private class FakeQuizRepository(
        private val quizzes: List<Quiz>,
        private val detailResult: QuizCatalogResult<QuizDetail> = QuizCatalogResult.Failure(
            QuizCatalogError.Unknown,
        ),
    ) : QuizRepository {
        override suspend fun getQuizzes(): QuizCatalogResult<List<Quiz>> =
            QuizCatalogResult.Success(quizzes)

        override suspend fun getQuizById(id: QuizId): QuizCatalogResult<QuizDetail> = detailResult

        override suspend fun getScoringConfigurationByQuizId(
            id: QuizId,
        ): QuizCatalogResult<QuizScoringConfiguration> = QuizCatalogResult.Failure(
            QuizCatalogError.Unknown,
        )
    }
}

private fun quiz(
    id: String,
    category: QuizCategory,
    title: String,
    tags: Set<String>,
): Quiz = Quiz(
    id = QuizId(id),
    title = title,
    description = "Mô tả vui",
    category = category,
    thumbnailKey = ThumbnailKey(category.name.lowercase()),
    questionCount = 5,
    estimatedTime = 2.minutes,
    tags = tags,
    status = QuizStatus.Published,
)
