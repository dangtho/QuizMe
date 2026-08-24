package com.dangtho.quizeme.presentation.share

import com.dangtho.quizeme.domain.model.ShareCardData

data class GeneratedShareCard(
    val contentUri: String,
    val mimeType: String,
    val widthPixels: Int,
    val heightPixels: Int,
)

sealed interface ShareCardGenerationResult {
    data class Success(val card: GeneratedShareCard) : ShareCardGenerationResult
    data object Failure : ShareCardGenerationResult
}

fun interface ShareCardGenerator {
    suspend fun generate(data: ShareCardData): ShareCardGenerationResult
}

fun interface ShareCardSharer {
    suspend fun share(card: GeneratedShareCard, text: String): ShareActionResult
}

fun interface ShareCardSaver {
    suspend fun save(card: GeneratedShareCard): ShareActionResult
}

enum class ShareActionResult { Success, Failure }
