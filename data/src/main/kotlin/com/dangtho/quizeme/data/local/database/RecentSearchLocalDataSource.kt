package com.dangtho.quizeme.data.local.database

import com.dangtho.quizeme.data.local.database.dao.RecentSearchDao
import com.dangtho.quizeme.data.local.database.entity.RecentSearchEntity

interface RecentSearchLocalDataSource {
    fun getRecentSearches(): kotlinx.coroutines.flow.Flow<List<RecentSearchEntity>>
    suspend fun save(search: RecentSearchEntity)
    suspend fun remove(normalizedQuery: String)
    suspend fun clear()
    suspend fun trimToSize(maximumSize: Int)
}

class RoomRecentSearchLocalDataSource(private val dao: RecentSearchDao) : RecentSearchLocalDataSource {
    override fun getRecentSearches() = dao.getRecentSearches()
    override suspend fun save(search: RecentSearchEntity) = dao.save(search)
    override suspend fun remove(normalizedQuery: String) = dao.remove(normalizedQuery)
    override suspend fun clear() = dao.clear()
    override suspend fun trimToSize(maximumSize: Int) = dao.trimToSize(maximumSize)
}
