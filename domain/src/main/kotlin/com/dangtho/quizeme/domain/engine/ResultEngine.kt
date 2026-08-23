package com.dangtho.quizeme.domain.engine

import com.dangtho.quizeme.domain.model.PersonalityProfile
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityResult
import com.dangtho.quizeme.domain.model.ResultEngineResult
import com.dangtho.quizeme.domain.model.ResultFailure
import com.dangtho.quizeme.domain.model.ScoringResult
import java.time.Instant
import kotlin.math.abs
import kotlin.math.roundToInt

class ResultEngine {
    fun match(
        scoringResult: ScoringResult,
        profiles: List<PersonalityProfile>,
        fallbackProfileId: PersonalityProfileId,
        completedAt: Instant,
    ): ResultEngineResult {
        val dimensionIds = scoringResult.dimensionScores.map { it.dimension.id }.toSet()
        if (profiles.isEmpty() || profiles.map { it.id }.distinct().size != profiles.size) {
            return ResultEngineResult.Failure(ResultFailure.InvalidConfiguration)
        }
        val fallback = profiles.firstOrNull { it.id == fallbackProfileId && it.isFallback }
            ?: return ResultEngineResult.Failure(ResultFailure.MissingFallbackProfile)
        if (profiles.count { it.isFallback } != 1 || profiles.any { !it.isValid(dimensionIds) }) {
            return ResultEngineResult.Failure(ResultFailure.InvalidConfiguration)
        }

        val percentages = scoringResult.dimensionScores.associate {
            it.dimension.id to it.percentage
        }
        val regularMatches = profiles
            .asSequence()
            .filterNot(PersonalityProfile::isFallback)
            .filter { profile ->
                profile.matchRules.all { rule ->
                    percentages.getValue(rule.dimensionId) in
                        rule.minPercentage..rule.maxPercentage
                }
            }
            .map { profile -> profile to profile.matchScore(percentages) }
            .toList()

        val winner = regularMatches.maxWithOrNull(
            compareBy<Pair<PersonalityProfile, MatchScore>> { it.second.ratio }
                .thenBy { it.first.priority }
                .thenByDescending { it.first.id.value },
        ) ?: (fallback to fallback.matchScore(percentages))

        return ResultEngineResult.Success(
            PersonalityResult(
                quizId = scoringResult.quizId,
                profile = winner.first,
                dimensionScores = scoringResult.dimensionScores,
                matchPercentage = winner.second.percentage,
                completedAt = completedAt,
            ),
        )
    }

    private fun PersonalityProfile.isValid(dimensionIds: Set<PersonalityDimensionId>) =
        name.isNotBlank() && shortDescription.isNotBlank() && longDescription.isNotBlank() &&
            matchRules.isNotEmpty() && matchRules.all { rule ->
                rule.dimensionId in dimensionIds &&
                    rule.minPercentage in 0..100 &&
                    rule.maxPercentage in 0..100 &&
                    rule.minPercentage <= rule.maxPercentage &&
                    rule.targetPercentage in rule.minPercentage..rule.maxPercentage &&
                    rule.weight > 0
            }

    private fun PersonalityProfile.matchScore(
        percentages: Map<PersonalityDimensionId, Int>,
    ): MatchScore {
        var weightedScore = 0
        var totalWeight = 0
        matchRules.forEach { rule ->
            val actual = requireNotNull(percentages[rule.dimensionId])
            weightedScore += (100 - abs(actual - rule.targetPercentage)) * rule.weight
            totalWeight += rule.weight
        }
        return MatchScore(weightedScore, totalWeight)
    }

    private data class MatchScore(val weightedScore: Int, val totalWeight: Int) {
        val ratio: Double get() = weightedScore.toDouble() / totalWeight
        val percentage: Int get() = ratio.roundToInt().coerceIn(0, 100)
    }
}
