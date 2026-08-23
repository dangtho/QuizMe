package com.dangtho.quizeme.domain.engine

import com.dangtho.quizeme.domain.model.DimensionScore
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizScoringConfiguration
import com.dangtho.quizeme.domain.model.ScoringEngineResult
import com.dangtho.quizeme.domain.model.ScoringFailure
import com.dangtho.quizeme.domain.model.ScoringResult
import com.dangtho.quizeme.domain.model.UserAnswer
import kotlin.math.roundToInt

class ScoringEngine {
    fun score(
        quiz: QuizDetail,
        answers: List<UserAnswer>,
        configuration: QuizScoringConfiguration,
    ): ScoringEngineResult {
        if (quiz.quiz.id != configuration.quizId) return failure(ScoringFailure.QuizMismatch)
        if (answers.isEmpty()) return failure(ScoringFailure.EmptyAnswers)
        if (answers.map { it.questionId }.distinct().size != answers.size) {
            return failure(ScoringFailure.DuplicateAnswer)
        }
        if (answers.size != quiz.questions.size) return failure(ScoringFailure.IncompleteAnswers)

        val dimensions = configuration.dimensions
        val dimensionIds = dimensions.map { it.id }
        if (
            dimensions.isEmpty() ||
            dimensionIds.distinct().size != dimensionIds.size ||
            dimensions.any { it.name.isBlank() || it.minScore >= it.maxScore }
        ) {
            return failure(ScoringFailure.InvalidConfiguration)
        }

        val rulesBySelection = configuration.scoringRules.associateBy {
            it.questionId to it.optionId
        }
        if (rulesBySelection.size != configuration.scoringRules.size) {
            return failure(ScoringFailure.InvalidConfiguration)
        }

        val rawScores = dimensions.associate { it.id to 0 }.toMutableMap()
        answers.forEach { answer ->
            val question = quiz.questions.firstOrNull { it.id == answer.questionId }
                ?: return failure(ScoringFailure.InvalidQuestion)
            if (question.options.none { it.id == answer.selectedOptionId }) {
                return failure(ScoringFailure.InvalidOption)
            }
            val rule = rulesBySelection[answer.questionId to answer.selectedOptionId]
                ?: return failure(ScoringFailure.MissingScoringRule)
            if (rule.contributions.isEmpty() || rule.contributions.any { it.dimensionId !in dimensionIds }) {
                return failure(ScoringFailure.InvalidConfiguration)
            }
            rule.contributions.forEach { contribution ->
                rawScores[contribution.dimensionId] =
                    rawScores.getValue(contribution.dimensionId) + contribution.points
            }
        }

        return ScoringEngineResult.Success(
            ScoringResult(
                quizId = quiz.quiz.id,
                dimensionScores = dimensions.map { dimension ->
                    val rawScore = rawScores.getValue(dimension.id)
                    val clamped = rawScore.coerceIn(dimension.minScore, dimension.maxScore)
                    val normalized = (clamped - dimension.minScore).toDouble() /
                        (dimension.maxScore - dimension.minScore).toDouble()
                    DimensionScore(
                        dimension = dimension,
                        rawScore = rawScore,
                        normalizedScore = normalized,
                        percentage = (normalized * 100).roundToInt().coerceIn(0, 100),
                    )
                },
            ),
        )
    }

    private fun failure(reason: ScoringFailure) = ScoringEngineResult.Failure(reason)
}
