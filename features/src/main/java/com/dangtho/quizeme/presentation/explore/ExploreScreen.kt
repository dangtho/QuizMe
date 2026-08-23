package com.dangtho.quizeme.presentation.explore

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import com.dangtho.quizeme.domain.usecase.FilterQuizzesByCategoryUseCase
import com.dangtho.quizeme.domain.usecase.GetQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.SearchQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.GetFavoriteQuizzesUseCase
import com.dangtho.quizeme.domain.usecase.AddFavoriteQuizUseCase
import com.dangtho.quizeme.domain.usecase.RemoveFavoriteQuizUseCase
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.catalog.PreviewCatalogData
import com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel
import com.dangtho.quizeme.presentation.catalog.catalogCategories
import com.dangtho.quizeme.presentation.catalog.component.QuizSearchField
import com.dangtho.quizeme.presentation.catalog.component.quizMetadata
import com.dangtho.quizeme.presentation.home.component.CategoryChip
import com.dangtho.quizeme.presentation.home.component.QuizPreviewCard
import com.dangtho.quizeme.presentation.home.component.SectionHeader

@Composable
fun ExploreRoute(
    getQuizzes: GetQuizzesUseCase,
    filterByCategory: FilterQuizzesByCategoryUseCase,
    searchQuizzes: SearchQuizzesUseCase,
    getFavorites: GetFavoriteQuizzesUseCase,
    addFavorite: AddFavoriteQuizUseCase,
    removeFavorite: RemoveFavoriteQuizUseCase,
    onQuizClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExploreViewModel = viewModel(
        factory = ExploreViewModel.factory(getQuizzes, filterByCategory, searchQuizzes, getFavorites, addFavorite, removeFavorite),
    ),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ExploreScreen(
        uiState = state,
        onCategorySelected = viewModel::selectCategory,
        onQueryChange = viewModel::updateQuery,
        onQuizClick = onQuizClick,
        onToggleFavorite = viewModel::toggleFavorite,
        onRetry = viewModel::retry,
        modifier = modifier,
    )
}

@Composable
fun ExploreScreen(
    uiState: ExploreUiState,
    onCategorySelected: (QuizCategory?) -> Unit,
    onQueryChange: (String) -> Unit,
    onQuizClick: (String) -> Unit,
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
            label = "exploreState",
            modifier = Modifier.widthIn(max = 840.dp).fillMaxWidth(),
        ) { state ->
            when (state) {
                ExploreUiState.Loading -> LoadingState(
                    contentDescription = stringResource(R.string.loading),
                    message = stringResource(R.string.explore_loading),
                    mode = LoadingMode.Screen,
                )
                ExploreUiState.Empty -> EmptyState(
                    icon = VibeIcons.Explore,
                    title = stringResource(R.string.home_empty_title),
                    description = stringResource(R.string.home_empty_description),
                )
                is ExploreUiState.Error -> ErrorState(
                    title = stringResource(R.string.error_title),
                    message = state.message.asString(),
                    retryLabel = stringResource(R.string.retry),
                    onRetry = onRetry,
                )
                is ExploreUiState.Content -> ExploreContent(
                    state,
                    onCategorySelected,
                    onQueryChange,
                    onQuizClick,
                    onToggleFavorite,
                )
            }
        }
    }
}

@Composable
private fun ExploreContent(
    state: ExploreUiState.Content,
    onCategorySelected: (QuizCategory?) -> Unit,
    onQueryChange: (String) -> Unit,
    onQuizClick: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
) {
    val recommended = state.visibleQuizzes.filter(QuizPreviewUiModel::isFeatured)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = VibeSpacing.xl, bottom = VibeSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(VibeSpacing.lg),
    ) {
        item(key = "title") {
            Text(
                text = stringResource(R.string.explore_title),
                style = MaterialTheme.typography.headlineLarge,
            )
        }
        item(key = "search") {
            QuizSearchField(
                query = state.query,
                onQueryChange = onQueryChange,
                placeholder = stringResource(R.string.search_quizzes),
                searchIcon = VibeIcons.Search,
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
                items(state.categories, key = { it.id }) { category ->
                    CategoryChip(
                        emoji = category.emoji.asString(),
                        label = category.label.asString(),
                        selected = category.category == state.selectedCategory,
                        onClick = { onCategorySelected(category.category) },
                    )
                }
            }
        }
        if (state.visibleQuizzes.isEmpty()) {
            item(key = "no_results") {
                EmptyState(
                    icon = VibeIcons.Search,
                    title = stringResource(R.string.no_quizzes_found),
                    description = stringResource(R.string.no_quizzes_found_description),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            if (recommended.isNotEmpty()) {
                item(key = "recommended_header") {
                    SectionHeader(title = stringResource(R.string.recommended_quizzes))
                }
                items(recommended, key = { "recommended_${it.id}" }) { quiz ->
                    CatalogQuizCard(quiz, onQuizClick, onToggleFavorite)
                }
            }
            item(key = "all_header") {
                SectionHeader(title = stringResource(R.string.all_quizzes))
            }
            items(state.visibleQuizzes, key = QuizPreviewUiModel::id) { quiz ->
                CatalogQuizCard(quiz, onQuizClick, onToggleFavorite)
            }
        }
    }
}

@Composable
private fun CatalogQuizCard(
    quiz: QuizPreviewUiModel,
    onQuizClick: (String) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit,
) {
    QuizPreviewCard(
        emoji = quiz.emoji.asString(),
        category = quiz.category.asString(),
        title = quiz.title,
        description = quiz.description,
        metadata = quizMetadata(quiz.questionCount, quiz.estimatedMinutes),
        popularity = null,
        onClick = { onQuizClick(quiz.id) },
        isFavorite = quiz.isFavorite,
        onFavoriteClick = { onToggleFavorite(quiz.id, quiz.isFavorite) },
        addFavoriteDescription = stringResource(R.string.add_to_favorites),
        removeFavoriteDescription = stringResource(R.string.remove_from_favorites),
    )
}

@VibePreview
@Composable
private fun ExploreScreenPreview() {
    VibeCheckTheme {
        ExploreScreen(
            uiState = ExploreUiState.Content(
                categories = catalogCategories(includeAll = true),
                selectedCategory = null,
                query = "",
                visibleQuizzes = listOf(PreviewCatalogData.quiz),
            ),
            onCategorySelected = {},
            onQueryChange = {},
            onQuizClick = {},
            onToggleFavorite = { _, _ -> },
            onRetry = {},
        )
    }
}
