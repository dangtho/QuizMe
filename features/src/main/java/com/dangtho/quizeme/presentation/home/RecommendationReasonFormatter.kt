package com.dangtho.quizeme.presentation.home

import com.dangtho.quizeme.core.ui.UiText
import com.dangtho.quizeme.domain.model.DiscoverySection
import com.dangtho.quizeme.domain.model.DiscoverySectionType
import com.dangtho.quizeme.domain.model.RecommendationReason
import com.dangtho.quizeme.features.R

class RecommendationReasonFormatter {
    fun sectionTitle(section: DiscoverySection): UiText = when (section.type) {
        DiscoverySectionType.CONTINUE -> resource(R.string.discovery_continue)
        DiscoverySectionType.FOR_YOU -> resource(R.string.discovery_for_you)
        DiscoverySectionType.BECAUSE_YOU_LIKED -> resource(R.string.discovery_because_you_liked)
        DiscoverySectionType.RECENTLY_PLAYED -> resource(R.string.recently_played)
        DiscoverySectionType.RECENTLY_VIEWED -> resource(R.string.recently_viewed)
        DiscoverySectionType.TRENDING -> resource(R.string.discovery_trending)
        DiscoverySectionType.NEW -> resource(R.string.new_quizzes)
        DiscoverySectionType.FAVORITES -> resource(R.string.your_favorites)
    }

    fun reason(reason: RecommendationReason): UiText = when (reason) {
        RecommendationReason.FAVORITE_CATEGORY -> resource(R.string.reason_favorite_category)
        RecommendationReason.RECENTLY_COMPLETED -> resource(R.string.reason_recently_completed)
        RecommendationReason.RECENTLY_VIEWED -> resource(R.string.reason_recently_viewed)
        RecommendationReason.SIMILAR_CATEGORY -> resource(R.string.reason_similar_category)
        RecommendationReason.SIMILAR_TAG -> resource(R.string.reason_similar_tag)
        RecommendationReason.POPULAR -> resource(R.string.reason_popular_local)
        RecommendationReason.NEW_CONTENT -> resource(R.string.reason_new_content)
        RecommendationReason.UNFINISHED -> resource(R.string.reason_continue_restart)
        RecommendationReason.DISCOVER_MORE -> resource(R.string.reason_discover_more)
    }

    private fun resource(id: Int) = UiText.Resource(id)
}
