package com.dangtho.quizeme.domain.engine

import com.dangtho.quizeme.domain.model.DiscoveryContext
import com.dangtho.quizeme.domain.model.PERSONALIZATION_INTERACTION_THRESHOLD
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizStatus
import com.dangtho.quizeme.domain.model.Recommendation
import com.dangtho.quizeme.domain.model.RecommendationReason
import com.dangtho.quizeme.domain.model.RecommendationSource
import com.dangtho.quizeme.domain.model.RecommendationWeights
import com.dangtho.quizeme.domain.model.UserDiscoverySignal
import java.time.Duration
import java.time.Instant
import kotlin.math.max

class RecommendationEngine(
    private val weights: RecommendationWeights = RecommendationWeights(),
) {
    fun hasPersonalization(signals: List<UserDiscoverySignal>): Boolean =
        signals.sumOf { signal ->
            signal.completedCount +
                (if (signal.isFavorite) 1 else 0) +
                (if (signal.openedCount > 0) 1 else 0)
        } >= PERSONALIZATION_INTERACTION_THRESHOLD

    fun categoryAffinity(
        signals: List<UserDiscoverySignal>,
        now: Instant,
    ): Map<QuizCategory, Double> = signals.groupBy(UserDiscoverySignal::category).mapValues { (_, values) ->
        values.sumOf { signal ->
            val open = weights.openAffinity * signal.openedCount.coerceAtMost(3) *
                recencyMultiplier(signal.lastOpenedAt, now)
            val completed = weights.completionAffinity * signal.completedCount.coerceAtMost(3) *
                recencyMultiplier(signal.lastCompletedAt, now)
            val favorite = if (signal.isFavorite) {
                weights.favoriteAffinity * recencyMultiplier(signal.favoriteChangedAt ?: signal.lastInteractionAt, now)
            } else 0.0
            val search = weights.searchAffinity * signal.searchCount.coerceAtMost(2) *
                recencyMultiplier(signal.lastSearchedAt, now)
            open + completed + favorite + search
        }
    }

    fun recommend(
        quizzes: List<Quiz>,
        signals: List<UserDiscoverySignal>,
        now: Instant,
        count: Int = 5,
        context: DiscoveryContext = DiscoveryContext.HOME,
        currentQuizId: QuizId? = null,
    ): List<Recommendation> {
        if (count <= 0) return emptyList()
        val available = quizzes.filter { it.status != QuizStatus.Hidden && it.id != currentQuizId }
        if (available.isEmpty()) return emptyList()
        val validIds = available.mapTo(mutableSetOf(), Quiz::id)
        val validSignals = signals.filter { it.quizId in validIds || it.quizId == currentQuizId }
        if (!hasPersonalization(validSignals)) {
            return fallback(available, now, count)
        }
        val affinities = categoryAffinity(validSignals, now)
        val quizById = quizzes.associateBy(Quiz::id)
        val completedIds = validSignals.filter { it.completedCount > 0 }.mapTo(mutableSetOf(), UserDiscoverySignal::quizId)
        val tagAffinity = buildTagAffinity(validSignals, quizById, now)
        val favoriteCategories = validSignals.filter(UserDiscoverySignal::isFavorite).mapTo(mutableSetOf(), UserDiscoverySignal::category)
        val recentCompletedCategories = validSignals.filter { it.completedCount > 0 }
            .sortedByDescending(UserDiscoverySignal::lastCompletedAt)
            .map(UserDiscoverySignal::category)
            .toSet()
        val maxTrending = max(1, available.maxOf(Quiz::trendingScore))
        val maxPopularity = max(1, available.maxOf(Quiz::popularityScore))

        val candidates = available.map { quiz ->
            val categoryScore = (affinities[quiz.category] ?: 0.0) * weights.categoryAffinity
            val tagsScore = quiz.tags.sumOf { tagAffinity[it] ?: 0.0 }
            val editorial = weights.editorialTrending * quiz.trendingScore / maxTrending +
                weights.editorialPopularity * quiz.popularityScore / maxPopularity
            val freshness = freshnessScore(quiz, now)
            val completedPenalty = if (quiz.id in completedIds) weights.completedPenalty else 0.0
            val reason = when {
                quiz.category in favoriteCategories -> RecommendationReason.FAVORITE_CATEGORY
                quiz.category in recentCompletedCategories -> RecommendationReason.RECENTLY_COMPLETED
                tagsScore > 0.0 -> RecommendationReason.SIMILAR_TAG
                else -> RecommendationReason.DISCOVER_MORE
            }
            Recommendation(
                quizId = quiz.id,
                score = categoryScore + tagsScore + editorial + freshness - completedPenalty,
                reason = reason,
                source = if (context == DiscoveryContext.HOME) RecommendationSource.FOR_YOU else RecommendationSource.SIMILAR,
            )
        }
        return diversify(candidates, available.associateBy(Quiz::id), count, reserveExploration = true)
    }

    fun similar(
        current: Quiz,
        quizzes: List<Quiz>,
        count: Int = 4,
    ): List<Recommendation> {
        val candidates = quizzes.asSequence()
            .filter { it.status != QuizStatus.Hidden && it.id != current.id }
            .mapNotNull { quiz ->
                val sharedTags = current.tags.intersect(quiz.tags).size
                val sameCategory = quiz.category == current.category
                if (!sameCategory && sharedTags == 0) return@mapNotNull null
                val score = (if (sameCategory) weights.sameCategorySimilarity else 0.0) +
                    sharedTags * weights.sharedTag + quiz.popularityScore / 100.0
                Recommendation(
                    quizId = quiz.id,
                    score = score,
                    reason = if (sharedTags > 0) RecommendationReason.SIMILAR_TAG else RecommendationReason.SIMILAR_CATEGORY,
                    source = RecommendationSource.SIMILAR,
                    anchorQuizId = current.id,
                )
            }
            .sortedWith(recommendationComparator)
            .toList()
        return diversify(candidates, quizzes.associateBy(Quiz::id), count, reserveExploration = false)
    }

    fun trending(
        quizzes: List<Quiz>,
        signals: List<UserDiscoverySignal>,
        now: Instant,
        count: Int = 5,
    ): List<Recommendation> {
        val signalById = signals.associateBy(UserDiscoverySignal::quizId)
        val visible = quizzes.filter { it.status != QuizStatus.Hidden }
        val maxTrending = max(1, visible.maxOfOrNull(Quiz::trendingScore) ?: 1)
        return quizzes.asSequence().filter { it.status != QuizStatus.Hidden }.map { quiz ->
            val signal = signalById[quiz.id]
            val local = if (signal == null) 0.0 else {
                signal.openedCount.coerceAtMost(3) * weights.openAffinity * recencyMultiplier(signal.lastOpenedAt, now) +
                    signal.completedCount.coerceAtMost(3) * weights.completionAffinity * recencyMultiplier(signal.lastCompletedAt, now) +
                    if (signal.isFavorite) weights.favoriteAffinity else 0.0
            }
            Recommendation(
                quiz.id,
                weights.editorialTrending * quiz.trendingScore / maxTrending + local,
                RecommendationReason.POPULAR,
                RecommendationSource.TRENDING,
            )
        }.sortedWith(recommendationComparator).take(count).toList()
    }

    fun newest(quizzes: List<Quiz>, count: Int = 5): List<Recommendation> =
        quizzes.asSequence().filter { it.status != QuizStatus.Hidden }
            .sortedWith(compareByDescending<Quiz> { it.createdAt }.thenBy { it.id.value })
            .take(count)
            .mapIndexed { index, quiz ->
                Recommendation(
                    quiz.id,
                    (count - index).toDouble(),
                    RecommendationReason.NEW_CONTENT,
                    RecommendationSource.NEW,
                )
            }.toList()

    private fun fallback(quizzes: List<Quiz>, now: Instant, count: Int): List<Recommendation> {
        val ranked = quizzes.sortedWith(
            compareByDescending<Quiz> { freshnessScore(it, now) + it.trendingScore / 100.0 }
                .thenBy { it.id.value },
        ).map { quiz ->
            Recommendation(
                quiz.id,
                freshnessScore(quiz, now) + quiz.trendingScore / 100.0,
                if (freshnessScore(quiz, now) > 0.0) RecommendationReason.NEW_CONTENT else RecommendationReason.DISCOVER_MORE,
                RecommendationSource.EXPLORATION,
            )
        }
        return diversify(ranked, quizzes.associateBy(Quiz::id), count, reserveExploration = false)
    }

    private fun buildTagAffinity(
        signals: List<UserDiscoverySignal>,
        quizById: Map<QuizId, Quiz>,
        now: Instant,
    ): Map<String, Double> = buildMap {
        signals.forEach { signal ->
            val quiz = quizById[signal.quizId] ?: return@forEach
            val strength = signal.completedCount.coerceAtMost(2) * weights.completionAffinity +
                if (signal.isFavorite) weights.favoriteAffinity else 0.0
            val decayed = strength * recencyMultiplier(signal.lastInteractionAt, now)
            quiz.tags.forEach { tag -> put(tag, (get(tag) ?: 0.0) + decayed * 0.25) }
        }
    }

    private fun diversify(
        candidates: List<Recommendation>,
        quizzes: Map<QuizId, Quiz>,
        count: Int,
        reserveExploration: Boolean,
    ): List<Recommendation> {
        val remaining = candidates.distinctBy(Recommendation::quizId).toMutableList()
        val selected = mutableListOf<Recommendation>()
        val categoryCounts = mutableMapOf<QuizCategory, Int>()
        val personalizedSlots = if (reserveExploration && count >= 4) count - 1 else count
        while (remaining.isNotEmpty() && selected.size < personalizedSlots) {
            val next = remaining.minWithOrNull(
                compareBy<Recommendation> { recommendation ->
                    val category = quizzes[recommendation.quizId]?.category
                    -(recommendation.score - weights.categoryRepeatPenalty * (categoryCounts[category] ?: 0))
                }.thenBy { it.quizId.value },
            ) ?: break
            selected += next
            quizzes[next.quizId]?.category?.let { category -> categoryCounts[category] = (categoryCounts[category] ?: 0) + 1 }
            remaining.remove(next)
        }
        if (reserveExploration && selected.size < count && remaining.isNotEmpty()) {
            val leastUsed = remaining.sortedWith(
                compareBy<Recommendation> { categoryCounts[quizzes[it.quizId]?.category] ?: 0 }
                    .thenByDescending { quizzes[it.quizId]?.createdAt }
                    .thenBy { it.quizId.value },
            ).first()
            selected += leastUsed.copy(
                source = RecommendationSource.EXPLORATION,
                reason = RecommendationReason.DISCOVER_MORE,
            )
        }
        return selected.take(count)
    }

    private fun recencyMultiplier(at: Instant?, now: Instant): Double {
        if (at == null) return 0.0
        val days = Duration.between(at, now).toDays().coerceAtLeast(0)
        return when {
            days <= 7 -> 1.0
            days <= 30 -> 0.6
            days <= 90 -> 0.35
            else -> 0.15
        }
    }

    private fun freshnessScore(quiz: Quiz, now: Instant): Double {
        val ageDays = Duration.between(quiz.createdAt, now).toDays().coerceAtLeast(0)
        return when {
            ageDays <= 30 -> weights.freshness
            ageDays <= 90 -> weights.freshness * 0.5
            else -> 0.0
        }
    }

    private companion object {
        val recommendationComparator = compareByDescending<Recommendation> { it.score }
            .thenBy { it.quizId.value }
    }
}
