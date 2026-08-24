package com.dangtho.quizeme.data.local

import com.dangtho.quizeme.data.local.model.ContentBundleDto
import com.dangtho.quizeme.data.local.model.QuizDto
import com.dangtho.quizeme.data.mapper.toDomain
import com.dangtho.quizeme.domain.deeplink.DeepLinkBuilder
import com.dangtho.quizeme.domain.deeplink.DeepLinkParser
import com.dangtho.quizeme.domain.model.DeepLinkDestination
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizFilter
import com.dangtho.quizeme.domain.usecase.GetQuizzesByCategoryUseCase
import com.dangtho.quizeme.domain.usecase.SearchQuizzesUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest

class ContentValidationTest {
    private val validator = ContentValidator()
    private val validContent = productionContent()

    @Test
    fun everyBundledDocumentLoadsAndPassesTheContentQualityGate() {
        assertEquals(ValidationResult.Valid, validator.validate(validContent))
        assertTrue(validContent.quizzes.size >= 20)
        assertEquals(10, validContent.categories.size)
        assertTrue(validContent.quizzes.all { it.questions.size >= ContentValidator.MIN_QUESTIONS })
        assertTrue(validContent.quizzes.drop(12).all { it.questions.size in 10..15 })
        assertTrue(validContent.quizzes.drop(12).all { quiz -> quiz.questions.all { it.options.size == 4 } })
        assertEquals(
            validContent.categories.map { it.id }.toSet(),
            validContent.quizzes.map(QuizDto::categoryId).toSet(),
        )
    }

    @Test
    fun everyBundledQuizRoundTripsThroughCanonicalDeepLinks() {
        val builder = DeepLinkBuilder()
        val parser = DeepLinkParser()
        validContent.quizzes.forEach { quiz ->
            assertEquals(
                DeepLinkDestination.Quiz(QuizId(quiz.id)),
                parser.parse(builder.buildQuizLink(QuizId(quiz.id))),
            )
        }
    }

    @Test
    fun expandedCatalogSupportsVietnamesePartialTagAndCategorySearch() {
        val quizzes = validContent.quizzes.map { it.toDomain().quiz }
        val search = SearchQuizzesUseCase()
        assertTrue(search(quizzes, "cuoi tuan").any { it.id.value == "quiz.lifestyle.001" })
        assertTrue(search(quizzes, "an vat").any { it.id.value == "quiz.food.002" })
        assertTrue(search(quizzes, "anime").size >= 2)
        assertEquals(
            2,
            search(quizzes, "", QuizFilter(QuizCategory.Social)).size,
        )
        assertEquals(2, GetQuizzesByCategoryUseCase()(quizzes, QuizCategory.Food).size)
    }

