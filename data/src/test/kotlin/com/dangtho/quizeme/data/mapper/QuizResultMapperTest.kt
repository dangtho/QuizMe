package com.dangtho.quizeme.data.mapper

import com.dangtho.quizeme.data.local.database.entity.QuizResultEntity
import com.dangtho.quizeme.domain.model.HistoricalDimensionScore
import com.dangtho.quizeme.domain.model.HistoricalProfileSnapshot
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class QuizResultMapperTest {
    @Test
    fun entityRoundTrip_preservesHistoricalSnapshot() {
        val history = historyFixture()
        assertEquals(history, history.toEntity().toDomain())
    }

    @Test
    fun malformedDimensionJson_isRejected() {
        val malformed = historyFixture().toEntity().copy(dimensionScoresJson = "not-json")
        assertThrows(Exception::class.java) { malformed.toDomain() }
    }

    @Test
    fun invalidPercentage_isRejected() {
        val invalid = historyFixture().toEntity().copy(matchPercentage = 101)
        assertThrows(IllegalArgumentException::class.java) { invalid.toDomain() }
    }
}

internal fun historyFixture(
    resultId: String = "result-1",
    quizId: String = "quiz.test.001",
    completedAt: Instant = Instant.EPOCH,
) = QuizResultHistory(
    resultId = ResultId(resultId),
    quizId = QuizId(quizId),
    quizTitle = "Quiz title",
    profile = HistoricalProfileSnapshot(
        PersonalityProfileId("profile.test"), "Profile", "😂", "Short", "Long",
        listOf("Good"), listOf("Busy"), setOf("fun"),
    ),
    matchPercentage = 91,
    dimensionScores = listOf(
        HistoricalDimensionScore(
            PersonalityDimensionId("SOCIAL"), "Social", "📱", 3, 0.65, 65,
        ),
    ),
    completedAt = completedAt,
    scoringVersion = 1,
)
