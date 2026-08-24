package com.dangtho.quizeme.domain.model

import java.time.Instant

data class RecentSearch(
    val query: String,
    val normalizedQuery: String,
    val searchedAt: Instant,
)
