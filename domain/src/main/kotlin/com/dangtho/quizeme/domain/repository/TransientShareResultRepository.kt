package com.dangtho.quizeme.domain.repository

import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId

interface TransientShareResultRepository {
    suspend fun put(result: QuizResultHistory)
    suspend fun get(resultId: ResultId): QuizResultHistory?
}
