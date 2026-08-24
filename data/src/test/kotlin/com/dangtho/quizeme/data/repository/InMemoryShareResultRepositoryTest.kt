package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.domain.model.HistoricalDimensionScore
import com.dangtho.quizeme.domain.model.HistoricalProfileSnapshot
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InMemoryShareResultRepositoryTest {
    @Test
    fun repository_isBoundedAndKeepsNewestSnapshots() = runTest {
        val repository = InMemoryShareResultRepository(maximumEntries = 2)
        repository.put(history("one"))
        repository.put(history("two"))
        repository.put(history("three"))

        assertNull(repository.get(ResultId("one")))
        assertEquals("two", repository.get(ResultId("two"))?.resultId?.value)
        assertEquals("three", repository.get(ResultId("three"))?.resultId?.value)
    }

    private fun history(id: String) = QuizResultHistory(
        ResultId(id), QuizId("quiz"), "Quiz",
        HistoricalProfileSnapshot(
            PersonalityProfileId("profile"), "Profile", "😂", "Short", "Long",
            emptyList(), emptyList(), emptySet(),
        ),
        50,
        listOf(
            HistoricalDimensionScore(
                PersonalityDimensionId("D"), "Dimension", "✨", 1, 0.5, 50,
            ),
        ),
        Instant.EPOCH,
        1,
    )
}
