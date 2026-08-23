package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.domain.model.QuizSummary
import com.dangtho.quizeme.domain.repository.QuizCatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Phase 0 source. A local JSON implementation will replace this in a later phase. */
class EmptyQuizCatalogRepository : QuizCatalogRepository {
    override fun observeQuizSummaries(): Flow<List<QuizSummary>> = flowOf(emptyList())
}
