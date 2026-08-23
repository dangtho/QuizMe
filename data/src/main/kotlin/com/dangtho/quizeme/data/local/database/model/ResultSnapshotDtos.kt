package com.dangtho.quizeme.data.local.database.model

import kotlinx.serialization.Serializable

@Serializable
data class HistoricalProfileSnapshotDto(
    val name: String,
    val emoji: String,
    val shortDescription: String,
    val longDescription: String,
    val strengths: List<String>,
    val weaknesses: List<String>,
    val tags: Set<String>,
)

@Serializable
data class HistoricalDimensionScoreDto(
    val dimensionId: String,
    val name: String,
    val emoji: String,
    val rawScore: Int,
    val normalizedScore: Double,
    val percentage: Int,
)
