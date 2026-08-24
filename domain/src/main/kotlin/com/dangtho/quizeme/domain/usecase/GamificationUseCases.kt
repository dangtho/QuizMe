package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.gamification.AchievementEvaluationInput
import com.dangtho.quizeme.domain.gamification.AchievementEvaluator
import com.dangtho.quizeme.domain.gamification.CategoryProgressCalculator
import com.dangtho.quizeme.domain.gamification.DailyChallengeSelector
import com.dangtho.quizeme.domain.model.AchievementState
import com.dangtho.quizeme.domain.model.DailyChallenge
import com.dangtho.quizeme.domain.model.GamificationOperationResult
import com.dangtho.quizeme.domain.model.GamificationHome
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizCompletionRewardContext
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.UserStatistics
import com.dangtho.quizeme.domain.repository.FavoriteRepository
import com.dangtho.quizeme.domain.repository.GamificationRepository
import com.dangtho.quizeme.domain.repository.QuizRepository
import java.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

fun interface CurrentDateProvider { fun currentDate(): LocalDate }

class GetGamificationProfileUseCase(private val repository: GamificationRepository) {
    operator fun invoke() = repository.observeProfile()
}

class AwardQuizCompletionRewardUseCase(
    private val repository: GamificationRepository,
    private val favoriteRepository: FavoriteRepository,
    private val currentDate: CurrentDateProvider,
) {
    suspend operator fun invoke(
        completionId: com.dangtho.quizeme.domain.model.ResultId,
        quizId: QuizId,
        category: com.dangtho.quizeme.domain.model.QuizCategory,
        completedAt: Instant,
    ) = repository.awardQuizCompletion(
        QuizCompletionRewardContext(
            completionId,
            quizId,
            category,
            completedAt,
            currentDate.currentDate(),
            favoriteRepository.getFavoriteCount().first(),
        ),
    )
}

class GetDailyChallengeUseCase(
    private val repository: GamificationRepository,
    private val quizRepository: QuizRepository,
    private val selector: DailyChallengeSelector,
    private val currentDate: CurrentDateProvider,
) {
    suspend operator fun invoke(): GamificationOperationResult<DailyChallenge?> {
        val date = currentDate.currentDate()
        repository.observeDailyChallenge(date).first()?.let {
            return GamificationOperationResult.Success(it)
        }
        return when (val catalog = quizRepository.getQuizzes()) {
            is QuizCatalogResult.Failure -> GamificationOperationResult.Failure
            is QuizCatalogResult.Success -> {
                val quizId = selector.select(date, catalog.value)
                    ?: return GamificationOperationResult.Success(null)
                repository.saveDailyChallenge(DailyChallenge(date, quizId))
            }
        }
    }
}

class ObserveDailyChallengeUseCase(
    private val repository: GamificationRepository,
    private val currentDate: CurrentDateProvider,
) {
    operator fun invoke() = repository.observeDailyChallenge(currentDate.currentDate())
}

class GetGamificationHomeUseCase(
    private val repository: GamificationRepository,
    private val quizRepository: QuizRepository,
    private val getDailyChallenge: GetDailyChallengeUseCase,
) {
    suspend operator fun invoke(): Flow<GamificationOperationResult<GamificationHome>> {
        val ensured = getDailyChallenge()
        val challenge = (ensured as? GamificationOperationResult.Success)?.value
        val quiz = challenge?.let { daily ->
            (quizRepository.getQuizById(daily.quizId) as? QuizCatalogResult.Success)?.value?.quiz
        }
        val challengeFlow = challenge?.let { repository.observeDailyChallenge(it.date) } ?: flowOf(null)
        return combine(repository.observeProfile(), challengeFlow) { profile, currentChallenge ->
            GamificationOperationResult.Success(GamificationHome(profile, currentChallenge, quiz))
        }
    }
}

class GetAchievementsUseCase(private val repository: GamificationRepository) {
    operator fun invoke(): Flow<List<AchievementState>> = repository.observeAchievements()
}

class GetProgressStatisticsUseCase(
    private val repository: GamificationRepository,
    private val quizRepository: QuizRepository,
    private val favoriteRepository: FavoriteRepository,
    private val categoryProgressCalculator: CategoryProgressCalculator,
) {
    suspend operator fun invoke(): Flow<GamificationOperationResult<UserStatistics>> {
        val catalog = quizRepository.getQuizzes()
        if (catalog !is QuizCatalogResult.Success) {
            return kotlinx.coroutines.flow.flowOf(GamificationOperationResult.Failure)
        }
        return combine(
            repository.observeProfile(),
            repository.observeCompletions(),
            repository.observeAchievements(),
            favoriteRepository.getFavoriteCount(),
        ) { profile, completions, achievements, favorites ->
            val completedIds = completions.map { it.quizId }.toSet()
            GamificationOperationResult.Success(
                UserStatistics(
                    profile = profile,
                    categoriesExplored = completions.map { it.category }.distinct().size,
                    favoriteCount = favorites,
                    categoryProgress = categoryProgressCalculator.calculate(catalog.value, completedIds),
                    achievements = achievements,
                ),
            )
        }
    }
}

class EvaluateAchievementsUseCase(private val evaluator: AchievementEvaluator) {
    operator fun invoke(input: AchievementEvaluationInput, unlockedIds: Set<String>) =
        evaluator.newlyUnlocked(input, unlockedIds)
}
