package com.example.wallpaper

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.provider.Settings
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.ClockFillMode
import com.example.model.ClockFont
import com.example.model.ClockLayout
import com.example.model.ClockVerticalAlign
import com.example.model.LockCraftCatalog
import com.example.model.LockScreenConfig
import com.example.model.LockTextStyle
import com.example.model.WallpaperKind
import com.example.ui.components.formatClockInWords
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class ApplyTargetMode {
  LOCK_DESIGNED,
  LOCK_CLEAN_BACKDROP,
  BOTH_CLEAN_BACKDROP,
}

object LockScreenWallpaperApplier {

  suspend fun applyToSystem(
    context: Context,
    config: LockScreenConfig,
    mode: ApplyTargetMode,
  ): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val metrics = context.resources.displayMetrics
        val targetWidth = metrics.widthPixels.coerceIn(720, 1440)
        val targetHeight = metrics.heightPixels.coerceIn(1280, 3200)

        val rendered = renderWallpaperBitmap(
          context = context,
          config = config,
          width = targetWidth,
          height = targetHeight,
          includeClockAndQuote = mode == ApplyTargetMode.LOCK_DESIGNED,
        )

        val wallpaperManager = WallpaperManager.getInstance(context)
        val flags =
          when (mode) {
            ApplyTargetMode.LOCK_DESIGNED,
            ApplyTargetMode.LOCK_CLEAN_BACKDROP -> WallpaperManager.FLAG_LOCK
            ApplyTargetMode.BOTH_CLEAN_BACKDROP ->
              WallpaperManager.FLAG_LOCK or WallpaperManager.FLAG_SYSTEM
          }

