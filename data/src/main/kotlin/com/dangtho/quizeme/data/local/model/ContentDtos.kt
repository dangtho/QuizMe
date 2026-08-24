package com.dangtho.quizeme.data.local.model

import kotlinx.serialization.Serializable

@Serializable
data class ContentManifestDto(
    val schemaVersion: Int,
    val contentVersion: String,
    val locale: String,
    val categoriesFile: String,
    val profileSetsFile: String,
    val quizzes: List<QuizManifestEntryDto>,
)

@Serializable
data class QuizManifestEntryDto(
    val id: String,
    val file: String,
    val version: String,
    val status: String,
)

@Serializable
data class CategoriesDocumentDto(
    val categories: List<CategoryDto>,
)

@Serializable
data class ProfileSetsDocumentDto(
    val profileSets: List<ProfileSetDto>,
)

data class ContentBundleDto(
    val manifest: ContentManifestDto,
    val categories: List<CategoryDto>,
    val profileSets: List<ProfileSetDto>,
    val quizzes: List<QuizDto>,
) {
    fun toCatalog(): QuizCatalogDto = QuizCatalogDto(
        quizzes = quizzes,
        profileSets = profileSets,
        categories = categories,
        schemaVersion = manifest.schemaVersion,
        contentVersion = manifest.contentVersion,
    )
}
