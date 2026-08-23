package com.dangtho.quizeme.data.local.model

import kotlinx.serialization.Serializable

@Serializable
data class QuizCatalogDto(
    val quizzes: List<QuizDto>,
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
    val questions: List<QuestionDto>,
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
)
