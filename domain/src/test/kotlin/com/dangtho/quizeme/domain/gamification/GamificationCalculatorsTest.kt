package com.dangtho.quizeme.domain.gamification

import com.dangtho.quizeme.domain.model.AchievementRequirementType
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizStatus
import com.dangtho.quizeme.domain.model.ThumbnailKey
import com.dangtho.quizeme.domain.model.Xp
import java.time.Instant
import java.time.LocalDate
import kotlin.time.Duration.Companion.minutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GamificationCalculatorsTest {
    private val levels = LevelProgression()

    @Test
    fun levelProgression_handlesThresholdsAndMultipleLevelJump() {
        assertEquals(1, levels.levelFor(Xp(0)))
        assertEquals(1, levels.levelFor(Xp(99)))
        assertEquals(2, levels.levelFor(Xp(100)))
        assertEquals(3, levels.levelFor(Xp(250)))
        assertEquals(5, levels.levelFor(Xp(700)))
        assertEquals(50, levels.progress(Xp(150)).currentLevelXp.value)
        assertEquals(100, levels.progress(Xp(150)).xpToNextLevel.value)
    }

    @Test
    fun streak_sameDayDoesNotIncrement_nextDayDoes_andMissedDayRestarts() {
        val calculator = StreakCalculator()
        val today = LocalDate.of(2026, 8, 24)
        assertEquals(4, calculator.calculate(today, today, 4, 7).currentStreak)
        assertTrue(calculator.calculate(today, today, 4, 7).activeToday)
        assertEquals(5, calculator.calculate(today, today.plusDays(1), 4, 7).currentStreak)
        assertEquals(1, calculator.calculate(today, today.plusDays(2), 4, 7).currentStreak)
        assertEquals(1, calculator.calculate(LocalDate.of(2025, 12, 30), LocalDate.of(2026, 1, 1), 9, 9).currentStreak)
        assertEquals(10, calculator.calculate(LocalDate.of(2025, 12, 31), LocalDate.of(2026, 1, 1), 9, 9).longestStreak)
    }

    @Test
    fun streak_handlesMonthBoundaryAndLeapDay() {
        val calculator = StreakCalculator()
        assertEquals(
            3,
            calculator.calculate(LocalDate.of(2026, 1, 31), LocalDate.of(2026, 2, 1), 2, 4).currentStreak,
        )
        assertEquals(
            8,
            calculator.calculate(LocalDate.of(2028, 2, 28), LocalDate.of(2028, 2, 29), 7, 7).currentStreak,
        )
    }

    @Test
    fun rewardCalculator_centralizesBaseAndBonuses() {
        val reward = XpRewardCalculator().calculate(firstQuizOfDay = true, dailyChallenge = true)
        assertEquals(175, reward.xp.value)
        assertEquals(2, reward.bonuses.size)
    }

    @Test
    fun dailyChallenge_isStableFiltersHiddenAndHandlesEmpty() {
        val selector = DailyChallengeSelector()
        val date = LocalDate.of(2026, 8, 24)
        val quizzes = listOf(quiz("a"), quiz("b"), quiz("hidden", QuizStatus.Hidden))
        assertEquals(selector.select(date, quizzes), selector.select(date, quizzes.reversed()))
        assertNotEquals(selector.select(date, quizzes), selector.select(date.plusDays(1), quizzes))
        assertNull(selector.select(date, emptyList()))
        assertFalse(selector.select(date, quizzes) == QuizId("hidden"))
    }

    @Test
    fun achievementEvaluator_unlocksOnlySatisfiedAndNotPreviouslyUnlocked() {
        val evaluator = AchievementEvaluator()
        val input = AchievementEvaluationInput(
            totalCompletions = 5,
            level = 2,
            streak = 3,
            categoriesExplored = 2,
            favoriteCount = 0,
            categoryCompletions = mapOf(QuizCategory.Developer to 1),
            dailyChallengesCompleted = 0,
        )
        val unlocked = evaluator.newlyUnlocked(input, setOf("first_quiz"))
        assertTrue(unlocked.any { it.id == "complete_5" })
        assertTrue(unlocked.any { it.requirementType == AchievementRequirementType.STREAK })
        assertFalse(unlocked.any { it.id == "first_quiz" })
    }

    @Test
    fun categoryProgress_countsUniqueQuizIdsOnly() {
        val quizzes = listOf(quiz("a"), quiz("b"), quiz("c", category = QuizCategory.Anime))
        val progress = CategoryProgressCalculator().calculate(
            quizzes,
            setOf(QuizId("a"), QuizId("a"), QuizId("c")),
        )
        assertEquals(1, progress.first { it.category == QuizCategory.Developer }.completed)
        assertEquals(2, progress.first { it.category == QuizCategory.Developer }.available)
        assertEquals(1f, progress.first { it.category == QuizCategory.Anime }.progress)
    }

    private fun quiz(
        id: String,
        status: QuizStatus = QuizStatus.Published,
        category: QuizCategory = QuizCategory.Developer,
    ) = Quiz(
        QuizId(id),
        id,
        "description",
        category,
        ThumbnailKey("developer"),
        10,
        3.minutes,
        emptySet(),
        status,
        createdAt = Instant.EPOCH,
    )
}
