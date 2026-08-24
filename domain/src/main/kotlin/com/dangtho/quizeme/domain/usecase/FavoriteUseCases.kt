package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.repository.FavoriteRepository
import com.dangtho.quizeme.domain.repository.DiscoveryRepository
import com.dangtho.quizeme.domain.repository.QuizRepository
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import java.time.Instant
import java.util.concurrent.CancellationException

class AddFavoriteQuizUseCase(
    private val repository: FavoriteRepository,
    private val discoveryRepository: DiscoveryRepository? = null,
    private val quizRepository: QuizRepository? = null,
) {
    suspend operator fun invoke(favorite: FavoriteQuiz): PersistenceOperationResult {
        val result = repository.addFavorite(favorite)
        if (result == PersistenceOperationResult.Success) {
            trackFavorite(favorite.quizId, true, favorite.createdAt, discoveryRepository, quizRepository)
        }
        return result
    }
}

class RemoveFavoriteQuizUseCase(
    private val repository: FavoriteRepository,
    private val discoveryRepository: DiscoveryRepository? = null,
    private val quizRepository: QuizRepository? = null,
    private val now: () -> Instant = Instant::now,
) {
    suspend operator fun invoke(quizId: QuizId): PersistenceOperationResult {
        val result = repository.removeFavorite(quizId)
        if (result == PersistenceOperationResult.Success) {
            trackFavorite(quizId, false, now(), discoveryRepository, quizRepository)
        }
        return result
    }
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

private suspend fun trackFavorite(
    quizId: QuizId,
    favorite: Boolean,
    at: Instant,
    discoveryRepository: DiscoveryRepository?,
    quizRepository: QuizRepository?,
) {
    if (discoveryRepository == null || quizRepository == null) return
    try {
        val detail = quizRepository.getQuizById(quizId)
        if (detail is QuizCatalogResult.Success) {
            discoveryRepository.setFavorite(quizId, detail.value.quiz.category, favorite, at)
        }
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        // Favorite persistence remains the source of truth if optional discovery tracking fails.
    }
}
