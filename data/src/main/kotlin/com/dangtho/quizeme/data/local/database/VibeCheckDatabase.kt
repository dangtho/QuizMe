package com.dangtho.quizeme.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dangtho.quizeme.data.local.database.dao.FavoriteQuizDao
import com.dangtho.quizeme.data.local.database.dao.QuizResultDao
import com.dangtho.quizeme.data.local.database.entity.FavoriteQuizEntity
import com.dangtho.quizeme.data.local.database.entity.QuizResultEntity
import com.dangtho.quizeme.data.local.database.entity.RecentSearchEntity
import com.dangtho.quizeme.data.local.database.dao.RecentSearchDao

@Database(
    entities = [QuizResultEntity::class, FavoriteQuizEntity::class, RecentSearchEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class VibeCheckDatabase : RoomDatabase() {
    abstract fun quizResultDao(): QuizResultDao
    abstract fun favoriteQuizDao(): FavoriteQuizDao
    abstract fun recentSearchDao(): RecentSearchDao

    companion object {
        private const val DATABASE_NAME = "vibecheck.db"

        fun create(context: Context): VibeCheckDatabase = Room.databaseBuilder(
            context.applicationContext,
            VibeCheckDatabase::class.java,
            DATABASE_NAME,
        ).addMigrations(Migration1To2).build()

        val Migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `recent_searches` (`normalizedQuery` TEXT NOT NULL, `displayQuery` TEXT NOT NULL, `searchedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`normalizedQuery`))",
                )
            }
        }
    }
}
