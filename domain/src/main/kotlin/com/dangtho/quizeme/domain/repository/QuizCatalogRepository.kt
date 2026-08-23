package com.dangtho.quizeme.domain.repository

import com.dangtho.quizeme.domain.model.QuizSummary
import kotlinx.coroutines.flow.Flow

interface QuizCatalogRepository {
    fun observeQuizSummaries(): Flow<List<QuizSummary>>
}
