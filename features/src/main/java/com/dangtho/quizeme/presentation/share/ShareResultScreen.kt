package com.dangtho.quizeme.presentation.share

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dangtho.quizeme.core.designsystem.component.ErrorState
import com.dangtho.quizeme.core.designsystem.component.LoadingMode
import com.dangtho.quizeme.core.designsystem.component.LoadingState
import com.dangtho.quizeme.core.designsystem.component.PrimaryButton
import com.dangtho.quizeme.core.designsystem.component.SecondaryButton
import com.dangtho.quizeme.core.designsystem.component.VibeIconButton
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.usecase.GetShareableResultByIdUseCase
import com.dangtho.quizeme.domain.usecase.ShareCardDataMapper
import com.dangtho.quizeme.domain.usecase.ShareTextGenerator
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.share.component.ShareCard

@Composable
fun ShareResultRoute(
    resultId: ResultId,
    getResult: GetShareableResultByIdUseCase,
    dataMapper: ShareCardDataMapper,
    uiMapper: ShareCardUiModelMapper,
    textGenerator: ShareTextGenerator,
    cardGenerator: ShareCardGenerator,
    cardSharer: ShareCardSharer,
    cardSaver: ShareCardSaver,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShareResultViewModel = viewModel(
        factory = ShareResultViewModel.factory(
            resultId, getResult, dataMapper, uiMapper, textGenerator,
            cardGenerator, cardSharer, cardSaver,
        ),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val shareFailed = stringResource(R.string.share_failed)
    val saveFailed = stringResource(R.string.share_save_failed)
    val imageSaved = stringResource(R.string.share_image_saved)
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            onShowMessage(
                when (effect) {
                    ShareResultEffect.ShareFailed -> shareFailed
                    ShareResultEffect.SaveFailed -> saveFailed
                    ShareResultEffect.ImageSaved -> imageSaved
                },
            )
        }
    }
    ShareResultScreen(
        state = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onShare = viewModel::share,
        onSave = viewModel::save,
        modifier = modifier,
    )
}

@Composable
fun ShareResultScreen(
    state: ShareResultUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(VibeSpacing.lg),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(modifier = Modifier.widthIn(max = 620.dp).fillMaxWidth()) {
            VibeIconButton(
                icon = VibeIcons.Back,
                contentDescription = stringResource(R.string.back),
                onClick = onBack,
            )
            AnimatedContent(
                targetState = state,
                contentKey = { it::class },
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "shareResultState",
            ) { current ->
                when (current) {
                    ShareResultUiState.Loading -> LoadingState(
                        contentDescription = stringResource(R.string.loading),
                        message = stringResource(R.string.share_generating),
                        mode = LoadingMode.Screen,
                    )
                    ShareResultUiState.Error -> ErrorState(
                        title = stringResource(R.string.share_generation_failed_title),
                        message = stringResource(R.string.share_generation_failed_message),
                        retryLabel = stringResource(R.string.retry),
                        onRetry = onRetry,
                    )
                    is ShareResultUiState.Success -> ShareResultContent(
                        state = current,
                        onShare = onShare,
                        onSave = onSave,
                    )
                }
            }
        }
    }
}

@Composable
private fun ShareResultContent(
    state: ShareResultUiState.Success,
    onShare: () -> Unit,
    onSave: () -> Unit,
) {
    val card = state.card
    val previewDescription = stringResource(
        R.string.share_preview_description,
        card.profileName,
        card.formattedMatchPercentage,
    )
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(VibeSpacing.lg),
    ) {
        Text(text = stringResource(R.string.share_result_title), style = MaterialTheme.typography.headlineMedium)
        Text(
            text = stringResource(R.string.share_card_heading),
            style = MaterialTheme.typography.titleLarge,
        )
        ShareCard(
            generatedCard = state.generatedCard,
            accessibilityDescription = previewDescription,
        )
        Column(verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm)) {
            Text(
                text = "${card.profileEmoji} ${card.profileName}",
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
            )
            Text(
                text = card.formattedMatchPercentage,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
            )
            card.dimensions.forEach { dimension ->
                Text(
                    text = "${dimension.label}: ${dimension.formattedPercentage}",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        val isSharing = state.action == ShareActionState.Sharing
        val isSaving = state.action == ShareActionState.Saving
        PrimaryButton(
            text = stringResource(R.string.share_action),
            onClick = onShare,
            modifier = Modifier.fillMaxWidth(),
            isLoading = isSharing,
            loadingContentDescription = stringResource(R.string.share_sharing),
            enabled = state.action == ShareActionState.Idle,
        )
        SecondaryButton(
            text = stringResource(R.string.share_save_image),
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            isLoading = isSaving,
            loadingContentDescription = stringResource(R.string.share_saving),
            enabled = state.action == ShareActionState.Idle,
        )
        Spacer(modifier = Modifier.height(VibeSpacing.xl))
    }
}