        wallpaperManager.setBitmap(rendered, null, true, flags)
        if (!rendered.isRecycled) {
          rendered.recycle()
        }
      }
    }

  fun openLiveWallpaperChooser(context: Context): Boolean {
    val targeted = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
      putExtra(
        WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
        ComponentName(context, LockCraftLiveWallpaperService::class.java),
      )
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (runCatching { context.startActivity(targeted) }.isSuccess) return true

    val fallback = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    return runCatching { context.startActivity(fallback) }.isSuccess
  }

  fun openSystemLockSettings(context: Context): Boolean {
    val candidates = listOf(
      Intent(Settings.ACTION_SECURITY_SETTINGS),
      Intent(Settings.ACTION_DISPLAY_SETTINGS),
      Intent(Settings.ACTION_SETTINGS),
    )
    for (intent in candidates) {
      intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      val started = runCatching { context.startActivity(intent) }.isSuccess
      if (started) return true
    }
    return false
  }

  internal fun renderWallpaperBitmap(
    context: Context,
    config: LockScreenConfig,
    width: Int,
    height: Int,
    includeClockAndQuote: Boolean,
  ): Bitmap {
    val output = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(output)

    // 1. Draw base wallpaper layer
    when (config.wallpaperKind) {
      WallpaperKind.CURATED_IMAGE -> {
        val curated = LockCraftCatalog.findCurated(config.curatedWallpaperId)
        val decoded = decodeSampledResource(context, curated.drawableRes, width, height)
        if (decoded != null) {
          drawCenterCroppedBitmap(canvas, decoded, width, height, config.backdropBlurDp)
          decoded.recycle()
        } else {
          drawGradientMesh(canvas, LockCraftCatalog.gradientWallpapers.first(), width, height)
        }
      }
      WallpaperKind.GRADIENT_MESH -> {
        val gradient = LockCraftCatalog.findGradient(config.gradientWallpaperId)
        drawGradientMesh(canvas, gradient, width, height)
      }
      WallpaperKind.CUSTOM_PHOTO -> {
        val uriStr = config.customPhotoUri
        val decoded =
          if (!uriStr.isNullOrBlank()) decodeSampledSource(context, uriStr, width, height)
          else null
        if (decoded != null) {
          drawCenterCroppedBitmap(canvas, decoded, width, height, config.backdropBlurDp)
          decoded.recycle()
        } else {
          val fallback = LockCraftCatalog.findCurated(config.curatedWallpaperId)
          val resBmp = decodeSampledResource(context, fallback.drawableRes, width, height)
          if (resBmp != null) {
            drawCenterCroppedBitmap(canvas, resBmp, width, height, config.backdropBlurDp)
            resBmp.recycle()
          }
        }
      }
    }

    // 2. Tint overlay
    val tintAlpha = ((config.tintColorHex ushr 24) and 0xFFL).toInt()
    if (tintAlpha > 0) {
      val tintPaint = Paint().apply { color = config.tintColorHex.toInt() }
      canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), tintPaint)
    }

    // 3. Dim overlay
    if (config.backdropDimAlpha > 0.005f) {
      val alphaInt = (config.backdropDimAlpha.coerceIn(0f, 0.85f) * 255).toInt()
      val dimPaint = Paint().apply { color = Color.argb(alphaInt, 0, 0, 0) }
      canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), dimPaint)
    }

    // 4. Vignette
    if (config.vignetteEnabled) {
      val vignettePaint = Paint().apply {
        shader = LinearGradient(
          0f,
          0f,
          0f,
          height.toFloat(),
          intArrayOf(
            Color.argb(115, 0, 0, 0),
            Color.argb(0, 0, 0, 0),
            Color.argb(140, 0, 0, 0),
          ),
          floatArrayOf(0f, 0.45f, 1f),
          Shader.TileMode.CLAMP,
        )
      }
      canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), vignettePaint)
    }

    // 5. Optional baked-in Clock & Quote design
    if (includeClockAndQuote) {
      drawClockAndQuoteOverlay(context, canvas, config, width, height)
    }

    return output
  }

  private fun drawCenterCroppedBitmap(
    canvas: Canvas,
    source: Bitmap,
    targetW: Int,
    targetH: Int,
    blurDp: Float,
  ) {
    val prepared =
      if (blurDp >= 2f) {
        applyFastBlur(source, blurDp)
      } else {
        source
      }

    val srcW = prepared.width.toFloat()
    val srcH = prepared.height.toFloat()
    val scale = maxOf(targetW / srcW, targetH / srcH)
    val scaledW = srcW * scale
    val scaledH = srcH * scale
    val left = (targetW - scaledW) / 2f
    val top = (targetH - scaledH) / 2f
    val dest = RectF(left, top, left + scaledW, top + scaledH)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(prepared, null, dest, paint)

    if (prepared !== source && !prepared.isRecycled) {
      prepared.recycle()
    }
  }

  private fun drawGradientMesh(
    canvas: Canvas,
    gradient: com.example.model.GradientWallpaper,
    width: Int,
    height: Int,
  ) {
    val bgPaint = Paint().apply {
      shader = LinearGradient(
        0f,
        0f,
        width * 0.25f,
        height.toFloat(),
        intArrayOf(
          gradient.topColorHex.toInt(),
          gradient.middleColorHex.toInt(),
          gradient.bottomColorHex.toInt(),
        ),
        floatArrayOf(0f, 0.52f, 1f),
        Shader.TileMode.CLAMP,
      )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      shader = RadialGradient(
        width * 0.78f,
        height * 0.34f,
        width * 0.65f,
        intArrayOf(
          Color.argb(65, 255, 255, 255),
          Color.argb(0, 255, 255, 255),
        ),
        null,
        Shader.TileMode.CLAMP,
      )
    }
    canvas.drawCircle(width * 0.78f, height * 0.34f, width * 0.65f, glowPaint)
  }

  private fun drawClockAndQuoteOverlay(
    context: Context,
    canvas: Canvas,
    config: LockScreenConfig,
    width: Int,
    height: Int,
  ) {
    val typeface = loadTypeface(context, config.clockFont)
    val clockColor = config.clockColorHex.toInt()
    val now = Date()
    val cal = Calendar.getInstance().apply { time = now }
    val timePattern = if (config.is24HourFormat) "HH:mm" else "h:mm"
    val timeText = SimpleDateFormat(timePattern, Locale.getDefault()).format(now)
    val dateText = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now)

    val anchorX = width * config.clockPosX
    val anchorY = height * config.clockPosY

    canvas.save()
    canvas.rotate(config.clockRotationDeg, anchorX, anchorY)

    val alphaScale = config.clockAlpha.coerceIn(0.3f, 1.0f)

    if (config.showDatePill) {
      val dateY = if (config.attachDateToClock) anchorY - width * 0.14f else height * 0.175f
      val dateX = if (config.attachDateToClock) anchorX else width * 0.5f
      val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = clockColor
        alpha = (220 * alphaScale).toInt()
        textSize = width * 0.038f
        textAlign = Paint.Align.CENTER
        this.typeface = Typeface.create(typeface, Typeface.BOLD)
      }
      canvas.drawText(
        dateText.uppercase(Locale.getDefault()),
        dateX,
        dateY,
        datePaint,
      )
    }

    val baseClockSize = width * 0.21f * config.clockScale
    val clockPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = clockColor
      alpha = (255 * alphaScale).toInt()
      textSize = baseClockSize
      textAlign = Paint.Align.CENTER
      this.typeface = Typeface.create(typeface, Typeface.BOLD)
      letterSpacing = config.clockLetterSpacingSp * 0.025f
      if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
        shader = LinearGradient(
          anchorX - width * 0.3f,
          anchorY - height * 0.1f,
          anchorX + width * 0.3f,
          anchorY + height * 0.1f,
          config.clockFillMode.colors.map { it.toInt() }.toIntArray(),
          null,
          Shader.TileMode.CLAMP,
        )
      }
      setShadowLayer(
        18f + config.clockGlowIntensity * 22f,
        0f,
        if (config.clockGlowIntensity > 0.35f) 0f else 6f,
        if (config.clockGlowIntensity > 0.35f) clockColor else Color.argb(75, 0, 0, 0),
      )
    }

    when (config.clockLayout) {
      ClockLayout.BOLD_STACKED -> {
        val parts = timeText.split(":")
        val hh = parts.getOrElse(0) { "09" }.padStart(2, '0')
        val mm = parts.getOrElse(1) { "41" }
        clockPaint.textSize = baseClockSize * 1.15f
        canvas.drawText(hh, anchorX, anchorY - baseClockSize * 0.1f, clockPaint)
        canvas.drawText(mm, anchorX, anchorY + baseClockSize * 0.92f, clockPaint)
      }
      ClockLayout.OUTLINE_HOLLOW -> {
        clockPaint.style = Paint.Style.STROKE
        clockPaint.strokeWidth = 6f
        canvas.drawText(timeText, anchorX, anchorY + baseClockSize * 0.32f, clockPaint)
      }
      ClockLayout.ANALOG_MINIMAL -> {
        val cx = anchorX
        val cy = anchorY
        val r = width * 0.19f * config.clockScale
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = clockColor
          alpha = (95 * alphaScale).toInt()
          style = Paint.Style.STROKE
          strokeWidth = 6f
        }
        canvas.drawCircle(cx, cy, r, ringPaint)

        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = clockColor
          alpha = (255 * alphaScale).toInt()
          strokeCap = Paint.Cap.ROUND
        }
        val hr = cal.get(Calendar.HOUR)
        val min = cal.get(Calendar.MINUTE)
        val hrAng = ((hr + min / 60f) * 30.0 - 90.0) * PI / 180.0
        val minAng = (min * 6.0 - 90.0) * PI / 180.0
        handPaint.strokeWidth = 12f
        canvas.drawLine(
          cx,
          cy,
          cx + (r * 0.52f * cos(hrAng)).toFloat(),
          cy + (r * 0.52f * sin(hrAng)).toFloat(),
          handPaint,
        )
        handPaint.strokeWidth = 8f
        canvas.drawLine(
          cx,
          cy,
          cx + (r * 0.74f * cos(minAng)).toFloat(),
          cy + (r * 0.74f * sin(minAng)).toFloat(),
          handPaint,
        )
      }
      ClockLayout.ROMAN_LUXURY, ClockLayout.CHRONO_SPORT -> {
        val r = width * 0.21f * config.clockScale
        val accent =
          if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
            config.clockFillMode.colors.first().toInt()
          } else {
            Color.rgb(255, 209, 128)
          }
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = clockColor
          alpha = (160 * alphaScale).toInt()
          style = Paint.Style.STROKE
          strokeWidth = 6f
        }
        if (config.clockLayout == ClockLayout.CHRONO_SPORT) {
          val bgDisc = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb((130 * alphaScale).toInt(), 10, 14, 25)
          }
          canvas.drawCircle(anchorX, anchorY, r, bgDisc)
        }
        canvas.drawCircle(anchorX, anchorY, r, ringPaint)
        ringPaint.strokeWidth = 3f
        ringPaint.alpha = (80 * alphaScale).toInt()
        canvas.drawCircle(anchorX, anchorY, r * 0.86f, ringPaint)

        if (config.clockLayout == ClockLayout.ROMAN_LUXURY) {
          val numPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = clockColor
            alpha = (235 * alphaScale).toInt()
            textSize = r * 0.22f
            textAlign = Paint.Align.CENTER
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
          }
          canvas.drawText("XII", anchorX, anchorY - r * 0.64f, numPaint)
          canvas.drawText("VI", anchorX, anchorY + r * 0.77f, numPaint)
          canvas.drawText("IX", anchorX - r * 0.68f, anchorY + r * 0.08f, numPaint)
          canvas.drawText("III", anchorX + r * 0.68f, anchorY + r * 0.08f, numPaint)
        } else {
          val subR = r * 0.21f
          canvas.drawCircle(anchorX - r * 0.36f, anchorY, subR, ringPaint)
          canvas.drawCircle(anchorX + r * 0.36f, anchorY, subR, ringPaint)
        }

        val handPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = clockColor
          alpha = (255 * alphaScale).toInt()
          strokeCap = Paint.Cap.ROUND
        }
        val hr = cal.get(Calendar.HOUR)
        val min = cal.get(Calendar.MINUTE)
        val hrAng = ((hr + min / 60f) * 30.0 - 90.0) * PI / 180.0
        val minAng = (min * 6.0 - 90.0) * PI / 180.0
        handPaint.strokeWidth = 12f
        canvas.drawLine(anchorX, anchorY, anchorX + (r * 0.48f * cos(hrAng)).toFloat(), anchorY + (r * 0.48f * sin(hrAng)).toFloat(), handPaint)
        handPaint.strokeWidth = 8f
        canvas.drawLine(anchorX, anchorY, anchorX + (r * 0.72f * cos(minAng)).toFloat(), anchorY + (r * 0.72f * sin(minAng)).toFloat(), handPaint)
        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        canvas.drawCircle(anchorX, anchorY, 12f, capPaint)
      }
      ClockLayout.RETRO_FLIP -> {
        val parts = timeText.split(":")
        val hh = parts.getOrElse(0) { "09" }.padStart(2, '0')
        val mm = parts.getOrElse(1) { "41" }.padStart(2, '0')
        val tileW = width * 0.21f * config.clockScale
        val tileH = width * 0.23f * config.clockScale
        val gap = width * 0.025f * config.clockScale
        val corner = width * 0.036f
        val tileBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.argb((235 * alphaScale).toInt(), 18, 23, 37)
        }
        val tileBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = 3f
          color = clockColor
          alpha = (90 * alphaScale).toInt()
        }
        val leftRect = RectF(anchorX - tileW - gap / 2f, anchorY - tileH / 2f, anchorX - gap / 2f, anchorY + tileH / 2f)
        val rightRect = RectF(anchorX + gap / 2f, anchorY - tileH / 2f, anchorX + tileW + gap / 2f, anchorY + tileH / 2f)
        canvas.drawRoundRect(leftRect, corner, corner, tileBg)
        canvas.drawRoundRect(leftRect, corner, corner, tileBorder)
        canvas.drawRoundRect(rightRect, corner, corner, tileBg)
        canvas.drawRoundRect(rightRect, corner, corner, tileBorder)
        clockPaint.textSize = width * 0.125f * config.clockScale
        val textY = anchorY + clockPaint.textSize * 0.35f
        canvas.drawText(hh, leftRect.centerX(), textY, clockPaint)
        canvas.drawText(mm, rightRect.centerX(), textY, clockPaint)
      }
      ClockLayout.SOLAR_ORBIT -> {
        val r = width * 0.21f * config.clockScale
        val accent =
          if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
            config.clockFillMode.colors.first().toInt()
          } else {
            Color.rgb(255, 209, 128)
          }
        val orbitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = 3.5f
          color = clockColor
          alpha = (85 * alphaScale).toInt()
        }
        canvas.drawCircle(anchorX, anchorY, r, orbitPaint)
        canvas.drawCircle(anchorX, anchorY, r * 0.72f, orbitPaint)
        val hr = cal.get(Calendar.HOUR)
        val min = cal.get(Calendar.MINUTE)
        val hAng = ((hr + min / 60f) * 30.0 - 90.0) * PI / 180.0
        val mAng = (min * 6.0 - 90.0) * PI / 180.0
        val planetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        val moonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = clockColor }
        canvas.drawCircle(anchorX + (r * cos(hAng)).toFloat(), anchorY + (r * sin(hAng)).toFloat(), 16f, planetPaint)
        canvas.drawCircle(anchorX + (r * 0.72f * cos(mAng)).toFloat(), anchorY + (r * 0.72f * sin(mAng)).toFloat(), 11f, moonPaint)
        clockPaint.textSize = width * 0.082f * config.clockScale
        canvas.drawText(timeText, anchorX, anchorY + clockPaint.textSize * 0.34f, clockPaint)
      }
      ClockLayout.WORD_TYPO -> {
        val (phrase, hourWord) = formatClockInWords(cal)
        val accent =
          if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
            config.clockFillMode.colors.first().toInt()
          } else {
            Color.rgb(86, 224, 224)
          }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = accent
          alpha = (240 * alphaScale).toInt()
          textSize = width * 0.042f * config.clockScale
          textAlign = Paint.Align.CENTER
          this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        canvas.drawText("IT IS $phrase", anchorX, anchorY - width * 0.06f * config.clockScale, subPaint)
        clockPaint.textSize = width * 0.115f * config.clockScale
        canvas.drawText(hourWord, anchorX, anchorY + width * 0.04f * config.clockScale, clockPaint)
      }
      ClockLayout.NEON_RADAR, ClockLayout.COMPASS_ASTRO, ClockLayout.WATER_WAVE, ClockLayout.KALEIDO_MANDALA, ClockLayout.ARC_GAUGE -> {
        val r = width * 0.21f * config.clockScale
        val accent =
          if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
            config.clockFillMode.colors.first().toInt()
          } else {
            Color.rgb(86, 224, 224)
          }
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = 6f
          color = if (config.clockLayout == ClockLayout.NEON_RADAR) accent else clockColor
          alpha = (180 * alphaScale).toInt()
        }
        if (config.clockLayout == ClockLayout.ARC_GAUGE) {
          val hr = cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
          val min = cal.get(Calendar.MINUTE)
          val arcRect = RectF(anchorX - r, anchorY - r, anchorX + r, anchorY + r)
          ringPaint.strokeWidth = 18f
          ringPaint.strokeCap = Paint.Cap.ROUND
          canvas.drawArc(arcRect, 140f, (hr / 12f) * 260f, false, ringPaint)
          ringPaint.color = accent
          ringPaint.strokeWidth = 12f
          val inRect = RectF(anchorX - r * 0.78f, anchorY - r * 0.78f, anchorX + r * 0.78f, anchorY + r * 0.78f)
          canvas.drawArc(inRect, 140f, (min / 60f) * 260f, false, ringPaint)
        } else {
          canvas.drawCircle(anchorX, anchorY, r, ringPaint)
          ringPaint.alpha = (85 * alphaScale).toInt()
          ringPaint.strokeWidth = 3f
          canvas.drawCircle(anchorX, anchorY, r * 0.68f, ringPaint)
        }
        clockPaint.textSize = width * 0.088f * config.clockScale
        canvas.drawText(timeText, anchorX, anchorY + clockPaint.textSize * 0.34f, clockPaint)
      }
      ClockLayout.VERTICAL_RAIL -> {
        val parts = timeText.split(":")
        val hh = parts.getOrElse(0) { "09" }.padStart(2, '0')
        val mm = parts.getOrElse(1) { "41" }.padStart(2, '0')
        val accent =
          if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
            config.clockFillMode.colors.first().toInt()
          } else {
            Color.rgb(86, 224, 224)
          }
        clockPaint.textSize = baseClockSize * 1.05f
        canvas.drawText(hh, anchorX, anchorY, clockPaint)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        val badgeW = width * 0.17f * config.clockScale
        val badgeH = width * 0.085f * config.clockScale
        val badgeRect = RectF(anchorX - badgeW / 2f, anchorY + width * 0.03f, anchorX + badgeW / 2f, anchorY + width * 0.03f + badgeH)
        canvas.drawRoundRect(badgeRect, 18f, 18f, badgePaint)
        val mmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.rgb(14, 19, 32)
          textSize = badgeH * 0.72f
          textAlign = Paint.Align.CENTER
          this.typeface = Typeface.create(typeface, Typeface.BOLD)
        }
        canvas.drawText(mm, anchorX, badgeRect.centerY() + mmPaint.textSize * 0.34f, mmPaint)
      }
      else -> {
        canvas.drawText(timeText, anchorX, anchorY + baseClockSize * 0.32f, clockPaint)
      }
    }

    canvas.restore()

    if (config.showQuotePill && config.quoteText.isNotBlank()) {
      val quotePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = clockColor
        alpha = 225
        textSize = width * 0.034f
        textAlign = Paint.Align.CENTER
        this.typeface = typeface
      }
      canvas.drawText(
        config.quoteText.take(48),
        width * 0.5f,
        height * 0.855f,
        quotePaint,
      )
    }

    config.customTexts.forEach { item ->
      if (item.text.isBlank()) return@forEach
      val itemTypeface = Typeface.create(loadTypeface(context, item.font), Typeface.BOLD)
      val baseColor = item.colorHex.toInt()
      val textSizePx = item.sizeSp * (width / 360f)
      val lines = item.text.split("\n")

      val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = textSizePx
        textAlign = Paint.Align.CENTER
        this.typeface = itemTypeface
        color =
          if (item.style == LockTextStyle.SOLID_BADGE) {
            val r = Color.red(baseColor)
            val g = Color.green(baseColor)
            val b = Color.blue(baseColor)
            val luma = 0.299f * r + 0.587f * g + 0.114f * b
            if (luma > 138f) Color.rgb(16, 20, 32) else Color.WHITE
          } else {
            baseColor
          }
        when (item.style) {
          LockTextStyle.NEON_TAG -> setShadowLayer(22f, 0f, 0f, baseColor)
          LockTextStyle.CLEAN, LockTextStyle.OUTLINE_TAG ->
            setShadowLayer(12f, 0f, 4f, Color.argb(170, 0, 0, 0))
          else -> Unit
        }
      }

      val fm = textPaint.fontMetrics
      val lineH = (fm.descent - fm.ascent) * 1.15f
      val maxLineW = lines.maxOf { textPaint.measureText(it) }
      val totalTextH = lineH * lines.size
      val padX = width * 0.036f
      val padY = width * 0.018f
      val tx = width * item.posX
      val ty = height * item.posY
      val rect = RectF(
        tx - maxLineW / 2f - padX,
        ty - totalTextH / 2f - padY,
        tx + maxLineW / 2f + padX,
        ty + totalTextH / 2f + padY,
      )
      val corner = width * 0.042f

      canvas.save()
      canvas.rotate(item.rotationDeg, tx, ty)

      when (item.style) {
        LockTextStyle.CLEAN -> Unit
        LockTextStyle.FROSTED_PILL -> {
          val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(95, 16, 21, 36)
          }
          val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = Color.argb(72, Color.red(baseColor), Color.green(baseColor), Color.blue(baseColor))
          }
          canvas.drawRoundRect(rect, corner, corner, bgPaint)
          canvas.drawRoundRect(rect, corner, corner, strokePaint)
        }
        LockTextStyle.NEON_TAG -> {
          val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(145, 10, 14, 27)
          }
          val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3.2f
            color = baseColor
            alpha = 225
          }
          canvas.drawRoundRect(rect, corner, corner, bgPaint)
          canvas.drawRoundRect(rect, corner, corner, strokePaint)
        }
        LockTextStyle.OUTLINE_TAG -> {
          val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = baseColor
            alpha = 210
          }
          canvas.drawRoundRect(rect, corner, corner, strokePaint)
        }
        LockTextStyle.SOLID_BADGE -> {
          val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = baseColor
            alpha = 242
          }
          canvas.drawRoundRect(rect, corner, corner, bgPaint)
        }
      }

      val firstBaseline = ty - totalTextH / 2f - fm.ascent + (lineH - (fm.descent - fm.ascent)) / 2f
      lines.forEachIndexed { idx, line ->
        canvas.drawText(line, tx, firstBaseline + idx * lineH, textPaint)
      }

      canvas.restore()
    }
  }

  private fun loadTypeface(context: Context, clockFont: ClockFont): Typeface {
    val fontRes =
      when (clockFont) {
        ClockFont.OUTFIT -> R.font.outfit
        ClockFont.PLAYFAIR -> R.font.playfair_display
        ClockFont.SPACE_GROTESK -> R.font.space_grotesk
        ClockFont.JETBRAINS_MONO -> R.font.jetbrains_mono
        ClockFont.PLUS_JAKARTA -> R.font.plus_jakarta_sans
        ClockFont.BEBAS_NEUE -> R.font.bebas_neue
        ClockFont.PACIFICO -> R.font.pacifico
      }
    return ResourcesCompat.getFont(context, fontRes) ?: Typeface.DEFAULT_BOLD
  }

  private fun applyFastBlur(source: Bitmap, blurDp: Float): Bitmap {
    val factor = (blurDp / 24f).coerceIn(0.08f, 0.5f)
    val downScale = (1f - factor * 0.82f).coerceIn(0.12f, 0.7f)
    val smallW = (source.width * downScale).toInt().coerceAtLeast(32)
    val smallH = (source.height * downScale).toInt().coerceAtLeast(32)
    val small = Bitmap.createScaledBitmap(source, smallW, smallH, true)
    val up = Bitmap.createScaledBitmap(small, source.width, source.height, true)
    if (small !== up && !small.isRecycled) small.recycle()
    return up
  }

  private fun decodeSampledResource(
    context: Context,
    resId: Int,
    reqWidth: Int,
    reqHeight: Int,
  ): Bitmap? {
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeResource(context.resources, resId, opts)
    opts.inSampleSize = calculateInSampleSize(opts, reqWidth, reqHeight)
    opts.inJustDecodeBounds = false
    return BitmapFactory.decodeResource(context.resources, resId, opts)
  }

  private fun decodeSampledSource(
    context: Context,
    source: String,
    reqWidth: Int,
    reqHeight: Int,
  ): Bitmap? {
    val file = java.io.File(source)
    if (file.exists()) {
      val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
      BitmapFactory.decodeFile(file.absolutePath, opts)
      if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
      opts.inSampleSize = calculateInSampleSize(opts, reqWidth, reqHeight)
      opts.inJustDecodeBounds = false
      return BitmapFactory.decodeFile(file.absolutePath, opts)
    }

    val uri = runCatching { Uri.parse(source) }.getOrNull() ?: return null
    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, opts)
    }
    if (opts.outWidth <= 0 || opts.outHeight <= 0) return null
    opts.inSampleSize = calculateInSampleSize(opts, reqWidth, reqHeight)
    opts.inJustDecodeBounds = false
    return context.contentResolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, opts)
    }
  }

  private fun calculateInSampleSize(
    options: BitmapFactory.Options,
    reqWidth: Int,
    reqHeight: Int,
  ): Int {
    val (height, width) = options.outHeight to options.outWidth
    var inSampleSize = 1
    if (height > reqHeight || width > reqWidth) {
      val halfHeight = height / 2
      val halfWidth = width / 2
      while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
        inSampleSize *= 2
      }
    }
    return inSampleSize
  }
}
