package com.dangtho.quizeme.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.dangtho.quizeme.presentation.explore.ExploreScreen
import com.dangtho.quizeme.presentation.home.HomeRoute
import com.dangtho.quizeme.presentation.profile.ProfileScreen

@Composable
fun VibeCheckNavHost(
    navController: NavHostController,
    onComingSoon: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.Home,
        modifier = modifier,
    ) {
        composable(route = AppRoute.Home) {
            HomeRoute(onQuizClick = onComingSoon)
        }
        composable(route = AppRoute.Explore) {
            ExploreScreen()
        }
        composable(route = AppRoute.Profile) {
            ProfileScreen(onComingSoon = onComingSoon)
        }
    }
}
