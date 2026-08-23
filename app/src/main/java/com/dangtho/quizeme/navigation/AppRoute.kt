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

    const val History = "history"
    const val Favorites = "favorites"
    const val Search = "search"
    const val Settings = "settings"
}
