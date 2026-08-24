package com.dangtho.quizeme.domain.model

sealed interface DeepLinkDestination {
    data class Quiz(val quizId: QuizId) : DeepLinkDestination
}

enum class QuizEntryPoint {
    NORMAL,
    DEEP_LINK,
    SEARCH,
    CATEGORY,
    FAVORITE,
    HISTORY,
    RECOMMENDED,
}
