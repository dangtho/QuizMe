package com.dangtho.quizeme.presentation.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dangtho.quizeme.core.designsystem.component.EmptyState
import com.dangtho.quizeme.core.designsystem.component.ErrorState
import com.dangtho.quizeme.core.designsystem.component.LoadingMode
import com.dangtho.quizeme.core.designsystem.component.LoadingState
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.preview.VibePreview
import com.dangtho.quizeme.core.designsystem.theme.VibeCheckTheme
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.core.ui.asString
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.GetDiscoveryHomeUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.GetGamificationHomeUseCase
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.catalog.PreviewCatalogData
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel
import com.dangtho.quizeme.presentation.catalog.catalogCategories
import com.dangtho.quizeme.presentation.catalog.component.quizMetadata
import com.dangtho.quizeme.presentation.home.component.CategoryChip
import com.dangtho.quizeme.presentation.home.component.FeaturedQuizCard
import com.dangtho.quizeme.presentation.home.component.QuizPreviewCard
import com.dangtho.quizeme.presentation.home.component.SectionHeader

@Composable
fun HomeRoute(
    getDiscoveryHome: GetDiscoveryHomeUseCase,
    addFavorite: AddFavoriteQuizUseCase,
    removeFavorite: RemoveFavoriteQuizUseCase,
    getGamificationHome: GetGamificationHomeUseCase? = null,
    onQuizClick: (String) -> Unit,
    onCategoryClick: (QuizCategory) -> Unit,
    onSearchClick: () -> Unit,
    onProgressClick: () -> Unit = {},
    onResultClick: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(
        factory = HomeViewModel.factory(getDiscoveryHome, addFavorite, removeFavorite, getGamificationHome),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onCategoryClick = onCategoryClick,
        onQuizClick = onQuizClick,
        onSearchClick = onSearchClick,
        onProgressClick = onProgressClick,
        onResultClick = onResultClick,
        onToggleFavorite = viewModel::toggleFavorite,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onCategoryClick: (QuizCategory) -> Unit,
    onQuizClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onProgressClick: () -> Unit = {},
    onResultClick: (String) -> Unit = {},
    onToggleFavorite: (String, Boolean) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize().padding(horizontal = VibeSpacing.lg),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedContent(
            targetState = uiState,
            label = "homeState",
            modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        ) { state ->
            when (state) {
                HomeUiState.Loading -> LoadingState(
                    contentDescription = stringResource(R.string.loading),
                    message = stringResource(R.string.home_loading),
                    mode = LoadingMode.Screen,
                    modifier = Modifier.fillMaxWidth(),
                )
                HomeUiState.Empty -> EmptyState(
                    icon = VibeIcons.Featured,
                    title = stringResource(R.string.home_empty_title),
                    description = stringResource(R.string.home_empty_description),
                    modifier = Modifier.fillMaxWidth(),
                )
                is HomeUiState.Error -> ErrorState(
                    title = stringResource(R.string.error_title),
                    message = state.message.asString(),
                    retryLabel = stringResource(R.string.retry),
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxWidth(),
                )
                is HomeUiState.Content -> HomeContent(
                    state.content,
                    onCategoryClick,
                    onQuizClick,
                    onSearchClick,
                    onProgressClick,
                    onResultClick,
                    onToggleFavorite,
                )
            }
        }
    }
}

