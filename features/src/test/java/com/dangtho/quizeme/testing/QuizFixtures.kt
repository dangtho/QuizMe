package com.dangtho.quizeme.testing

import com.dangtho.quizeme.domain.model.Option
import com.dangtho.quizeme.domain.model.OptionId
import com.dangtho.quizeme.domain.model.Question
import com.dangtho.quizeme.domain.model.QuestionId
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizDetail
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizStatus
import com.dangtho.quizeme.domain.model.ThumbnailKey
import com.dangtho.quizeme.domain.model.PersonalityDimension
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfile
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.ProfileMatchRule
import com.dangtho.quizeme.domain.model.QuizScoringConfiguration
import com.dangtho.quizeme.domain.model.ScoreContribution
import com.dangtho.quizeme.domain.model.ScoringRule
import kotlin.time.Duration.Companion.minutes

fun quizFixture(
    id: String = "quiz.developer.001",
    category: QuizCategory = QuizCategory.Developer,
    status: QuizStatus = QuizStatus.Featured,
): Quiz = Quiz(
    id = QuizId(id),
    title = if (category == QuizCategory.Developer) "Developer vibe" else "Love vibe",
    description = "A playful quiz",
    category = category,
    thumbnailKey = ThumbnailKey(category.name.lowercase()),
    questionCount = 1,
    estimatedTime = 2.minutes,
    tags = setOf(category.name.lowercase()),
    status = status,
)

fun quizDetailFixture(
    quiz: Quiz = quizFixture(),
    questionCount: Int = quiz.questionCount,
): QuizDetail {
    return QuizDetail(
        quiz = quiz.copy(questionCount = questionCount),
        questions = (1..questionCount).map { number ->
            val questionId = QuestionId("${quiz.id.value}.q${number.toString().padStart(2, '0')}")
            Question(
                id = questionId,
                quizId = quiz.id,
                text = "A fun question $number?",
                order = number,
                options = listOf(
                    Option(OptionId("${questionId.value}.a"), questionId, "Answer A"),
                    Option(OptionId("${questionId.value}.b"), questionId, "Answer B"),
                ),
            )
        },
    )
}

fun quizScoringFixture(
    detail: QuizDetail = quizDetailFixture(),
): QuizScoringConfiguration {
    val dimensionId = PersonalityDimensionId("SOCIAL")
    val fallbackId = PersonalityProfileId("profile.fallback")
    return QuizScoringConfiguration(
        quizId = detail.quiz.id,
        dimensions = listOf(PersonalityDimension(dimensionId, "Kết nối", "📱", 0, 10)),
        scoringRules = detail.questions.flatMap { question ->
            question.options.mapIndexed { index, option ->
                ScoringRule(
                    question.id,
                    option.id,
                    listOf(ScoreContribution(dimensionId, if (index == 0) 10 else 0)),
                )
            }
        },
        profiles = listOf(
            PersonalityProfile(
                PersonalityProfileId("profile.social"), "Người Bạn Quốc Dân", "📱",
                "Friendly", "A friendly profile", listOf("Connects"), listOf("Busy"),
                emptySet(), listOf(ProfileMatchRule(dimensionId, 50, 100, 100, 1)), 1, false,
            ),
            PersonalityProfile(
                fallbackId, "Một Ẩn Số Thú Vị", "👀", "Balanced", "A balanced profile",
                listOf("Flexible"), listOf("Unclear"), emptySet(),
                listOf(ProfileMatchRule(dimensionId, 0, 100, 50, 1)), 0, true,
            ),
        ),
        fallbackProfileId = fallbackId,
    )
}
