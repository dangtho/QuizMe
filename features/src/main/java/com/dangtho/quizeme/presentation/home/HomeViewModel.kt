package com.dangtho.quizeme.presentation.home

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class HomeViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<HomeUiState>(
        HomeUiState.Content(
            content = PreviewHomeData.content,
            selectedCategoryId = PreviewHomeData.content.categories.firstOrNull()?.id,
        ),
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    fun selectCategory(categoryId: String) {
        _uiState.update { current ->
            if (current is HomeUiState.Content &&
                current.content.categories.any { it.id == categoryId }
            ) {
                current.copy(selectedCategoryId = categoryId)
            } else {
                current
            }
        }
    }

    fun retry() = Unit
}
