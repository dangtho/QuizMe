package com.dangtho.quizeme.domain.model

/** Source-independent metadata used to list a quiz. */
data class QuizSummary(
    val id: String,
    val title: String,
    val description: String,
    val thumbnailUri: String,
    val questionCount: Int,
    val estimatedMinutes: Int,
)
