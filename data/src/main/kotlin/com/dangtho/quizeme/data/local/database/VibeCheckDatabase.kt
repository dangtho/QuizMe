package com.dangtho.quizeme.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dangtho.quizeme.data.local.database.dao.FavoriteQuizDao
import com.dangtho.quizeme.data.local.database.dao.QuizResultDao
import com.dangtho.quizeme.data.local.database.dao.GamificationDao
import com.dangtho.quizeme.data.local.database.entity.FavoriteQuizEntity
import com.dangtho.quizeme.data.local.database.entity.QuizResultEntity
import com.dangtho.quizeme.data.local.database.entity.RecentSearchEntity
import com.dangtho.quizeme.data.local.database.entity.DailyChallengeEntity
import com.dangtho.quizeme.data.local.database.entity.GamificationAchievementEntity
import com.dangtho.quizeme.data.local.database.entity.GamificationCompletionEntity
import com.dangtho.quizeme.data.local.database.entity.GamificationProfileEntity
import com.dangtho.quizeme.data.local.database.dao.RecentSearchDao

@Database(
    entities = [
        QuizResultEntity::class,
        FavoriteQuizEntity::class,
        RecentSearchEntity::class,
        GamificationProfileEntity::class,
        GamificationCompletionEntity::class,
        GamificationAchievementEntity::class,
        DailyChallengeEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
abstract class VibeCheckDatabase : RoomDatabase() {
    abstract fun quizResultDao(): QuizResultDao
    abstract fun favoriteQuizDao(): FavoriteQuizDao
    abstract fun recentSearchDao(): RecentSearchDao
    abstract fun gamificationDao(): GamificationDao

    companion object {
        private const val DATABASE_NAME = "vibecheck.db"

        fun create(context: Context): VibeCheckDatabase = Room.databaseBuilder(
            context.applicationContext,
            VibeCheckDatabase::class.java,
            DATABASE_NAME,
        ).addMigrations(Migration1To2, Migration2To3).build()

        val Migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `recent_searches` (`normalizedQuery` TEXT NOT NULL, `displayQuery` TEXT NOT NULL, `searchedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`normalizedQuery`))",
                )
            }
        }

        val Migration2To3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `gamification_profile` (`id` INTEGER NOT NULL, `totalXp` INTEGER NOT NULL, `currentStreak` INTEGER NOT NULL, `longestStreak` INTEGER NOT NULL, `lastActiveEpochDay` INTEGER, `favoriteCountSnapshot` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE TABLE IF NOT EXISTS `gamification_completions` (`completionId` TEXT NOT NULL, `quizId` TEXT NOT NULL, `category` TEXT NOT NULL, `completedAtEpochMillis` INTEGER NOT NULL, `activeEpochDay` INTEGER NOT NULL, `wasDailyChallenge` INTEGER NOT NULL, PRIMARY KEY(`completionId`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_gamification_completions_quizId` ON `gamification_completions` (`quizId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_gamification_completions_category` ON `gamification_completions` (`category`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_gamification_completions_activeEpochDay` ON `gamification_completions` (`activeEpochDay`)")
                db.execSQL("CREATE TABLE IF NOT EXISTS `gamification_achievements` (`achievementId` TEXT NOT NULL, `unlockedAtEpochMillis` INTEGER NOT NULL, PRIMARY KEY(`achievementId`))")
                db.execSQL("CREATE TABLE IF NOT EXISTS `daily_challenges` (`dateEpochDay` INTEGER NOT NULL, `quizId` TEXT NOT NULL, `completedAtEpochMillis` INTEGER, `resultId` TEXT, PRIMARY KEY(`dateEpochDay`))")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_daily_challenges_quizId` ON `daily_challenges` (`quizId`)")
            }
        }
    }
}
