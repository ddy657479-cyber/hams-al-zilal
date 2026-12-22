package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.AppFont
import java.io.File
import java.io.FileOutputStream

object ShareImageHelper {

    fun shareStyledCard(
        context: Context,
        title: String,
        body: String,
        footer: String,
        appFont: AppFont
    ): Boolean {
        return try {
            val bitmap = renderCardBitmap(context, title, body, footer, appFont)
            val cacheDir = File(context.cacheDir, "shared_images").apply { mkdirs() }
            val imageFile = File(cacheDir, "whisper_card_${System.currentTimeMillis()}.png")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "$body\n\n— $footer")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(shareIntent, context.getString(R.string.share_chooser_title))
            )
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun renderCardBitmap(
        context: Context,
        title: String,
        body: String,
        footer: String,
        appFont: AppFont
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val fontRes = when (appFont) {
            AppFont.CAIRO -> R.font.cairo
            AppFont.TAJAWAL -> R.font.tajawal
            AppFont.AMIRI -> R.font.amiri
        }
        val baseTypeface = ResourcesCompat.getFont(context, fontRes) ?: Typeface.DEFAULT
        val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)

        // Base gradient fill (#150C22 -> #0A0612)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                intArrayOf(0xFF150C22.toInt(), 0xFF0A0612.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle top violet radial glow
        val radialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width * 0.5f,
                height * 0.18f,
                width * 0.85f,
                intArrayOf(0x667B3FA0, 0x000A0612),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), radialPaint)

        // Subtle glowing particles
        val motePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val coords = listOf(
            0.14f to 0.16f, 0.85f to 0.22f, 0.22f to 0.78f,
            0.78f to 0.84f, 0.5f to 0.10f, 0.90f to 0.55f
        )
        coords.forEachIndexed { idx, (fx, fy) ->
            motePaint.color = if (idx % 2 == 0) 0x55A855F7 else 0x447B3FA0
            canvas.drawCircle(width * fx, height * fy, (6 + idx * 3).toFloat(), motePaint)
        }

        // Midnight rounded card
        val cardRect = RectF(84f, 120f, width - 84f, height - 120f)
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                cardRect.left, cardRect.top, cardRect.left, cardRect.bottom,
                intArrayOf(0xF5150C22.toInt(), 0xFA0A0612.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(cardRect, 56f, 56f, cardBgPaint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            shader = LinearGradient(
                cardRect.left, cardRect.top, cardRect.left, cardRect.bottom,
                intArrayOf(0x99A855F7.toInt(), 0x553A2352, 0x887B3FA0.toInt()),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(cardRect, 56f, 56f, borderPaint)

        val textWidth = (cardRect.width() - 140f).toInt()

        // App brand "همس الظلال" at top
        val brandTopPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFC084FC.toInt()
            textSize = 48f
            typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(context.getString(R.string.app_name), width * 0.5f, cardRect.top + 112f, brandTopPaint)

        // Section / Source subtitle
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF9B8AAE.toInt()
            textSize = 32f
            typeface = baseTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(title, width * 0.5f, cardRect.top + 166f, titlePaint)

        // Divider line
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 2.5f
            shader = LinearGradient(
                width * 0.3f, 0f, width * 0.7f, 0f,
                intArrayOf(0x00A855F7, 0xCCA855F7.toInt(), 0x00A855F7),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(width * 0.3f, cardRect.top + 205f, width * 0.7f, cardRect.top + 205f, linePaint)

        // Body text centered with StaticLayout (handles Arabic RTL shaping perfectly!)
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFEDE6F5.toInt()
            textSize = if (body.length > 160) 44f else 54f
            typeface = baseTypeface
        }
        val bodyLayout = StaticLayout.Builder.obtain(
            "« $body »",
            0,
            body.length + 4,
            bodyPaint,
            textWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(12f, 1.32f)
            .build()

        val bodyTop = (height - bodyLayout.height) * 0.5f + 16f
        canvas.save()
        canvas.translate(cardRect.left + 70f, bodyTop)
        bodyLayout.draw(canvas)
        canvas.restore()

        // Bottom divider
        canvas.drawLine(width * 0.38f, cardRect.bottom - 170f, width * 0.62f, cardRect.bottom - 170f, linePaint)

        // Attribution footer at bottom
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD8B4FE.toInt()
            textSize = 40f
            typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("— $footer —", width * 0.5f, cardRect.bottom - 95f, footerPaint)

        return bitmap
    }
}
