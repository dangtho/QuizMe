package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.data.local.database.RecentSearchLocalDataSource
import com.dangtho.quizeme.data.local.database.entity.RecentSearchEntity
import com.dangtho.quizeme.domain.model.*
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RecentSearchRepositoryTest {
    @Test fun repositoryMapsWritesOrdersAndTrims() = runBlocking {
        val source = FakeRecentSource()
        val repository = RecentSearchRepositoryImpl(source)
        repository.save(RecentSearch("Developer", "developer", Instant.ofEpochMilli(1)))
        repository.save(RecentSearch("Ăn uống", "an uong", Instant.ofEpochMilli(2)))
        assertEquals(listOf("Ăn uống", "Developer"), repository.getRecentSearches().first().map { it.query })
        assertEquals(PersistenceOperationResult.Success, repository.trimToSize(1))
        assertEquals(listOf("Ăn uống"), repository.getRecentSearches().first().map { it.query })
        repository.remove("an uong")
        assertTrue(repository.getRecentSearches().first().isEmpty())
    }
}

private class FakeRecentSource : RecentSearchLocalDataSource {
    private val state = MutableStateFlow<List<RecentSearchEntity>>(emptyList())
    override fun getRecentSearches() = state
    override suspend fun save(search: RecentSearchEntity) {
        state.value = (state.value.filterNot { it.normalizedQuery == search.normalizedQuery } + search)
            .sortedByDescending { it.searchedAtEpochMillis }
    }
    override suspend fun remove(normalizedQuery: String) { state.value = state.value.filterNot { it.normalizedQuery == normalizedQuery } }
    override suspend fun clear() { state.value = emptyList() }
    override suspend fun trimToSize(maximumSize: Int) { state.value = state.value.take(maximumSize) }
}
