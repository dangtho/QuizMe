package com.dangtho.quizeme.presentation.gamification

import androidx.compose.runtime.Immutable
import com.dangtho.quizeme.core.ui.UiText

@Immutable
data class AchievementUiModel(
    val id: String,
    val icon: String,
    val title: UiText,
    val description: UiText,
    val progress: Int,
    val target: Int,
    val unlocked: Boolean,
    val unlockedAtEpochMillis: Long?,
)

@Immutable
data class CategoryProgressUiModel(
    val name: UiText,
    val completed: Int,
    val available: Int,
    val progress: Float,
)

@Immutable
data class ProgressContentUiModel(
    val level: Int,
    val totalXp: Int,
    val currentLevelXp: Int,
    val nextLevelXp: Int,
    val levelProgress: Float,
    val currentStreak: Int,
    val longestStreak: Int,
    val totalCompletions: Int,
    val uniqueCompletions: Int,
    val categoriesExplored: Int,
    val unlockedAchievements: Int,
    val totalAchievements: Int,
    val categories: List<CategoryProgressUiModel>,
    val achievements: List<AchievementUiModel>,
)

sealed interface ProgressUiState {
    data object Loading : ProgressUiState
    data object Error : ProgressUiState
    data class Content(val value: ProgressContentUiModel) : ProgressUiState
}

sealed interface AchievementsUiState {
    data object Loading : AchievementsUiState
    data object Error : AchievementsUiState
    data class Content(val achievements: List<AchievementUiModel>) : AchievementsUiState
}
