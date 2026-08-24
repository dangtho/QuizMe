package com.dangtho.quizeme.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.dangtho.quizeme.navigation.TopLevelDestination
import com.dangtho.quizeme.navigation.AppRoute
import com.dangtho.quizeme.domain.model.QuizEntryPoint

@Stable
class VibeCheckAppState(
    val navController: NavHostController,
    val snackbarHostState: SnackbarHostState,
) {
    fun navigateTo(destination: TopLevelDestination) {
        navController.navigate(destination.route) {
            popUpTo(navController.graph.startDestinationId) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateHomeFromDeepLink() {
        navController.navigate(AppRoute.Home) {
            popUpTo(AppRoute.Home) {
                inclusive = false
                saveState = false
            }
            launchSingleTop = true
            restoreState = false
        }
    }

    fun navigateToQuiz(quizId: String) = navigateToQuiz(quizId, QuizEntryPoint.NORMAL)

    fun navigateToQuiz(quizId: String, entryPoint: QuizEntryPoint) {
        if (
            entryPoint == QuizEntryPoint.DEEP_LINK &&
            navController.currentDestination?.route == AppRoute.QuizDetail.Pattern
        ) {
            navController.popBackStack()
        }
        navController.navigate(AppRoute.QuizDetail.create(quizId, entryPoint)) {
            launchSingleTop = true
        }
    }

    fun navigateToQuizPlayer(quizId: String) {
        navController.navigate(AppRoute.QuizPlayer.create(quizId)) {
            launchSingleTop = true
        }
    }

    fun navigateToHistory() {
        navController.navigate(AppRoute.History) { launchSingleTop = true }
    }

    fun navigateToFavorites() {
        navController.navigate(AppRoute.Favorites) { launchSingleTop = true }
    }
    fun navigateToSettings() {
        navController.navigate(AppRoute.Settings) { launchSingleTop = true }
    }
    fun navigateToProgress() {
        navController.navigate(AppRoute.Progress) { launchSingleTop = true }
    }
    fun navigateToAchievements() {
        navController.navigate(AppRoute.Achievements) { launchSingleTop = true }
    }
    fun navigateToSearch() { navController.navigate(AppRoute.Search) { launchSingleTop = true } }
    fun navigateToCategory(categoryId: String) {
        navController.navigate(AppRoute.Category.create(categoryId)) { launchSingleTop = true }
    }

    fun navigateToResult(resultId: String) {
        navController.navigate(AppRoute.Result.create(resultId)) { launchSingleTop = true }
    }

    fun navigateToShareResult(resultId: String) {
        navController.navigate(AppRoute.ShareResult.create(resultId)) { launchSingleTop = true }
    }

    suspend fun showSnackbar(message: String) {
        snackbarHostState.showSnackbar(message)
    }
}

@Composable
fun rememberVibeCheckAppState(
    navController: NavHostController = rememberNavController(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
): VibeCheckAppState = remember(navController, snackbarHostState) {
    VibeCheckAppState(
        navController = navController,
        snackbarHostState = snackbarHostState,
    )
}
