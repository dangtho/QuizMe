package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizFilter
import com.dangtho.quizeme.domain.model.QuizSort
import java.text.Normalizer

object SearchNormalizer {
    private val whitespace = Regex("\\s+")
    private val combiningMark = Regex("\\p{M}+")

    fun normalize(value: String): String {
        val collapsed = value.trim().lowercase().replace(whitespace, " ")
        return Normalizer.normalize(collapsed.replace('đ', 'd'), Normalizer.Form.NFD)
            .replace(combiningMark, "")
    }
}

class SearchQuizzesUseCase {
    operator fun invoke(
        quizzes: List<Quiz>,
        query: String,
        filter: QuizFilter = QuizFilter(),
        sort: QuizSort = QuizSort.Relevance,
    ): List<Quiz> {
        val normalizedQuery = SearchNormalizer.normalize(query)
        val matches = quizzes.asSequence()
            .filter { filter.category == null || it.category == filter.category }
            .filter { filter.maximumDuration == null || it.estimatedTime <= filter.maximumDuration }
            .mapNotNull { quiz ->
                val rank = matchRank(quiz, normalizedQuery) ?: return@mapNotNull null
                RankedQuiz(quiz, rank)
            }.toList()
        val comparator = when (sort) {
            QuizSort.Relevance -> compareBy<RankedQuiz> { it.rank }
                .thenByDescending { it.quiz.popularityScore }.thenBy { it.quiz.id.value }
            QuizSort.Popular -> compareByDescending<RankedQuiz> { it.quiz.popularityScore }
                .thenBy { it.rank }.thenBy { it.quiz.id.value }
            QuizSort.Newest -> compareByDescending<RankedQuiz> { it.quiz.createdAt }
                .thenBy { it.rank }.thenBy { it.quiz.id.value }
            QuizSort.Alphabetical -> compareBy<RankedQuiz> { SearchNormalizer.normalize(it.quiz.title) }
                .thenBy { it.quiz.id.value }
        }
        return matches.sortedWith(comparator).map(RankedQuiz::quiz)
    }

    private fun matchRank(quiz: Quiz, query: String): Int? {
        if (query.isEmpty()) return 0
        val title = SearchNormalizer.normalize(quiz.title)
        val tags = quiz.tags.map(SearchNormalizer::normalize)
        return when {
            title == query -> 0
            title.startsWith(query) -> 1
            title.contains(query) -> 2
            tags.any { it == query || it.contains(query) } -> 3
            SearchNormalizer.normalize(quiz.category.name).contains(query) -> 4
            SearchNormalizer.normalize(quiz.description).contains(query) -> 5
            else -> null
        }
    }

    private data class RankedQuiz(val quiz: Quiz, val rank: Int)
}
