package com.dangtho.quizeme.presentation.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dangtho.quizeme.core.designsystem.component.*
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.core.ui.asString
import com.dangtho.quizeme.domain.model.QuizCategory
import com.dangtho.quizeme.domain.model.QuizSort
import com.dangtho.quizeme.domain.usecase.*
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.catalog.catalogCategories
import com.dangtho.quizeme.presentation.catalog.component.QuizSearchField
import com.dangtho.quizeme.presentation.catalog.component.quizMetadata
import com.dangtho.quizeme.presentation.home.component.QuizPreviewCard

@Composable
fun SearchRoute(
    getQuizzes: GetQuizzesUseCase, searchQuizzes: SearchQuizzesUseCase,
    getRecentSearches: GetRecentSearchesUseCase, saveRecentSearch: SaveRecentSearchUseCase,
    removeRecentSearch: RemoveRecentSearchUseCase, clearRecentSearches: ClearRecentSearchesUseCase,
    getFavorites: GetFavoriteQuizzesUseCase, addFavorite: AddFavoriteQuizUseCase,
    removeFavorite: RemoveFavoriteQuizUseCase, onBack: () -> Unit,
    recordSearchInteraction: RecordSearchInteractionUseCase,
    onQuizClick: (String) -> Unit,
    viewModel: SearchViewModel = viewModel(factory = SearchViewModel.factory(
        getQuizzes, searchQuizzes, getRecentSearches, saveRecentSearch, removeRecentSearch,
        clearRecentSearches, getFavorites, addFavorite, removeFavorite,
        recordSearchInteraction,
    )),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    SearchScreen(
        state, query, viewModel::updateQuery, viewModel::clearQuery, viewModel::submitSearch,
        viewModel::useRecent, viewModel::removeRecent, viewModel::clearRecent,
        viewModel::selectCategory, viewModel::selectSort, viewModel::toggleFavorite,
        onBack, onQuizClick, viewModel::retry,
    )
}

@Composable
fun SearchScreen(
    state: SearchUiState, query: String, onQueryChange: (String) -> Unit, onClearQuery: () -> Unit,
    onSubmit: () -> Unit, onUseRecent: (String) -> Unit, onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit, onCategory: (QuizCategory?) -> Unit, onSort: (QuizSort) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit, onBack: () -> Unit,
    onQuizClick: (String) -> Unit, onRetry: () -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(horizontal = VibeSpacing.lg)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VibeIconButton(VibeIcons.Back, stringResource(R.string.back), onBack)
            Text(stringResource(R.string.search_title), style = MaterialTheme.typography.headlineSmall)
        }
        QuizSearchField(
            query, onQueryChange, stringResource(R.string.search_placeholder), VibeIcons.Search,
            clearIcon = VibeIcons.Close, clearDescription = stringResource(R.string.clear_search),
            onClear = onClearQuery, onSearch = onSubmit,
        )
        Spacer(Modifier.height(VibeSpacing.md))
        when (state) {
            SearchUiState.Loading -> LoadingState(stringResource(R.string.loading), message = stringResource(R.string.search_loading))
            SearchUiState.Error -> ErrorState(stringResource(R.string.error_title), stringResource(R.string.search_error), stringResource(R.string.retry), onRetry)
            is SearchUiState.Idle -> LazyColumn(verticalArrangement = Arrangement.spacedBy(VibeSpacing.sm)) {
                if (state.recentSearches.isNotEmpty()) {
                    item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.recent_searches), style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = onClearRecent) { Text(stringResource(R.string.clear_all)) }
                    } }
                    items(state.recentSearches, key = { it }) { recent ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { onUseRecent(recent) }, modifier = Modifier.weight(1f)) { Text(recent, Modifier.fillMaxWidth()) }
                            VibeIconButton(VibeIcons.Close, stringResource(R.string.remove_recent_search), { onRemoveRecent(recent) })
                        }
                    }
                }
            }
            is SearchUiState.Success -> SearchResults(state.results, state.category, state.sort, onCategory, onSort, onToggleFavorite, onQuizClick)
            is SearchUiState.Empty -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                SearchControls(state.category, state.sort, onCategory, onSort)
                EmptyState(VibeIcons.Search, stringResource(R.string.search_empty_title), stringResource(R.string.search_empty_description))
            }
        }
    }
}

@Composable
private fun SearchResults(
    quizzes: List<com.dangtho.quizeme.presentation.catalog.QuizPreviewUiModel>, category: QuizCategory?, sort: QuizSort,
    onCategory: (QuizCategory?) -> Unit, onSort: (QuizSort) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit, onQuizClick: (String) -> Unit,
) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(VibeSpacing.md), contentPadding = PaddingValues(bottom = VibeSpacing.xxl)) {
        item { SearchControls(category, sort, onCategory, onSort) }
        items(quizzes, key = { it.id }) { quiz -> QuizPreviewCard(
            quiz.emoji.asString(), quiz.category.asString(), quiz.title, quiz.description,
            quizMetadata(quiz.questionCount, quiz.estimatedMinutes), null, { onQuizClick(quiz.id) },
            isFavorite = quiz.isFavorite, onFavoriteClick = { onToggleFavorite(quiz.id, quiz.isFavorite) },
            addFavoriteDescription = stringResource(R.string.add_to_favorites),
            removeFavoriteDescription = stringResource(R.string.remove_from_favorites),
        ) }
    }
}

@Composable
private fun SearchControls(category: QuizCategory?, sort: QuizSort, onCategory: (QuizCategory?) -> Unit, onSort: (QuizSort) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(VibeSpacing.xs)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(VibeSpacing.xs)) {
            items(catalogCategories(includeAll = true), key = { it.id }) { item ->
                FilterChip(item.category == category, { onCategory(item.category) }, { Text(item.label.asString()) })
            }
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(VibeSpacing.xs)) {
            items(QuizSort.entries, key = { it.name }) { item ->
                FilterChip(item == sort, { onSort(item) }, { Text(sortLabel(item)) })
            }
        }
    }
}

@Composable
private fun sortLabel(sort: QuizSort): String = stringResource(when (sort) {
    QuizSort.Relevance -> R.string.sort_relevance
    QuizSort.Popular -> R.string.sort_popular
    QuizSort.Newest -> R.string.sort_newest
    QuizSort.Alphabetical -> R.string.sort_alphabetical
})
