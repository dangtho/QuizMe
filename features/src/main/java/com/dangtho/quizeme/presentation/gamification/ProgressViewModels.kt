package com.dangtho.quizeme.presentation.gamification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.dangtho.quizeme.domain.model.AchievementState
import com.dangtho.quizeme.domain.model.GamificationOperationResult
import com.dangtho.quizeme.domain.model.UserStatistics
import com.dangtho.quizeme.domain.usecase.GetAchievementsUseCase
import com.dangtho.quizeme.domain.usecase.GetProgressStatisticsUseCase
import com.dangtho.quizeme.presentation.catalog.toPresentation
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class ProgressViewModel(
    private val getStatistics: GetProgressStatisticsUseCase,
    private val formatter: AchievementUiTextFormatter = AchievementUiTextFormatter(),
) : ViewModel() {
    private val _uiState = MutableStateFlow<ProgressUiState>(ProgressUiState.Loading)
    val uiState: StateFlow<ProgressUiState> = _uiState.asStateFlow()

    init { load() }
    fun retry() = load()

    private fun load() = viewModelScope.launch {
        _uiState.value = ProgressUiState.Loading
        try {
            getStatistics().collect { result ->
                _uiState.value = when (result) {
                    GamificationOperationResult.Failure -> ProgressUiState.Error
                    is GamificationOperationResult.Success -> ProgressUiState.Content(result.value.toUi())
                }
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            _uiState.value = ProgressUiState.Error
        }
    }

    private fun UserStatistics.toUi(): ProgressContentUiModel = ProgressContentUiModel(
        level = profile.levelProgress.level,
        totalXp = profile.totalXp.value,
        currentLevelXp = profile.levelProgress.currentLevelXp.value,
        nextLevelXp = profile.levelProgress.currentLevelXp.value + profile.levelProgress.xpToNextLevel.value,
        levelProgress = profile.levelProgress.progress,
        currentStreak = profile.currentStreak,
        longestStreak = profile.longestStreak,
        totalCompletions = profile.totalQuizCompletions,
        uniqueCompletions = profile.uniqueQuizCompletions,
        categoriesExplored = categoriesExplored,
        unlockedAchievements = achievements.count { it.isUnlocked },
        totalAchievements = achievements.size,
        categories = categoryProgress.map {
            CategoryProgressUiModel(it.category.toPresentation().label, it.completed, it.available, it.progress)
        },
        achievements = achievements.map(::mapAchievement),
    )

    private fun mapAchievement(state: AchievementState) = state.toUi(formatter)

    companion object {
        fun factory(getStatistics: GetProgressStatisticsUseCase): ViewModelProvider.Factory =
            factoryOf { ProgressViewModel(getStatistics) }
    }
}

class AchievementsViewModel(
    private val getAchievements: GetAchievementsUseCase,
    private val formatter: AchievementUiTextFormatter = AchievementUiTextFormatter(),
) : ViewModel() {
    private val _uiState = MutableStateFlow<AchievementsUiState>(AchievementsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getAchievements().catch { _uiState.value = AchievementsUiState.Error }.collect { values ->
                _uiState.value = AchievementsUiState.Content(values.map { it.toUi(formatter) })
            }
        }
    }

    companion object {
        fun factory(getAchievements: GetAchievementsUseCase): ViewModelProvider.Factory =
            factoryOf { AchievementsViewModel(getAchievements) }
    }
}

private fun AchievementState.toUi(formatter: AchievementUiTextFormatter) = AchievementUiModel(
    id = definition.id,
    icon = definition.icon,
    title = formatter.title(definition),
    description = formatter.description(definition),
    progress = boundedProgress,
    target = definition.target,
    unlocked = isUnlocked,
    unlockedAtEpochMillis = unlockedAt?.toEpochMilli(),
)

private fun <T : ViewModel> factoryOf(create: () -> T): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = create() as VM
    }
