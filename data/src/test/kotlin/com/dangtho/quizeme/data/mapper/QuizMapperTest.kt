package com.dangtho.quizeme.data.mapper

import com.dangtho.quizeme.data.local.VALID_JSON
import com.dangtho.quizeme.data.local.model.QuizCatalogDto
import com.dangtho.quizeme.domain.model.QuizCategory
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

class QuizMapperTest {
    @Test
    fun dto_mapsNestedQuizQuestionAndOptionModels() {
        val dto = Json.decodeFromString<QuizCatalogDto>(VALID_JSON).quizzes.single()

        val detail = dto.toDomain()

        assertEquals("quiz.developer.001", detail.quiz.id.value)
        assertEquals(QuizCategory.Developer, detail.quiz.category)
        assertEquals(1, detail.quiz.questionCount)
        assertEquals(60.seconds, detail.quiz.estimatedTime)
        assertEquals(detail.quiz.id, detail.questions.single().quizId)
        assertEquals(
            detail.questions.single().id,
            detail.questions.single().options.first().questionId,
        )
    }
}
