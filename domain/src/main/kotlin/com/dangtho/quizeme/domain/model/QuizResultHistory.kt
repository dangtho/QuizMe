package com.dangtho.quizeme.domain.model

import java.time.Instant

const val CURRENT_SCORING_VERSION: Int = 1

@JvmInline
value class ResultId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

data class HistoricalProfileSnapshot(
    val id: PersonalityProfileId,
    val name: String,
    val emoji: String,
    val shortDescription: String,
    val longDescription: String,
    val strengths: List<String>,
    val weaknesses: List<String>,
    val tags: Set<String>,
) {
    init {
        require(name.isNotBlank())
        require(emoji.isNotBlank())
    }
}

data class HistoricalDimensionScore(
    val dimensionId: PersonalityDimensionId,
    val name: String,
    val emoji: String,
    val rawScore: Int,
    val normalizedScore: Double,
    val percentage: Int,
) {
    init {
        require(name.isNotBlank())
        require(normalizedScore in 0.0..1.0)
        require(percentage in 0..100)
    }
}

data class QuizResultHistory(
    val resultId: ResultId,
    val quizId: QuizId,
    val quizTitle: String,
    val profile: HistoricalProfileSnapshot,
    val matchPercentage: Int,
    val dimensionScores: List<HistoricalDimensionScore>,
    val completedAt: Instant,
    val scoringVersion: Int,
) {
    init {
        require(quizTitle.isNotBlank())
        require(matchPercentage in 0..100)
        require(dimensionScores.isNotEmpty())
        require(dimensionScores.map { it.dimensionId }.distinct().size == dimensionScores.size)
        require(scoringVersion > 0)
    }
}

data class FavoriteQuiz(
    val quizId: QuizId,
    val createdAt: Instant,
)

sealed interface PersistenceOperationResult {
    data object Success : PersistenceOperationResult
    data object Failure : PersistenceOperationResult
}

sealed interface SaveQuizResultResult {
    val history: QuizResultHistory

    data class Saved(override val history: QuizResultHistory) : SaveQuizResultResult
    data class NotSaved(override val history: QuizResultHistory) : SaveQuizResultResult
}
