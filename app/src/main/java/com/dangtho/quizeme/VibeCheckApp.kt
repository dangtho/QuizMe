package com.dangtho.quizeme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dangtho.quizeme.core.designsystem.theme.ThemeMode
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.navigation.VibeCheckNavHost
import com.dangtho.quizeme.navigation.TopLevelDestination
import com.dangtho.quizeme.ui.VibeCheckScaffold
import com.dangtho.quizeme.ui.rememberVibeCheckAppState
import kotlinx.coroutines.launch

@Composable
fun VibeCheckApp(
    modifier: Modifier = Modifier,
    themeMode: ThemeMode = ThemeMode.System,
) {
    VibeCheckTheme(themeMode = themeMode) {
        val applicationContext = LocalContext.current.applicationContext
        val container = remember(applicationContext) { VibeCheckContainer(applicationContext) }
        val appState = rememberVibeCheckAppState()
        val coroutineScope = rememberCoroutineScope()
        val comingSoonMessage = stringResource(R.string.feature_coming_soon)
        val sharingComingSoonMessage = stringResource(R.string.sharing_coming_soon)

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
                onBack = appState.navController::popBackStack,
                onComingSoon = {
                    coroutineScope.launch {
                        appState.showSnackbar(comingSoonMessage)
                    }
                },
                onShareComingSoon = {
                    coroutineScope.launch {
                        appState.showSnackbar(sharingComingSoonMessage)
                    }
                },
            )
        }
    }
}
