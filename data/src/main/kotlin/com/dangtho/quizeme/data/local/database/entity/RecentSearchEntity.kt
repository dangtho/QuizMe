package com.dangtho.quizeme.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recent_searches")
data class RecentSearchEntity(
    @PrimaryKey val normalizedQuery: String,
    val displayQuery: String,
    val searchedAtEpochMillis: Long,
)
