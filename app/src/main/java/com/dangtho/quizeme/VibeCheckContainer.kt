package com.dangtho.quizeme

import android.content.Context
import com.dangtho.quizeme.data.local.AssetContentReader
import com.dangtho.quizeme.data.local.ManifestContentLoader
import com.dangtho.quizeme.data.repository.QuizRepositoryImpl
import com.dangtho.quizeme.data.repository.InMemoryShareResultRepository
import com.dangtho.quizeme.data.preferences.DataStoreOnboardingRepository
import com.dangtho.quizeme.data.preferences.DataStoreDiscoveryRepository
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
import com.dangtho.quizeme.domain.usecase.CacheTransientShareResultUseCase
import com.dangtho.quizeme.domain.usecase.GetShareableResultByIdUseCase
import com.dangtho.quizeme.domain.usecase.ShareCardCopy
import com.dangtho.quizeme.domain.usecase.ShareCardDataMapper
import com.dangtho.quizeme.domain.usecase.ShareLinkProvider
import com.dangtho.quizeme.domain.usecase.ShareTextGenerator
import com.dangtho.quizeme.domain.usecase.ShareTextTemplate
import com.dangtho.quizeme.domain.usecase.CompleteOnboardingUseCase
import com.dangtho.quizeme.domain.usecase.ObserveOnboardingCompletedUseCase
import com.dangtho.quizeme.domain.deeplink.DeepLinkBuilder
import com.dangtho.quizeme.domain.deeplink.DeepLinkParser
import com.dangtho.quizeme.presentation.share.ShareCardUiModelMapper
import com.dangtho.quizeme.presentation.share.ShareCardGenerator
import com.dangtho.quizeme.presentation.share.ShareCardSaver
import com.dangtho.quizeme.presentation.share.ShareCardSharer
import com.dangtho.quizeme.presentation.share.platform.AndroidShareCardGenerator
import com.dangtho.quizeme.presentation.share.platform.AndroidShareCardSaver
import com.dangtho.quizeme.presentation.share.platform.AndroidShareCardSharer
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.domain.engine.RecommendationEngine
import com.dangtho.quizeme.domain.usecase.GetDiscoveryHomeUseCase
import com.dangtho.quizeme.domain.usecase.GetRecommendationsUseCase
import com.dangtho.quizeme.domain.usecase.GetSimilarQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.RecordQuizOpenedUseCase
import com.dangtho.quizeme.domain.usecase.RecordQuizCompletedUseCase
import com.dangtho.quizeme.domain.usecase.RecordSearchInteractionUseCase
import com.dangtho.quizeme.domain.gamification.CategoryProgressCalculator
import com.dangtho.quizeme.domain.gamification.DailyChallengeSelector
import com.dangtho.quizeme.domain.usecase.AwardQuizCompletionRewardUseCase
import com.dangtho.quizeme.domain.usecase.CurrentDateProvider
import com.dangtho.quizeme.domain.usecase.GetAchievementsUseCase
import com.dangtho.quizeme.domain.usecase.GetDailyChallengeUseCase
import com.dangtho.quizeme.domain.usecase.GetGamificationHomeUseCase
import com.dangtho.quizeme.domain.usecase.GetGamificationProfileUseCase
import com.dangtho.quizeme.domain.usecase.GetProgressStatisticsUseCase
import java.time.LocalDate

