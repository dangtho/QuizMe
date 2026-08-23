package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.RecentSearch
import com.dangtho.quizeme.domain.repository.RecentSearchRepository
import java.time.Instant

class GetRecentSearchesUseCase(private val repository: RecentSearchRepository) {
    operator fun invoke() = repository.getRecentSearches()
}

class SaveRecentSearchUseCase(
    private val repository: RecentSearchRepository,
    private val maximumSize: Int = 8,
) {
    suspend operator fun invoke(query: String): PersistenceOperationResult {
        val displayQuery = query.trim().replace(Regex("\\s+"), " ")
        val normalized = SearchNormalizer.normalize(displayQuery)
        if (normalized.isEmpty()) return PersistenceOperationResult.Success
        val saved = repository.save(RecentSearch(displayQuery, normalized, Instant.now()))
        if (saved == PersistenceOperationResult.Failure) return saved
        return repository.trimToSize(maximumSize)
    }
}

class RemoveRecentSearchUseCase(private val repository: RecentSearchRepository) {
    suspend operator fun invoke(query: String) = repository.remove(SearchNormalizer.normalize(query))
}

class ClearRecentSearchesUseCase(private val repository: RecentSearchRepository) {
    suspend operator fun invoke() = repository.clear()
}
