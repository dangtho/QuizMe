package com.dangtho.quizeme.domain.deeplink

import com.dangtho.quizeme.domain.model.DeepLinkDestination
import com.dangtho.quizeme.domain.model.QuizId
import java.net.URI

private val VALID_QUIZ_ID = Regex("[A-Za-z0-9](?:[A-Za-z0-9._-]{0,98}[A-Za-z0-9])?")

class DeepLinkParser(
    private val customScheme: String = "vibecheck",
    private val customHost: String = "quiz",
    private val webHost: String = "vibecheck.app",
) {
    fun parse(rawLink: String?): DeepLinkDestination? {
        val value = rawLink?.trim()?.takeIf(String::isNotEmpty) ?: return null
        val uri = runCatching { URI(value) }.getOrNull() ?: return null
        if (uri.query != null || uri.fragment != null || uri.userInfo != null || uri.port != -1) {
            return null
        }

        val quizId = when {
            uri.scheme.equals(customScheme, ignoreCase = true) &&
                uri.host.equals(customHost, ignoreCase = true) -> singlePathSegment(uri.path)
            uri.scheme.equals("https", ignoreCase = true) &&
                uri.host.equals(webHost, ignoreCase = true) -> {
                val segments = pathSegments(uri.path)
                segments.takeIf { it.size == 2 && it.first() == "quiz" }?.last()
            }
            else -> null
        } ?: return null

        return quizId.takeIf(VALID_QUIZ_ID::matches)
            ?.let { DeepLinkDestination.Quiz(QuizId(it)) }
    }

    private fun singlePathSegment(path: String?): String? =
        pathSegments(path).singleOrNull()

    private fun pathSegments(path: String?): List<String> =
        path.orEmpty().split('/').filter(String::isNotEmpty)
}

class DeepLinkBuilder(
    private val scheme: String = "vibecheck",
    private val quizHost: String = "quiz",
) {
    fun buildQuizLink(quizId: QuizId): String {
        require(VALID_QUIZ_ID.matches(quizId.value)) { "Invalid quiz ID" }
        return "$scheme://$quizHost/${quizId.value}"
    }
}
