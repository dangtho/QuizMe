package com.dangtho.quizeme.presentation.gamification

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dangtho.quizeme.core.designsystem.component.ErrorState
import com.dangtho.quizeme.core.designsystem.component.LoadingMode
import com.dangtho.quizeme.core.designsystem.component.LoadingState
import com.dangtho.quizeme.core.designsystem.component.SecondaryButton
import com.dangtho.quizeme.core.designsystem.component.VibeDialog
import com.dangtho.quizeme.core.designsystem.component.VibeIconButton
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.core.ui.asString
import com.dangtho.quizeme.domain.usecase.GetAchievementsUseCase
import com.dangtho.quizeme.domain.usecase.GetProgressStatisticsUseCase
import com.dangtho.quizeme.features.R
import java.text.DateFormat
import java.util.Date

@Composable
fun ProgressRoute(
    getStatistics: GetProgressStatisticsUseCase,
    onBack: () -> Unit,
    onAchievements: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProgressViewModel = viewModel(factory = ProgressViewModel.factory(getStatistics)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProgressScreen(state, onBack, onAchievements, viewModel::retry, modifier)
}

@Composable
fun ProgressScreen(
    state: ProgressUiState,
    onBack: () -> Unit,
    onAchievements: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().padding(VibeSpacing.lg), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
            VibeIconButton(VibeIcons.Back, stringResource(R.string.back), onBack)
            when (state) {
                ProgressUiState.Loading -> LoadingState(
                    contentDescription = stringResource(R.string.loading),
                    message = stringResource(R.string.progress_loading),
                    mode = LoadingMode.Screen,
                )
                ProgressUiState.Error -> ErrorState(
                    stringResource(R.string.error_title), stringResource(R.string.progress_error),
                    stringResource(R.string.retry), onRetry,
                )
                is ProgressUiState.Content -> ProgressContent(state.value, onAchievements)
            }
        }
    }
}

@Composable
private fun ProgressContent(content: ProgressContentUiModel, onAchievements: () -> Unit) {
    val levelDescription = stringResource(R.string.progress_level_description, content.level, content.totalXp)
    LazyColumn(verticalArrangement = Arrangement.spacedBy(VibeSpacing.lg)) {
        item { Text(stringResource(R.string.progress_title), style = MaterialTheme.typography.headlineLarge) }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(
                    Modifier.fillMaxWidth().padding(VibeSpacing.lg).semantics {
                        contentDescription = levelDescription
                    },
                    verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
                ) {
                    Text(stringResource(R.string.gamification_level, content.level), style = MaterialTheme.typography.headlineMedium)
                    LinearProgressIndicator({ content.levelProgress }, Modifier.fillMaxWidth())
                    Text(stringResource(R.string.gamification_xp_progress, content.currentLevelXp, content.nextLevelXp))
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(VibeSpacing.md)) {
                StatCard(stringResource(R.string.progress_current_streak), content.currentStreak, Modifier.weight(1f))
                StatCard(stringResource(R.string.progress_longest_streak), content.longestStreak, Modifier.weight(1f))
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(VibeSpacing.md)) {
                StatCard(stringResource(R.string.progress_total_plays), content.totalCompletions, Modifier.weight(1f))
                StatCard(stringResource(R.string.progress_unique_quizzes), content.uniqueCompletions, Modifier.weight(1f))
            }
        }
        item { Text(stringResource(R.string.progress_categories), style = MaterialTheme.typography.titleLarge) }
        items(content.categories, key = { it.name.toString() }) { category ->
            Column(verticalArrangement = Arrangement.spacedBy(VibeSpacing.xs)) {
                Text(stringResource(R.string.progress_category_count, category.name.asString(), category.completed, category.available))
                LinearProgressIndicator({ category.progress }, Modifier.fillMaxWidth())
            }
        }
        item {
            Text(
                stringResource(R.string.progress_achievement_count, content.unlockedAchievements, content.totalAchievements),
                style = MaterialTheme.typography.titleLarge,
            )
            SecondaryButton(stringResource(R.string.view_achievements), onAchievements, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun StatCard(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(Modifier.fillMaxWidth().padding(VibeSpacing.md), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value.toString(), style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
fun AchievementsRoute(
    getAchievements: GetAchievementsUseCase,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AchievementsViewModel = viewModel(factory = AchievementsViewModel.factory(getAchievements)),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    AchievementsScreen(state, onBack, modifier)
}

@Composable
fun AchievementsScreen(
    state: AchievementsUiState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedAchievement by remember { mutableStateOf<AchievementUiModel?>(null) }
    Box(modifier.fillMaxSize().padding(VibeSpacing.lg), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
            VibeIconButton(VibeIcons.Back, stringResource(R.string.back), onBack)
            Text(stringResource(R.string.achievements_title), style = MaterialTheme.typography.headlineLarge)
            when (val value = state) {
                AchievementsUiState.Loading -> LoadingState(
                    contentDescription = stringResource(R.string.loading),
                    message = stringResource(R.string.progress_loading),
                    mode = LoadingMode.Screen,
                )
                AchievementsUiState.Error -> Text(stringResource(R.string.progress_error))
                is AchievementsUiState.Content -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(VibeSpacing.md),
                ) {
                    items(value.achievements, key = AchievementUiModel::id) {
                        AchievementCard(it, onClick = { selectedAchievement = it })
                    }
                }
            }
        }
    }

    selectedAchievement?.let { achievement ->
        val unlockedDate = achievement.unlockedAtEpochMillis?.let {
            DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(it))
        }
        val status = if (achievement.unlocked) {
            unlockedDate?.let { stringResource(R.string.achievement_unlocked_on, it) }
                ?: stringResource(R.string.achievement_unlocked)
        } else {
            stringResource(R.string.achievement_locked)
        }
        VibeDialog(
            title = "${achievement.icon} ${achievement.title.asString()}",
            message = buildString {
                append(achievement.description.asString())
                append("\n\n")
                append(stringResource(R.string.achievement_progress, achievement.progress, achievement.target))
                append("\n")
                append(status)
            },
            confirmLabel = stringResource(R.string.close),
            onConfirm = { selectedAchievement = null },
            onDismiss = { selectedAchievement = null },
        )
    }
}

@Composable
private fun AchievementCard(item: AchievementUiModel, onClick: () -> Unit) {
    val itemTitle = item.title.asString()
    val itemDescription = stringResource(
        R.string.achievement_content_description,
        itemTitle,
        item.progress,
        item.target,
    )
    Card(
        Modifier.fillMaxWidth().alpha(if (item.unlocked) 1f else 0.55f).clickable(onClick = onClick).semantics {
            contentDescription = itemDescription
        },
    ) {
        Row(
            Modifier.padding(VibeSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(VibeSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(if (item.unlocked) item.icon else "🔒", style = MaterialTheme.typography.headlineMedium)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(VibeSpacing.xs)) {
                Text(itemTitle, style = MaterialTheme.typography.titleMedium)
                Text(item.description.asString(), style = MaterialTheme.typography.bodyMedium)
                LinearProgressIndicator(
                    progress = { (item.progress.toFloat() / item.target).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(stringResource(R.string.achievement_progress, item.progress, item.target))
            }
        }
    }
}
