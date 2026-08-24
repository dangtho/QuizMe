package com.dangtho.quizeme.presentation.quizplayer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dangtho.quizeme.core.designsystem.component.EmptyState
import com.dangtho.quizeme.core.designsystem.component.ErrorState
import com.dangtho.quizeme.core.designsystem.component.LoadingMode
import com.dangtho.quizeme.core.designsystem.component.LoadingState
import com.dangtho.quizeme.core.designsystem.component.PrimaryButton
import com.dangtho.quizeme.core.designsystem.component.SecondaryButton
import com.dangtho.quizeme.core.designsystem.component.VibeDialog
import com.dangtho.quizeme.core.designsystem.component.VibeIconButton
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.preview.VibePreview
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.core.ui.asString
import com.dangtho.quizeme.domain.usecase.GetQuizByIdUseCase
import com.dangtho.quizeme.domain.usecase.GeneratePersonalityResultUseCase
import com.dangtho.quizeme.domain.usecase.SaveQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizResultByIdUseCase
import com.dangtho.quizeme.domain.usecase.DeleteQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.IsQuizFavoriteUseCase
import com.dangtho.quizeme.domain.usecase.CacheTransientShareResultUseCase
import com.dangtho.quizeme.domain.usecase.RecordQuizCompletedUseCase
import com.dangtho.quizeme.domain.usecase.GetSimilarQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.AwardQuizCompletionRewardUseCase
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.result.ResultRoute
import com.dangtho.quizeme.presentation.result.ResultSource
import com.dangtho.quizeme.presentation.quizplayer.component.AnswerOptionCard
import com.dangtho.quizeme.presentation.quizplayer.component.QuizProgress

@Composable
fun QuizPlayerRoute(
    quizId: String,
    getQuizById: GetQuizByIdUseCase,
    recordQuizCompleted: RecordQuizCompletedUseCase,
    getSimilarQuizzes: GetSimilarQuizzesUseCase,
    awardQuizCompletionReward: AwardQuizCompletionRewardUseCase? = null,
    generateResult: GeneratePersonalityResultUseCase,
    saveResult: SaveQuizResultUseCase,
    cacheTransientShareResult: CacheTransientShareResultUseCase,
    getResultById: GetQuizResultByIdUseCase,
    deleteResult: DeleteQuizResultUseCase,
    addFavorite: AddFavoriteQuizUseCase,
    removeFavorite: RemoveFavoriteQuizUseCase,
    isFavorite: IsQuizFavoriteUseCase,
    onExit: () -> Unit,
    onViewHistory: () -> Unit,
    onShareResult: (String) -> Unit,
    onRecommendedQuiz: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuizPlayerViewModel = viewModel(
        factory = QuizPlayerViewModel.factory(quizId, getQuizById, recordQuizCompleted),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isPlaying = state is QuizPlayerUiState.Playing
    BackHandler(enabled = isPlaying, onBack = viewModel::requestQuit)

    val completed = state as? QuizPlayerUiState.Completed
    if (completed != null) {
        ResultRoute(
            source = ResultSource.New(completed.completion, completed.quizTitle, completed.category),
            generateResult = generateResult,
            saveResult = saveResult,
            cacheTransientShareResult = cacheTransientShareResult,
            getResultById = getResultById,
            deleteResult = deleteResult,
            addFavorite = addFavorite,
            removeFavorite = removeFavorite,
            isFavorite = isFavorite,
            getSimilarQuizzes = getSimilarQuizzes,
            awardReward = awardQuizCompletionReward,
            onBack = onExit,
            onPlayAgain = { onExit() },
            onViewHistory = onViewHistory,
            onShareResult = onShareResult,
            onRecommendedQuiz = onRecommendedQuiz,
            onShowMessage = onShowMessage,
            modifier = modifier,
        )
    } else {
        QuizPlayerScreen(
            uiState = state,
            onBack = if (isPlaying) viewModel::requestQuit else onExit,
            onSelectAnswer = viewModel::selectAnswer,
            onNext = viewModel::next,
            onPrevious = viewModel::previous,
            onFinish = viewModel::finish,
            onRetry = viewModel::retry,
            onKeepPlaying = viewModel::keepPlaying,
            onConfirmQuit = {
                viewModel.confirmQuit()
                onExit()
            },
            modifier = modifier,
        )
    }
}

@Composable
fun QuizPlayerScreen(
    uiState: QuizPlayerUiState,
    onBack: () -> Unit,
    onSelectAnswer: (String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onFinish: () -> Unit,
    onRetry: () -> Unit,
    onKeepPlaying: () -> Unit,
    onConfirmQuit: () -> Unit,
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
                contentKey = { state -> state::class },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "quizPlayerState",
                modifier = Modifier.fillMaxWidth(),
            ) { state ->
                when (state) {
                    QuizPlayerUiState.Loading -> LoadingState(
                        contentDescription = stringResource(R.string.loading),
                        message = stringResource(R.string.quiz_player_loading),
                        mode = LoadingMode.Screen,
                    )
                    QuizPlayerUiState.EmptyQuiz -> EmptyState(
                        icon = VibeIcons.Info,
                        title = stringResource(R.string.quiz_not_ready),
                        description = stringResource(R.string.quiz_not_ready_description),
                        actionLabel = stringResource(R.string.go_back),
                        onAction = onBack,
                    )
                    QuizPlayerUiState.NotFound -> EmptyState(
                        icon = VibeIcons.Info,
                        title = stringResource(R.string.quiz_not_found),
                        description = stringResource(R.string.quiz_not_found_description),
                        actionLabel = stringResource(R.string.go_back),
                        onAction = onBack,
                    )
                    is QuizPlayerUiState.Error -> ErrorState(
                        title = stringResource(R.string.error_title),
                        message = state.message.asString(),
                        retryLabel = stringResource(R.string.retry),
                        onRetry = onRetry,
                    )
                    is QuizPlayerUiState.Playing -> PlayingContent(
                        state = state,
                        onSelectAnswer = onSelectAnswer,
                        onNext = onNext,
                        onPrevious = onPrevious,
                        onFinish = onFinish,
                    )
                    is QuizPlayerUiState.Completed -> LoadingState(
                        contentDescription = stringResource(R.string.loading),
                        message = stringResource(R.string.result_loading),
                        mode = LoadingMode.Screen,
                    )
                }
            }
        }
    }

    val playing = uiState as? QuizPlayerUiState.Playing
    if (playing?.showQuitDialog == true) {
        VibeDialog(
            title = stringResource(R.string.quit_quiz_title),
            message = stringResource(R.string.quit_quiz_message),
            confirmLabel = stringResource(R.string.quit_quiz_confirm),
            dismissLabel = stringResource(R.string.keep_playing),
            onConfirm = onConfirmQuit,
            onDismiss = onKeepPlaying,
        )
    }
}

