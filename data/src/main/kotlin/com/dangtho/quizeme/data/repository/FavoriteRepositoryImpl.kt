package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.data.local.database.FavoriteQuizLocalDataSource
import com.dangtho.quizeme.data.mapper.toDomain
import com.dangtho.quizeme.data.mapper.toEntity
import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.repository.FavoriteRepository
import java.util.concurrent.CancellationException
import kotlinx.coroutines.flow.map

class FavoriteRepositoryImpl(
    private val localDataSource: FavoriteQuizLocalDataSource,
) : FavoriteRepository {
    override suspend fun addFavorite(favorite: FavoriteQuiz) = write {
        localDataSource.addFavorite(favorite.toEntity())
    }

    override suspend fun removeFavorite(quizId: QuizId) = write {
        localDataSource.removeFavorite(quizId.value)
    }

    override fun isFavorite(quizId: QuizId) = localDataSource.isFavorite(quizId.value)
    override fun getFavorites() = localDataSource.getFavorites().map { values ->
        values.map { it.toDomain() }
    }
    override fun getFavoriteCount() = localDataSource.getFavoriteCount()

    private suspend fun write(block: suspend () -> Unit): PersistenceOperationResult = try {
        block()
        PersistenceOperationResult.Success
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        PersistenceOperationResult.Failure
    }
}
