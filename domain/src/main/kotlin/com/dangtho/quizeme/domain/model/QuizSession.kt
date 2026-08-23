package com.dangtho.quizeme.domain.model

import java.time.Instant

data class UserAnswer(
    val questionId: QuestionId,
    val selectedOptionId: OptionId,
)

data class QuizCompleted(
    val quizId: QuizId,
    val answers: List<UserAnswer>,
    val completedAt: Instant,
)

/**
 * Immutable state for one in-memory quiz attempt.
 *
 * The session records selections only. It deliberately has no scoring or result behavior.
 */
class QuizSession private constructor(
    val quizId: QuizId,
    val currentQuestionIndex: Int,
    val questionIds: List<QuestionId>,
    answers: Map<QuestionId, UserAnswer>,
    val startedAt: Instant,
    val completedAt: Instant?,
) {
    val answers: Map<QuestionId, UserAnswer> = answers.toMap()
    val totalQuestions: Int get() = questionIds.size
    val completed: Boolean get() = completedAt != null
    val currentQuestionId: QuestionId get() = questionIds[currentQuestionIndex]
    val canGoPrevious: Boolean get() = currentQuestionIndex > 0
    val isLastQuestion: Boolean get() = currentQuestionIndex == questionIds.lastIndex

    fun selectAnswer(
        question: Question,
        optionId: OptionId,
    ): QuizSessionTransition {
        if (completed) return QuizSessionTransition.Rejected(QuizSessionRejection.AlreadyCompleted)
        if (question.quizId != quizId || question.id != currentQuestionId) {
            return QuizSessionTransition.Rejected(QuizSessionRejection.InvalidQuestion)
        }
        val option = question.options.firstOrNull { it.id == optionId }
        if (option == null || option.questionId != question.id) {
            return QuizSessionTransition.Rejected(QuizSessionRejection.InvalidOption)
        }

        val updatedAnswer = UserAnswer(question.id, optionId)
        return QuizSessionTransition.Updated(
            recreate(answers = answers + (question.id to updatedAnswer)),
        )
    }

    fun next(): QuizSessionTransition {
        if (completed) return QuizSessionTransition.Rejected(QuizSessionRejection.AlreadyCompleted)
        if (answers[currentQuestionId] == null) {
            return QuizSessionTransition.Rejected(QuizSessionRejection.AnswerRequired)
        }
        if (isLastQuestion) {
            return QuizSessionTransition.Rejected(QuizSessionRejection.AlreadyAtLastQuestion)
        }
        return QuizSessionTransition.Updated(
            recreate(currentQuestionIndex = currentQuestionIndex + 1),
        )
    }

    fun previous(): QuizSessionTransition {
        if (completed) return QuizSessionTransition.Rejected(QuizSessionRejection.AlreadyCompleted)
        if (!canGoPrevious) {
            return QuizSessionTransition.Rejected(QuizSessionRejection.AlreadyAtFirstQuestion)
        }
        return QuizSessionTransition.Updated(
            recreate(currentQuestionIndex = currentQuestionIndex - 1),
        )
    }

    fun complete(at: Instant): QuizSessionTransition {
        if (completed) return QuizSessionTransition.Rejected(QuizSessionRejection.AlreadyCompleted)
        if (!isLastQuestion) {
            return QuizSessionTransition.Rejected(QuizSessionRejection.NotAtLastQuestion)
        }
        if (questionIds.any { answers[it] == null }) {
            return QuizSessionTransition.Rejected(QuizSessionRejection.AnswerRequired)
        }
        if (at.isBefore(startedAt)) {
            return QuizSessionTransition.Rejected(QuizSessionRejection.InvalidCompletionTime)
        }

        val completedSession = recreate(completedAt = at)
        val completion = QuizCompleted(
            quizId = quizId,
            answers = questionIds.map { requireNotNull(answers[it]) },
            completedAt = at,
        )
        return QuizSessionTransition.Completed(completedSession, completion)
    }

    private fun recreate(
        currentQuestionIndex: Int = this.currentQuestionIndex,
        answers: Map<QuestionId, UserAnswer> = this.answers,
        completedAt: Instant? = this.completedAt,
    ): QuizSession = QuizSession(
        quizId = quizId,
        currentQuestionIndex = currentQuestionIndex,
        questionIds = questionIds,
        answers = answers,
        startedAt = startedAt,
        completedAt = completedAt,
    )

    companion object {
        fun start(
            quiz: QuizDetail,
            at: Instant,
        ): QuizSessionStartResult {
            if (quiz.questions.isEmpty()) return QuizSessionStartResult.EmptyQuiz

            val orderedQuestions = quiz.questions.sortedBy(Question::order)
            val questionIds = orderedQuestions.map(Question::id)
            val orders = orderedQuestions.map(Question::order)
            val isInvalid = orderedQuestions.any { it.quizId != quiz.quiz.id } ||
                questionIds.distinct().size != questionIds.size ||
                orders.any { it <= 0 } ||
                orders.distinct().size != orders.size ||
                orders != (1..orderedQuestions.size).toList() ||
                orderedQuestions.any { question ->
                    question.text.isBlank() ||
                        question.options.size < 2 ||
                        question.options.map(Option::id).distinct().size != question.options.size ||
                        question.options.any { option ->
                            option.questionId != question.id || option.text.isBlank()
                        }
                }
            if (isInvalid) return QuizSessionStartResult.InvalidQuiz

            return QuizSessionStartResult.Started(
                QuizSession(
                    quizId = quiz.quiz.id,
                    currentQuestionIndex = 0,
                    questionIds = questionIds,
                    answers = emptyMap(),
                    startedAt = at,
                    completedAt = null,
                ),
            )
        }
    }
}

sealed interface QuizSessionStartResult {
    data class Started(val session: QuizSession) : QuizSessionStartResult
    data object EmptyQuiz : QuizSessionStartResult
    data object InvalidQuiz : QuizSessionStartResult
}

sealed interface QuizSessionTransition {
    data class Updated(val session: QuizSession) : QuizSessionTransition
    data class Completed(
        val session: QuizSession,
        val completion: QuizCompleted,
    ) : QuizSessionTransition

    data class Rejected(val reason: QuizSessionRejection) : QuizSessionTransition
}

enum class QuizSessionRejection {
    InvalidQuestion,
    InvalidOption,
    AnswerRequired,
    AlreadyAtFirstQuestion,
    AlreadyAtLastQuestion,
    NotAtLastQuestion,
    InvalidCompletionTime,
    AlreadyCompleted,
}
