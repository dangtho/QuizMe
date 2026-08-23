package com.dangtho.quizeme.data.local.model

import kotlinx.serialization.Serializable

@Serializable
data class QuizCatalogDto(
    val quizzes: List<QuizDto>,
    val profileSets: List<ProfileSetDto> = emptyList(),
)

@Serializable
data class ProfileSetDto(
    val id: String,
    val dimensions: List<DimensionDefinitionDto>,
    val profiles: List<PersonalityProfileDto>,
    val fallbackProfileId: String,
)

@Serializable
data class DimensionDefinitionDto(
    val id: String,
    val name: String,
    val emoji: String,
)

@Serializable
data class PersonalityProfileDto(
    val id: String,
    val name: String,
    val emoji: String,
    val shortDescription: String,
    val longDescription: String,
    val strengths: List<String>,
    val weaknesses: List<String>,
    val tags: List<String>,
    val matchRules: List<ProfileMatchRuleDto>,
    val priority: Int,
    val isFallback: Boolean = false,
)

@Serializable
data class ProfileMatchRuleDto(
    val dimension: String,
    val minPercentage: Int,
    val maxPercentage: Int,
    val targetPercentage: Int,
    val weight: Int,
)

@Serializable
data class QuizDto(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val thumbnailKey: String,
    val estimatedTimeSeconds: Int,
    val tags: List<String>,
    val status: String,
    val popularityScore: Int = 0,
    val trendingScore: Int = 0,
    val createdAt: String = "1970-01-01T00:00:00Z",
    val scoring: QuizScoringDto = QuizScoringDto(),
    val questions: List<QuestionDto>,
)

@Serializable
data class QuizScoringDto(
    val profileSetId: String = "",
    val dimensionRanges: List<DimensionRangeDto> = emptyList(),
)

@Serializable
data class DimensionRangeDto(
    val dimension: String,
    val minScore: Int,
    val maxScore: Int,
)

@Serializable
data class QuestionDto(
    val id: String,
    val text: String,
    val order: Int,
    val options: List<OptionDto>,
)

@Serializable
data class OptionDto(
    val id: String,
    val text: String,
    val scores: List<ScoreContributionDto> = emptyList(),
)

@Serializable
data class ScoreContributionDto(
    val dimension: String,
    val points: Int,
)
