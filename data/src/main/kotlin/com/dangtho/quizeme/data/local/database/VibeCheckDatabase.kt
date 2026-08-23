package com.dangtho.quizeme.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.dangtho.quizeme.data.local.database.dao.FavoriteQuizDao
import com.dangtho.quizeme.data.local.database.dao.QuizResultDao
import com.dangtho.quizeme.data.local.database.entity.FavoriteQuizEntity
import com.dangtho.quizeme.data.local.database.entity.QuizResultEntity

@Database(
    entities = [QuizResultEntity::class, FavoriteQuizEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class VibeCheckDatabase : RoomDatabase() {
    abstract fun quizResultDao(): QuizResultDao
    abstract fun favoriteQuizDao(): FavoriteQuizDao

    companion object {
        private const val DATABASE_NAME = "vibecheck.db"

        fun create(context: Context): VibeCheckDatabase = Room.databaseBuilder(
            context.applicationContext,
            VibeCheckDatabase::class.java,
            DATABASE_NAME,
        ).build()
    }
}
