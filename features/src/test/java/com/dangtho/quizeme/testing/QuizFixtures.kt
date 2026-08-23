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

fun quizDetailFixture(quiz: Quiz = quizFixture()): QuizDetail {
    val questionId = QuestionId("${quiz.id.value}.q01")
    return QuizDetail(
        quiz = quiz,
        questions = listOf(
            Question(
                id = questionId,
                quizId = quiz.id,
                text = "A fun question?",
                order = 1,
                options = listOf(
                    Option(OptionId("${questionId.value}.a"), questionId, "A"),
                    Option(OptionId("${questionId.value}.b"), questionId, "B"),
                ),
            ),
        ),
    )
}
