package com.dangtho.quizeme.presentation.result

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dangtho.quizeme.core.designsystem.component.ErrorState
import com.dangtho.quizeme.core.designsystem.component.EmptyState
import com.dangtho.quizeme.core.designsystem.component.LoadingMode
import com.dangtho.quizeme.core.designsystem.component.LoadingState
import com.dangtho.quizeme.core.designsystem.component.VibeIconButton
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.DeleteQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.GeneratePersonalityResultUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizResultByIdUseCase
import com.dangtho.quizeme.domain.usecase.IsQuizFavoriteUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.SaveQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.CacheTransientShareResultUseCase
import com.dangtho.quizeme.domain.usecase.GetSimilarQuizzesUseCase
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.common.FavoriteButton
import com.dangtho.quizeme.presentation.result.component.DimensionScoreCard
import com.dangtho.quizeme.presentation.result.component.ProfileDescription
import com.dangtho.quizeme.presentation.result.component.ResultActionButtons
import com.dangtho.quizeme.presentation.result.component.ResultHeader
import com.dangtho.quizeme.presentation.result.component.StrengthList
import com.dangtho.quizeme.presentation.result.component.WeaknessList
import com.dangtho.quizeme.presentation.home.component.QuizPreviewCard
import com.dangtho.quizeme.presentation.catalog.component.quizMetadata
import com.dangtho.quizeme.core.ui.asString
import com.dangtho.quizeme.presentation.gamification.AchievementUiTextFormatter

@Composable
fun ResultRoute(
    source: ResultSource,
    generateResult: GeneratePersonalityResultUseCase,
    saveResult: SaveQuizResultUseCase,
    cacheTransientShareResult: CacheTransientShareResultUseCase,
    getResultById: GetQuizResultByIdUseCase,
    deleteResult: DeleteQuizResultUseCase,
    addFavorite: AddFavoriteQuizUseCase,
    removeFavorite: RemoveFavoriteQuizUseCase,
    isFavorite: IsQuizFavoriteUseCase,
    getSimilarQuizzes: GetSimilarQuizzesUseCase,
    awardReward: com.dangtho.quizeme.domain.usecase.AwardQuizCompletionRewardUseCase? = null,
    onBack: () -> Unit,
    onPlayAgain: (String) -> Unit,
    onViewHistory: () -> Unit,
    onShareResult: (String) -> Unit,
    onRecommendedQuiz: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ResultViewModel = viewModel(
        factory = ResultViewModel.factory(
            source,
            generateResult,
            saveResult,
            cacheTransientShareResult,
            getResultById,
            deleteResult,
            addFavorite,
            removeFavorite,
            isFavorite,
            getSimilarQuizzes,
            awardReward,
        ),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val saveFailed = stringResource(R.string.result_save_failed)
    val favoriteFailed = stringResource(R.string.favorite_update_failed)
    val deleteFailed = stringResource(R.string.result_delete_failed)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ResultEffect.SaveFailed -> onShowMessage(saveFailed)
                ResultEffect.FavoriteUpdateFailed -> onShowMessage(favoriteFailed)
                ResultEffect.DeleteFailed -> onShowMessage(deleteFailed)
                ResultEffect.Deleted -> onBack()
            }
        }
    }
    ResultScreen(
        uiState = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onPlayAgain = {
            val success = state as? ResultUiState.Success
            if (success != null) onPlayAgain(success.result.quizId.value)
        },
        onViewHistory = onViewHistory,
        onShare = {
            val success = state as? ResultUiState.Success
            if (success != null) onShareResult(success.shareResultId.value)
        },
        onToggleFavorite = viewModel::toggleFavorite,
        onDelete = viewModel::delete,
        onRecommendedQuiz = onRecommendedQuiz,
        modifier = modifier,
    )
}

