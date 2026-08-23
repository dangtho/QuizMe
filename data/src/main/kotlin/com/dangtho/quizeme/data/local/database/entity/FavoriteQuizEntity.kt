package com.dangtho.quizeme.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_quizzes")
data class FavoriteQuizEntity(
    @PrimaryKey val quizId: String,
    val createdAtEpochMillis: Long,
)
