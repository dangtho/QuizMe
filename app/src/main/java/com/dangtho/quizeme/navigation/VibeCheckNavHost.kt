package com.dangtho.quizeme.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dangtho.quizeme.VibeCheckContainer
import com.dangtho.quizeme.presentation.explore.ExploreRoute
import com.dangtho.quizeme.presentation.home.HomeRoute
import com.dangtho.quizeme.presentation.profile.ProfileScreen
import com.dangtho.quizeme.presentation.quizdetail.QuizDetailRoute
import com.dangtho.quizeme.presentation.quizplayer.QuizPlayerRoute

@Composable
fun VibeCheckNavHost(
    navController: NavHostController,
    container: VibeCheckContainer,
    onNavigateToQuiz: (String) -> Unit,
    onNavigateToQuizPlayer: (String) -> Unit,
    onNavigateToExplore: () -> Unit,
    onBack: () -> Unit,
    onComingSoon: () -> Unit,
    onShareComingSoon: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.Home,
        modifier = modifier,
    ) {
        composable(route = AppRoute.Home) {
            HomeRoute(
                getQuizzes = container.getQuizzes,
                onQuizClick = onNavigateToQuiz,
                onCategoryClick = { onNavigateToExplore() },
            )
        }
        composable(route = AppRoute.Explore) {
            ExploreRoute(
                getQuizzes = container.getQuizzes,
                filterByCategory = container.filterQuizzesByCategory,
                searchQuizzes = container.searchQuizzes,
                onQuizClick = onNavigateToQuiz,
            )
        }
        composable(route = AppRoute.Profile) {
            ProfileScreen(onComingSoon = onComingSoon)
        }
        composable(
            route = AppRoute.QuizDetail.Pattern,
            arguments = listOf(
                navArgument(AppRoute.QuizDetail.QuizIdArgument) {
                    type = NavType.StringType
                },
            ),
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments
                ?.getString(AppRoute.QuizDetail.QuizIdArgument)
                .orEmpty()
            QuizDetailRoute(
                quizId = quizId,
                getQuizById = container.getQuizById,
                onBack = onBack,
                onStartQuiz = { onNavigateToQuizPlayer(quizId) },
            )
        }
        composable(
            route = AppRoute.QuizPlayer.Pattern,
            arguments = listOf(
                navArgument(AppRoute.QuizPlayer.QuizIdArgument) {
                    type = NavType.StringType
                },
            ),
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments
                ?.getString(AppRoute.QuizPlayer.QuizIdArgument)
                .orEmpty()
            QuizPlayerRoute(
                quizId = quizId,
                getQuizById = container.getQuizById,
                generateResult = container.generatePersonalityResult,
                onExit = onBack,
                onShare = onShareComingSoon,
            )
        }
    }
}
