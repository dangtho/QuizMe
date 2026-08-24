package com.dangtho.quizeme.presentation.share.platform

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withTranslation
import com.dangtho.quizeme.core.designsystem.theme.VibeShareCardPalette
import com.dangtho.quizeme.presentation.share.ShareCardUiModel

internal const val SHARE_CARD_WIDTH_PX: Int = 1080
internal const val SHARE_CARD_HEIGHT_PX: Int = 1350

internal class AndroidShareCardRenderer {
    fun render(model: ShareCardUiModel): Bitmap {
        val bitmap = createBitmap(
            SHARE_CARD_WIDTH_PX,
            SHARE_CARD_HEIGHT_PX,
        )
        val canvas = Canvas(bitmap)
        canvas.drawColor(VibeShareCardPalette.Background.toArgb())
        drawHeader(canvas, model)
        drawIdentity(canvas, model)
        drawDimensions(canvas, model)
        drawFooter(canvas, model)
        return bitmap
    }

    private fun drawHeader(canvas: Canvas, model: ShareCardUiModel) {
        val primary = VibeShareCardPalette.Primary.toArgb()
        canvas.drawRoundRect(
            RectF(56f, 48f, 1024f, 212f),
            44f,
            44f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary },
        )
        drawText(
            canvas = canvas,
            text = model.branding.uppercase(),
            left = 96f,
            top = 78f,
            width = 888,
            size = 34f,
            color = android.graphics.Color.WHITE,
            weight = Typeface.BOLD,
            maxLines = 1,
            alignment = Layout.Alignment.ALIGN_CENTER,
        )
        drawText(
            canvas = canvas,
            text = model.quizTitle,
            left = 96f,
            top = 128f,
            width = 888,
            size = 30f,
            color = android.graphics.Color.WHITE,
            weight = Typeface.NORMAL,
            maxLines = 2,
            alignment = Layout.Alignment.ALIGN_CENTER,
        )
    }

    private fun drawIdentity(canvas: Canvas, model: ShareCardUiModel) {
        drawText(
            canvas, model.profileEmoji, 80f, 244f, 920, 128f,
            VibeShareCardPalette.Text.toArgb(), Typeface.NORMAL, 1,
            Layout.Alignment.ALIGN_CENTER,
        )
        drawText(
            canvas, model.profileName.uppercase(), 80f, 382f, 920, 56f,
            VibeShareCardPalette.Text.toArgb(), Typeface.BOLD, 3,
            Layout.Alignment.ALIGN_CENTER,
        )
        canvas.drawRoundRect(
            RectF(326f, 570f, 754f, 686f),
            58f,
            58f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = VibeShareCardPalette.PrimaryContainer.toArgb()
            },
        )
        drawText(
            canvas, model.formattedMatchPercentage, 346f, 596f, 388, 48f,
            VibeShareCardPalette.Primary.toArgb(), Typeface.BOLD, 1,
            Layout.Alignment.ALIGN_CENTER,
        )
    }

    private fun drawDimensions(canvas: Canvas, model: ShareCardUiModel) {
        val surfacePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = VibeShareCardPalette.Surface.toArgb()
        }
        canvas.drawRoundRect(RectF(64f, 724f, 1016f, 1088f), 36f, 36f, surfacePaint)
        model.dimensions.forEachIndexed { index, dimension ->
            val top = 752f + index * 66f
            drawText(
                canvas, dimension.label, 104f, top, 650, 31f,
                VibeShareCardPalette.Text.toArgb(), Typeface.BOLD, 1,
                Layout.Alignment.ALIGN_NORMAL,
            )
            drawText(
                canvas, dimension.formattedPercentage, 794f, top, 182, 31f,
                VibeShareCardPalette.Primary.toArgb(), Typeface.BOLD, 1,
                Layout.Alignment.ALIGN_OPPOSITE,
            )
            val track = RectF(104f, top + 43f, 976f, top + 53f)
            canvas.drawRoundRect(
                track,
                5f,
                5f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = VibeShareCardPalette.Track.toArgb() },
            )
            val progressRight = track.left + track.width() * dimension.percentage / 100f
            canvas.drawRoundRect(
                RectF(track.left, track.top, progressRight, track.bottom),
                5f,
                5f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = VibeShareCardPalette.Primary.toArgb() },
            )
        }
    }

    private fun drawFooter(canvas: Canvas, model: ShareCardUiModel) {
        model.description?.let { description ->
            drawText(
                canvas, "“$description”", 96f, 1110f, 888, 31f,
                VibeShareCardPalette.MutedText.toArgb(), Typeface.NORMAL, 3,
                Layout.Alignment.ALIGN_CENTER,
            )
        }
        val footer = listOfNotNull(model.callToAction, model.shareUrl).joinToString("  •  ")
        if (footer.isNotEmpty()) {
            drawText(
                canvas, footer, 96f, 1272f, 888, 28f,
                VibeShareCardPalette.Secondary.toArgb(), Typeface.BOLD, 1,
                Layout.Alignment.ALIGN_CENTER,
            )
        }
    }

    @Suppress("LongParameterList")
    private fun drawText(
        canvas: Canvas,
        text: String,
        left: Float,
        top: Float,
        width: Int,
        size: Float,
        color: Int,
        weight: Int,
        maxLines: Int,
        alignment: Layout.Alignment,
    ) {
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            textSize = size
            this.color = color
            typeface = Typeface.create(Typeface.SANS_SERIF, weight)
        }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(alignment)
            .setIncludePad(false)
            .setLineSpacing(0f, 1f)
            .setMaxLines(maxLines)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()
        canvas.withTranslation(left, top) { layout.draw(this) }
    }
}
