package com.dangtho.quizeme.domain.engine

import com.dangtho.quizeme.domain.model.*
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class ResultEngineTest {
    private val engine = ResultEngine()
    private val dimensionId = PersonalityDimensionId("SOCIAL")
    private val completedAt = Instant.parse("2026-08-23T00:00:00Z")

    @Test
    fun exactThreshold_matchesProfile() {
        val result = match(50, listOf(profile("regular", 50, 100, 80), fallback()))
        assertEquals("regular", result.profile.id.value)
    }

    @Test
    fun justAboveThreshold_matchesProfile() {
        val result = match(51, listOf(profile("regular", 50, 100, 80), fallback()))
        assertEquals("regular", result.profile.id.value)
    }

    @Test
    fun belowThreshold_usesFallback() {
        val result = match(49, listOf(profile("regular", 50, 100, 80), fallback()))
        assertEquals("fallback", result.profile.id.value)
    }

    @Test
    fun higherWeightedClosenessWins() {
        val result = match(
            80,
            listOf(profile("near", 0, 100, 80), profile("far", 0, 100, 20), fallback()),
        )
        assertEquals("near", result.profile.id.value)
        assertEquals(100, result.matchPercentage)
    }

    @Test
    fun tie_isResolvedByPriorityThenStableId() {
        val priorityWinner = match(
            50,
            listOf(profile("low", 0, 100, 50, priority = 1), profile("high", 0, 100, 50, priority = 2), fallback()),
        )
        assertEquals("high", priorityWinner.profile.id.value)

        val idWinner = match(
            50,
            listOf(profile("zeta", 0, 100, 50), profile("alpha", 0, 100, 50), fallback()),
        )
        assertEquals("alpha", idWinner.profile.id.value)
    }

    @Test
    fun sameInput_isDeterministic() {
        val profiles = listOf(profile("regular", 0, 100, 75), fallback())
        assertEquals(match(72, profiles), match(72, profiles))
    }

    @Test
    fun missingFallback_isRejected() {
        val result = engine.match(scoring(50), listOf(profile("regular", 0, 100, 50)), PersonalityProfileId("missing"), completedAt)
        assertEquals(ResultFailure.MissingFallbackProfile, (result as ResultEngineResult.Failure).reason)
    }

    private fun match(percentage: Int, profiles: List<PersonalityProfile>) =
        (engine.match(scoring(percentage), profiles, PersonalityProfileId("fallback"), completedAt) as ResultEngineResult.Success).value

    private fun scoring(percentage: Int) = ScoringResult(
        QuizId("quiz.test"),
        listOf(
            DimensionScore(
                PersonalityDimension(dimensionId, "Social", "📱", 0, 100),
                percentage,
                percentage / 100.0,
                percentage,
            ),
        ),
    )

    private fun fallback() = profile("fallback", 0, 100, 50, fallback = true)

    private fun profile(
        id: String,
        min: Int,
        max: Int,
        target: Int,
        priority: Int = 0,
        fallback: Boolean = false,
    ) = PersonalityProfile(
        PersonalityProfileId(id), id, "✨", "Short", "Long",
        listOf("Strength"), listOf("Weakness"), emptySet(),
        listOf(ProfileMatchRule(dimensionId, min, max, target, 1)),
        priority, fallback,
    )
}
