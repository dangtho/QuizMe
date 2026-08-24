package com.dangtho.quizeme.data.local.database

import android.content.Context
import com.dangtho.quizeme.data.repository.FavoriteRepositoryImpl
import com.dangtho.quizeme.data.repository.QuizResultRepositoryImpl
import com.dangtho.quizeme.domain.repository.FavoriteRepository
import com.dangtho.quizeme.domain.repository.QuizResultRepository
import com.dangtho.quizeme.data.repository.RecentSearchRepositoryImpl
import com.dangtho.quizeme.domain.repository.RecentSearchRepository
import com.dangtho.quizeme.domain.repository.GamificationRepository
import com.dangtho.quizeme.data.repository.RoomGamificationRepository

class VibeCheckLocalPersistence(context: Context) {
    private val database = VibeCheckDatabase.create(context)

    val quizResults: QuizResultRepository = QuizResultRepositoryImpl(
        RoomQuizResultLocalDataSource(database.quizResultDao()),
    )
    val favorites: FavoriteRepository = FavoriteRepositoryImpl(
        RoomFavoriteQuizLocalDataSource(database.favoriteQuizDao()),
    )
    val recentSearches: RecentSearchRepository = RecentSearchRepositoryImpl(
        RoomRecentSearchLocalDataSource(database.recentSearchDao()),
    )
    val gamification: GamificationRepository = RoomGamificationRepository(database)
}
