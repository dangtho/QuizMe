package com.dangtho.quizeme.domain.repository

import com.dangtho.quizeme.domain.model.AchievementState
import com.dangtho.quizeme.domain.model.DailyChallenge
import com.dangtho.quizeme.domain.model.GamificationCompletion
import com.dangtho.quizeme.domain.model.GamificationOperationResult
import com.dangtho.quizeme.domain.model.GamificationProfile
import com.dangtho.quizeme.domain.model.GamificationRewardResult
import com.dangtho.quizeme.domain.model.QuizCompletionRewardContext
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface GamificationRepository {
    fun observeProfile(): Flow<GamificationProfile>
    fun observeAchievements(): Flow<List<AchievementState>>
    fun observeCompletions(): Flow<List<GamificationCompletion>>
    fun observeDailyChallenge(date: LocalDate): Flow<DailyChallenge?>
    suspend fun saveDailyChallenge(challenge: DailyChallenge): GamificationOperationResult<DailyChallenge>
    suspend fun awardQuizCompletion(
        context: QuizCompletionRewardContext,
    ): GamificationOperationResult<GamificationRewardResult>
}
