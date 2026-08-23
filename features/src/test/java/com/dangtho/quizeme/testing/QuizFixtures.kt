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
