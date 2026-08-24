package com.dangtho.quizeme.domain.usecase

import com.dangtho.quizeme.domain.model.*
import com.dangtho.quizeme.domain.repository.RecentSearchRepository
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class RecentSearchUseCasesTest {
    @Test fun saveDeduplicatesIgnoresBlankAndTrimsNewestFirst() = runBlocking {
        val repository = FakeRecentSearchRepository()
        val save = SaveRecentSearchUseCase(repository, maximumSize = 2)
        save("  Ăn   uống "); save("developer"); save("AN UONG"); save("   ")
        val values = GetRecentSearchesUseCase(repository)().first()
        assertEquals(2, values.size)
        assertEquals("AN UONG", values.first().query)
        assertEquals("an uong", values.first().normalizedQuery)
    }

    @Test fun removeAndClearWork() = runBlocking {
        val repository = FakeRecentSearchRepository()
        SaveRecentSearchUseCase(repository)("developer")
        RemoveRecentSearchUseCase(repository)(" Developer ")
        assertTrue(repository.values.value.isEmpty())
        SaveRecentSearchUseCase(repository)("anime")
        assertEquals(PersistenceOperationResult.Success, ClearRecentSearchesUseCase(repository)())
        assertTrue(repository.values.value.isEmpty())
    }
}

private class FakeRecentSearchRepository : RecentSearchRepository {
    val values = MutableStateFlow<List<RecentSearch>>(emptyList())
    override fun getRecentSearches() = values
    override suspend fun save(search: RecentSearch): PersistenceOperationResult {
        values.value = listOf(search.copy(searchedAt = Instant.now())) + values.value.filterNot { it.normalizedQuery == search.normalizedQuery }
        return PersistenceOperationResult.Success
    }
    override suspend fun remove(normalizedQuery: String): PersistenceOperationResult {
        values.value = values.value.filterNot { it.normalizedQuery == normalizedQuery }; return PersistenceOperationResult.Success
    }
    override suspend fun clear(): PersistenceOperationResult { values.value = emptyList(); return PersistenceOperationResult.Success }
    override suspend fun trimToSize(maximumSize: Int): PersistenceOperationResult {
        values.value = values.value.take(maximumSize); return PersistenceOperationResult.Success
    }
}
