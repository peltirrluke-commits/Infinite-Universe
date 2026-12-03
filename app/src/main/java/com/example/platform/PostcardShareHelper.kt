package com.example.platform

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.model.CommissionedStarSystem
import com.example.model.EnrichedElement
import java.io.File
import java.io.FileOutputStream

object PostcardShareHelper {

    fun shareElementPostcard(
        context: Context,
        enriched: EnrichedElement,
        explorerName: String
    ): Result<Unit> {
        val badgeText = when {
            enriched.isPurpleMythical -> "MYTHICAL DISCOVERY • UNCHARTED"
            enriched.isGoldFirstDiscovery -> "GOLD FIRST REAL-WORLD DISCOVERY"
            else -> "${enriched.rarity.label.uppercase()} • ${enriched.scale.label.uppercase()}"
        }
        val accentHex = when {
            enriched.isPurpleMythical -> Color.parseColor("#C084FC")
            enriched.isGoldFirstDiscovery -> Color.parseColor("#F59E0B")
            else -> Color.parseColor("#38BDF8")
        }
        val chainText = enriched.element.recipeFormula.ifBlank { "Primordial Corner Origin" }
        val creditLine = enriched.firstDiscovererLabel ?: "Cataloged by $explorerName"
        val bitmap = renderPostcardBitmap(
            emoji = enriched.element.emoji,
            title = enriched.element.name,
            symbol = enriched.element.symbolOrFormula,
            badgeText = badgeText,
            accentColor = accentHex,
            lineageLabel = "LINEAGE: $chainText",
            bodyText = enriched.element.lore.ifBlank { "Cataloged inside Observatory-09 Crucible." },
            footerLeft = creditLine,
            footerRight = "AetherForge • Observatory-09"
        )
        return shareBitmap(
            context = context,
            bitmap = bitmap,
            filename = "postcard_${enriched.element.slug.take(28)}.png",
            chooserTitle = "Share ${enriched.element.name} Lineage Postcard",
            shareText = "Check out '${enriched.element.name}' (${enriched.element.emoji}) forged in AetherForge! Lineage: $chainText"
        )
    }

    fun shareStarSystemPostcard(
        context: Context,
        system: CommissionedStarSystem,
        explorerName: String
    ): Result<Unit> {
        val shieldTag = if (system.shieldedBiosphere) "SHIELDED BIOSPHERE" else "ACTIVE STAR CHART"
        val lineage = "${system.starEmoji} ${system.starName}  ->  ${system.goldilocksPlanetEmoji} ${system.goldilocksPlanetName}  (${system.planetCount} worlds)"
        val body = buildString {
            append("Dominant Species: ${system.dominantSpecies ?: "Uncharted Biosphere"}. ")
            system.notableIncident?.takeIf { it.isNotBlank() }?.let {
                append("Bureau Note: $it")
            }
        }
        val bitmap = renderPostcardBitmap(
            emoji = system.starEmoji,
            title = system.name,
            symbol = "SYS",
            badgeText = shieldTag,
            accentColor = Color.parseColor("#34D399"),
            lineageLabel = lineage,
            bodyText = body,
            footerLeft = "Charted by $explorerName",
            footerRight = "Cosmic Museum • Observatory-09"
        )
        return shareBitmap(
            context = context,
            bitmap = bitmap,
            filename = "system_${system.id.take(28)}.png",
            chooserTitle = "Share ${system.name} Star Chart Postcard",
            shareText = "Retired Star Chart '${system.name}' from AetherForge: $lineage"
        )
    }

    private fun shareBitmap(
        context: Context,
        bitmap: Bitmap,
        filename: String,
        chooserTitle: String,
        shareText: String
    ): Result<Unit> {
        return runCatching {
            val dir = File(context.cacheDir, "postcards").apply { mkdirs() }
            val file = File(dir, filename)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }

    private fun renderPostcardBitmap(
        emoji: String,
        title: String,
        symbol: String,
        badgeText: String,
        accentColor: Int,
        lineageLabel: String,
        bodyText: String,
        footerLeft: String,
        footerRight: String
    ): Bitmap {
        val width = 960
        val height = 540
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#080C17"),
                    Color.parseColor("#0F172A"),
                    Color.parseColor("#131C31")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle telemetry grid lines
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(24, 148, 163, 184)
            strokeWidth = 1.5f
        }
        for (x in 60 until width step 60) {
            canvas.drawLine(x.toFloat(), 24f, x.toFloat(), height - 24f, gridPaint)
        }
        for (y in 60 until height step 60) {
            canvas.drawLine(24f, y.toFloat(), width - 24f, y.toFloat(), gridPaint)
        }

        // Card border
        val frameRect = RectF(28f, 28f, width - 28f, height - 28f)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 4f
            color = accentColor
        }
        canvas.drawRoundRect(frameRect, 28f, 28f, borderPaint)

        // Header badge pill
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(42, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
        }
        val badgeRect = RectF(60f, 58f, 580f, 102f)
        canvas.drawRoundRect(badgeRect, 14f, 14f, badgePaint)

        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(badgeText.take(44), 78f, 87f, badgeTextPaint)

        // Emoji + Title + Symbol
        val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 72f
        }
        canvas.drawText(emoji, 60f, 195f, emojiPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 46f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(title.take(26), 156f, 182f, titlePaint)

        if (symbol.isNotBlank()) {
            val symbolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentColor
                textSize = 24f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            canvas.drawText("[$symbol]", 156f, 218f, symbolPaint)
        }

        // Lineage box
        val lineageBox = RectF(60f, 245f, width - 60f, 325f)
        val lineageBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, 15, 23, 42)
        }
        canvas.drawRoundRect(lineageBox, 16f, 16f, lineageBg)
        val lineageStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(90, 148, 163, 184)
        }
        canvas.drawRoundRect(lineageBox, 16f, 16f, lineageStroke)

        val lineagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E2E8F0")
            textSize = 22f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        drawWrappedLines(canvas, lineageLabel, 82f, 280f, width - 164f, 26f, 2, lineagePaint)

        // Lore / Body
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        drawWrappedLines(canvas, bodyText, 62f, 368f, width - 124f, 32f, 3, bodyPaint)

        // Footer divider & credits
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(90, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
            strokeWidth = 2f
        }
        canvas.drawLine(60f, height - 86f, width - 60f, height - 86f, dividerPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 20f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(footerLeft.take(40), 60f, height - 52f, footerPaint)

        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#94A3B8")
            textSize = 20f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }
        canvas.drawText(footerRight, width - 60f, height - 52f, rightPaint)

        return bitmap
    }

    private fun drawWrappedLines(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        lineHeight: Float,
        maxLines: Int,
        paint: Paint
    ) {
        val words = text.split(Regex("\\s+"))
        var currentLine = StringBuilder()
        var lineIndex = 0
        for (word in words) {
            val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = StringBuilder(candidate)
            } else {
                if (lineIndex >= maxLines - 1) {
                    val clipped = "$currentLine...".take(currentLine.length + 3)
                    canvas.drawText(clipped, x, startY + lineIndex * lineHeight, paint)
                    return
                }
                canvas.drawText(currentLine.toString(), x, startY + lineIndex * lineHeight, paint)
                lineIndex++
                currentLine = StringBuilder(word)
            }
        }
        if (currentLine.isNotEmpty() && lineIndex < maxLines) {
            canvas.drawText(currentLine.toString(), x, startY + lineIndex * lineHeight, paint)
        }
    }
}
