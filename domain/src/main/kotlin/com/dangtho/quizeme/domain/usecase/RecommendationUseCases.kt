package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.engine.RecommendationEngine
import com.dangtho.quizeme.domain.model.DiscoveryContext
import com.dangtho.quizeme.domain.model.DiscoveryHome
import com.dangtho.quizeme.domain.model.DiscoverySection
import com.dangtho.quizeme.domain.model.DiscoverySectionType
import com.dangtho.quizeme.domain.model.FavoriteQuiz
import com.dangtho.quizeme.domain.model.Quiz
import com.dangtho.quizeme.domain.model.QuizCatalogError
import com.dangtho.quizeme.domain.model.QuizCatalogResult
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.QuizStatus
import com.dangtho.quizeme.domain.model.Recommendation
import com.dangtho.quizeme.domain.model.RecommendationReason
import com.dangtho.quizeme.domain.model.RecommendationSource
import com.dangtho.quizeme.domain.model.UserDiscoverySignal
import com.dangtho.quizeme.domain.repository.DiscoveryRepository
import com.dangtho.quizeme.domain.repository.FavoriteRepository
import com.dangtho.quizeme.domain.repository.QuizRepository
import com.dangtho.quizeme.domain.repository.QuizResultRepository
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.first

class GetDiscoveryHomeUseCase(
    private val quizRepository: QuizRepository,
    private val discoveryRepository: DiscoveryRepository,
    private val favoriteRepository: FavoriteRepository,
    private val resultRepository: QuizResultRepository,
    private val engine: RecommendationEngine,
    private val now: () -> Instant = Instant::now,
) {
    operator fun invoke(): Flow<QuizCatalogResult<DiscoveryHome>> = flow {
        when (val catalog = quizRepository.getQuizzes()) {
            is QuizCatalogResult.Failure -> emit(catalog)
            is QuizCatalogResult.Success -> {
                val quizzes = catalog.value.filter { it.status != QuizStatus.Hidden }
                if (quizzes.isEmpty()) {
                    emit(QuizCatalogResult.Success(emptyHome()))
                    return@flow
                }
                emitAllHome(quizzes)
            }
        }
    }.catch { emit(QuizCatalogResult.Failure(QuizCatalogError.Unknown)) }

    private suspend fun kotlinx.coroutines.flow.FlowCollector<QuizCatalogResult<DiscoveryHome>>.emitAllHome(
        quizzes: List<Quiz>,
    ) {
        combine(
            discoveryRepository.observeSignals(),
            favoriteRepository.getFavorites(),
            resultRepository.getResults(),
        ) { signals, favorites, history ->
            QuizCatalogResult.Success(buildHome(quizzes, signals, favorites, history, now()))
        }.collect(::emit)
    }

    private fun buildHome(
        quizzes: List<Quiz>,
        signals: List<UserDiscoverySignal>,
        favorites: List<FavoriteQuiz>,
        history: List<QuizResultHistory>,
        now: Instant,
    ): DiscoveryHome {
        val quizzesById = quizzes.associateBy(Quiz::id)
        val favoriteIds = favorites.mapNotNull { favorite ->
            favorite.quizId.takeIf(quizzesById::containsKey)
        }.toSet()
        val favoriteById = favorites.associateBy(FavoriteQuiz::quizId)
        val signalById = signals.filter { quizzesById.containsKey(it.quizId) }
            .associateBy(UserDiscoverySignal::quizId)
        val effectiveSignals = (signalById.keys + favoriteIds).map { quizId ->
            val quiz = requireNotNull(quizzesById[quizId])
            val favorite = favoriteById[quizId]
            (signalById[quizId] ?: UserDiscoverySignal(quizId, quiz.category)).copy(
                category = quiz.category,
                isFavorite = favorite != null,
                favoriteChangedAt = favorite?.createdAt ?: signalById[quizId]?.favoriteChangedAt,
            )
        }
        val sections = buildList {
            val continueItem = continueRecommendation(effectiveSignals)
            continueItem?.let { add(section("continue", DiscoverySectionType.CONTINUE, listOf(it))) }

            val recentlyViewed = effectiveSignals.asSequence()
                .filter { it.lastOpenedAt != null && it.quizId != continueItem?.quizId }
                .sortedByDescending(UserDiscoverySignal::lastOpenedAt)
                .map { signal ->
                    Recommendation(signal.quizId, signal.lastOpenedAt!!.toEpochMilli().toDouble(), RecommendationReason.RECENTLY_VIEWED, RecommendationSource.RECENT)
                }.take(RECENT_ITEM_COUNT).toList()
            if (recentlyViewed.isNotEmpty()) add(section("viewed", DiscoverySectionType.RECENTLY_VIEWED, recentlyViewed))

            if (engine.hasPersonalization(effectiveSignals)) {
                engine.recommend(quizzes, effectiveSignals, now, HOME_ITEM_COUNT).takeIf(List<*>::isNotEmpty)?.let {
                    add(section("for_you", DiscoverySectionType.FOR_YOU, it))
                }
                becauseYouLiked(quizzes, effectiveSignals, favorites, history)?.let(::add)
            }

            val recent = history.sortedByDescending(QuizResultHistory::completedAt)
                .distinctBy(QuizResultHistory::quizId)
                .mapNotNull { item -> quizzesById[item.quizId]?.let { quiz ->
                    Recommendation(quiz.id, item.completedAt.toEpochMilli().toDouble(), RecommendationReason.RECENTLY_COMPLETED, RecommendationSource.RECENT)
                } }.take(RECENT_ITEM_COUNT)
            if (recent.isNotEmpty()) add(section("recent", DiscoverySectionType.RECENTLY_PLAYED, recent))

            engine.trending(quizzes, effectiveSignals, now, HOME_ITEM_COUNT).takeIf(List<*>::isNotEmpty)?.let {
                add(section("trending", DiscoverySectionType.TRENDING, it))
            }
            engine.newest(quizzes, HOME_ITEM_COUNT).takeIf(List<*>::isNotEmpty)?.let {
                add(section("new", DiscoverySectionType.NEW, it))
            }
            favoriteIds.mapNotNull { quizzesById[it] }.sortedBy(Quiz::title).map { quiz ->
                Recommendation(quiz.id, 1.0, RecommendationReason.FAVORITE_CATEGORY, RecommendationSource.BECAUSE_YOU_LIKED)
            }.take(HOME_ITEM_COUNT).takeIf(List<*>::isNotEmpty)?.let {
                add(section("favorites", DiscoverySectionType.FAVORITES, it))
            }
        }
        val featured = quizzes.firstOrNull { it.status == QuizStatus.Featured } ?: quizzes.first()
        return DiscoveryHome(quizzes, featured.id, favoriteIds, sections, engine.hasPersonalization(effectiveSignals))
    }

    private fun continueRecommendation(signals: List<UserDiscoverySignal>): Recommendation? = signals.asSequence()
        .filter { signal -> signal.lastOpenedAt != null && (signal.lastCompletedAt == null || signal.lastOpenedAt > signal.lastCompletedAt) }
        .sortedByDescending(UserDiscoverySignal::lastOpenedAt)
        .map { signal -> Recommendation(signal.quizId, 1.0, RecommendationReason.UNFINISHED, RecommendationSource.CONTINUE) }
        .firstOrNull()

    private fun becauseYouLiked(
        quizzes: List<Quiz>,
        signals: List<UserDiscoverySignal>,
        favorites: List<FavoriteQuiz>,
        history: List<QuizResultHistory>,
    ): DiscoverySection? {
        val quizzesById = quizzes.associateBy(Quiz::id)
        val anchorId = favorites.sortedByDescending(FavoriteQuiz::createdAt).firstNotNullOfOrNull { favorite ->
            favorite.quizId.takeIf(quizzesById::containsKey)
        } ?: history.sortedByDescending(QuizResultHistory::completedAt).firstNotNullOfOrNull { item ->
            item.quizId.takeIf(quizzesById::containsKey)
        } ?: signals.filter { it.isFavorite || it.completedCount > 0 }
            .maxByOrNull { it.lastInteractionAt ?: Instant.EPOCH }?.quizId
        val anchor = anchorId?.let(quizzesById::get) ?: return null
        val similar = engine.similar(anchor, quizzes, BECAUSE_ITEM_COUNT).map {
            it.copy(source = RecommendationSource.BECAUSE_YOU_LIKED, reason = RecommendationReason.FAVORITE_CATEGORY)
        }
        return similar.takeIf(List<*>::isNotEmpty)?.let {
            DiscoverySection("because_${anchor.category.name.lowercase()}", DiscoverySectionType.BECAUSE_YOU_LIKED, it, anchor.category)
        }
    }

    private fun section(id: String, type: DiscoverySectionType, items: List<Recommendation>) =
        DiscoverySection(id, type, items)

    private fun emptyHome() = DiscoveryHome(
        quizzes = emptyList(),
        featuredQuizId = null,
        favoriteQuizIds = emptySet(),
        sections = emptyList(),
        isPersonalized = false,
    )

    private companion object {
        const val HOME_ITEM_COUNT = 5
        const val BECAUSE_ITEM_COUNT = 4
        const val RECENT_ITEM_COUNT = 3
    }
}

