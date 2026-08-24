package com.dangtho.quizeme.data.mapper

import com.dangtho.quizeme.data.local.productionContent
import com.dangtho.quizeme.domain.model.QuizCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class QuizMapperTest {
    @Test
    fun dto_mapsNestedQuizQuestionAndOptionModels() {
        val catalog = productionContent().toCatalog()
        val dto = catalog.quizzes.first { it.id == "quiz.developer.001" }

        val detail = dto.toDomain()

        assertEquals("quiz.developer.001", detail.quiz.id.value)
        assertEquals(QuizCategory.Developer, detail.quiz.category)
        assertEquals(5, detail.quiz.questionCount)
        assertEquals(120.seconds, detail.quiz.estimatedTime)
        assertEquals(detail.quiz.id, detail.questions.first().quizId)
        assertEquals(
            detail.questions.first().id,
            detail.questions.first().options.first().questionId,
        )
        val scoring = catalog.toScoringConfigurations().first { it.quizId.value == "quiz.developer.001" }
        assertEquals(5, scoring.dimensions.size)
        assertTrue(scoring.scoringRules.first().contributions.isNotEmpty())
        assertEquals("profile.interesting-mystery", scoring.fallbackProfileId.value)
    }
}
