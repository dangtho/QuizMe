package com.dangtho.quizeme.presentation.quizdetail

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dangtho.quizeme.core.designsystem.component.EmptyState
import com.dangtho.quizeme.core.designsystem.component.ErrorState
import com.dangtho.quizeme.core.designsystem.component.LoadingMode
import com.dangtho.quizeme.core.designsystem.component.LoadingState
import com.dangtho.quizeme.core.designsystem.component.PrimaryButton
import com.dangtho.quizeme.core.designsystem.component.VibeIconButton
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.preview.VibePreview
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.core.ui.asString
import com.dangtho.quizeme.domain.usecase.GetQuizByIdUseCase
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.IsQuizFavoriteUseCase
import com.dangtho.quizeme.domain.usecase.GetSimilarQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.RecordQuizOpenedUseCase
import com.dangtho.quizeme.domain.model.QuizEntryPoint
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.catalog.PreviewCatalogData
import com.dangtho.quizeme.presentation.catalog.QuizDetailUiModel
import com.dangtho.quizeme.presentation.catalog.component.quizMetadata
import com.dangtho.quizeme.presentation.common.FavoriteButton
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel
import com.dangtho.quizeme.presentation.home.component.QuizPreviewCard

@Composable
fun QuizDetailRoute(
    quizId: String,
    entryPoint: QuizEntryPoint,
    getQuizById: GetQuizByIdUseCase,
    addFavorite: AddFavoriteQuizUseCase,
    removeFavorite: RemoveFavoriteQuizUseCase,
    isFavorite: IsQuizFavoriteUseCase,
    getSimilarQuizzes: GetSimilarQuizzesUseCase,
    recordQuizOpened: RecordQuizOpenedUseCase,
    onBack: () -> Unit,
    onExplore: () -> Unit,
    onStartQuiz: () -> Unit,
    onQuizClick: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuizDetailViewModel = viewModel(
        factory = QuizDetailViewModel.factory(
            quizId,
            getQuizById,
            addFavorite,
            removeFavorite,
            isFavorite,
            getSimilarQuizzes,
            recordQuizOpened,
        ),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val updateFailed = stringResource(R.string.favorite_update_failed)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { onShowMessage(updateFailed) }
    }
    QuizDetailScreen(
        uiState = state,
        entryPoint = entryPoint,
        onBack = onBack,
        onExplore = onExplore,
        onRetry = viewModel::retry,
        onStartQuiz = onStartQuiz,
        onToggleFavorite = viewModel::toggleFavorite,
        onQuizClick = onQuizClick,
        modifier = modifier,
    )
}

@Composable
fun QuizDetailScreen(
    uiState: QuizDetailUiState,
    entryPoint: QuizEntryPoint,
    onBack: () -> Unit,
    onExplore: () -> Unit,
    onRetry: () -> Unit,
    onStartQuiz: () -> Unit,
    onToggleFavorite: () -> Unit,
    onQuizClick: (String) -> Unit,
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
                label = "quizDetailState",
                modifier = Modifier.fillMaxWidth(),
            ) { state ->
                when (state) {
                    QuizDetailUiState.Loading -> LoadingState(
                        contentDescription = stringResource(R.string.loading),
                        message = stringResource(R.string.quiz_detail_loading),
                        mode = LoadingMode.Screen,
                    )
                    QuizDetailUiState.NotFound -> EmptyState(
                        icon = VibeIcons.Info,
                        title = stringResource(R.string.quiz_not_found),
                        description = stringResource(
                            if (entryPoint == QuizEntryPoint.DEEP_LINK) R.string.shared_quiz_missing
                            else R.string.quiz_not_found_description,
                        ),
                        actionLabel = stringResource(
                            if (entryPoint == QuizEntryPoint.DEEP_LINK) R.string.explore_quizzes
                            else R.string.go_back,
                        ),
                        onAction = if (entryPoint == QuizEntryPoint.DEEP_LINK) onExplore else onBack,
                    )
                    is QuizDetailUiState.Error -> ErrorState(
                        title = stringResource(R.string.error_title),
                        message = state.message.asString(),
                        retryLabel = stringResource(R.string.retry),
                        onRetry = onRetry,
                    )
                    is QuizDetailUiState.Content -> QuizDetailContent(
                        quiz = state.quiz,
                        isFavorite = state.isFavorite,
                        isShared = entryPoint == QuizEntryPoint.DEEP_LINK,
                        onStartQuiz = onStartQuiz,
                        onToggleFavorite = onToggleFavorite,
                        similarQuizzes = state.similarQuizzes,
                        onQuizClick = onQuizClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizDetailContent(
    quiz: QuizDetailUiModel,
    isFavorite: Boolean?,
    isShared: Boolean,
    onStartQuiz: () -> Unit,
    onToggleFavorite: () -> Unit,
    similarQuizzes: List<QuizPreviewUiModel>,
    onQuizClick: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(VibeSpacing.lg),
    ) {
        if (isShared) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.tertiaryContainer,
            ) {
                Text(
                    text = stringResource(R.string.shared_quiz_banner),
                    modifier = Modifier.padding(VibeSpacing.md),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                )
            }
        }
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = quiz.emoji.asString(), style = MaterialTheme.typography.displayLarge)
            FavoriteButton(
                isFavorite = isFavorite == true,
                enabled = isFavorite != null,
                addDescription = stringResource(R.string.add_to_favorites),
                removeDescription = stringResource(R.string.remove_from_favorites),
                onClick = onToggleFavorite,
            )
        }
        Text(
            text = quiz.category.asString().uppercase(),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(text = quiz.title, style = MaterialTheme.typography.headlineLarge)
        Text(
            text = quiz.description,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = quizMetadata(quiz.questionCount, quiz.estimatedMinutes),
            style = MaterialTheme.typography.titleMedium,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
        ) {
            quiz.tags.forEach { tag ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.tag_format, tag),
                        modifier = Modifier.padding(
                            horizontal = VibeSpacing.md,
                            vertical = VibeSpacing.sm,
                        ),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(VibeSpacing.sm))
        PrimaryButton(
            text = stringResource(R.string.start_quiz),
            onClick = onStartQuiz,
            leadingIcon = VibeIcons.Play,
            modifier = Modifier.fillMaxWidth(),
        )
        if (similarQuizzes.isNotEmpty()) {
            Text(text = stringResource(R.string.similar_quizzes), style = MaterialTheme.typography.headlineSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(VibeSpacing.md)) {
                items(similarQuizzes, key = { it.id }) { item ->
                    QuizPreviewCard(
                        emoji = item.emoji.asString(),
                        category = item.category.asString(),
                        title = item.title,
                        description = item.description,
                        metadata = quizMetadata(item.questionCount, item.estimatedMinutes),
                        popularity = null,
                        reason = stringResource(R.string.reason_similar_category),
                        onClick = { onQuizClick(item.id) },
                        modifier = Modifier.width(300.dp),
                    )
                }
            }
        }
    }
}

@VibePreview
@Composable
private fun QuizDetailPreview() {
    VibeCheckTheme {
        QuizDetailScreen(
            uiState = QuizDetailUiState.Content(PreviewCatalogData.detail),
            entryPoint = QuizEntryPoint.NORMAL,
            onBack = {},
            onExplore = {},
            onRetry = {},
            onStartQuiz = {},
            onToggleFavorite = {},
            onQuizClick = {},
        )
    }
}
