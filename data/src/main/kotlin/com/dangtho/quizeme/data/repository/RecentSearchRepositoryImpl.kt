package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.data.local.database.RecentSearchLocalDataSource
import com.dangtho.quizeme.data.local.database.entity.RecentSearchEntity
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.RecentSearch
import com.dangtho.quizeme.domain.repository.RecentSearchRepository
import java.util.concurrent.CancellationException
import kotlinx.coroutines.flow.map
import java.time.Instant

class RecentSearchRepositoryImpl(
    private val localDataSource: RecentSearchLocalDataSource,
) : RecentSearchRepository {
    override fun getRecentSearches() = localDataSource.getRecentSearches().map { searches ->
        searches.map { it.toDomain() }
    }

    override suspend fun save(search: RecentSearch) = write {
        localDataSource.save(search.toEntity())
    }
    override suspend fun remove(normalizedQuery: String) = write {
        localDataSource.remove(normalizedQuery)
    }
    override suspend fun clear() = write { localDataSource.clear() }
    override suspend fun trimToSize(maximumSize: Int) = write {
        require(maximumSize > 0)
        localDataSource.trimToSize(maximumSize)
    }

    private suspend fun write(block: suspend () -> Unit): PersistenceOperationResult = try {
        block()
        PersistenceOperationResult.Success
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        PersistenceOperationResult.Failure
    }
}

private fun RecentSearchEntity.toDomain() = RecentSearch(
    query = displayQuery,
    normalizedQuery = normalizedQuery,
    searchedAt = Instant.ofEpochMilli(searchedAtEpochMillis),
)

private fun RecentSearch.toEntity() = RecentSearchEntity(
    normalizedQuery = normalizedQuery,
    displayQuery = query,
    searchedAtEpochMillis = searchedAt.toEpochMilli(),
)
