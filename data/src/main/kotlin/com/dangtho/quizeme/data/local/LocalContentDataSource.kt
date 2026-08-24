package com.dangtho.quizeme.data.local

import com.dangtho.quizeme.data.local.model.CategoriesDocumentDto
import com.dangtho.quizeme.data.local.model.ContentBundleDto
import com.dangtho.quizeme.data.local.model.ContentManifestDto
import com.dangtho.quizeme.data.local.model.ProfileSetsDocumentDto
import com.dangtho.quizeme.data.local.model.QuizDto
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

sealed interface ContentLoadResult<out T> {
    data class Success<T>(val value: T) : ContentLoadResult<T>
    data object Unavailable : ContentLoadResult<Nothing>
    data object ParseError : ContentLoadResult<Nothing>
    data object Unknown : ContentLoadResult<Nothing>
}

interface ContentLoader {
    suspend fun load(): ContentLoadResult<ContentBundleDto>
}

interface LocalContentDataSource : ContentLoader

class ManifestContentLoader(
    private val contentReader: ContentReader,
    private val rootPath: String = DEFAULT_ROOT_PATH,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val json: Json = Json {
        ignoreUnknownKeys = false
        explicitNulls = false
    },
) : LocalContentDataSource {
    override suspend fun load(): ContentLoadResult<ContentBundleDto> = withContext(ioDispatcher) {
        try {
            val manifest = decode<ContentManifestDto>(MANIFEST_FILE)
            require(manifest.categoriesFile.isSafeRelativePath())
            require(manifest.profileSetsFile.isSafeRelativePath())
            require(manifest.quizzes.all { it.file.isSafeRelativePath() })
            val categories = decode<CategoriesDocumentDto>(manifest.categoriesFile).categories
            val profileSets = decode<ProfileSetsDocumentDto>(manifest.profileSetsFile).profileSets
            val quizzes = manifest.quizzes.map { entry -> decode<QuizDto>(entry.file) }
            ContentLoadResult.Success(ContentBundleDto(manifest, categories, profileSets, quizzes))
        } catch (_: IOException) {
            ContentLoadResult.Unavailable
        } catch (_: SerializationException) {
            ContentLoadResult.ParseError
        } catch (_: IllegalArgumentException) {
            ContentLoadResult.ParseError
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            ContentLoadResult.Unknown
        }
    }

    private inline fun <reified T> decode(relativePath: String): T =
        json.decodeFromString(contentReader.read("$rootPath/$relativePath"))

    private fun String.isSafeRelativePath(): Boolean =
        isNotBlank() && !startsWith('/') && split('/').none { it.isBlank() || it == "." || it == ".." }

    companion object {
        const val DEFAULT_ROOT_PATH = "content/vi"
        const val MANIFEST_FILE = "manifest.json"
    }
}
