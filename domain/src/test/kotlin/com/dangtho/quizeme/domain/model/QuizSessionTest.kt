package com.dangtho.quizeme.domain.model

import java.time.Instant
import kotlin.time.Duration.Companion.minutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizSessionTest {
    private val startedAt = Instant.parse("2026-08-23T00:00:00Z")
    private val completedAt = Instant.parse("2026-08-23T00:02:00Z")

    @Test
    fun start_initializesFirstQuestionAndEmptyAnswers() {
        val session = startSession()

        assertEquals(0, session.currentQuestionIndex)
        assertEquals(question(1).id, session.currentQuestionId)
        assertEquals(3, session.totalQuestions)
        assertTrue(session.answers.isEmpty())
        assertFalse(session.completed)
    }

    @Test
    fun start_emptyQuiz_isRejected() {
        assertEquals(
            QuizSessionStartResult.EmptyQuiz,
            QuizSession.start(detail(questionCount = 0), startedAt),
        )
    }

    @Test
    fun start_questionFromAnotherQuiz_isRejected() {
        val invalidQuestion = question(1).copy(quizId = QuizId("quiz.other.001"))
        val invalidDetail = detail().copy(questions = listOf(invalidQuestion))

        assertEquals(
            QuizSessionStartResult.InvalidQuiz,
            QuizSession.start(invalidDetail, startedAt),
        )
    }

    @Test
    fun start_invalidOptionStructure_isRejected() {
        val validQuestion = question(1)
        val invalidQuestion = validQuestion.copy(
            options = listOf(
                validQuestion.options.first().copy(questionId = QuestionId("wrong.question")),
            ),
        )
        val invalidDetail = detail(questionCount = 1).copy(questions = listOf(invalidQuestion))

        assertEquals(
            QuizSessionStartResult.InvalidQuiz,
            QuizSession.start(invalidDetail, startedAt),
        )
    }

    @Test
    fun selectAnswer_recordsSelectionByStableQuestionId() {
        val session = startSession()
        val currentQuestion = question(1)

        val updated = session.selectAnswer(currentQuestion, currentQuestion.options[0].id).updated()

        assertEquals(
            currentQuestion.options[0].id,
            updated.answers.getValue(currentQuestion.id).selectedOptionId,
        )
    }

    @Test
    fun selectAnswer_again_replacesPreviousSelection() {
        val currentQuestion = question(1)
        val first = startSession().selectAnswer(currentQuestion, currentQuestion.options[0].id).updated()

        val changed = first.selectAnswer(currentQuestion, currentQuestion.options[1].id).updated()

        assertEquals(
            currentQuestion.options[1].id,
            changed.answers.getValue(currentQuestion.id).selectedOptionId,
        )
        assertEquals(1, changed.answers.size)
    }

    @Test
    fun selectAnswer_invalidQuestion_isRejectedWithoutChangingSession() {
        val session = startSession()

        val transition = session.selectAnswer(question(2), question(2).options[0].id)

        assertEquals(
            QuizSessionTransition.Rejected(QuizSessionRejection.InvalidQuestion),
            transition,
        )
        assertTrue(session.answers.isEmpty())
    }

    @Test
    fun selectAnswer_invalidOption_isRejectedWithoutChangingSession() {
        val session = startSession()

        val transition = session.selectAnswer(question(1), OptionId("missing.option"))

        assertEquals(
            QuizSessionTransition.Rejected(QuizSessionRejection.InvalidOption),
            transition,
        )
        assertTrue(session.answers.isEmpty())
    }

    @Test
    fun next_withoutAnswer_isRejected() {
        assertEquals(
            QuizSessionTransition.Rejected(QuizSessionRejection.AnswerRequired),
            startSession().next(),
        )
    }

    @Test
    fun nextAndPrevious_moveDeterministicallyAndRestoreAnswer() {
        val firstQuestion = question(1)
        val answered = startSession()
            .selectAnswer(firstQuestion, firstQuestion.options[1].id)
            .updated()

        val second = answered.next().updated()
        val restored = second.previous().updated()

        assertEquals(1, second.currentQuestionIndex)
        assertEquals(0, restored.currentQuestionIndex)
        assertEquals(
            firstQuestion.options[1].id,
            restored.answers.getValue(firstQuestion.id).selectedOptionId,
        )
    }

    @Test
    fun previous_onFirstQuestion_isRejected() {
        assertEquals(
            QuizSessionTransition.Rejected(QuizSessionRejection.AlreadyAtFirstQuestion),
            startSession().previous(),
        )
    }

    @Test
    fun lastQuestion_isDetectedAfterOrderedNavigation() {
        val last = answerAndAdvance(answerAndAdvance(startSession(), 1), 2)

        assertTrue(last.isLastQuestion)
        assertEquals(question(3).id, last.currentQuestionId)
    }

    @Test
    fun complete_producesOrderedAnswersAndCompletionState() {
        val last = answerAndAdvance(answerAndAdvance(startSession(), 1), 2)
        val third = question(3)
        val answered = last.selectAnswer(third, third.options[0].id).updated()

        val transition = answered.complete(completedAt) as QuizSessionTransition.Completed

        assertTrue(transition.session.completed)
        assertEquals(completedAt, transition.session.completedAt)
        assertEquals(listOf(question(1).id, question(2).id, question(3).id), transition.completion.answers.map(UserAnswer::questionId))
        assertEquals(quizId, transition.completion.quizId)
    }

    @Test
    fun complete_beforeLastQuestion_isRejected() {
        assertEquals(
            QuizSessionTransition.Rejected(QuizSessionRejection.NotAtLastQuestion),
            startSession().complete(completedAt),
        )
    }

    private fun answerAndAdvance(session: QuizSession, number: Int): QuizSession {
        val question = question(number)
        return session.selectAnswer(question, question.options[0].id).updated().next().updated()
    }

    private fun startSession(): QuizSession =
        (QuizSession.start(detail(), startedAt) as QuizSessionStartResult.Started).session

    private fun QuizSessionTransition.updated(): QuizSession =
        (this as QuizSessionTransition.Updated).session

    private fun detail(questionCount: Int = 3): QuizDetail {
        val quiz = Quiz(
            id = quizId,
            title = "Generic quiz",
            description = "A content-driven quiz",
            category = QuizCategory.Personality,
            thumbnailKey = ThumbnailKey("generic"),
            questionCount = questionCount,
            estimatedTime = 2.minutes,
            tags = emptySet(),
            status = QuizStatus.Published,
        )
        return QuizDetail(quiz, (1..questionCount).map(::question))
    }

    private fun question(number: Int): Question {
        val questionId = QuestionId("${quizId.value}.q0$number")
        return Question(
            id = questionId,
            quizId = quizId,
            text = "Question $number",
            order = number,
            options = listOf(
                Option(OptionId("${questionId.value}.a"), questionId, "Option A"),
                Option(OptionId("${questionId.value}.b"), questionId, "Option B"),
            ),
        )
    }

    private companion object {
        val quizId = QuizId("quiz.generic.001")
    }
}
