package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.repository.FavoriteRepository

class AddFavoriteQuizUseCase(private val repository: FavoriteRepository) {
    suspend operator fun invoke(favorite: FavoriteQuiz) = repository.addFavorite(favorite)
}

class RemoveFavoriteQuizUseCase(private val repository: FavoriteRepository) {
    suspend operator fun invoke(quizId: QuizId) = repository.removeFavorite(quizId)
}

class IsQuizFavoriteUseCase(private val repository: FavoriteRepository) {
    operator fun invoke(quizId: QuizId) = repository.isFavorite(quizId)
}

class GetFavoriteQuizzesUseCase(private val repository: FavoriteRepository) {
    operator fun invoke() = repository.getFavorites()
}

class GetFavoriteCountUseCase(private val repository: FavoriteRepository) {
    operator fun invoke() = repository.getFavoriteCount()
}
