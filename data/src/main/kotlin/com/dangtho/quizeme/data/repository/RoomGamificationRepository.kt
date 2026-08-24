package com.dangtho.quizeme.data.repository

import androidx.room.withTransaction
import com.dangtho.quizeme.data.local.database.VibeCheckDatabase
import com.dangtho.quizeme.data.local.database.dao.GamificationDao
import com.dangtho.quizeme.data.local.database.entity.DailyChallengeEntity
import com.dangtho.quizeme.data.local.database.entity.GamificationAchievementEntity
import com.dangtho.quizeme.data.local.database.entity.GamificationCompletionEntity
import com.dangtho.quizeme.data.local.database.entity.GamificationProfileEntity
import com.dangtho.quizeme.domain.gamification.AchievementDefinitions
import com.dangtho.quizeme.domain.gamification.AchievementEvaluationInput
import com.dangtho.quizeme.domain.gamification.AchievementEvaluator
import com.dangtho.quizeme.domain.gamification.LevelProgression
import com.dangtho.quizeme.domain.gamification.StreakCalculator
import com.dangtho.quizeme.domain.gamification.XpRewardCalculator
import com.dangtho.quizeme.domain.model.AchievementState
import com.dangtho.quizeme.domain.model.DailyChallenge
import com.dangtho.quizeme.domain.model.GamificationCompletion
import com.dangtho.quizeme.domain.model.GamificationOperationResult
import com.dangtho.quizeme.domain.model.GamificationProfile
import com.dangtho.quizeme.domain.model.GamificationRewardResult
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizCompletionRewardContext
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.model.RewardBonus
import com.dangtho.quizeme.domain.model.Xp
import com.dangtho.quizeme.domain.repository.GamificationRepository
import java.time.Instant
import java.time.LocalDate
import java.util.concurrent.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class RoomGamificationRepository(
    private val database: VibeCheckDatabase,
    private val dao: GamificationDao = database.gamificationDao(),
    private val levels: LevelProgression = LevelProgression(),
    private val rewards: XpRewardCalculator = XpRewardCalculator(),
    private val streaks: StreakCalculator = StreakCalculator(),
    private val achievements: AchievementEvaluator = AchievementEvaluator(),
) : GamificationRepository {
    override fun observeProfile(): Flow<GamificationProfile> = combine(
        dao.observeProfile(),
        dao.observeCompletions(),
        dao.observeUnlockedAchievements(),
    ) { profile, completions, unlocked ->
        (profile ?: GamificationProfileEntity()).toDomain(completions, unlocked.size)
    }

    override fun observeAchievements(): Flow<List<AchievementState>> = combine(
        dao.observeProfile(),
        dao.observeCompletions(),
        dao.observeUnlockedAchievements(),
    ) { profileEntity, completionEntities, unlockedEntities ->
        val profile = profileEntity ?: GamificationProfileEntity()
        val unlocked = unlockedEntities.associateBy { it.achievementId }
        val input = evaluationInput(
            profile = profile,
            completions = completionEntities,
            dailyChallengesCompleted = completionEntities.count { it.wasDailyChallenge },
        )
        AchievementDefinitions.all.map { definition ->
            AchievementState(
                definition = definition,
                progress = achievements.progress(definition, input),
                unlockedAt = unlocked[definition.id]?.let { Instant.ofEpochMilli(it.unlockedAtEpochMillis) },
            )
        }
    }

    override fun observeCompletions(): Flow<List<GamificationCompletion>> =
        dao.observeCompletions().map { items -> items.map { it.toDomain() } }

    override fun observeDailyChallenge(date: LocalDate): Flow<DailyChallenge?> =
        dao.observeDailyChallenge(date.toEpochDay()).map { it?.toDomain() }

    override suspend fun saveDailyChallenge(
        challenge: DailyChallenge,
    ): GamificationOperationResult<DailyChallenge> = safely {
        database.withTransaction {
            val existing = dao.getDailyChallenge(challenge.date.toEpochDay())
            if (existing == null) dao.upsertDailyChallenge(challenge.toEntity())
            dao.deleteChallengesBefore(challenge.date.minusDays(35).toEpochDay())
            (existing?.toDomain() ?: challenge)
        }
    }

    override suspend fun awardQuizCompletion(
        context: QuizCompletionRewardContext,
    ): GamificationOperationResult<GamificationRewardResult> = safely {
        database.withTransaction { awardInTransaction(context) }
    }

    private suspend fun awardInTransaction(context: QuizCompletionRewardContext): GamificationRewardResult {
        val storedProfile = dao.getProfile() ?: GamificationProfileEntity()
        if (dao.hasCompletion(context.completionId.value)) {
            val level = levels.levelFor(Xp(storedProfile.totalXp))
            return GamificationRewardResult(
                completionId = context.completionId,
                xpAwarded = Xp(0),
                bonuses = emptySet(),
                previousLevel = level,
                newLevel = level,
                currentStreak = storedProfile.currentStreak,
                newlyUnlockedAchievements = emptyList(),
                dailyChallengeCompleted = false,
                alreadyProcessed = true,
            )
        }

        val previousCompletions = dao.getCompletions()
        val challenge = dao.getDailyChallenge(context.activeDate.toEpochDay())
        val isDaily = challenge?.quizId == context.quizId.value && challenge.completedAtEpochMillis == null
        val calculated = rewards.calculate(
            firstQuizOfDay = previousCompletions.none { it.activeEpochDay == context.activeDate.toEpochDay() },
            dailyChallenge = isDaily,
        )
        val streak = streaks.calculate(
            storedProfile.lastActiveEpochDay?.let(LocalDate::ofEpochDay),
            context.activeDate,
            storedProfile.currentStreak,
            storedProfile.longestStreak,
        )
        val completion = GamificationCompletionEntity(
            completionId = context.completionId.value,
            quizId = context.quizId.value,
            category = context.category.name,
            completedAtEpochMillis = context.completedAt.toEpochMilli(),
            activeEpochDay = context.activeDate.toEpochDay(),
            wasDailyChallenge = isDaily,
        )
        val allCompletions = previousCompletions + completion
        val previouslyUnlocked = dao.getUnlockedAchievements().map { it.achievementId }.toMutableSet()
        val newlyUnlocked = mutableListOf<com.dangtho.quizeme.domain.model.AchievementDefinition>()
        var totalXp = Math.addExact(storedProfile.totalXp, calculated.xp.value)
        while (true) {
            val candidateProfile = storedProfile.copy(
                totalXp = totalXp,
                currentStreak = streak.currentStreak,
                longestStreak = streak.longestStreak,
                lastActiveEpochDay = context.activeDate.toEpochDay(),
                favoriteCountSnapshot = context.favoriteCount,
            )
            val input = evaluationInput(
                candidateProfile,
                allCompletions,
                dao.getCompletedDailyChallengeCount() + if (isDaily) 1 else 0,
            )
            val unlockedThisPass = achievements.newlyUnlocked(input, previouslyUnlocked)
            if (unlockedThisPass.isEmpty()) break
            newlyUnlocked += unlockedThisPass
            previouslyUnlocked += unlockedThisPass.map { it.id }
            totalXp = unlockedThisPass.fold(totalXp) { xp, definition ->
                Math.addExact(xp, definition.rewardXp.value)
            }
        }
        val updatedProfile = storedProfile.copy(
            totalXp = totalXp,
            currentStreak = streak.currentStreak,
            longestStreak = streak.longestStreak,
            lastActiveEpochDay = context.activeDate.toEpochDay(),
            favoriteCountSnapshot = context.favoriteCount,
        )
        dao.insertCompletion(completion)
        dao.insertAchievements(newlyUnlocked.map {
            GamificationAchievementEntity(it.id, context.completedAt.toEpochMilli())
        })
        dao.upsertProfile(updatedProfile)
        if (isDaily) {
            dao.upsertDailyChallenge(
                requireNotNull(challenge).copy(
                    completedAtEpochMillis = context.completedAt.toEpochMilli(),
                    resultId = context.completionId.value,
                ),
            )
        }
        val achievementXp = newlyUnlocked.sumOf { it.rewardXp.value }
        return GamificationRewardResult(
            completionId = context.completionId,
            xpAwarded = Xp(calculated.xp.value + achievementXp),
            bonuses = calculated.bonuses + if (newlyUnlocked.isNotEmpty()) setOf(RewardBonus.ACHIEVEMENT) else emptySet(),
            previousLevel = levels.levelFor(Xp(storedProfile.totalXp)),
            newLevel = levels.levelFor(Xp(totalXp)),
            currentStreak = streak.currentStreak,
            newlyUnlockedAchievements = newlyUnlocked,
            dailyChallengeCompleted = isDaily,
        )
    }

    private fun evaluationInput(
        profile: GamificationProfileEntity,
        completions: List<GamificationCompletionEntity>,
        dailyChallengesCompleted: Int,
    ) = AchievementEvaluationInput(
        totalCompletions = completions.size,
        level = levels.levelFor(Xp(profile.totalXp)),
        streak = profile.currentStreak,
        categoriesExplored = completions.map { it.category }.distinct().size,
        favoriteCount = profile.favoriteCountSnapshot,
        categoryCompletions = completions.groupBy { QuizCategory.valueOf(it.category) }
            .mapValues { (_, values) -> values.map { it.quizId }.distinct().size },
        dailyChallengesCompleted = dailyChallengesCompleted,
    )

    private suspend fun <T> safely(block: suspend () -> T): GamificationOperationResult<T> = try {
        GamificationOperationResult.Success(block())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        GamificationOperationResult.Failure
    }

    private fun GamificationProfileEntity.toDomain(
        completions: List<GamificationCompletionEntity>,
        achievementCount: Int,
    ) = GamificationProfile(
        totalXp = Xp(totalXp),
        levelProgress = levels.progress(Xp(totalXp)),
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        lastActiveDate = lastActiveEpochDay?.let(LocalDate::ofEpochDay),
        totalQuizCompletions = completions.size,
        uniqueQuizCompletions = completions.map { it.quizId }.distinct().size,
        achievementCount = achievementCount,
    )

    private fun GamificationCompletionEntity.toDomain() = GamificationCompletion(
        ResultId(completionId),
        QuizId(quizId),
        QuizCategory.valueOf(category),
        Instant.ofEpochMilli(completedAtEpochMillis),
        LocalDate.ofEpochDay(activeEpochDay),
        wasDailyChallenge,
    )

    private fun DailyChallengeEntity.toDomain() = DailyChallenge(
        LocalDate.ofEpochDay(dateEpochDay),
        QuizId(quizId),
        completedAtEpochMillis?.let(Instant::ofEpochMilli),
        resultId?.let(::ResultId),
    )

    private fun DailyChallenge.toEntity() = DailyChallengeEntity(
        date.toEpochDay(),
        quizId.value,
        completedAt?.toEpochMilli(),
        resultId?.value,
    )
}
