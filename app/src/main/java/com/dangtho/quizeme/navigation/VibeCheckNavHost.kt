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
import com.dangtho.quizeme.presentation.profile.ProfileRoute
import com.dangtho.quizeme.presentation.history.HistoryRoute
import com.dangtho.quizeme.presentation.favorites.FavoritesRoute
import com.dangtho.quizeme.presentation.quizdetail.QuizDetailRoute
import com.dangtho.quizeme.presentation.quizplayer.QuizPlayerRoute
import com.dangtho.quizeme.presentation.result.ResultRoute
import com.dangtho.quizeme.presentation.result.ResultSource
import com.dangtho.quizeme.domain.model.ResultId

@Composable
fun VibeCheckNavHost(
    navController: NavHostController,
    container: VibeCheckContainer,
    onNavigateToQuiz: (String) -> Unit,
    onNavigateToQuizPlayer: (String) -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToResult: (String) -> Unit,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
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
            ProfileRoute(
                getPlayedQuizCount = container.getPlayedQuizCount,
                getResultCount = container.getResultCount,
                getFavoriteCount = container.getFavoriteCount,
                onHistory = onNavigateToHistory,
                onFavorites = onNavigateToFavorites,
            )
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
                addFavorite = container.addFavoriteQuiz,
                removeFavorite = container.removeFavoriteQuiz,
                isFavorite = container.isQuizFavorite,
                onBack = onBack,
                onStartQuiz = { onNavigateToQuizPlayer(quizId) },
                onShowMessage = onShowMessage,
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
                saveResult = container.saveQuizResult,
                getResultById = container.getQuizResultById,
                deleteResult = container.deleteQuizResult,
                addFavorite = container.addFavoriteQuiz,
                removeFavorite = container.removeFavoriteQuiz,
                isFavorite = container.isQuizFavorite,
                onExit = onBack,
                onViewHistory = onNavigateToHistory,
                onShowMessage = onShowMessage,
            )
        }
        composable(route = AppRoute.History) {
            HistoryRoute(
                getHistory = container.getQuizHistory,
                deleteResult = container.deleteQuizResult,
                clearHistory = container.clearQuizHistory,
                onBack = onBack,
                onOpenResult = onNavigateToResult,
                onExplore = onNavigateToExplore,
                onShowMessage = onShowMessage,
            )
        }
        composable(route = AppRoute.Favorites) {
            FavoritesRoute(
                getFavorites = container.getFavoriteQuizzes,
                getQuizzes = container.getQuizzes,
                removeFavorite = container.removeFavoriteQuiz,
                onBack = onBack,
                onQuizClick = onNavigateToQuiz,
                onExplore = onNavigateToExplore,
                onShowMessage = onShowMessage,
            )
        }
        composable(
            route = AppRoute.Result.Pattern,
            arguments = listOf(
                navArgument(AppRoute.Result.ResultIdArgument) { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val resultId = backStackEntry.arguments
                ?.getString(AppRoute.Result.ResultIdArgument)
                .orEmpty()
            if (resultId.isNotBlank()) {
                ResultRoute(
                    source = ResultSource.Historical(ResultId(resultId)),
                    generateResult = container.generatePersonalityResult,
                    saveResult = container.saveQuizResult,
                    getResultById = container.getQuizResultById,
                    deleteResult = container.deleteQuizResult,
                    addFavorite = container.addFavoriteQuiz,
                    removeFavorite = container.removeFavoriteQuiz,
                    isFavorite = container.isQuizFavorite,
                    onBack = onBack,
                    onPlayAgain = onNavigateToQuiz,
                    onViewHistory = onNavigateToHistory,
                    onShowMessage = onShowMessage,
                )
            }
        }
    }
}
