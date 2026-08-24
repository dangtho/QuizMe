package com.dangtho.quizeme.domain.engine

import com.dangtho.quizeme.domain.model.DiscoveryContext
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizStatus
import com.dangtho.quizeme.domain.model.RecommendationSource
import com.dangtho.quizeme.domain.model.ThumbnailKey
import com.dangtho.quizeme.domain.model.UserDiscoverySignal
import java.time.Instant
import kotlin.system.measureTimeMillis
import kotlin.time.Duration.Companion.minutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendationEngineTest {
    private val now = Instant.parse("2026-08-24T00:00:00Z")
    private val engine = RecommendationEngine()

    @Test
    fun newUser_getsDeterministicDiverseFallback() {
        val quizzes = catalog()
        val first = engine.recommend(quizzes, emptyList(), now, 5)
        val second = engine.recommend(quizzes.reversed(), emptyList(), now, 5)

        assertEquals(first, second)
        assertEquals(5, first.map { it.quizId }.distinct().size)
        assertTrue(first.all { it.source == RecommendationSource.EXPLORATION })
        assertTrue(first.map { quizzes.quiz(it.quizId).category }.distinct().size >= 3)
    }

    @Test
    fun favoriteCategory_ranksRelatedQuizFirst() {
        val quizzes = catalog()
        val signals = listOf(signal("developer.1", QuizCategory.Developer, favorite = true))

        val result = engine.recommend(quizzes, signals + signal("social.1", QuizCategory.Social, completed = 1), now, 4)

        assertEquals(QuizCategory.Developer, quizzes.quiz(result.first().quizId).category)
    }

    @Test
    fun completedCategory_isStrongerThanOpening() {
        val affinities = engine.categoryAffinity(
            listOf(
                signal("developer.1", QuizCategory.Developer, completed = 1),
                signal("love.1", QuizCategory.Love, opened = 1),
            ),
            now,
        )
        assertTrue(requireNotNull(affinities[QuizCategory.Developer]) > requireNotNull(affinities[QuizCategory.Love]))
    }

    @Test
    fun recentInteraction_outweighsOldInteraction() {
        val recent = signal("developer.1", QuizCategory.Developer, completed = 1, at = now.minusSeconds(86_400))
        val old = signal("love.1", QuizCategory.Love, completed = 1, at = now.minusSeconds(120L * 86_400))
        val affinity = engine.categoryAffinity(listOf(recent, old), now)
        assertTrue(requireNotNull(affinity[QuizCategory.Developer]) > requireNotNull(affinity[QuizCategory.Love]))
    }

    @Test
    fun repeatedOpens_areCappedAndDoNotBeatFavorite() {
        val affinity = engine.categoryAffinity(
            listOf(
                signal("developer.1", QuizCategory.Developer, opened = 100),
                signal("love.1", QuizCategory.Love, favorite = true),
            ), now,
        )
        assertTrue(requireNotNull(affinity[QuizCategory.Love]) > requireNotNull(affinity[QuizCategory.Developer]))
    }

    @Test
    fun multipleCategories_areDiversified() {
        val quizzes = (1..10).map { quiz("developer.$it", QuizCategory.Developer, trending = 100 - it) } +
            listOf(quiz("love.1", QuizCategory.Love), quiz("anime.1", QuizCategory.Anime))
        val signals = listOf(
            signal("developer.1", QuizCategory.Developer, favorite = true, completed = 2),
            signal("love.1", QuizCategory.Love, opened = 1),
        )
        val result = engine.recommend(quizzes, signals, now, 5)
        assertTrue(result.map { quizzes.quiz(it.quizId).category }.distinct().size >= 2)
    }

    @Test
    fun archivedAndMissingSignals_areIgnored() {
        val hidden = quiz("hidden", QuizCategory.Developer).copy(status = QuizStatus.Hidden)
        val quizzes = catalog() + hidden
        val signals = listOf(
            signal("missing", QuizCategory.Developer, favorite = true),
            signal("social.1", QuizCategory.Social, completed = 1),
        )
        val result = engine.recommend(quizzes, signals, now, 20)
        assertFalse(result.any { it.quizId == hidden.id || it.quizId.value == "missing" })
    }

    @Test
    fun completedQuiz_isPenalizedRatherThanDominating() {
        val quizzes = catalog()
        val signals = listOf(
            signal("developer.1", QuizCategory.Developer, favorite = true, completed = 2),
            signal("social.1", QuizCategory.Social, opened = 1),
        )
        val result = engine.recommend(quizzes, signals, now, 5)
        assertTrue(result.indexOfFirst { it.quizId.value == "developer.1" } > 0 || result.none { it.quizId.value == "developer.1" })
    }

    @Test
    fun similarQuiz_usesCategoryAndSharedTagsAndExcludesCurrent() {
        val current = quiz("developer.current", QuizCategory.Developer, tags = setOf("coding", "career"))
        val sameTags = quiz("developer.tags", QuizCategory.Developer, tags = setOf("coding"))
        val other = quiz("love.other", QuizCategory.Love, tags = setOf("romance"))
        val result = engine.similar(current, listOf(other, current, sameTags), 3)
        assertEquals(listOf(sameTags.id), result.map { it.quizId })
    }

    @Test
    fun recommendations_haveNoDuplicatesAndReserveExploration() {
        val quizzes = catalog()
        val signals = listOf(
            signal("developer.1", QuizCategory.Developer, favorite = true),
            signal("developer.2", QuizCategory.Developer, completed = 1),
        )
        val result = engine.recommend(quizzes, signals, now, 5, DiscoveryContext.HOME)
        assertEquals(result.size, result.map { it.quizId }.distinct().size)
        assertTrue(result.any { it.source == RecommendationSource.EXPLORATION })
    }

    @Test
    fun emptyContent_returnsEmpty() {
        assertTrue(engine.recommend(emptyList(), emptyList(), now).isEmpty())
        assertTrue(engine.trending(emptyList(), emptyList(), now).isEmpty())
    }

    @Test
    fun oneHundredQuizzes_remainsLightweight() {
        val quizzes = (1..100).map { index ->
            quiz("quiz.$index", QuizCategory.entries[index % QuizCategory.entries.size], trending = index)
        }
        val signals = quizzes.take(20).mapIndexed { index, quiz ->
            signal(quiz.id.value, quiz.category, completed = index % 3, opened = 1)
        }
        val elapsed = measureTimeMillis { repeat(100) { engine.recommend(quizzes, signals, now, 6) } }
        assertTrue("100 recommendation runs took ${elapsed}ms", elapsed < 2_000)
    }

    private fun catalog() = listOf(
        quiz("developer.1", QuizCategory.Developer, setOf("coding", "career"), 90),
        quiz("developer.2", QuizCategory.Developer, setOf("coding"), 80),
        quiz("love.1", QuizCategory.Love, setOf("love"), 75),
        quiz("anime.1", QuizCategory.Anime, setOf("fun"), 70),
        quiz("social.1", QuizCategory.Social, setOf("social"), 65),
        quiz("food.1", QuizCategory.Food, setOf("food"), 60),
        quiz("money.1", QuizCategory.Money, setOf("money"), 55),
    )

    private fun quiz(
        id: String,
        category: QuizCategory,
        tags: Set<String> = setOf(category.name.lowercase()),
        trending: Int = 50,
    ) = Quiz(
        QuizId(id), id, "Fun", category, ThumbnailKey("cover"), 10, 3.minutes, tags,
        QuizStatus.Published, popularityScore = trending, trendingScore = trending,
        createdAt = now.minusSeconds((id.hashCode().toLong() and 15) * 86_400),
    )

    private fun signal(
        id: String,
        category: QuizCategory,
        opened: Int = 0,
        completed: Int = 0,
        favorite: Boolean = false,
        at: Instant = now,
    ) = UserDiscoverySignal(
        QuizId(id), category, opened, completed, favorite,
        lastOpenedAt = at.takeIf { opened > 0 },
        lastCompletedAt = at.takeIf { completed > 0 },
        favoriteChangedAt = at.takeIf { favorite },
    )

    private fun List<Quiz>.quiz(id: QuizId) = first { it.id == id }
}
