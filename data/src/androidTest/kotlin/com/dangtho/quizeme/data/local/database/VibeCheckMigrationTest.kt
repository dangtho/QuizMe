package com.dangtho.quizeme.data.local.database

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VibeCheckMigrationTest {
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        VibeCheckDatabase::class.java,
    )

    @Test
    fun migrate2To3_preservesExistingDataAndCreatesGamificationTables() {
        helper.createDatabase(DATABASE_NAME, 2).apply {
            execSQL("INSERT INTO favorite_quizzes (quizId, createdAtEpochMillis) VALUES ('quiz.keep', 1)")
            close()
        }

        val migrated = helper.runMigrationsAndValidate(
            DATABASE_NAME,
            3,
            true,
            VibeCheckDatabase.Migration2To3,
        )

        assertEquals(1, migrated.count("favorite_quizzes"))
        assertEquals(0, migrated.count("gamification_completions"))
        assertEquals(0, migrated.count("gamification_achievements"))
        assertEquals(0, migrated.count("daily_challenges"))
        migrated.close()
    }

    private fun SupportSQLiteDatabase.count(table: String): Int =
        query("SELECT COUNT(*) FROM `$table`").use { cursor ->
            cursor.moveToFirst()
            cursor.getInt(0)
        }

    private companion object { const val DATABASE_NAME = "phase11-migration" }
}
