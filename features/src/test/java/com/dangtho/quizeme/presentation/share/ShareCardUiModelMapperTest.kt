package com.dangtho.quizeme.presentation.share

import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.model.ShareCardData
import com.dangtho.quizeme.domain.model.ShareDimensionScore
import org.junit.Assert.assertEquals
import org.junit.Test

class ShareCardUiModelMapperTest {
    @Test
    fun mapper_selectsHighestFiveWithStableTies() {
        val scores = listOf(10, 80, 80, 20, 90, 30, 70).mapIndexed { index, percentage ->
            ShareDimensionScore(PersonalityDimensionId("D$index"), "D$index", null, percentage)
        }
        val data = ShareCardData(
            ResultId("result"), QuizId("quiz"), "Quiz", PersonalityProfileId("profile"),
            "Profile", null, 100, scores, null, "VibeCheck", null, null,
        )

        val mapped = ShareCardUiModelMapper("✨", "{matchPercentage}% MATCH", "{percentage}%").map(data)

        assertEquals(listOf("D4", "D1", "D2", "D6", "D5"), mapped.dimensions.map { it.label })
        assertEquals("✨", mapped.profileEmoji)
        assertEquals("100% MATCH", mapped.formattedMatchPercentage)
    }
}