class GetRecommendationsUseCase(
    private val quizRepository: QuizRepository,
    private val discoveryRepository: DiscoveryRepository,
    private val favoriteRepository: FavoriteRepository,
    private val engine: RecommendationEngine,
    private val now: () -> Instant = Instant::now,
) {
    suspend operator fun invoke(
        count: Int,
        context: DiscoveryContext,
        currentQuizId: QuizId? = null,
    ): QuizCatalogResult<List<Recommendation>> = when (val catalog = quizRepository.getQuizzes()) {
        is QuizCatalogResult.Failure -> catalog
        is QuizCatalogResult.Success -> {
            val favorites = favoriteRepository.getFavorites().first()
            val favoriteById = favorites.associateBy(FavoriteQuiz::quizId)
            val quizzesById = catalog.value.associateBy(Quiz::id)
            val stored = discoveryRepository.observeSignals().first().filter { it.quizId in quizzesById }
                .associateBy(UserDiscoverySignal::quizId)
            val signals = (stored.keys + favoriteById.keys.filter { it in quizzesById }).map { id ->
                val quiz = requireNotNull(quizzesById[id])
                (stored[id] ?: UserDiscoverySignal(id, quiz.category)).copy(
                    category = quiz.category,
                    isFavorite = id in favoriteById,
                    favoriteChangedAt = favoriteById[id]?.createdAt ?: stored[id]?.favoriteChangedAt,
                )
            }
            QuizCatalogResult.Success(engine.recommend(catalog.value, signals, now(), count, context, currentQuizId))
        }
    }
}

