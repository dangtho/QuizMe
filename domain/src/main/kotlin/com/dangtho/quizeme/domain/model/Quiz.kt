package com.dangtho.quizeme.domain.model

import kotlin.time.Duration
import java.time.Instant

@JvmInline
value class QuizId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

@JvmInline
value class QuestionId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

@JvmInline
value class OptionId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

@JvmInline
value class ThumbnailKey(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

enum class QuizCategory {
    Personality,
    Love,
    Lifestyle,
    Food,
    Developer,
    Anime,
    Survival,
    Money,
    Social,
    Funny,
}

enum class QuizStatus {
    Featured,
    Published,
    Hidden,
}

data class Quiz(
    val id: QuizId,
    val title: String,
    val description: String,
    val category: QuizCategory,
    val thumbnailKey: ThumbnailKey,
    val questionCount: Int,
    val estimatedTime: Duration,
    val tags: Set<String>,
    val status: QuizStatus,
    val popularityScore: Int = 0,
    val trendingScore: Int = 0,
    val createdAt: Instant = Instant.EPOCH,
)

enum class QuizSort { Relevance, Popular, Newest, Alphabetical }

data class QuizFilter(
    val category: QuizCategory? = null,
    val maximumDuration: Duration? = null,
)

data class Question(
    val id: QuestionId,
    val quizId: QuizId,
    val text: String,
    val order: Int,
    val options: List<Option>,
)

data class Option(
    val id: OptionId,
    val questionId: QuestionId,
    val text: String,
)

data class QuizDetail(
    val quiz: Quiz,
    val questions: List<Question>,
)
