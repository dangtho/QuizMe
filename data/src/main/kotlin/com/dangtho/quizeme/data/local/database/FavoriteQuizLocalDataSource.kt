package com.dangtho.quizeme.data.local.database

import com.dangtho.quizeme.data.local.database.dao.FavoriteQuizDao
import com.dangtho.quizeme.data.local.database.entity.FavoriteQuizEntity
import kotlinx.coroutines.flow.Flow

interface FavoriteQuizLocalDataSource {
    suspend fun addFavorite(favorite: FavoriteQuizEntity)
    suspend fun removeFavorite(quizId: String)
    fun isFavorite(quizId: String): Flow<Boolean>
    fun getFavorites(): Flow<List<FavoriteQuizEntity>>
    fun getFavoriteCount(): Flow<Int>
}

class RoomFavoriteQuizLocalDataSource(
    private val dao: FavoriteQuizDao,
) : FavoriteQuizLocalDataSource {
    override suspend fun addFavorite(favorite: FavoriteQuizEntity) = dao.addFavorite(favorite)
    override suspend fun removeFavorite(quizId: String) = dao.removeFavorite(quizId)
    override fun isFavorite(quizId: String) = dao.isFavorite(quizId)
    override fun getFavorites() = dao.getFavorites()
    override fun getFavoriteCount() = dao.getFavoriteCount()
}
