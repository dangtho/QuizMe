package com.dangtho.quizeme.presentation.share.platform

import android.content.Context
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import com.dangtho.quizeme.domain.model.ShareCardData
import com.dangtho.quizeme.presentation.share.GeneratedShareCard
import com.dangtho.quizeme.presentation.share.ShareCardGenerationResult
import com.dangtho.quizeme.presentation.share.ShareCardGenerator
import com.dangtho.quizeme.presentation.share.ShareCardUiModelMapper
import java.io.File
import java.security.MessageDigest
import java.util.concurrent.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidShareCardGenerator(
    context: Context,
    private val uiMapper: ShareCardUiModelMapper,
) : ShareCardGenerator {
    private val renderer = AndroidShareCardRenderer()
    private val applicationContext = context.applicationContext
    private val authority = "${applicationContext.packageName}.share.fileprovider"
    private val directory = File(applicationContext.cacheDir, SHARE_IMAGE_DIRECTORY)

    override suspend fun generate(data: ShareCardData): ShareCardGenerationResult = try {
        val uiModel = uiMapper.map(data)
        val file = withContext(Dispatchers.IO) {
            directory.mkdirs()
            cleanupExpiredFiles()
            File(directory, "vibecheck-${sha256(uiModel.toString())}.png")
        }
        if (!file.isFile || file.length() == 0L) {
            val bitmap = withContext(Dispatchers.Default) { renderer.render(uiModel) }
            withContext(Dispatchers.IO) {
                val temporary = File(directory, "${file.name}.tmp")
                try {
                    temporary.outputStream().buffered().use { output ->
                        check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
                    }
                    if (file.exists()) check(file.delete())
                    check(temporary.renameTo(file))
                } finally {
                    bitmap.recycle()
                    if (temporary.exists()) temporary.delete()
                }
            }
        }
        val uri = FileProvider.getUriForFile(applicationContext, authority, file)
        ShareCardGenerationResult.Success(
            GeneratedShareCard(
                contentUri = uri.toString(),
                mimeType = IMAGE_MIME_TYPE,
                widthPixels = SHARE_CARD_WIDTH_PX,
                heightPixels = SHARE_CARD_HEIGHT_PX,
            ),
        )
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        ShareCardGenerationResult.Failure
    }

    private fun cleanupExpiredFiles() {
        val cutoff = System.currentTimeMillis() - CACHE_MAX_AGE_MILLIS
        directory.listFiles()?.filter { it.isFile && it.lastModified() < cutoff }?.forEach(File::delete)
    }

    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))
        .joinToString("") { byte -> "%02x".format(byte) }

    private companion object {
        const val SHARE_IMAGE_DIRECTORY = "share_images"
        const val IMAGE_MIME_TYPE = "image/png"
        const val CACHE_MAX_AGE_MILLIS = 7L * 24L * 60L * 60L * 1_000L
    }
}
