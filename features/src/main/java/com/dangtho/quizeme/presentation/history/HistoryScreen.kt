package com.dangtho.quizeme.presentation.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.dangtho.quizeme.core.designsystem.component.VibeDialog
import com.dangtho.quizeme.core.designsystem.component.VibeIconButton
import com.dangtho.quizeme.core.designsystem.component.VibeTextButton
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.domain.usecase.ClearQuizHistoryUseCase
import com.dangtho.quizeme.domain.usecase.DeleteQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizHistoryUseCase
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.history.component.HistoryResultCard

@Composable
fun HistoryRoute(
    getHistory: GetQuizHistoryUseCase,
    deleteResult: DeleteQuizResultUseCase,
    clearHistory: ClearQuizHistoryUseCase,
    onBack: () -> Unit,
    onOpenResult: (String) -> Unit,
    onExplore: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = viewModel(
        factory = HistoryViewModel.factory(getHistory, deleteResult, clearHistory),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val deleteFailed = stringResource(R.string.result_delete_failed)
    val clearFailed = stringResource(R.string.history_clear_failed)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            onShowMessage(if (effect == HistoryEffect.DeleteFailed) deleteFailed else clearFailed)
        }
    }
    HistoryScreen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onOpenResult = onOpenResult,
        onDelete = viewModel::delete,
        onExplore = onExplore,
        onRequestClear = viewModel::requestClear,
        onDismissClear = viewModel::dismissClear,
        onConfirmClear = viewModel::confirmClear,
        modifier = modifier,
    )
}

@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onOpenResult: (String) -> Unit,
    onDelete: (String) -> Unit,
    onExplore: () -> Unit,
    onRequestClear: () -> Unit,
    onDismissClear: () -> Unit,
    onConfirmClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(VibeSpacing.lg),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth()) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VibeIconButton(VibeIcons.Back, stringResource(R.string.back), onBack)
                Text(stringResource(R.string.history_title), style = MaterialTheme.typography.headlineMedium)
                if (state is HistoryUiState.Content) {
                    VibeTextButton(stringResource(R.string.clear_history), onRequestClear)
                } else {
                    androidx.compose.foundation.layout.Box(Modifier.padding(horizontal = VibeSpacing.xl))
                }
            }
            when (state) {
                HistoryUiState.Loading -> LoadingState(
                    contentDescription = stringResource(R.string.loading),
                    message = stringResource(R.string.history_loading),
                    mode = LoadingMode.Screen,
                )
                HistoryUiState.Empty -> EmptyState(
                    icon = VibeIcons.History,
                    title = stringResource(R.string.history_empty_title),
                    description = stringResource(R.string.history_empty_description),
                    actionLabel = stringResource(R.string.explore_quizzes),
                    onAction = onExplore,
                )
                HistoryUiState.Error -> ErrorState(
                    stringResource(R.string.error_title),
                    stringResource(R.string.history_load_failed),
                    stringResource(R.string.retry),
                    onRetry,
                )
                is HistoryUiState.Content -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(VibeSpacing.md),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    state.sections.forEach { section ->
                        item(section.period) {
                            Text(
                                text = stringResource(
                                    when (section.period) {
                                        HistoryPeriod.Today -> R.string.history_today
                                        HistoryPeriod.Yesterday -> R.string.history_yesterday
                                        HistoryPeriod.Earlier -> R.string.history_earlier
                                    },
                                ),
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(top = VibeSpacing.md),
                            )
                        }
                        items(section.results.size, key = { section.results[it].resultId }) { index ->
                            val result = section.results[index]
                            HistoryResultCard(
                                result = result,
                                openDescription = stringResource(R.string.open_result),
                                deleteDescription = stringResource(R.string.delete_result),
                                onOpen = { onOpenResult(result.resultId) },
                                onDelete = { onDelete(result.resultId) },
                            )
                        }
                    }
                }
            }
        }
    }
    if ((state as? HistoryUiState.Content)?.showClearDialog == true) {
        VibeDialog(
            title = stringResource(R.string.clear_history_title),
            message = stringResource(R.string.clear_history_message),
            confirmLabel = stringResource(R.string.delete),
            dismissLabel = stringResource(R.string.cancel),
            onConfirm = onConfirmClear,
            onDismiss = onDismissClear,
        )
    }
}