    @Test
    fun originalQuizScoringContractHasNotChanged() {
        val originalQuizzes = validContent.quizzes.filter { it.displayOrder <= 12 }.sortedBy { it.id }
        val quizContract = originalQuizzes.joinToString("|") { quiz ->
            buildString {
                append(quiz.id).append(':').append(quiz.scoring.profileSetId)
                quiz.scoring.dimensionRanges.forEach { append(':').append(it.dimension).append('=').append(it.minScore).append("..").append(it.maxScore) }
                quiz.questions.sortedBy { it.order }.forEach { question ->
                    append('|').append(question.id)
                    question.options.sortedBy { it.order }.forEach { answer ->
                        append('>').append(answer.id)
                        answer.scores.forEach { append(':').append(it.dimension).append('=').append(it.points) }
                    }
                }
            }
        }
        val profileContract = validContent.profileSets.joinToString("|") { set ->
            buildString {
                append(set.id).append(':').append(set.fallbackProfileId)
                set.dimensions.forEach { append(':').append(it.id) }
                set.profiles.sortedBy { it.id }.forEach { profile ->
                    append('|').append(profile.id).append(':').append(profile.priority).append(':').append(profile.isFallback)
                    profile.matchRules.forEach { rule ->
                        append(':').append(rule.dimension).append('=').append(rule.minPercentage).append("..").append(rule.maxPercentage)
                            .append('@').append(rule.targetPercentage).append('*').append(rule.weight)
                    }
                }
            }
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$quizContract#$profileContract".toByteArray())
            .joinToString("") { "%02x".format(it) }
        assertEquals("8859a2596b4dd911a9c1aabe70f0c0a81e9ec0d9b5a905d183741d82c0cf4a9d", digest)
    }

    @Test
    fun duplicateQuizQuestionAnswerAndCategoryIdsAreStructuredErrors() {
        val quiz = validContent.quizzes.first()
        val duplicateQuestion = quiz.questions.first().copy(id = quiz.questions[1].id)
        val duplicateAnswer = quiz.questions.first().options.first().copy(id = quiz.questions[1].options.first().id)
        val changedQuiz = quiz.copy(questions = quiz.questions.mapIndexed { index, question ->
            when (index) {
                0 -> question.copy(options = listOf(duplicateAnswer) + question.options.drop(1))
                1 -> duplicateQuestion
                else -> question
            }
        })
        val invalid = validContent.copy(
            categories = validContent.categories + validContent.categories.first(),
            quizzes = listOf(changedQuiz, changedQuiz) + validContent.quizzes.drop(1),
        )
        assertTrue(invalid.errors().any { it.errorCode == ContentValidationErrorCode.DUPLICATE_ID })
    }

    @Test
    fun normalizedDuplicateQuestionTextIsRejected() {
        val first = validContent.quizzes.first()
        val second = validContent.quizzes[1]
        val duplicate = second.questions.first().copy(text = "  ${first.questions.first().text.uppercase()}  ")
        val invalid = validContent.copy(quizzes = validContent.quizzes.toMutableList().also { quizzes ->
            quizzes[1] = second.copy(questions = listOf(duplicate) + second.questions.drop(1))
        })
        assertTrue(invalid.errors().any { it.errorCode == ContentValidationErrorCode.DUPLICATE_TEXT })
    }

    @Test
    fun unknownCategoryAndScoreDimensionReferencesAreRejected() {
        val quiz = validContent.quizzes.first()
        val question = quiz.questions.first()
        val answer = question.options.first()
        val invalidAnswer = answer.copy(scores = answer.scores.mapIndexed { index, score ->
            if (index == 0) score.copy(dimension = "UNKNOWN") else score
        })
        val invalidQuiz = quiz.copy(
            categoryId = "unknown",
            questions = listOf(question.copy(options = listOf(invalidAnswer) + question.options.drop(1))) + quiz.questions.drop(1),
        )
        assertTrue(validContent.withQuiz(invalidQuiz).errors().count { it.errorCode == ContentValidationErrorCode.INVALID_REFERENCE } >= 2)
    }

    @Test
    fun profileRulesFallbackAndDimensionIdsAreValidated() {
        val set = validContent.profileSets.single()
        val profile = set.profiles.first()
        val invalidSet = set.copy(
            dimensions = set.dimensions + set.dimensions.first(),
            fallbackProfileId = "missing",
            profiles = listOf(profile.copy(matchRules = profile.matchRules.map { it.copy(dimension = "UNKNOWN") })) + set.profiles.drop(1),
        )
        val errors = validContent.copy(profileSets = listOf(invalidSet)).errors()
        assertTrue(errors.any { it.errorCode == ContentValidationErrorCode.DUPLICATE_ID })
        assertTrue(errors.any { it.location == "fallbackProfileId" })
        assertTrue(errors.any { it.errorCode == ContentValidationErrorCode.INVALID_REFERENCE })
    }

    @Test
    fun unreachableConfiguredScoreRangeIsRejected() {
        val quiz = validContent.quizzes.first()
        val range = quiz.scoring.dimensionRanges.first()
        val invalidQuiz = quiz.copy(scoring = quiz.scoring.copy(
            dimensionRanges = listOf(range.copy(maxScore = range.minScore + 1)) + quiz.scoring.dimensionRanges.drop(1),
        ))
        assertTrue(validContent.withQuiz(invalidQuiz).errors().any { it.errorCode == ContentValidationErrorCode.INVALID_SCORE_COVERAGE })
    }

    @Test
    fun manifestAndQuizMetadataMustMatch() {
        val quiz = validContent.quizzes.first().copy(contentVersion = "1.0.1")
        assertTrue(validContent.withQuiz(quiz).errors().any { it.errorCode == ContentValidationErrorCode.MANIFEST_MISMATCH })
    }

    private fun ContentBundleDto.withQuiz(quiz: QuizDto) = copy(quizzes = listOf(quiz) + quizzes.drop(1))
    private fun ContentBundleDto.errors(): List<ContentValidationError> =
        (validator.validate(this) as ValidationResult.Invalid).errors
}
