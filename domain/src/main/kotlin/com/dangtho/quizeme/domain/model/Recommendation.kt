package com.dangtho.quizeme.domain.model

import java.time.Instant

enum class RecommendationSource {
    FOR_YOU,
    BECAUSE_YOU_LIKED,
    SIMILAR,
    TRENDING,
    NEW,
    CONTINUE,
    RECENT,
    EXPLORATION,
}

enum class RecommendationReason {
    FAVORITE_CATEGORY,
    RECENTLY_COMPLETED,
    RECENTLY_VIEWED,
    SIMILAR_CATEGORY,
    SIMILAR_TAG,
    POPULAR,
    NEW_CONTENT,
    UNFINISHED,
    DISCOVER_MORE,
}

enum class DiscoveryContext { HOME, QUIZ_DETAIL, RESULT }

data class Recommendation(
    val quizId: QuizId,
    val score: Double,
    val reason: RecommendationReason,
    val source: RecommendationSource,
    val anchorQuizId: QuizId? = null,
) {
    init {
        require(score.isFinite())
    }
}

data class UserDiscoverySignal(
    val quizId: QuizId,
    val category: QuizCategory,
    val openedCount: Int = 0,
    val completedCount: Int = 0,
    val isFavorite: Boolean = false,
    val lastOpenedAt: Instant? = null,
    val lastCompletedAt: Instant? = null,
    val favoriteChangedAt: Instant? = null,
    val searchCount: Int = 0,
    val lastSearchedAt: Instant? = null,
) {
    init {
        require(openedCount >= 0)
        require(completedCount >= 0)
        require(searchCount >= 0)
    }

    val lastInteractionAt: Instant?
        get() = listOfNotNull(lastOpenedAt, lastCompletedAt, favoriteChangedAt, lastSearchedAt).maxOrNull()
}

enum class DiscoverySectionType {
    CONTINUE,
    FOR_YOU,
    BECAUSE_YOU_LIKED,
    RECENTLY_PLAYED,
    RECENTLY_VIEWED,
    TRENDING,
    NEW,
    FAVORITES,
}

data class DiscoverySection(
    val id: String,
    val type: DiscoverySectionType,
    val items: List<Recommendation>,
    val anchorCategory: QuizCategory? = null,
) {
    init {
        require(id.isNotBlank())
        require(items.isNotEmpty())
    }
}

data class DiscoveryHome(
    val quizzes: List<Quiz>,
    val featuredQuizId: QuizId?,
    val favoriteQuizIds: Set<QuizId>,
    val sections: List<DiscoverySection>,
    val isPersonalized: Boolean,
)

data class RecommendationWeights(
    val favoriteAffinity: Double = 5.0,
    val completionAffinity: Double = 3.0,
    val openAffinity: Double = 0.75,
    val searchAffinity: Double = 0.35,
    val categoryAffinity: Double = 1.0,
    val sharedTag: Double = 2.0,
    val sameCategorySimilarity: Double = 5.0,
    val editorialTrending: Double = 1.5,
    val editorialPopularity: Double = 1.0,
    val freshness: Double = 1.25,
    val completedPenalty: Double = 4.0,
    val categoryRepeatPenalty: Double = 3.0,
)

const val PERSONALIZATION_INTERACTION_THRESHOLD = 2
const val MAX_DISCOVERY_SIGNALS = 50
