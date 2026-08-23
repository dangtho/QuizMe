package com.dangtho.quizeme

import android.content.Context
import com.dangtho.quizeme.data.local.AssetQuizContentReader
import com.dangtho.quizeme.data.local.JsonQuizLocalDataSource
import com.dangtho.quizeme.data.repository.QuizRepositoryImpl
import com.dangtho.quizeme.data.local.database.VibeCheckLocalPersistence
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.ClearQuizHistoryUseCase
import com.dangtho.quizeme.domain.usecase.DeleteQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.GetFavoriteCountUseCase
import com.dangtho.quizeme.domain.usecase.GetFavoriteQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GetPlayedQuizCountUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizHistoryUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizResultByIdUseCase
import com.dangtho.quizeme.domain.usecase.GetResultCountUseCase
import com.dangtho.quizeme.domain.usecase.IsQuizFavoriteUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.SaveQuizResultUseCase
import com.dangtho.quizeme.domain.usecase.FilterQuizzesByCategoryUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizByIdUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.SearchQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GeneratePersonalityResultUseCase
import com.dangtho.quizeme.domain.usecase.GetFeaturedQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GetTrendingQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GetPopularQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GetNewQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GetRecentSearchesUseCase
import com.dangtho.quizeme.domain.usecase.SaveRecentSearchUseCase
import com.dangtho.quizeme.domain.usecase.RemoveRecentSearchUseCase
import com.dangtho.quizeme.domain.usecase.ClearRecentSearchesUseCase

class VibeCheckContainer(context: Context) {
    private val quizRepository = QuizRepositoryImpl(
        localDataSource = JsonQuizLocalDataSource(
            contentReader = AssetQuizContentReader(context.assets),
        ),
    )
    private val persistence = VibeCheckLocalPersistence(context)
    private val resultRepository = persistence.quizResults
    private val favoriteRepository = persistence.favorites
    private val recentSearchRepository = persistence.recentSearches

    val getQuizzes = GetQuizzesUseCase(quizRepository)
    val getQuizById = GetQuizByIdUseCase(quizRepository)
    val filterQuizzesByCategory = FilterQuizzesByCategoryUseCase()
    val searchQuizzes = SearchQuizzesUseCase()
    val getFeaturedQuizzes = GetFeaturedQuizzesUseCase()
    val getTrendingQuizzes = GetTrendingQuizzesUseCase()
    val getPopularQuizzes = GetPopularQuizzesUseCase()
    val getNewQuizzes = GetNewQuizzesUseCase()
    val generatePersonalityResult = GeneratePersonalityResultUseCase(quizRepository)
    val saveQuizResult = SaveQuizResultUseCase(resultRepository)
    val getQuizHistory = GetQuizHistoryUseCase(resultRepository)
    val getQuizResultById = GetQuizResultByIdUseCase(resultRepository)
    val deleteQuizResult = DeleteQuizResultUseCase(resultRepository)
    val clearQuizHistory = ClearQuizHistoryUseCase(resultRepository)
    val getResultCount = GetResultCountUseCase(resultRepository)
    val getPlayedQuizCount = GetPlayedQuizCountUseCase(resultRepository)
    val addFavoriteQuiz = AddFavoriteQuizUseCase(favoriteRepository)
    val removeFavoriteQuiz = RemoveFavoriteQuizUseCase(favoriteRepository)
    val isQuizFavorite = IsQuizFavoriteUseCase(favoriteRepository)
    val getFavoriteQuizzes = GetFavoriteQuizzesUseCase(favoriteRepository)
    val getFavoriteCount = GetFavoriteCountUseCase(favoriteRepository)
    val getRecentSearches = GetRecentSearchesUseCase(recentSearchRepository)
    val saveRecentSearch = SaveRecentSearchUseCase(recentSearchRepository)
    val removeRecentSearch = RemoveRecentSearchUseCase(recentSearchRepository)
    val clearRecentSearches = ClearRecentSearchesUseCase(recentSearchRepository)
}