@Composable
private fun HomeContent(
    content: HomeContentUiModel,
    onCategoryClick: (QuizCategory) -> Unit,
    onQuizClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onProgressClick: () -> Unit,
    onResultClick: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
) {
    val featured = content.featuredQuiz
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = VibeSpacing.xl, bottom = VibeSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(VibeSpacing.lg),
    ) {
        item(key = "greeting") {
            Column(verticalArrangement = Arrangement.spacedBy(VibeSpacing.xs)) {
                Text(
                    text = stringResource(R.string.home_greeting),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = stringResource(R.string.home_subtitle),
                    style = MaterialTheme.typography.headlineLarge,
                )
            }
        }
        item(key = "search") {
            com.dangtho.quizeme.core.designsystem.component.SecondaryButton(
                text = stringResource(R.string.search_quizzes),
                onClick = onSearchClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        content.gamification?.let { summary ->
            item(key = "gamification_summary") {
                GamificationSummaryCard(summary, onProgressClick)
            }
        }
        content.dailyChallenge?.let { daily ->
            item(key = "daily_challenge") {
                DailyChallengeCard(
                    daily,
                    onClick = {
                        val resultId = daily.resultId
                        if (daily.completed && resultId != null) onResultClick(resultId)
                        else onQuizClick(daily.quizId)
                    },
                )
            }
        }
        item(key = "featured") {
            FeaturedQuizCard(
                eyebrow = stringResource(R.string.featured_quiz),
                emoji = featured.emoji.asString(),
                title = featured.title,
                description = featured.description,
                metadata = quizMetadata(featured.questionCount, featured.estimatedMinutes),
                actionLabel = stringResource(R.string.view_quiz),
                onClick = { onQuizClick(featured.id) },
            )
        }
        content.sections.forEach { section ->
            item(key = "${section.id}_header") {
                val title = section.anchorCategory?.let { category ->
                    stringResource(R.string.discovery_because_you_liked, category.asString())
                } ?: section.title.asString()
                SectionHeader(title = title)
            }
            item(key = "${section.id}_items") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 1.dp),
                    horizontalArrangement = Arrangement.spacedBy(VibeSpacing.md),
                ) {
                    items(section.items, key = { "${section.id}_${it.quiz.id}" }) { item ->
                        DiscoveryQuizCard(
                            quiz = item.quiz,
                            reason = item.reason?.asString(),
                            onQuizClick = onQuizClick,
                            onToggleFavorite = onToggleFavorite,
                            modifier = Modifier.widthIn(min = 280.dp, max = 320.dp),
                        )
                    }
                }
            }
        }
        item(key = "categories_header") {
            SectionHeader(title = stringResource(R.string.categories))
        }
        item(key = "categories") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 1.dp),
                horizontalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
            ) {
                items(items = content.categories, key = { it.id }) { category ->
                    CategoryChip(
                        emoji = category.emoji.asString(),
                        label = category.label.asString(),
                        selected = false,
                        onClick = { category.category?.let(onCategoryClick) },
                    )
                }
            }
        }
    }
}

@Composable
private fun GamificationSummaryCard(
    summary: GamificationSummaryUiModel,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(VibeSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
        ) {
            Text(stringResource(R.string.gamification_level, summary.level), style = MaterialTheme.typography.titleLarge)
            LinearProgressIndicator(
                progress = { summary.progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                stringResource(
                    R.string.gamification_xp_progress,
                    summary.currentLevelXp,
                    summary.currentLevelXp + summary.xpToNextLevel,
                ),
            )
            Text(stringResource(R.string.gamification_streak, summary.currentStreak))
        }
    }
}

@Composable
private fun DailyChallengeCard(daily: DailyChallengeUiModel, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    ) {
        Column(
            modifier = Modifier.padding(VibeSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm),
        ) {
            Text(stringResource(R.string.daily_challenge), style = MaterialTheme.typography.titleLarge)
            Text(daily.quizTitle, style = MaterialTheme.typography.titleMedium)
            Text(
                if (daily.completed) stringResource(R.string.daily_completed)
                else stringResource(R.string.daily_play),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun DiscoveryQuizCard(
    quiz: QuizPreviewUiModel,
    reason: String?,
    onQuizClick: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    QuizPreviewCard(
        quiz.emoji.asString(), quiz.category.asString(), quiz.title, quiz.description,
        quizMetadata(quiz.questionCount, quiz.estimatedMinutes), null, { onQuizClick(quiz.id) },
        isFavorite = quiz.isFavorite, onFavoriteClick = { onToggleFavorite(quiz.id, quiz.isFavorite) },
        modifier = modifier,
        reason = reason,
        addFavoriteDescription = stringResource(R.string.add_to_favorites),
        removeFavoriteDescription = stringResource(R.string.remove_from_favorites),
    )
}

@VibePreview
@Composable
private fun HomeScreenPreview() {
    VibeCheckTheme {
        HomeScreen(
            uiState = HomeUiState.Content(
                HomeContentUiModel(
                    featuredQuiz = PreviewCatalogData.quiz,
                    categories = catalogCategories(),
                    sections = emptyList(),
                ),
            ),
            onCategoryClick = {},
            onQuizClick = {},
            onSearchClick = {},
            onProgressClick = {},
            onResultClick = {},
            onToggleFavorite = { _, _ -> },
            onRetry = {},
        )
    }
}
