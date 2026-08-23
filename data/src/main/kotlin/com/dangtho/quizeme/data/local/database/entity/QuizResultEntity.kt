package com.dangtho.quizeme.data.local.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "quiz_results",
    indices = [
        Index(value = ["quizId"]),
        Index(value = ["profileId"]),
        Index(value = ["completedAtEpochMillis"]),
    ],
)
data class QuizResultEntity(
    @PrimaryKey val resultId: String,
    val quizId: String,
    val profileId: String,
    val quizTitle: String,
    val matchPercentage: Int,
    val completedAtEpochMillis: Long,
    val scoringVersion: Int,
    val profileSnapshotJson: String,
    val dimensionScoresJson: String,
)