@Composable
private fun PlayingContent(
    state: QuizPlayerUiState.Playing,
    onSelectAnswer: (String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onFinish: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(VibeSpacing.lg),
    ) {
        QuizProgress(
            currentQuestion = state.currentQuestionIndex + 1,
            totalQuestions = state.totalQuestions,
            label = stringResource(
                R.string.question_progress,
                state.currentQuestionIndex + 1,
                state.totalQuestions,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = state.quizTitle,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        AnimatedContent(
            targetState = state.currentQuestion,
            contentKey = QuizQuestionUiModel::id,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "quizQuestion",
        ) { question ->
            Column(verticalArrangement = Arrangement.spacedBy(VibeSpacing.lg)) {
                Text(
                    text = question.text,
                    style = MaterialTheme.typography.headlineMedium,
                )
                Column(verticalArrangement = Arrangement.spacedBy(VibeSpacing.md)) {
                    question.options.forEach { option ->
                        AnswerOptionCard(
                            label = option.label,
                            text = option.text,
                            selected = option.id == question.selectedOptionId,
                            selectedStateDescription = stringResource(R.string.answer_selected),
                            unselectedStateDescription = stringResource(R.string.answer_not_selected),
                            onClick = { onSelectAnswer(option.id) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
        if (state.answerRequired) {
            Text(
                text = stringResource(R.string.answer_required),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(VibeSpacing.sm))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(VibeSpacing.md),
        ) {
            SecondaryButton(
                text = stringResource(R.string.previous_question),
                onClick = onPrevious,
                enabled = state.canGoPrevious,
                modifier = Modifier.weight(1f),
            )
            PrimaryButton(
                text = stringResource(
                    if (state.isLastQuestion) R.string.finish_quiz else R.string.next_question,
                ),
                onClick = if (state.isLastQuestion) onFinish else onNext,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(VibeSpacing.lg))
    }
}

@VibePreview
@Composable
private fun QuizPlayerPreview() {
    VibeCheckTheme {
        QuizPlayerScreen(
            uiState = previewPlayingState(),
            onBack = {},
            onSelectAnswer = {},
            onNext = {},
            onPrevious = {},
            onFinish = {},
            onRetry = {},
            onKeepPlaying = {},
            onConfirmQuit = {},
        )
    }
}

private fun previewPlayingState(): QuizPlayerUiState.Playing = QuizPlayerUiState.Playing(
    quizId = "preview.quiz",
    quizTitle = "Bạn thuộc kiểu Developer nào?",
    currentQuestion = QuizQuestionUiModel(
        id = "preview.question",
        text = "Bug xuất hiện lúc 2 giờ sáng, bạn làm gì?",
        options = listOf(
            QuizOptionUiModel("a", "A", "Debug ngay"),
            QuizOptionUiModel("b", "B", "Đi ngủ, mai tính"),
            QuizOptionUiModel("c", "C", "Nhắn đồng đội cứu viện"),
        ),
        selectedOptionId = "a",
    ),
    currentQuestionIndex = 0,
    totalQuestions = 5,
    answers = mapOf("preview.question" to "a"),
    canGoPrevious = false,
    canGoNext = true,
    isLastQuestion = false,
)
