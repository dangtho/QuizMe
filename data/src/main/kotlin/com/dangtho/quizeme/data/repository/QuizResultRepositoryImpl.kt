package com.dangtho.quizeme.data.repository

import com.dangtho.quizeme.data.local.database.QuizResultLocalDataSource
import com.dangtho.quizeme.data.mapper.toDomain
import com.dangtho.quizeme.data.mapper.toEntity
import com.dangtho.quizeme.domain.model.PersistenceOperationResult
import com.dangtho.quizeme.domain.model.QuizResultHistory
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.repository.QuizResultRepository
import java.util.concurrent.CancellationException
import kotlinx.coroutines.flow.map

class QuizResultRepositoryImpl(
    private val localDataSource: QuizResultLocalDataSource,
) : QuizResultRepository {
    override suspend fun saveResult(result: QuizResultHistory) = write {
        localDataSource.insertResult(result.toEntity())
    }

    override fun getResults() = localDataSource.getAllResults().map { entities ->
        entities.map { it.toDomain() }
    }

    override fun getResult(resultId: ResultId) =
        localDataSource.getResultById(resultId.value).map { it?.toDomain() }

    override suspend fun deleteResult(resultId: ResultId) = write {
        localDataSource.deleteResult(resultId.value)
    }

    override suspend fun clearResults() = write(localDataSource::deleteAllResults)
    override fun getResultCount() = localDataSource.getResultCount()
    override fun getPlayedQuizCount() = localDataSource.getPlayedQuizCount()

    private suspend fun write(block: suspend () -> Unit): PersistenceOperationResult = try {
        block()
        PersistenceOperationResult.Success
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        PersistenceOperationResult.Failure
    }
}
