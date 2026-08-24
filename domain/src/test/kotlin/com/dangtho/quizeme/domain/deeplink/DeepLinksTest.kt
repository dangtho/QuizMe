package com.dangtho.quizeme.domain.deeplink

import com.dangtho.quizeme.domain.model.DeepLinkDestination
import com.dangtho.quizeme.domain.model.QuizId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class DeepLinksTest {
    private val parser = DeepLinkParser()
    private val builder = DeepLinkBuilder()

    @Test
    fun parser_acceptsCanonicalAndPreparedHttpsQuizLinks() {
        val expected = DeepLinkDestination.Quiz(QuizId("quiz_001"))
        assertEquals(expected, parser.parse("vibecheck://quiz/quiz_001"))
        assertEquals(expected, parser.parse("https://vibecheck.app/quiz/quiz_001"))
    }

    @Test
    fun parser_rejectsMissingMalformedAndUnexpectedValues() {
        assertNull(parser.parse("vibecheck://quiz/"))
        assertNull(parser.parse("vibecheck://unknown/quiz_001"))
        assertNull(parser.parse("vibecheck://quiz/quiz_001/extra"))
        assertNull(parser.parse("vibecheck://quiz/../private"))
        assertNull(parser.parse("vibecheck://quiz/.."))
        assertNull(parser.parse("vibecheck://quiz/quiz_001?unexpected=true"))
        assertNull(parser.parse(null))
    }

    @Test
    fun builder_isCanonicalAndRejectsInvalidIds() {
        assertEquals(
            "vibecheck://quiz/quiz_001",
            builder.buildQuizLink(QuizId("quiz_001")),
        )
        assertThrows(IllegalArgumentException::class.java) {
            builder.buildQuizLink(QuizId("quiz/id"))
        }
    }
}
