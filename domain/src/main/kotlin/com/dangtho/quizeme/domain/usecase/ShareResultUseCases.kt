package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.model.ShareCardData
import com.dangtho.quizeme.domain.model.ShareDimensionScore
import com.dangtho.quizeme.domain.repository.QuizResultRepository
import com.dangtho.quizeme.domain.repository.TransientShareResultRepository
import kotlinx.coroutines.flow.first
import java.util.concurrent.CancellationException

fun interface ShareLinkProvider {
    fun getShareUrl(quizId: QuizId): String?
}

data class ShareCardCopy(
    val branding: String,
    val callToAction: String?,
)

class ShareCardDataMapper(
    private val copy: ShareCardCopy,
    private val linkProvider: ShareLinkProvider,
) {
    fun map(result: QuizResultHistory): ShareCardData = ShareCardData(
        resultId = result.resultId,
        quizId = result.quizId,
        quizTitle = result.quizTitle,
        profileId = result.profile.id,
        profileName = result.profile.name,
        profileEmoji = result.profile.emoji.trim().takeIf(String::isNotEmpty),
        matchPercentage = result.matchPercentage,
        dimensionScores = result.dimensionScores.map { score ->
            ShareDimensionScore(
                dimensionId = score.dimensionId,
                name = score.name,
                emoji = score.emoji.trim().takeIf(String::isNotEmpty),
                percentage = score.percentage,
            )
        },
        description = result.profile.shortDescription.trim().takeIf(String::isNotEmpty)
            ?: result.profile.longDescription.trim().takeIf(String::isNotEmpty),
        branding = copy.branding,
        callToAction = copy.callToAction?.trim()?.takeIf(String::isNotEmpty),
        shareUrl = linkProvider.getShareUrl(result.quizId)?.trim()?.takeIf(String::isNotEmpty),
    )
}

data class ShareTextTemplate(
    val introTemplate: String,
    val matchTemplate: String,
    val callToAction: String,
    val fallbackEmoji: String,
)

class ShareTextGenerator(private val template: ShareTextTemplate) {
    fun generate(data: ShareCardData): String = buildList {
        add(
            template.introTemplate
                .replace("{emoji}", data.profileEmoji ?: template.fallbackEmoji)
                .replace("{quizTitle}", data.quizTitle),
        )
        add(data.profileName)
        add(template.matchTemplate.replace("{matchPercentage}", data.matchPercentage.toString()))
        add(template.callToAction)
        data.shareUrl?.let(::add)
    }.joinToString(separator = "\n\n")
}

class CacheTransientShareResultUseCase(
    private val repository: TransientShareResultRepository,
) {
    suspend operator fun invoke(result: QuizResultHistory) = repository.put(result)
}

class GetShareableResultByIdUseCase(
    private val resultRepository: QuizResultRepository,
    private val transientRepository: TransientShareResultRepository,
) {
    suspend operator fun invoke(resultId: ResultId): QuizResultHistory? {
        val persisted = try {
            resultRepository.getResult(resultId).first()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        }
        return persisted ?: transientRepository.get(resultId)
    }
}
