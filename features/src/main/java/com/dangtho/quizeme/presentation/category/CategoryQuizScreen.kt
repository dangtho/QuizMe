package com.dangtho.quizeme.presentation.category

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dangtho.quizeme.core.designsystem.component.*
import com.dangtho.quizeme.core.designsystem.icon.VibeIcons
import com.dangtho.quizeme.core.designsystem.theme.VibeSpacing
import com.dangtho.quizeme.core.ui.asString
import com.dangtho.quizeme.domain.model.*
import com.dangtho.quizeme.domain.usecase.*
import com.dangtho.quizeme.features.R
import com.dangtho.quizeme.presentation.catalog.component.quizMetadata
import com.dangtho.quizeme.presentation.catalog.toPresentation
import com.dangtho.quizeme.presentation.home.component.QuizPreviewCard

@Composable
fun CategoryQuizRoute(
    category: QuizCategory, getQuizzes: GetQuizzesUseCase, searchQuizzes: SearchQuizzesUseCase,
    getFavorites: GetFavoriteQuizzesUseCase, addFavorite: AddFavoriteQuizUseCase,
    removeFavorite: RemoveFavoriteQuizUseCase, onBack: () -> Unit, onExplore: () -> Unit,
    onQuizClick: (String) -> Unit,
    viewModel: CategoryQuizViewModel = viewModel(factory = CategoryQuizViewModel.factory(
        category, getQuizzes, searchQuizzes, getFavorites, addFavorite, removeFavorite,
    )),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CategoryQuizScreen(state, viewModel::selectSort, viewModel::toggleFavorite, onBack, onExplore, onQuizClick, viewModel::retry)
}

@Composable
fun CategoryQuizScreen(state: CategoryQuizUiState, onSort: (QuizSort) -> Unit,
    onToggleFavorite: (String, Boolean) -> Unit, onBack: () -> Unit, onExplore: () -> Unit,
    onQuizClick: (String) -> Unit, onRetry: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = VibeSpacing.lg)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VibeIconButton(VibeIcons.Back, stringResource(R.string.back), onBack)
            val category = when (state) { is CategoryQuizUiState.Success -> state.category; is CategoryQuizUiState.Empty -> state.category; else -> null }
            Text(category?.toPresentation()?.label?.asString() ?: stringResource(R.string.categories), style = MaterialTheme.typography.headlineSmall)
        }
        when (state) {
            CategoryQuizUiState.Loading -> LoadingState(stringResource(R.string.loading), message = stringResource(R.string.category_loading))
            CategoryQuizUiState.Error -> ErrorState(stringResource(R.string.error_title), stringResource(R.string.catalog_error_message), stringResource(R.string.retry), onRetry)
            is CategoryQuizUiState.Empty -> EmptyState(VibeIcons.Explore, stringResource(R.string.category_empty_title), stringResource(R.string.category_empty_description), actionLabel = stringResource(R.string.explore_quizzes), onAction = onExplore)
            is CategoryQuizUiState.Success -> LazyColumn(verticalArrangement = Arrangement.spacedBy(VibeSpacing.md), contentPadding = PaddingValues(bottom = VibeSpacing.xxl)) {
                item { Text(stringResource(R.string.category_quiz_count, state.quizzes.size), style = MaterialTheme.typography.bodyMedium) }
                item { LazyRow(horizontalArrangement = Arrangement.spacedBy(VibeSpacing.xs)) { items(QuizSort.entries) { sort -> FilterChip(sort == state.sort, { onSort(sort) }, { Text(sortLabel(sort)) }) } } }
                items(state.quizzes, key = { it.id }) { quiz -> QuizPreviewCard(
                    quiz.emoji.asString(), quiz.category.asString(), quiz.title, quiz.description,
                    quizMetadata(quiz.questionCount, quiz.estimatedMinutes), null, { onQuizClick(quiz.id) },
                    isFavorite = quiz.isFavorite, onFavoriteClick = { onToggleFavorite(quiz.id, quiz.isFavorite) },
                    addFavoriteDescription = stringResource(R.string.add_to_favorites), removeFavoriteDescription = stringResource(R.string.remove_from_favorites),
                ) }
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
