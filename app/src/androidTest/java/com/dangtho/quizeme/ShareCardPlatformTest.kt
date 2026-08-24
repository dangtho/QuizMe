package com.dangtho.quizeme

import android.graphics.BitmapFactory
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import androidx.test.platform.app.InstrumentationRegistry
import com.dangtho.quizeme.domain.model.PersonalityDimensionId
import com.dangtho.quizeme.domain.model.PersonalityProfileId
import com.dangtho.quizeme.domain.model.QuizId
import com.dangtho.quizeme.domain.model.ResultId
import com.dangtho.quizeme.domain.model.ShareCardData
import com.dangtho.quizeme.domain.model.ShareDimensionScore
import com.dangtho.quizeme.presentation.share.ShareCardGenerationResult
import com.dangtho.quizeme.presentation.share.ShareCardUiModelMapper
import com.dangtho.quizeme.presentation.share.ShareActionResult
import com.dangtho.quizeme.presentation.share.platform.AndroidShareCardGenerator
import com.dangtho.quizeme.presentation.share.platform.AndroidShareCardSaver
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ShareCardPlatformTest {
    @Test
    fun generator_createsReadableFourByFivePngBehindNarrowProvider() {
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val generator = AndroidShareCardGenerator(
                context,
                ShareCardUiModelMapper("✨", "{matchPercentage}% MATCH", "{percentage}%"),
            )
            val result = generator.generate(
                ShareCardData(
                    ResultId("platform-test"), QuizId("quiz"), "Một quiz rất dài",
                    PersonalityProfileId("profile"), "Người Tối Ưu Cuộc Sống", "😂", 92,
                    (1..7).map { index ->
                        ShareDimensionScore(
                            PersonalityDimensionId("D$index"), "Chiều $index", "🚀", index * 10,
                        )
                    },
                    "Bạn luôn tìm ra một cách vui để hoàn thành mọi thứ.",
                    "VibeCheck", "Bạn thuộc kiểu nào?", null,
                ),
            ) as ShareCardGenerationResult.Success

            val uri = result.card.contentUri.toUri()
            assertEquals("content", uri.scheme)
            val bitmap = context.contentResolver.openInputStream(uri).use(BitmapFactory::decodeStream)
            assertNotNull(bitmap)
            assertEquals(1080, bitmap.width)
            assertEquals(1350, bitmap.height)

            assertThrows(IllegalArgumentException::class.java) {
                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.share.fileprovider",
                    File(context.cacheDir, "unrelated.txt"),
                )
            }
        }
    }

    @Test
    fun saver_writesReadablePngToPicturesAndTestCleansItUp() {
        runBlocking {
            val context = InstrumentationRegistry.getInstrumentation().targetContext
            val generator = AndroidShareCardGenerator(
                context,
                ShareCardUiModelMapper("✨", "{matchPercentage}% MATCH", "{percentage}%"),
            )
            val generated = generator.generate(cardData("save-test")) as ShareCardGenerationResult.Success

            assertEquals(
                ShareActionResult.Success,
                AndroidShareCardSaver(context).save(generated.card),
            )

            val resolver = context.contentResolver
            val projection = arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.MIME_TYPE)
            val selection = "${MediaStore.Images.Media.RELATIVE_PATH} = ?"
            val cursor = resolver.query(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                arrayOf("Pictures/VibeCheck/"),
                "${MediaStore.Images.Media.DATE_ADDED} DESC",
            )
            val savedUri = cursor.use { values ->
                checkNotNull(values)
                check(values.moveToFirst())
                assertEquals("image/png", values.getString(1))
                android.content.ContentUris.withAppendedId(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    values.getLong(0),
                )
            }
            val bitmap = resolver.openInputStream(savedUri).use(BitmapFactory::decodeStream)
            assertEquals(1080, bitmap.width)
            assertEquals(1350, bitmap.height)
            resolver.delete(savedUri, null, null)
        }
    }

    private fun cardData(resultId: String) = ShareCardData(
        ResultId(resultId), QuizId("quiz"), "Một quiz rất dài",
        PersonalityProfileId("profile"), "Người Tối Ưu Cuộc Sống", "😂", 92,
        (1..7).map { index ->
            ShareDimensionScore(
                PersonalityDimensionId("D$index"), "Chiều $index", "🚀", index * 10,
            )
        },
        "Bạn luôn tìm ra một cách vui để hoàn thành mọi thứ.",
        "VibeCheck", "Bạn thuộc kiểu nào?", null,
    )
}
