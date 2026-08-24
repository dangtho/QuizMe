package com.dangtho.quizeme.data.mapper

import com.dangtho.quizeme.data.local.model.OptionDto
import com.dangtho.quizeme.data.local.model.QuestionDto
import com.dangtho.quizeme.data.local.model.QuizDto
import com.dangtho.quizeme.data.local.model.QuizCatalogDto
import com.dangtho.quizeme.data.local.toQuizCategory
import com.dangtho.quizeme.data.local.toQuizStatus
import com.dangtho.quizeme.domain.model.Option
import com.dangtho.quizeme.domain.model.OptionId
import com.dangtho.quizeme.domain.model.Question
import com.dangtho.quizeme.domain.model.QuestionId
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.ThumbnailKey
import com.dangtho.quizeme.domain.model.PersonalityDimension
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfile
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.ProfileMatchRule
import com.dangtho.quizeme.domain.model.QuizScoringConfiguration
import com.dangtho.quizeme.domain.model.ScoreContribution
import com.dangtho.quizeme.domain.model.ScoringRule
import kotlin.time.Duration.Companion.seconds
import java.time.Instant

fun QuizDto.toDomain(): QuizDetail {
    val quizId = QuizId(id)
    val domainQuestions = questions
        .sortedBy(QuestionDto::order)
        .map { it.toDomain(quizId) }
    val quiz = Quiz(
        id = quizId,
        title = title,
        description = description,
        category = requireNotNull(categoryId.toQuizCategory()),
        thumbnailKey = ThumbnailKey(thumbnailKey),
        questionCount = domainQuestions.size,
        estimatedTime = estimatedTimeSeconds.seconds,
        tags = tags.toSet(),
        status = requireNotNull(status.toQuizStatus(featured)),
        popularityScore = popularityScore,
        trendingScore = trendingScore,
        createdAt = Instant.parse(createdAt),
    )
    return QuizDetail(quiz = quiz, questions = domainQuestions)
}

private fun QuestionDto.toDomain(quizId: QuizId): Question {
    val questionId = QuestionId(id)
    return Question(
        id = questionId,
        quizId = quizId,
        text = text,
        order = order,
        options = options.sortedBy(OptionDto::order).map { it.toDomain(questionId) },
    )
}

private fun OptionDto.toDomain(questionId: QuestionId): Option = Option(
    id = OptionId(id),
    questionId = questionId,
    text = text,
)

fun QuizCatalogDto.toScoringConfigurations(): List<QuizScoringConfiguration> = quizzes.map { quiz ->
    val profileSet = profileSets.first { it.id == quiz.scoring.profileSetId }
    val definitions = profileSet.dimensions.associateBy { it.id }
    val ranges = quiz.scoring.dimensionRanges.associateBy { it.dimension }
    val dimensions = profileSet.dimensions.map { definition ->
        val range = ranges.getValue(definition.id)
        PersonalityDimension(
            id = PersonalityDimensionId(definition.id),
            name = definition.name,
            emoji = definition.emoji,
            minScore = range.minScore,
            maxScore = range.maxScore,
        )
    }
    QuizScoringConfiguration(
        quizId = QuizId(quiz.id),
        dimensions = dimensions,
        scoringRules = quiz.questions.flatMap { question ->
            question.options.map { option ->
                ScoringRule(
                    questionId = QuestionId(question.id),
                    optionId = OptionId(option.id),
                    contributions = option.scores.map { score ->
                        ScoreContribution(
                            dimensionId = PersonalityDimensionId(score.dimension),
                            points = score.points,
                        )
                    },
                )
            }
        },
        profiles = profileSet.profiles.map { profile ->
            PersonalityProfile(
                id = PersonalityProfileId(profile.id),
                name = profile.name,
                emoji = profile.emoji,
                shortDescription = profile.shortDescription,
                longDescription = profile.longDescription,
                strengths = profile.strengths,
                weaknesses = profile.weaknesses,
                tags = profile.tags.toSet(),
                matchRules = profile.matchRules.map { rule ->
                    require(definitions.containsKey(rule.dimension))
                    ProfileMatchRule(
                        dimensionId = PersonalityDimensionId(rule.dimension),
                        minPercentage = rule.minPercentage,
                        maxPercentage = rule.maxPercentage,
                        targetPercentage = rule.targetPercentage,
                        weight = rule.weight,
                    )
                },
                priority = profile.priority,
                isFallback = profile.isFallback,
            )
        },
        fallbackProfileId = PersonalityProfileId(profileSet.fallbackProfileId),
    )
}
