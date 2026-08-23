package com.dangtho.quizeme.domain.model

import java.time.Instant

@JvmInline
value class PersonalityDimensionId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

@JvmInline
value class PersonalityProfileId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

data class PersonalityDimension(
    val id: PersonalityDimensionId,
    val name: String,
    val emoji: String,
    val minScore: Int,
    val maxScore: Int,
)

data class ScoreContribution(
    val dimensionId: PersonalityDimensionId,
    val points: Int,
)

data class ScoringRule(
    val questionId: QuestionId,
    val optionId: OptionId,
    val contributions: List<ScoreContribution>,
)

data class ProfileMatchRule(
    val dimensionId: PersonalityDimensionId,
    val minPercentage: Int,
    val maxPercentage: Int,
    val targetPercentage: Int,
    val weight: Int,
)

data class PersonalityProfile(
    val id: PersonalityProfileId,
    val name: String,
    val emoji: String,
    val shortDescription: String,
    val longDescription: String,
    val strengths: List<String>,
    val weaknesses: List<String>,
    val tags: Set<String>,
    val matchRules: List<ProfileMatchRule>,
    val priority: Int,
    val isFallback: Boolean,
)

data class QuizScoringConfiguration(
    val quizId: QuizId,
    val dimensions: List<PersonalityDimension>,
    val scoringRules: List<ScoringRule>,
    val profiles: List<PersonalityProfile>,
    val fallbackProfileId: PersonalityProfileId,
)

data class DimensionScore(
    val dimension: PersonalityDimension,
    val rawScore: Int,
    val normalizedScore: Double,
    val percentage: Int,
)

data class ScoringResult(
    val quizId: QuizId,
    val dimensionScores: List<DimensionScore>,
)

data class PersonalityResult(
    val quizId: QuizId,
    val profile: PersonalityProfile,
    val dimensionScores: List<DimensionScore>,
    val matchPercentage: Int,
    val completedAt: Instant,
)

sealed interface ScoringEngineResult {
    data class Success(val value: ScoringResult) : ScoringEngineResult
    data class Failure(val reason: ScoringFailure) : ScoringEngineResult
}

enum class ScoringFailure {
    QuizMismatch,
    EmptyAnswers,
    IncompleteAnswers,
    DuplicateAnswer,
    InvalidQuestion,
    InvalidOption,
    MissingScoringRule,
    InvalidConfiguration,
}

sealed interface ResultEngineResult {
    data class Success(val value: PersonalityResult) : ResultEngineResult
    data class Failure(val reason: ResultFailure) : ResultEngineResult
}

enum class ResultFailure {
    InvalidConfiguration,
    MissingFallbackProfile,
}

sealed interface PersonalityResultGenerationResult {
    data class Success(val value: PersonalityResult) : PersonalityResultGenerationResult
    data class Failure(val reason: PersonalityResultGenerationFailure) :
        PersonalityResultGenerationResult
}

enum class PersonalityResultGenerationFailure {
    QuizNotFound,
    ContentUnavailable,
    InvalidContent,
    ScoringFailed,
    ResultMatchingFailed,
    Unknown,
}
