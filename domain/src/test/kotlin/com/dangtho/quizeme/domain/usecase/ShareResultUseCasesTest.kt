package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.deeplink.DeepLinkBuilder
import com.dangtho.quizeme.domain.model.HistoricalDimensionScore
import com.dangtho.quizeme.domain.model.HistoricalProfileSnapshot
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.model.ShareCardData
import com.dangtho.quizeme.domain.model.ShareDimensionScore
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShareResultUseCasesTest {
    @Test
    fun mapper_preservesSnapshotAndAllDynamicDimensions() {
        val history = history(dimensionCount = 7)
        val mapper = ShareCardDataMapper(
            ShareCardCopy("VibeCheck", "Bạn thuộc kiểu nào?"),
            ShareLinkProvider { "vibecheck://quiz/${it.value}" },
        )

        val data = mapper.map(history)

        assertEquals(history.resultId, data.resultId)
        assertEquals("Quiz tiếng Việt rất dài", data.quizTitle)
        assertEquals("Người Tối Ưu Cuộc Sống 😂", data.profileName)
        assertEquals(7, data.dimensionScores.size)
        assertEquals(92, data.matchPercentage)
        assertEquals("Mô tả ngắn", data.description)
        assertEquals("vibecheck://quiz/quiz.test", data.shareUrl)
    }

    @Test
    fun shareText_isDynamicUnicodeSafeAndOmitsMissingOptionalValues() {
        val data = ShareCardData(
            ResultId("result"), QuizId("quiz.test"), "Quiz cực dài về developer",
            PersonalityProfileId("profile"), "Người Săn Bug Lúc 2 Giờ Sáng", null, 37,
            listOf(ShareDimensionScore(PersonalityDimensionId("D"), "Online", null, 4)),
            null, "VibeCheck", null, null,
        )
        val generator = ShareTextGenerator(
            ShareTextTemplate(
                "{emoji} Quiz: {quizTitle}",
                "{matchPercentage}% match!",
                "Bạn thử xem nhé 😆",
                "✨",
            ),
        )

        val text = generator.generate(data)

        assertTrue(text.contains("✨ Quiz: Quiz cực dài về developer"))
        assertTrue(text.contains("Người Săn Bug Lúc 2 Giờ Sáng"))
        assertTrue(text.contains("37% match!"))
        assertNull(data.description)
    }

    @Test
    fun shareText_containsCanonicalBuilderLink() {
        val mapper = ShareCardDataMapper(
            ShareCardCopy("VibeCheck", "Take the quiz"),
            ShareLinkProvider(DeepLinkBuilder()::buildQuizLink),
        )
        val data = mapper.map(history(dimensionCount = 1))
        val text = ShareTextGenerator(
            ShareTextTemplate("{emoji} {quizTitle}", "{matchPercentage}%", "Try it", "✨"),
        ).generate(data)

        assertEquals("vibecheck://quiz/quiz.test", data.shareUrl)
        assertTrue(text.endsWith("vibecheck://quiz/quiz.test"))
    }

    private fun history(dimensionCount: Int) = QuizResultHistory(
        resultId = ResultId("result"),
        quizId = QuizId("quiz.test"),
        quizTitle = "Quiz tiếng Việt rất dài",
        profile = HistoricalProfileSnapshot(
            PersonalityProfileId("profile"), "Người Tối Ưu Cuộc Sống 😂", "😂",
            "Mô tả ngắn", "Mô tả dài", emptyList(), emptyList(), emptySet(),
        ),
        matchPercentage = 92,
        dimensionScores = (1..dimensionCount).map { index ->
            HistoricalDimensionScore(
                PersonalityDimensionId("D$index"), "Chiều $index", "🚀",
                index, index / 10.0, index * 10,
            )
        },
        completedAt = Instant.EPOCH,
        scoringVersion = 1,
    )
}
