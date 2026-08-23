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
        assertTrue(catalog.quizzes.all { it.questions.size in 5..10 })
        assertTrue(catalog.quizzes.any { it.questions.size >= 10 })
    }

    @Test
    fun duplicateQuizId_isRejected() {
        val quiz = validCatalog.quizzes.single()
        assertFalse(validator.isValid(validCatalog.copy(quizzes = listOf(quiz, quiz))))
    }

    @Test
    fun duplicateQuestionIdAcrossQuizzes_isRejected() {
        val quiz = validCatalog.quizzes.single()
        val secondQuiz = quiz.copy(id = "quiz.developer.002")
        assertFalse(validator.isValid(validCatalog.copy(quizzes = listOf(quiz, secondQuiz))))
    }

    @Test
    fun invalidCategory_isRejected() {
        val invalid = validCatalog.copy(
            quizzes = listOf(validCatalog.quizzes.single().copy(category = "UNKNOWN")),
        )
        assertFalse(validator.isValid(invalid))
    }

    @Test
    fun invalidDiscoveryMetadata_isRejected() {
        val quiz = validCatalog.quizzes.single()
        assertFalse(validator.isValid(validCatalog.copy(quizzes = listOf(quiz.copy(popularityScore = -1)))))
        assertFalse(validator.isValid(validCatalog.copy(quizzes = listOf(quiz.copy(trendingScore = -1)))))
        assertFalse(validator.isValid(validCatalog.copy(quizzes = listOf(quiz.copy(createdAt = "not-a-date")))))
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

    @Test
    fun duplicateDimensionAndInvalidRange_areRejected() {
        val profileSet = validCatalog.profileSets.single()
        assertFalse(
            validator.isValid(
                validCatalog.copy(
                    profileSets = listOf(
                        profileSet.copy(dimensions = profileSet.dimensions + profileSet.dimensions.first()),
                    ),
                ),
            ),
        )

        val quiz = validCatalog.quizzes.single()
        val range = quiz.scoring.dimensionRanges.single().copy(minScore = 10, maxScore = 10)
        assertFalse(
            validator.isValid(
                validCatalog.copy(
                    quizzes = listOf(quiz.copy(scoring = quiz.scoring.copy(dimensionRanges = listOf(range)))),
                ),
            ),
        )
    }

    @Test
    fun invalidScoringAndProfileReferences_areRejected() {
        val quiz = validCatalog.quizzes.single()
        val question = quiz.questions.single()
        val option = question.options.first().copy(
            scores = listOf(question.options.first().scores.single().copy(dimension = "MISSING")),
        )
        val invalidQuestion = question.copy(options = listOf(option, question.options.last()))
        assertFalse(validator.isValid(catalogWith(quiz, invalidQuestion)))

        val profileSet = validCatalog.profileSets.single()
        val profile = profileSet.profiles.first().copy(
            matchRules = listOf(profileSet.profiles.first().matchRules.single().copy(dimension = "MISSING")),
        )
        assertFalse(
            validator.isValid(
                validCatalog.copy(profileSets = listOf(profileSet.copy(profiles = listOf(profile) + profileSet.profiles.drop(1)))),
            ),
        )
    }

    @Test
    fun missingConfiguredFallback_isRejected() {
        val profileSet = validCatalog.profileSets.single()
        assertFalse(
            validator.isValid(
                validCatalog.copy(
                    profileSets = listOf(profileSet.copy(fallbackProfileId = "missing")),
                ),
            ),
        )
    }

    private fun catalogWith(quiz: QuizDto, question: QuestionDto): QuizCatalogDto =
        validCatalog.copy(quizzes = listOf(quiz.copy(questions = listOf(question))))
}
