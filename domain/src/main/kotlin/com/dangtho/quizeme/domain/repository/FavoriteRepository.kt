package com.dangtho.quizeme.domain.repository

import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.QuizId
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    suspend fun addFavorite(favorite: FavoriteQuiz): PersistenceOperationResult
    suspend fun removeFavorite(quizId: QuizId): PersistenceOperationResult
    fun isFavorite(quizId: QuizId): Flow<Boolean>
    fun getFavorites(): Flow<List<FavoriteQuiz>>
    fun getFavoriteCount(): Flow<Int>
}
