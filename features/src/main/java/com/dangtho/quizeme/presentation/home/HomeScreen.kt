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
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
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
    getQuizzes: GetQuizzesUseCase,
    onQuizClick: (String) -> Unit,
    onCategoryClick: (QuizCategory) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(getQuizzes)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onCategoryClick = onCategoryClick,
        onQuizClick = onQuizClick,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onCategoryClick: (QuizCategory) -> Unit,
    onQuizClick: (String) -> Unit,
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
        item(key = "recommended_header") {
            SectionHeader(title = stringResource(R.string.recommended_quizzes))
        }
        items(items = content.recommendedQuizzes, key = QuizPreviewUiModel::id) { quiz ->
            QuizPreviewCard(
                emoji = quiz.emoji.asString(),
                category = quiz.category.asString(),
                title = quiz.title,
                description = quiz.description,
                metadata = quizMetadata(quiz.questionCount, quiz.estimatedMinutes),
                popularity = null,
                onClick = { onQuizClick(quiz.id) },
            )
        }
        item(key = "recent_header") {
            SectionHeader(title = stringResource(R.string.recently_played))
        }
        item(key = "recent_empty") {
            EmptyState(
                icon = VibeIcons.History,
                title = stringResource(R.string.recent_empty_title),
                description = stringResource(R.string.recent_empty_description),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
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
                    recommendedQuizzes = listOf(PreviewCatalogData.quiz),
                ),
            ),
            onCategoryClick = {},
            onQuizClick = {},
            onRetry = {},
        )
    }
}
