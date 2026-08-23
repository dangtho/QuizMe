package com.dangtho.quizeme.data.local

import com.dangtho.quizeme.data.local.model.OptionDto
import com.dangtho.quizeme.data.local.model.QuestionDto
import com.dangtho.quizeme.data.local.model.QuizCatalogDto
import com.dangtho.quizeme.data.local.model.QuizDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizContentValidatorTest {
    private val validator = QuizContentValidator()
    private val json = Json { explicitNulls = false }
    private val validCatalog = json.decodeFromString<QuizCatalogDto>(VALID_JSON)

    @Test
    fun productionAsset_containsTwelveValidQuizzesAcrossSixCategories() {
        val content = requireNotNull(javaClass.classLoader?.getResourceAsStream("quizzes/quizzes.json"))
            .bufferedReader()
            .use { it.readText() }
        val catalog = json.decodeFromString<QuizCatalogDto>(content)

        assertTrue(validator.isValid(catalog))
        assertEquals(12, catalog.quizzes.size)
        assertEquals(6, catalog.quizzes.map(QuizDto::category).toSet().size)
        assertTrue(catalog.quizzes.all { it.questions.size in 5..8 })
    }

    @Test
    fun duplicateQuizId_isRejected() {
        val quiz = validCatalog.quizzes.single()
        assertFalse(validator.isValid(QuizCatalogDto(listOf(quiz, quiz))))
    }

    @Test
    fun duplicateQuestionIdAcrossQuizzes_isRejected() {
        val quiz = validCatalog.quizzes.single()
        val secondQuiz = quiz.copy(id = "quiz.developer.002")
        assertFalse(validator.isValid(QuizCatalogDto(listOf(quiz, secondQuiz))))
    }

    @Test
    fun invalidCategory_isRejected() {
        val invalid = validCatalog.copy(
            quizzes = listOf(validCatalog.quizzes.single().copy(category = "UNKNOWN")),
        )
        assertFalse(validator.isValid(invalid))
    }

    @Test
    fun invalidQuestionStructure_isRejected() {
        val quiz = validCatalog.quizzes.single()
        val question = quiz.questions.single()
        val invalidCases = listOf(
            question.copy(text = ""),
            question.copy(order = 0),
            question.copy(options = listOf(question.options.first())),
            question.copy(options = listOf(question.options.first(), question.options.first())),
            question.copy(options = listOf(OptionDto("a", ""), OptionDto("b", "B"))),
        )

        invalidCases.forEach { invalidQuestion ->
            assertFalse(validator.isValid(catalogWith(quiz, invalidQuestion)))
        }
    }

    private fun catalogWith(quiz: QuizDto, question: QuestionDto): QuizCatalogDto =
        QuizCatalogDto(listOf(quiz.copy(questions = listOf(question))))
}