class GetSimilarQuizzesUseCase(
    private val quizRepository: QuizRepository,
    private val engine: RecommendationEngine,
) {
    suspend operator fun invoke(quizId: QuizId, count: Int = 4): QuizCatalogResult<List<Quiz>> {
        val catalog = quizRepository.getQuizzes()
        if (catalog is QuizCatalogResult.Failure) return catalog
        val quizzes = (catalog as QuizCatalogResult.Success).value
        val current = quizzes.firstOrNull { it.id == quizId }
            ?: return QuizCatalogResult.Failure(QuizCatalogError.QuizNotFound(quizId))
        val byId = quizzes.associateBy(Quiz::id)
        return QuizCatalogResult.Success(engine.similar(current, quizzes, count).mapNotNull { byId[it.quizId] })
    }
}

class RecordQuizOpenedUseCase(private val repository: DiscoveryRepository) {
    suspend operator fun invoke(quiz: Quiz, at: Instant = Instant.now()) = trackSafely {
        repository.recordQuizOpened(quiz.id, quiz.category, at)
    }
}

class RecordQuizCompletedUseCase(private val repository: DiscoveryRepository) {
    suspend operator fun invoke(quiz: Quiz, at: Instant = Instant.now()) = trackSafely {
        repository.recordQuizCompleted(quiz.id, quiz.category, at)
    }
}

class RecordSearchInteractionUseCase(private val repository: DiscoveryRepository) {
    suspend operator fun invoke(quiz: Quiz, at: Instant = Instant.now()) = trackSafely {
        repository.recordSearchInteraction(quiz.id, quiz.category, at)
    }
}

private suspend fun trackSafely(block: suspend () -> Unit) {
    try {
        block()
    } catch (cancellation: java.util.concurrent.CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        // Optional discovery tracking must never block the core quiz flow.
    }
}
