package com.dangtho.quizeme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.dangtho.quizeme.core.designsystem.theme.ThemeMode
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.navigation.VibeCheckNavHost
import com.dangtho.quizeme.ui.VibeCheckScaffold
import com.dangtho.quizeme.ui.rememberVibeCheckAppState
import kotlinx.coroutines.launch

@Composable
fun VibeCheckApp(
    modifier: Modifier = Modifier,
    themeMode: ThemeMode = ThemeMode.System,
) {
    VibeCheckTheme(themeMode = themeMode) {
        val appState = rememberVibeCheckAppState()
        val coroutineScope = rememberCoroutineScope()
        val comingSoonMessage = stringResource(R.string.phase_2_coming_soon)

        VibeCheckScaffold(
            appState = appState,
            modifier = modifier,
        ) { contentModifier ->
            VibeCheckNavHost(
                navController = appState.navController,
                modifier = contentModifier,
                onComingSoon = {
                    coroutineScope.launch {
                        appState.showSnackbar(comingSoonMessage)
                    }
                },
            )
        }
    }
}
