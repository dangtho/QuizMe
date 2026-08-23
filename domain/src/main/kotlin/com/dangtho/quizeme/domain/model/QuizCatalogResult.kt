package com.dangtho.quizeme.domain.model

sealed interface QuizCatalogResult<out T> {
    data class Success<T>(val value: T) : QuizCatalogResult<T>
    data class Failure(val error: QuizCatalogError) : QuizCatalogResult<Nothing>
}

sealed interface QuizCatalogError {
    data object ContentUnavailable : QuizCatalogError
    data object ContentParseError : QuizCatalogError
    data object InvalidQuizData : QuizCatalogError
    data class QuizNotFound(val quizId: QuizId) : QuizCatalogError
    data object Unknown : QuizCatalogError
}
