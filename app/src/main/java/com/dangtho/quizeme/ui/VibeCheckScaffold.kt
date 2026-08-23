package com.dangtho.quizeme.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.compose.currentBackStackEntryAsState
import com.dangtho.quizeme.navigation.TopLevelDestination

@Composable
fun VibeCheckScaffold(
    appState: VibeCheckAppState,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit,
) {
    val navBackStackEntry by appState.navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isTopLevelDestination = TopLevelDestination.entries.any { it.route == currentRoute }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(hostState = appState.snackbarHostState) },
        bottomBar = {
            if (isTopLevelDestination) {
                VibeCheckBottomBar(
                    currentRoute = currentRoute,
                    onDestinationSelected = appState::navigateTo,
                )
            }
        },
    ) { paddingValues: PaddingValues ->
        content(Modifier.padding(paddingValues))
    }
}

@Composable
private fun VibeCheckBottomBar(
    currentRoute: String?,
    onDestinationSelected: (TopLevelDestination) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { destination ->
            val label = stringResource(destination.labelRes)
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onDestinationSelected(destination) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = null,
                    )
                },
                label = { Text(text = label) },
                alwaysShowLabel = true,
            )
        }
    }
}
