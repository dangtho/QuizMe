package com.dangtho.quizeme.presentation.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelTest {
    @Test
    fun initialState_exposesPresentationPreviewContent() {
        val state = HomeViewModel().uiState.value

        assertTrue(state is HomeUiState.Content)
        state as HomeUiState.Content
        assertTrue(state.content.categories.isNotEmpty())
        assertTrue(state.content.popularQuizzes.isNotEmpty())
        assertEquals(state.content.categories.first().id, state.selectedCategoryId)
    }

    @Test
    fun selectCategory_updatesOnlySelectedCategory() {
        val viewModel = HomeViewModel()
        val initial = viewModel.uiState.value as HomeUiState.Content
        val category = initial.content.categories.last()

        viewModel.selectCategory(category.id)

        val updated = viewModel.uiState.value as HomeUiState.Content
        assertEquals(category.id, updated.selectedCategoryId)
        assertEquals(initial.content, updated.content)
    }

    @Test
    fun selectUnknownCategory_keepsCurrentSelection() {
        val viewModel = HomeViewModel()
        val initial = viewModel.uiState.value

        viewModel.selectCategory("unknown")

        assertEquals(initial, viewModel.uiState.value)
    }
}
