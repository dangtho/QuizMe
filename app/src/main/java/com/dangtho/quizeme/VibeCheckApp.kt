package com.dangtho.quizeme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dangtho.quizeme.core.designsystem.component.LoadingMode
import com.dangtho.quizeme.core.designsystem.component.LoadingState
import com.dangtho.quizeme.core.designsystem.theme.ThemeMode
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.domain.model.QuizEntryPoint
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.navigation.VibeCheckNavHost
import com.dangtho.quizeme.navigation.TopLevelDestination
import com.dangtho.quizeme.presentation.onboarding.OnboardingScreen
import com.dangtho.quizeme.startup.PendingDeepLinkAction
import com.dangtho.quizeme.startup.StartupUiState
import com.dangtho.quizeme.startup.StartupViewModel
import com.dangtho.quizeme.ui.VibeCheckScaffold
import com.dangtho.quizeme.ui.rememberVibeCheckAppState
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch

@Composable
fun VibeCheckApp(
    container: VibeCheckContainer,
    startupViewModel: StartupViewModel,
    modifier: Modifier = Modifier,
    themeMode: ThemeMode = ThemeMode.System,
) {
    VibeCheckTheme(themeMode = themeMode) {
        val appState = rememberVibeCheckAppState()
        val coroutineScope = rememberCoroutineScope()
        val startupState by startupViewModel.uiState.collectAsStateWithLifecycle()

        when (val state = startupState) {
            StartupUiState.Loading -> LoadingState(
                contentDescription = stringResource(R.string.loading),
                message = stringResource(R.string.startup_loading),
                mode = LoadingMode.Screen,
                modifier = modifier.fillMaxSize(),
            )
            is StartupUiState.NeedsOnboarding -> OnboardingScreen(
                isCompleting = state.isSaving,
                completionFailed = state.completionFailed,
                onComplete = startupViewModel::completeOnboarding,
                modifier = modifier,
            )
            is StartupUiState.Ready -> {
                val invalidLinkMessage = stringResource(R.string.invalid_deep_link)
                LaunchedEffect(state.pendingAction?.token) {
                    val action = state.pendingAction
                    when (action) {
                        is PendingDeepLinkAction.OpenQuiz -> appState.navigateToQuiz(
                            action.quizId,
                            QuizEntryPoint.DEEP_LINK,
                        )
                        is PendingDeepLinkAction.Invalid -> {
                            appState.navigateHomeFromDeepLink()
                            appState.showSnackbar(invalidLinkMessage)
                        }
                        null -> Unit
                    }
                    action?.let { startupViewModel.consumePendingAction(it.token) }
                }
                VibeCheckScaffold(
                    appState = appState,
                    modifier = modifier,
                ) { contentModifier ->
                    VibeCheckNavHost(
                        navController = appState.navController,
                        container = container,
                        modifier = contentModifier,
                        onNavigateToQuiz = appState::navigateToQuiz,
                        onNavigateToQuizPlayer = appState::navigateToQuizPlayer,
                        onNavigateToExplore = {
                            appState.navigateTo(TopLevelDestination.Explore)
                        },
                        onNavigateToHistory = appState::navigateToHistory,
                        onNavigateToFavorites = appState::navigateToFavorites,
                        onNavigateToSettings = appState::navigateToSettings,
                        onNavigateToProgress = appState::navigateToProgress,
                        onNavigateToAchievements = appState::navigateToAchievements,
                        onNavigateToSearch = appState::navigateToSearch,
                        onNavigateToCategory = appState::navigateToCategory,
                        onNavigateToResult = appState::navigateToResult,
                        onNavigateToShareResult = appState::navigateToShareResult,
                        onBack = appState.navController::popBackStack,
                        onShowMessage = { message ->
                            coroutineScope.launch { appState.showSnackbar(message) }
                        },
                    )
                }
            }
        }
    }
}
