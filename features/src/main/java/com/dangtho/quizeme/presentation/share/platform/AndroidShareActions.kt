package com.dangtho.quizeme.presentation.share.platform

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.core.net.toUri
import com.dangtho.quizeme.presentation.share.GeneratedShareCard
import com.dangtho.quizeme.presentation.share.ShareActionResult
import com.dangtho.quizeme.presentation.share.ShareCardSaver
import com.dangtho.quizeme.presentation.share.ShareCardSharer
import java.util.concurrent.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidShareCardSharer(
    context: Context,
    private val chooserTitle: String,
) : ShareCardSharer {
    private val applicationContext = context.applicationContext

    override suspend fun share(card: GeneratedShareCard, text: String): ShareActionResult = try {
        withContext(Dispatchers.Main) {
            val sendIntent = createShareIntent(card, text)
            val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            applicationContext.startActivity(chooser)
        }
        ShareActionResult.Success
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (_: Exception) {
        ShareActionResult.Failure
    }
}

internal fun createShareIntent(card: GeneratedShareCard, text: String): Intent {
    val uri = card.contentUri.toUri()
    return Intent(Intent.ACTION_SEND).apply {
        type = card.mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, text)
        clipData = ClipData.newRawUri("VibeCheck result", uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}

class AndroidShareCardSaver(context: Context) : ShareCardSaver {
    private val applicationContext = context.applicationContext

    override suspend fun save(card: GeneratedShareCard): ShareActionResult = withContext(Dispatchers.IO) {
        val resolver = applicationContext.contentResolver
        var destination: Uri? = null
        try {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "vibecheck-${System.currentTimeMillis()}.png")
                put(MediaStore.Images.Media.MIME_TYPE, card.mimeType)
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/VibeCheck",
                )
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            destination = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext ShareActionResult.Failure
            resolver.openInputStream(card.contentUri.toUri()).use { input ->
                resolver.openOutputStream(destination).use { output ->
                    if (input == null || output == null) error("Could not open image stream")
                    input.copyTo(output)
                }
            }
            resolver.update(
                destination,
                ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                null,
                null,
            )
            ShareActionResult.Success
        } catch (cancellation: CancellationException) {
            destination?.let { resolver.delete(it, null, null) }
            throw cancellation
        } catch (_: Exception) {
            destination?.let { resolver.delete(it, null, null) }
            ShareActionResult.Failure
        }
    }
}
