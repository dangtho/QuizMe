package com.dangtho.quizeme.navigation

object AppRoute {
    const val Home = "home"
    const val Explore = "explore"
    const val Profile = "profile"

    object QuizDetail {
        const val QuizIdArgument = "quizId"
        const val Pattern = "quiz/{$QuizIdArgument}"
    }

    object QuizPlayer {
        const val QuizIdArgument = "quizId"
        const val Pattern = "quiz/{$QuizIdArgument}/play"
    }

    object Result {
        const val ResultIdArgument = "resultId"
        const val Pattern = "result/{$ResultIdArgument}"
    }

    const val History = "history"
    const val Favorites = "favorites"
    const val Search = "search"
    const val Settings = "settings"
}
