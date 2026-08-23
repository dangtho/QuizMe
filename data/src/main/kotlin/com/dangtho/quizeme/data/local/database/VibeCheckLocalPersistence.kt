package com.dangtho.quizeme.data.local.database

import android.content.Context
import com.dangtho.quizeme.data.repository.FavoriteRepositoryImpl
import com.dangtho.quizeme.data.repository.QuizResultRepositoryImpl
import com.dangtho.quizeme.domain.repository.FavoriteRepository
import com.dangtho.quizeme.domain.repository.QuizResultRepository

class VibeCheckLocalPersistence(context: Context) {
    private val database = VibeCheckDatabase.create(context)

    val quizResults: QuizResultRepository = QuizResultRepositoryImpl(
        RoomQuizResultLocalDataSource(database.quizResultDao()),
    )
    val favorites: FavoriteRepository = FavoriteRepositoryImpl(
        RoomFavoriteQuizLocalDataSource(database.favoriteQuizDao()),
    )
}
