package com.dangtho.quizeme.data.local

import com.dangtho.quizeme.data.local.model.QuizCatalogDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.IOException

sealed interface LocalQuizContentResult<out T> {
    data class Success<T>(val value: T) : LocalQuizContentResult<T>
    data object Unavailable : LocalQuizContentResult<Nothing>
    data object ParseError : LocalQuizContentResult<Nothing>
    data object Unknown : LocalQuizContentResult<Nothing>
}

interface QuizLocalDataSource {
    suspend fun loadCatalog(): LocalQuizContentResult<QuizCatalogDto>
}

class JsonQuizLocalDataSource(
    private val contentReader: QuizContentReader,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val json: Json = Json {
        ignoreUnknownKeys = false
        explicitNulls = false
    },
) : QuizLocalDataSource {
    override suspend fun loadCatalog(): LocalQuizContentResult<QuizCatalogDto> =
        withContext(ioDispatcher) {
            try {
                LocalQuizContentResult.Success(
                    json.decodeFromString<QuizCatalogDto>(contentReader.read()),
                )
            } catch (_: IOException) {
                LocalQuizContentResult.Unavailable
            } catch (_: SerializationException) {
                LocalQuizContentResult.ParseError
            } catch (_: IllegalArgumentException) {
                LocalQuizContentResult.ParseError
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Exception) {
                LocalQuizContentResult.Unknown
            }
        }
}
