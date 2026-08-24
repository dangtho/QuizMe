package com.dangtho.quizeme.domain.repository

import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.RecentSearch
import kotlinx.coroutines.flow.Flow

interface RecentSearchRepository {
    fun getRecentSearches(): Flow<List<RecentSearch>>
    suspend fun save(search: RecentSearch): PersistenceOperationResult
    suspend fun remove(normalizedQuery: String): PersistenceOperationResult
    suspend fun clear(): PersistenceOperationResult
    suspend fun trimToSize(maximumSize: Int): PersistenceOperationResult
}
