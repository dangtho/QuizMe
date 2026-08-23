package com.dangtho.quizeme.data.mapper

import com.dangtho.quizeme.data.local.model.OptionDto
import com.dangtho.quizeme.data.local.model.QuestionDto
import com.dangtho.quizeme.data.local.model.QuizDto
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
import kotlin.time.Duration.Companion.seconds

fun QuizDto.toDomain(): QuizDetail {
    val quizId = QuizId(id)
    val domainQuestions = questions
        .sortedBy(QuestionDto::order)
        .map { it.toDomain(quizId) }
    val quiz = Quiz(
        id = quizId,
        title = title,
        description = description,
        category = requireNotNull(category.toQuizCategory()),
        thumbnailKey = ThumbnailKey(thumbnailKey),
        questionCount = domainQuestions.size,
        estimatedTime = estimatedTimeSeconds.seconds,
        tags = tags.toSet(),
        status = requireNotNull(status.toQuizStatus()),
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
        options = options.map { it.toDomain(questionId) },
    )
}

private fun OptionDto.toDomain(questionId: QuestionId): Option = Option(
    id = OptionId(id),
    questionId = questionId,
    text = text,
)
