package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.repository.TransientShareResultRepository

class InMemoryShareResultRepository(
    private val maximumEntries: Int = 4,
) : TransientShareResultRepository {
    init {
        require(maximumEntries > 0)
    }

    private val results = LinkedHashMap<ResultId, QuizResultHistory>()

    override suspend fun put(result: QuizResultHistory) = synchronized(results) {
        results.remove(result.resultId)
        results[result.resultId] = result
        while (results.size > maximumEntries) {
            results.remove(results.keys.first())
        }
    }

    override suspend fun get(resultId: ResultId): QuizResultHistory? = synchronized(results) {
        results[resultId]
    }
}
