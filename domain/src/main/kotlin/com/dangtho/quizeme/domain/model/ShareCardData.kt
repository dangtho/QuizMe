package com.dangtho.quizeme.domain.model

data class ShareDimensionScore(
    val dimensionId: PersonalityDimensionId,
    val name: String,
    val emoji: String?,
    val percentage: Int,
) {
    init {
        require(name.isNotBlank())
        require(percentage in 0..100)
    }
}

data class ShareCardData(
    val resultId: ResultId,
    val quizId: QuizId,
    val quizTitle: String,
    val profileId: PersonalityProfileId,
    val profileName: String,
    val profileEmoji: String?,
    val matchPercentage: Int,
    val dimensionScores: List<ShareDimensionScore>,
    val description: String?,
    val branding: String,
    val callToAction: String?,
    val shareUrl: String?,
) {
    init {
        require(quizTitle.isNotBlank())
        require(profileName.isNotBlank())
        require(matchPercentage in 0..100)
        require(dimensionScores.isNotEmpty())
        require(dimensionScores.map { it.dimensionId }.distinct().size == dimensionScores.size)
        require(branding.isNotBlank())
    }
}
