package com.dangtho.quizeme.data.repository

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class EmptyQuizCatalogRepositoryTest {
    @Test
    fun observeQuizSummaries_emitsEmptyCatalog() = runBlocking {
        val repository = EmptyQuizCatalogRepository()
        val quizzes = repository.observeQuizSummaries().first()
        assertTrue(quizzes.isEmpty())
    }
}
