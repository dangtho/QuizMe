package com.dangtho.quizeme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import com.dangtho.quizeme.core.designsystem.theme.ThemeMode
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.navigation.VibeCheckNavHost
import com.dangtho.quizeme.navigation.TopLevelDestination
import com.dangtho.quizeme.ui.VibeCheckScaffold
import com.dangtho.quizeme.ui.rememberVibeCheckAppState
import kotlinx.coroutines.launch

@Composable
fun VibeCheckApp(
    container: VibeCheckContainer,
    modifier: Modifier = Modifier,
    themeMode: ThemeMode = ThemeMode.System,
) {
    VibeCheckTheme(themeMode = themeMode) {
        val appState = rememberVibeCheckAppState()
        val coroutineScope = rememberCoroutineScope()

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
                onNavigateToSearch = appState::navigateToSearch,
                onNavigateToCategory = appState::navigateToCategory,
                onNavigateToResult = appState::navigateToResult,
                onNavigateToShareResult = appState::navigateToShareResult,
                onBack = appState.navController::popBackStack,
                onShowMessage = { message ->
                    coroutineScope.launch {
                        appState.showSnackbar(message)
                    }
                },
            )
        }
    }
}
