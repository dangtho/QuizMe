package com.dangtho.quizeme.navigation

import android.net.Uri

object AppRoute {
    const val Home = "home"
    const val Explore = "explore"
    const val Profile = "profile"

    object QuizDetail {
        const val QuizIdArgument = "quizId"
        const val Pattern = "quiz/{$QuizIdArgument}"

        fun create(quizId: String): String = "quiz/${Uri.encode(quizId)}"
    }

    object QuizPlayer {
        const val QuizIdArgument = "quizId"
        const val Pattern = "quiz/{$QuizIdArgument}/play"

        fun create(quizId: String): String = "quiz/${Uri.encode(quizId)}/play"
    }

    object Result {
        const val ResultIdArgument = "resultId"
        const val Pattern = "result/{$ResultIdArgument}"

        fun create(resultId: String): String = "result/${Uri.encode(resultId)}"
    }

    object ShareResult {
        const val ResultIdArgument = "resultId"
        const val Pattern = "result/{$ResultIdArgument}/share"

        fun create(resultId: String): String = "result/${Uri.encode(resultId)}/share"
    }

    const val History = "history"
    const val Favorites = "favorites"
    const val Search = "search"
    object Category {
        const val CategoryIdArgument = "categoryId"
        const val Pattern = "category/{$CategoryIdArgument}"
        fun create(categoryId: String) = "category/${Uri.encode(categoryId)}"
    }
    const val Settings = "settings"
}
