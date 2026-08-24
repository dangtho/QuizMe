package com.dangtho.quizeme.presentation.share

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.domain.model.ShareCardData

const val MAX_SHARE_DIMENSIONS: Int = 5

@Immutable
data class ShareDimensionUiModel(
    val label: String,
    val formattedPercentage: String,
    val percentage: Int,
)

@Immutable
data class ShareCardUiModel(
    val quizTitle: String,
    val profileName: String,
    val profileEmoji: String,
    val formattedMatchPercentage: String,
    val dimensions: List<ShareDimensionUiModel>,
    val description: String?,
    val branding: String,
    val callToAction: String?,
    val shareUrl: String?,
)

class ShareCardUiModelMapper(
    private val fallbackEmoji: String,
    private val matchTemplate: String,
    private val percentageTemplate: String,
    private val maximumDimensions: Int = MAX_SHARE_DIMENSIONS,
) {
    init {
        require(maximumDimensions > 0)
    }

    fun map(data: ShareCardData): ShareCardUiModel {
        val dimensions = data.dimensionScores.withIndex()
            .sortedWith(compareByDescending<IndexedValue<com.dangtho.quizeme.domain.model.ShareDimensionScore>> {
                it.value.percentage
            }.thenBy { it.index })
            .take(maximumDimensions)
            .map { indexed ->
                val score = indexed.value
                ShareDimensionUiModel(
                    label = listOfNotNull(score.emoji, score.name).joinToString(" "),
                    formattedPercentage = percentageTemplate.replace(
                        "{percentage}",
                        score.percentage.toString(),
                    ),
                    percentage = score.percentage,
                )
            }
        return ShareCardUiModel(
            quizTitle = data.quizTitle,
            profileName = data.profileName,
            profileEmoji = data.profileEmoji ?: fallbackEmoji,
            formattedMatchPercentage = matchTemplate.replace(
                "{matchPercentage}",
                data.matchPercentage.toString(),
            ),
            dimensions = dimensions,
            description = data.description,
            branding = data.branding,
            callToAction = data.callToAction,
            shareUrl = data.shareUrl,
        )
    }
}
