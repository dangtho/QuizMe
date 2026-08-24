package com.dangtho.quizeme.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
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
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizEntryPoint
import com.dangtho.quizeme.presentation.search.SearchRoute
import com.dangtho.quizeme.presentation.category.CategoryQuizRoute
import com.dangtho.quizeme.presentation.share.ShareResultRoute
import com.dangtho.quizeme.presentation.settings.SettingsRoute
import com.dangtho.quizeme.locale.AppLocaleManager
import com.dangtho.quizeme.presentation.gamification.ProgressRoute
import com.dangtho.quizeme.presentation.gamification.AchievementsRoute

@Composable
fun VibeCheckNavHost(
    navController: NavHostController,
    container: VibeCheckContainer,
    onNavigateToQuiz: (String) -> Unit,
    onNavigateToQuizPlayer: (String) -> Unit,
    onNavigateToExplore: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToProgress: () -> Unit = {},
    onNavigateToAchievements: () -> Unit = {},
    onNavigateToSearch: () -> Unit,
    onNavigateToCategory: (String) -> Unit,
    onNavigateToResult: (String) -> Unit,
    onNavigateToShareResult: (String) -> Unit,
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
                getDiscoveryHome = container.getDiscoveryHome,
                addFavorite = container.addFavoriteQuiz,
                removeFavorite = container.removeFavoriteQuiz,
                getGamificationHome = container.getGamificationHome,
                onQuizClick = onNavigateToQuiz,
                onCategoryClick = { onNavigateToCategory(it.name) },
                onSearchClick = onNavigateToSearch,
                onProgressClick = onNavigateToProgress,
                onResultClick = onNavigateToResult,
            )
        }
        composable(route = AppRoute.Explore) {
            ExploreRoute(
                getQuizzes = container.getQuizzes,
                filterByCategory = container.filterQuizzesByCategory,
                searchQuizzes = container.searchQuizzes,
                getFavorites = container.getFavoriteQuizzes,
                addFavorite = container.addFavoriteQuiz,
                removeFavorite = container.removeFavoriteQuiz,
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
                onSettings = onNavigateToSettings,
                onProgress = onNavigateToProgress,
            )
        }
        composable(route = AppRoute.Progress) {
            ProgressRoute(
                getStatistics = container.getProgressStatistics,
                onBack = onBack,
                onAchievements = onNavigateToAchievements,
            )
        }
        composable(route = AppRoute.Achievements) {
            AchievementsRoute(
                getAchievements = container.getAchievements,
                onBack = onBack,
            )
        }
        composable(route = AppRoute.Settings) {
            val context = LocalContext.current
            SettingsRoute(
                selectedLanguageTag = AppLocaleManager.currentLanguageTag(context),
                onLanguageSelected = AppLocaleManager::setLanguage,
                onBack = onBack,
            )
        }
        composable(
            route = AppRoute.QuizDetail.Pattern,
            arguments = listOf(
                navArgument(AppRoute.QuizDetail.QuizIdArgument) {
                    type = NavType.StringType
                },
                navArgument(AppRoute.QuizDetail.EntryPointArgument) {
                    type = NavType.StringType
                    defaultValue = QuizEntryPoint.NORMAL.name
                },
            ),
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments
                ?.getString(AppRoute.QuizDetail.QuizIdArgument)
                .orEmpty()
            val entryPoint = backStackEntry.arguments
                ?.getString(AppRoute.QuizDetail.EntryPointArgument)
                ?.let { value -> QuizEntryPoint.entries.firstOrNull { it.name == value } }
                ?: QuizEntryPoint.NORMAL
            QuizDetailRoute(
                quizId = quizId,
                entryPoint = entryPoint,
                getQuizById = container.getQuizById,
                addFavorite = container.addFavoriteQuiz,
                removeFavorite = container.removeFavoriteQuiz,
                isFavorite = container.isQuizFavorite,
                getSimilarQuizzes = container.getSimilarQuizzes,
                recordQuizOpened = container.recordQuizOpened,
                onBack = onBack,
                onExplore = onNavigateToExplore,
                onStartQuiz = { onNavigateToQuizPlayer(quizId) },
                onQuizClick = onNavigateToQuiz,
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
                recordQuizCompleted = container.recordQuizCompleted,
                awardQuizCompletionReward = container.awardQuizCompletionReward,
                getSimilarQuizzes = container.getSimilarQuizzes,
                generateResult = container.generatePersonalityResult,
                saveResult = container.saveQuizResult,
                cacheTransientShareResult = container.cacheTransientShareResult,
                getResultById = container.getQuizResultById,
                deleteResult = container.deleteQuizResult,
                addFavorite = container.addFavoriteQuiz,
                removeFavorite = container.removeFavoriteQuiz,
                isFavorite = container.isQuizFavorite,
                onExit = onBack,
                onViewHistory = onNavigateToHistory,
                onShareResult = onNavigateToShareResult,
                onRecommendedQuiz = onNavigateToQuiz,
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
        composable(route = AppRoute.Search) {
            SearchRoute(
                getQuizzes = container.getQuizzes, searchQuizzes = container.searchQuizzes,
                getRecentSearches = container.getRecentSearches, saveRecentSearch = container.saveRecentSearch,
                removeRecentSearch = container.removeRecentSearch, clearRecentSearches = container.clearRecentSearches,
                getFavorites = container.getFavoriteQuizzes, addFavorite = container.addFavoriteQuiz,
                removeFavorite = container.removeFavoriteQuiz, onBack = onBack, onQuizClick = onNavigateToQuiz,
                recordSearchInteraction = container.recordSearchInteraction,
            )
        }
        composable(
            route = AppRoute.Category.Pattern,
            arguments = listOf(navArgument(AppRoute.Category.CategoryIdArgument) { type = NavType.StringType }),
        ) { entry ->
            val category = entry.arguments?.getString(AppRoute.Category.CategoryIdArgument)
                ?.let { value -> QuizCategory.entries.firstOrNull { it.name == value } }
            if (category != null) CategoryQuizRoute(
                category, container.getQuizzes, container.searchQuizzes, container.getFavoriteQuizzes,
                container.addFavoriteQuiz, container.removeFavoriteQuiz, onBack, onNavigateToExplore, onNavigateToQuiz,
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
                    cacheTransientShareResult = container.cacheTransientShareResult,
                    getResultById = container.getQuizResultById,
                    deleteResult = container.deleteQuizResult,
                    addFavorite = container.addFavoriteQuiz,
                    removeFavorite = container.removeFavoriteQuiz,
                    isFavorite = container.isQuizFavorite,
                    getSimilarQuizzes = container.getSimilarQuizzes,
                    onBack = onBack,
                    onPlayAgain = onNavigateToQuiz,
                    onViewHistory = onNavigateToHistory,
                    onShareResult = onNavigateToShareResult,
                    onRecommendedQuiz = onNavigateToQuiz,
                    onShowMessage = onShowMessage,
                )
            }
        }
        composable(
            route = AppRoute.ShareResult.Pattern,
            arguments = listOf(
                navArgument(AppRoute.ShareResult.ResultIdArgument) { type = NavType.StringType },
            ),
        ) { backStackEntry ->
            val resultId = backStackEntry.arguments
                ?.getString(AppRoute.ShareResult.ResultIdArgument)
                .orEmpty()
            if (resultId.isNotBlank()) {
                val context = LocalContext.current
                val localeTags = LocalConfiguration.current.locales.toLanguageTags()
                val shareDependencies = remember(context, localeTags) {
                    container.createLocalizedShareDependencies(context)
                }
                ShareResultRoute(
                    resultId = ResultId(resultId),
                    getResult = container.getShareableResultById,
                    dataMapper = shareDependencies.dataMapper,
                    uiMapper = shareDependencies.uiMapper,
                    textGenerator = shareDependencies.textGenerator,
                    cardGenerator = shareDependencies.cardGenerator,
                    cardSharer = shareDependencies.cardSharer,
                    cardSaver = shareDependencies.cardSaver,
                    onBack = onBack,
                    onShowMessage = onShowMessage,
                )
            }
        }
    }
}