class VibeCheckContainer(context: Context) {
    private val quizRepository = QuizRepositoryImpl(
        localDataSource = ManifestContentLoader(
            contentReader = AssetContentReader(context.assets),
        ),
    )
    private val persistence = VibeCheckLocalPersistence(context)
    private val resultRepository = persistence.quizResults
    private val favoriteRepository = persistence.favorites
    private val recentSearchRepository = persistence.recentSearches
    private val transientShareResultRepository = InMemoryShareResultRepository()
    private val onboardingRepository = DataStoreOnboardingRepository(context)
    private val discoveryRepository = DataStoreDiscoveryRepository(context)
    private val gamificationRepository = persistence.gamification
    private val recommendationEngine = RecommendationEngine()
    val deepLinkParser = DeepLinkParser()
    val deepLinkBuilder = DeepLinkBuilder()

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
    val addFavoriteQuiz = AddFavoriteQuizUseCase(favoriteRepository, discoveryRepository, quizRepository)
    val removeFavoriteQuiz = RemoveFavoriteQuizUseCase(favoriteRepository, discoveryRepository, quizRepository)
    val isQuizFavorite = IsQuizFavoriteUseCase(favoriteRepository)
    val getFavoriteQuizzes = GetFavoriteQuizzesUseCase(favoriteRepository)
    val getFavoriteCount = GetFavoriteCountUseCase(favoriteRepository)
    val getRecentSearches = GetRecentSearchesUseCase(recentSearchRepository)
    val saveRecentSearch = SaveRecentSearchUseCase(recentSearchRepository)
    val removeRecentSearch = RemoveRecentSearchUseCase(recentSearchRepository)
    val clearRecentSearches = ClearRecentSearchesUseCase(recentSearchRepository)
    val observeOnboardingCompleted = ObserveOnboardingCompletedUseCase(onboardingRepository)
    val completeOnboarding = CompleteOnboardingUseCase(onboardingRepository)
    val getDiscoveryHome = GetDiscoveryHomeUseCase(
        quizRepository, discoveryRepository, favoriteRepository, resultRepository, recommendationEngine,
    )
    val getRecommendations = GetRecommendationsUseCase(
        quizRepository, discoveryRepository, favoriteRepository, recommendationEngine,
    )
    val getSimilarQuizzes = GetSimilarQuizzesUseCase(quizRepository, recommendationEngine)
    val recordQuizOpened = RecordQuizOpenedUseCase(discoveryRepository)
    val recordQuizCompleted = RecordQuizCompletedUseCase(discoveryRepository)
    val recordSearchInteraction = RecordSearchInteractionUseCase(discoveryRepository)
    private val currentDateProvider = CurrentDateProvider { LocalDate.now() }
    private val getDailyChallenge = GetDailyChallengeUseCase(
        gamificationRepository,
        quizRepository,
        DailyChallengeSelector(),
        currentDateProvider,
    )
    val getGamificationProfile = GetGamificationProfileUseCase(gamificationRepository)
    val awardQuizCompletionReward = AwardQuizCompletionRewardUseCase(
        gamificationRepository,
        favoriteRepository,
        currentDateProvider,
    )
    val getGamificationHome = GetGamificationHomeUseCase(
        gamificationRepository,
        quizRepository,
        getDailyChallenge,
    )
    val getAchievements = GetAchievementsUseCase(gamificationRepository)
    val getProgressStatistics = GetProgressStatisticsUseCase(
        gamificationRepository,
        quizRepository,
        favoriteRepository,
        CategoryProgressCalculator(),
    )
    val cacheTransientShareResult = CacheTransientShareResultUseCase(transientShareResultRepository)
    val getShareableResultById = GetShareableResultByIdUseCase(
        resultRepository,
        transientShareResultRepository,
    )
    fun createLocalizedShareDependencies(context: Context): LocalizedShareDependencies {
        val uiMapper = ShareCardUiModelMapper(
            fallbackEmoji = context.getString(R.string.emoji_sparkles),
            matchTemplate = context.getString(R.string.share_card_match_template),
            percentageTemplate = context.getString(R.string.share_card_percentage_template),
        )
        return LocalizedShareDependencies(
            dataMapper = ShareCardDataMapper(
                copy = ShareCardCopy(
                    branding = context.getString(R.string.share_branding),
                    callToAction = context.getString(R.string.share_card_cta),
                ),
                linkProvider = ShareLinkProvider(deepLinkBuilder::buildQuizLink),
            ),
            uiMapper = uiMapper,
            textGenerator = ShareTextGenerator(
                ShareTextTemplate(
                    introTemplate = context.getString(R.string.share_text_intro_template),
                    matchTemplate = context.getString(R.string.share_text_match_template),
                    callToAction = context.getString(R.string.share_text_cta),
                    fallbackEmoji = context.getString(R.string.emoji_sparkles),
                ),
            ),
            cardGenerator = AndroidShareCardGenerator(context, uiMapper),
            cardSharer = AndroidShareCardSharer(
                context,
                chooserTitle = context.getString(R.string.share_chooser_title),
            ),
            cardSaver = AndroidShareCardSaver(context),
        )
    }
}

data class LocalizedShareDependencies(
    val dataMapper: ShareCardDataMapper,
    val uiMapper: ShareCardUiModelMapper,
    val textGenerator: ShareTextGenerator,
    val cardGenerator: ShareCardGenerator,
    val cardSharer: ShareCardSharer,
    val cardSaver: ShareCardSaver,
)
