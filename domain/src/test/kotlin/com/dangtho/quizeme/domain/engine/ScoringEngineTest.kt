package com.dangtho.quizeme.domain.engine

import com.dangtho.quizeme.domain.model.*
import kotlin.time.Duration.Companion.minutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ScoringEngineTest {
    private val engine = ScoringEngine()

    @Test
    fun emptyAndIncompleteAnswers_areRejected() {
        assertEquals(
            ScoringFailure.EmptyAnswers,
            (engine.score(detail(), emptyList(), configuration()) as ScoringEngineResult.Failure).reason,
        )
        assertEquals(
            ScoringFailure.IncompleteAnswers,
            (engine.score(detail(), listOf(answer(1, "a")), configuration()) as ScoringEngineResult.Failure).reason,
        )
    }

    @Test
    fun oneOption_canContributeToMultipleDimensions() {
        val result = score(answer(1, "a"), answer(2, "a"))

        assertEquals(10, result.dimensionScores[0].rawScore)
        assertEquals(4, result.dimensionScores[1].rawScore)
    }

    @Test
    fun negativePoints_areSupportedAndNormalizedFromDeclaredRange() {
        val result = score(answer(1, "b"), answer(2, "b"))
        val social = result.dimensionScores[1]

        assertEquals(-4, social.rawScore)
        assertEquals(7, social.percentage)
    }

    @Test
    fun normalization_clampsBelowMinimumAndAboveMaximum() {
        val below = configuration().copy(
            scoringRules = configuration().scoringRules.map { rule ->
                rule.copy(contributions = rule.contributions.map { it.copy(points = -100) })
            },
        )
        val above = configuration().copy(
            scoringRules = configuration().scoringRules.map { rule ->
                rule.copy(contributions = rule.contributions.map { it.copy(points = 100) })
            },
        )

        val belowResult = success(engine.score(detail(), allAnswers(), below))
        val aboveResult = success(engine.score(detail(), allAnswers(), above))

        assertTrue(belowResult.dimensionScores.all { it.percentage == 0 })
        assertTrue(aboveResult.dimensionScores.all { it.percentage == 100 })
    }

    @Test
    fun percentageRounding_usesOneConsistentHalfUpRule() {
        val practical = PersonalityDimensionId("PRACTICAL")
        val configuration = configuration().copy(
            dimensions = listOf(PersonalityDimension(practical, "Practical", "🧩", 0, 8)),
            scoringRules = listOf(
                ScoringRule(questionId(1), optionId(1, "a"), listOf(ScoreContribution(practical, 2))),
                ScoringRule(questionId(2), optionId(2, "a"), listOf(ScoreContribution(practical, 3))),
            ),
        )

        val result = success(engine.score(detail(), allAnswers(), configuration))

        assertEquals(63, result.dimensionScores.single().percentage)
    }

    @Test
    fun sameInputs_alwaysProduceIdenticalOutput() {
        val first = score(*allAnswers().toTypedArray())
        val second = score(*allAnswers().toTypedArray())

        assertEquals(first, second)
    }

    @Test
    fun invalidQuestionOptionAndMissingRule_areTypedFailures() {
        val invalidQuestion = listOf(UserAnswer(QuestionId("missing.q"), OptionId("missing.a")), answer(2, "a"))
        assertEquals(
            ScoringFailure.InvalidQuestion,
            (engine.score(detail(), invalidQuestion, configuration()) as ScoringEngineResult.Failure).reason,
        )
        val invalidOption = listOf(UserAnswer(questionId(1), OptionId("missing.a")), answer(2, "a"))
        assertEquals(
            ScoringFailure.InvalidOption,
            (engine.score(detail(), invalidOption, configuration()) as ScoringEngineResult.Failure).reason,
        )
        assertEquals(
            ScoringFailure.MissingScoringRule,
            (engine.score(detail(), allAnswers(), configuration().copy(scoringRules = configuration().scoringRules.drop(1))) as ScoringEngineResult.Failure).reason,
        )
    }

    private fun score(vararg answers: UserAnswer) =
        success(engine.score(detail(), answers.toList(), configuration()))

    private fun success(result: ScoringEngineResult) =
        (result as ScoringEngineResult.Success).value

    private fun allAnswers() = listOf(answer(1, "a"), answer(2, "a"))

    private fun configuration(): QuizScoringConfiguration {
        val practical = PersonalityDimensionId("PRACTICAL")
        val social = PersonalityDimensionId("SOCIAL")
        return QuizScoringConfiguration(
            quizId = quizId,
            dimensions = listOf(
                PersonalityDimension(practical, "Practical", "🧩", 0, 10),
                PersonalityDimension(social, "Social", "📱", -5, 10),
            ),
            scoringRules = (1..2).flatMap { number ->
                listOf(
                    ScoringRule(
                        questionId(number), optionId(number, "a"),
                        listOf(ScoreContribution(practical, 5), ScoreContribution(social, 2)),
                    ),
                    ScoringRule(
                        questionId(number), optionId(number, "b"),
                        listOf(ScoreContribution(social, -2)),
                    ),
                )
            },
            profiles = emptyList(),
            fallbackProfileId = PersonalityProfileId("fallback"),
        )
    }

    private fun detail() = QuizDetail(
        quiz = Quiz(
            quizId, "Quiz", "Description", QuizCategory.Personality,
            ThumbnailKey("quiz"), 2, 1.minutes, emptySet(), QuizStatus.Published,
        ),
        questions = (1..2).map { number ->
            Question(
                questionId(number), quizId, "Question $number", number,
                listOf(
                    Option(optionId(number, "a"), questionId(number), "A"),
                    Option(optionId(number, "b"), questionId(number), "B"),
                ),
            )
        },
    )

    private fun answer(number: Int, option: String) =
        UserAnswer(questionId(number), optionId(number, option))

    private fun questionId(number: Int) = QuestionId("quiz.test.q0$number")
    private fun optionId(number: Int, option: String) = OptionId("quiz.test.q0$number.$option")

    private companion object {
        val quizId = QuizId("quiz.test")
    }
}
