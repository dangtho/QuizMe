package com.dangtho.quizeme.domain.repository

import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.UserDiscoverySignal
import java.time.Instant
import kotlinx.coroutines.flow.Flow

interface DiscoveryRepository {
    fun observeSignals(): Flow<List<UserDiscoverySignal>>

    suspend fun recordQuizOpened(quizId: QuizId, category: QuizCategory, at: Instant)

    suspend fun recordQuizCompleted(quizId: QuizId, category: QuizCategory, at: Instant)

    suspend fun setFavorite(quizId: QuizId, category: QuizCategory, favorite: Boolean, at: Instant)

    suspend fun recordSearchInteraction(quizId: QuizId, category: QuizCategory, at: Instant)
}
