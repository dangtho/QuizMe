package com.dangtho.quizeme.presentation.result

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dangtho.quizeme.core.designsystem.component.ErrorState
import com.dangtho.quizeme.core.designsystem.component.LoadingMode
import com.dangtho.quizeme.core.designsystem.component.LoadingState
import com.dangtho.quizeme.core.designsystem.component.VibeIconButton
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.domain.model.PersonalityResult
import com.dangtho.quizeme.domain.model.QuizCompleted
import com.dangtho.quizeme.domain.usecase.GeneratePersonalityResultUseCase
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.result.component.DimensionScoreCard
import com.dangtho.quizeme.presentation.result.component.ProfileDescription
import com.dangtho.quizeme.presentation.result.component.ResultActionButtons
import com.dangtho.quizeme.presentation.result.component.ResultHeader
import com.dangtho.quizeme.presentation.result.component.StrengthList
import com.dangtho.quizeme.presentation.result.component.WeaknessList

@Composable
fun ResultRoute(
    completion: QuizCompleted,
    generateResult: GeneratePersonalityResultUseCase,
    onBack: () -> Unit,
    onPlayAgain: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ResultViewModel = viewModel(
        factory = ResultViewModel.factory(completion, generateResult),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ResultScreen(
        uiState = state,
        onBack = onBack,
        onRetry = viewModel::retry,
        onPlayAgain = onPlayAgain,
        onShare = onShare,
        modifier = modifier,
    )
}

@Composable
fun ResultScreen(
    uiState: ResultUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onPlayAgain: () -> Unit,
    onShare: () -> Unit,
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
                    is ResultUiState.Success -> ResultContent(
                        result = state.result,
                        onPlayAgain = onPlayAgain,
                        onShare = onShare,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultContent(
    result: PersonalityResult,
    onPlayAgain: () -> Unit,
    onShare: () -> Unit,
) {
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
            playAgainLabel = stringResource(R.string.play_again),
            shareLabel = stringResource(R.string.share_result),
            onPlayAgain = onPlayAgain,
            onShare = onShare,
        )
        Spacer(modifier = Modifier.height(VibeSpacing.xl))
    }
}