@Composable
fun ResultScreen(
    uiState: ResultUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onPlayAgain: () -> Unit,
    onViewHistory: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onRecommendedQuiz: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(VibeSpacing.lg),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
            VibeIconButton(
                icon = VibeIcons.Back,
                contentDescription = stringResource(R.string.back),
                onClick = onBack,
            )
            AnimatedContent(
                targetState = uiState,
                contentKey = { it::class },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "resultState",
            ) { state ->
                when (state) {
                    ResultUiState.Loading -> LoadingState(
                        contentDescription = stringResource(R.string.loading),
                        message = stringResource(R.string.result_loading),
                        mode = LoadingMode.Screen,
                    )
                    ResultUiState.Error -> ErrorState(
                        title = stringResource(R.string.result_error_title),
                        message = stringResource(R.string.result_error_message),
                        retryLabel = stringResource(R.string.retry),
                        onRetry = onRetry,
                    )
                    ResultUiState.NotFound -> EmptyState(
                        icon = VibeIcons.Info,
                        title = stringResource(R.string.result_not_found),
                        description = stringResource(R.string.result_not_found_description),
                        actionLabel = stringResource(R.string.go_back),
                        onAction = onBack,
                    )
                    is ResultUiState.Success -> ResultContent(
                        state = state,
                        onPlayAgain = onPlayAgain,
                        onViewHistory = onViewHistory,
                        onShare = onShare,
                        onToggleFavorite = onToggleFavorite,
                        onDelete = onDelete,
                        onRecommendedQuiz = onRecommendedQuiz,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultContent(
    state: ResultUiState.Success,
    onPlayAgain: () -> Unit,
    onViewHistory: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    onRecommendedQuiz: (String) -> Unit,
) {
    val result = state.result
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(VibeSpacing.xl),
    ) {
        ResultHeader(
            profile = result.profile,
            matchPercentage = result.matchPercentage,
            resultLabel = stringResource(R.string.your_result),
            matchLabel = stringResource(R.string.result_match_label),
        )
        AnimatedVisibility(
            visible = state.reward != null,
            enter = fadeIn() + expandVertically(),
        ) {
            state.reward?.let { RewardSummaryCard(it) }
        }
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            androidx.compose.material3.Text(
                text = state.quizTitle,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
            )
            FavoriteButton(
                isFavorite = state.isFavorite == true,
                enabled = state.isFavorite != null,
                addDescription = stringResource(R.string.add_to_favorites),
                removeDescription = stringResource(R.string.remove_from_favorites),
                onClick = onToggleFavorite,
            )
        }
        DimensionScoreCard(
            scores = result.dimensionScores,
            title = stringResource(R.string.your_vibe),
            scoreDescription = { score ->
                stringResource(
                    R.string.dimension_score_description,
                    score.dimension.name,
                    score.percentage,
                )
            },
        )
        ProfileDescription(result.profile.longDescription)
        StrengthList(
            title = stringResource(R.string.result_strengths),
            items = result.profile.strengths,
        )
        WeaknessList(
            title = stringResource(R.string.result_weaknesses),
            items = result.profile.weaknesses,
        )
        ResultActionButtons(
            shareLabel = stringResource(R.string.share_your_vibe),
            playAgainLabel = stringResource(R.string.play_again),
            historyLabel = stringResource(R.string.view_history),
            onShare = onShare,
            onPlayAgain = onPlayAgain,
            onViewHistory = onViewHistory,
        )
        if (state.recommendations.isNotEmpty()) {
            androidx.compose.material3.Text(
                text = stringResource(R.string.result_try_another),
                style = MaterialTheme.typography.headlineSmall,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(VibeSpacing.md)) {
                items(state.recommendations, key = { it.id }) { quiz ->
                    QuizPreviewCard(
                        emoji = quiz.emoji.asString(),
                        category = quiz.category.asString(),
                        title = quiz.title,
                        description = quiz.description,
                        metadata = quizMetadata(quiz.questionCount, quiz.estimatedMinutes),
                        popularity = null,
                        reason = stringResource(R.string.reason_similar_category),
                        onClick = { onRecommendedQuiz(quiz.id) },
                        modifier = Modifier.width(300.dp),
                    )
                }
            }
        }
        if (state.isHistorical) {
            com.dangtho.quizeme.core.designsystem.component.VibeTextButton(
                text = stringResource(R.string.delete_result),
                onClick = onDelete,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(modifier = Modifier.height(VibeSpacing.xl))
    }
}

@Composable
private fun RewardSummaryCard(reward: com.dangtho.quizeme.domain.model.GamificationRewardResult) {
    val rewardDescription = stringResource(
        R.string.reward_content_description,
        reward.xpAwarded.value,
        reward.newLevel,
    )
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
        modifier = Modifier.fillMaxWidth().semantics {
            contentDescription = rewardDescription
        },
    ) {
        Column(
            modifier = Modifier.padding(VibeSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
        ) {
            Text(stringResource(R.string.reward_quiz_complete), style = MaterialTheme.typography.titleLarge)
            Text(
                stringResource(R.string.reward_xp, reward.xpAwarded.value),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.tertiary,
            )
            Text(stringResource(R.string.reward_streak, reward.currentStreak))
            if (reward.dailyChallengeCompleted) Text(stringResource(R.string.reward_daily_complete))
            if (reward.levelUp) {
                Text(
                    stringResource(R.string.reward_level_up, reward.newLevel),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (reward.newlyUnlockedAchievements.isNotEmpty()) {
                Text(stringResource(R.string.reward_achievements_unlocked))
                reward.newlyUnlockedAchievements.forEach { achievement ->
                    Text("${achievement.icon} ${AchievementUiTextFormatter().title(achievement).asString()}")
                }
            }
        }
    }
}
