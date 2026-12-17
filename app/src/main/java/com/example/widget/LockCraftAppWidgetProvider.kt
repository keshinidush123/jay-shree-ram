package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.ColorUtils
import com.example.MainActivity
import com.example.R
import com.example.data.DeviceBatteryInfo
import com.example.data.LockScreenRepository
import com.example.model.ClockFont
import com.example.model.LockCraftCatalog
import com.example.model.LockScreenConfig
import com.example.model.WidgetKind
import com.example.model.WidgetShape
import com.example.model.WidgetSurfaceStyle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class LockCraftAppWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    val pendingResult = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      try {
        renderAndPush(context.applicationContext, appWidgetManager, appWidgetIds)
      } finally {
        pendingResult.finish()
      }
    }
  }

  override fun onAppWidgetOptionsChanged(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int,
    newOptions: Bundle,
  ) {
    val pendingResult = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      try {
        renderAndPush(context.applicationContext, appWidgetManager, intArrayOf(appWidgetId))
      } finally {
        pendingResult.finish()
      }
    }
  }

  companion object {
    fun requestUpdateAll(context: Context) {
      val appCtx = context.applicationContext
      val manager = AppWidgetManager.getInstance(appCtx) ?: return
      val ids = manager.getAppWidgetIds(ComponentName(appCtx, LockCraftAppWidgetProvider::class.java))
      if (ids.isEmpty()) return
      CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        renderAndPush(appCtx, manager, ids)
      }
    }

    fun canPinWidget(context: Context): Boolean {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
      val manager = AppWidgetManager.getInstance(context.applicationContext) ?: return false
      return manager.isRequestPinAppWidgetSupported
    }

    fun requestPinToHomeScreen(context: Context): Boolean {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
      val appCtx = context.applicationContext
      val manager = AppWidgetManager.getInstance(appCtx) ?: return false
      if (!manager.isRequestPinAppWidgetSupported) return false
      val provider = ComponentName(appCtx, LockCraftAppWidgetProvider::class.java)
      return manager.requestPinAppWidget(provider, null, null)
    }

    private suspend fun renderAndPush(
      context: Context,
      appWidgetManager: AppWidgetManager,
      appWidgetIds: IntArray,
    ) {
      val repo = LockScreenRepository(context)
      val config = repo.activeConfigFlow.first()
      val battery = repo.readDeviceBattery()

      val launchIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
      val openPendingIntent = PendingIntent.getActivity(
        context,
        201,
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

      for (widgetId in appWidgetIds) {
        val options = appWidgetManager.getAppWidgetOptions(widgetId)
        val minW = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 260).coerceAtLeast(140)
        val minH = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 120).coerceAtLeast(80)
        // Keep bitmap well within Android RemoteViews memory cap
        val density = context.resources.displayMetrics.density.coerceIn(1.5f, 2.6f)
        val bmpW = (minW * density).toInt().coerceIn(360, 720)
        val bmpH = (minH * density).toInt().coerceIn(180, 420)

        val bitmap = renderWidgetBitmap(
          context = context,
          config = config,
          battery = battery,
          widthPx = bmpW,
          heightPx = bmpH,
        )

        val views = RemoteViews(context.packageName, R.layout.widget_lockcraft_custom).apply {
          setImageViewBitmap(R.id.widget_rendered_image, bitmap)
          setOnClickPendingIntent(R.id.widget_root, openPendingIntent)
        }
        appWidgetManager.updateAppWidget(widgetId, views)
      }
    }

    private fun renderWidgetBitmap(
      context: Context,
      config: LockScreenConfig,
      battery: DeviceBatteryInfo,
      widthPx: Int,
      heightPx: Int,
    ): Bitmap {
      val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)

      val w = widthPx.toFloat()
      val h = heightPx.toFloat()
      val inset = (widthPx * 0.025f).coerceIn(6f, 16f)
      val rect = RectF(inset, inset, w - inset, h - inset)

      val primaryColor = config.widgetPrimaryColorHex.toInt()
      val secondaryColor = config.widgetSecondaryColorHex.toInt()
      val textColor = config.widgetTextColorHex.toInt()
      val opacity = config.widgetOpacity.coerceIn(0.25f, 1.0f)

      val shapePath = buildWidgetShapePath(
        rect = rect,
        shape = config.widgetShape,
        customRadiusPx = (config.widgetCornerRadiusDp / 22f) * (rect.height() * 0.22f),
      )

      // Background surface fill
      val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
      }
      when (config.widgetStyle) {
        WidgetSurfaceStyle.FROSTED_GLASS -> {
          bgPaint.color = ColorUtils.setAlphaComponent(0xFF1A2238.toInt(), (opacity * 215).toInt())
        }
        WidgetSurfaceStyle.AMOLED_DARK -> {
          bgPaint.color = ColorUtils.setAlphaComponent(0xFF04060A.toInt(), (opacity * 250).toInt())
        }
        WidgetSurfaceStyle.AURORA_GRADIENT -> {
          val c1 = ColorUtils.blendARGB(0xFF10182E.toInt(), primaryColor, 0.42f)
          val c2 = ColorUtils.blendARGB(0xFF1B1438.toInt(), secondaryColor, 0.44f)
          bgPaint.shader = LinearGradient(
            rect.left,
            rect.top,
            rect.right,
            rect.bottom,
            ColorUtils.setAlphaComponent(c1, (opacity * 245).toInt()),
            ColorUtils.setAlphaComponent(c2, (opacity * 245).toInt()),
            Shader.TileMode.CLAMP,
          )
        }
        WidgetSurfaceStyle.NEON_CYBER -> {
          bgPaint.color = ColorUtils.setAlphaComponent(0xFF090E1C.toInt(), (opacity * 242).toInt())
        }
        WidgetSurfaceStyle.SOFT_PASTEL -> {
          bgPaint.shader = LinearGradient(
            rect.left,
            rect.top,
            rect.right,
            rect.bottom,
            ColorUtils.setAlphaComponent(0xFFF3F6FE.toInt(), (opacity * 246).toInt()),
            ColorUtils.setAlphaComponent(0xFFE5ECFA.toInt(), (opacity * 246).toInt()),
            Shader.TileMode.CLAMP,
          )
        }
        WidgetSurfaceStyle.MINIMAL_CLEAR -> {
          bgPaint.color = ColorUtils.setAlphaComponent(0xFF0D121D.toInt(), (opacity * 115).toInt())
        }
      }

      canvas.save()
      canvas.clipPath(shapePath)
      canvas.drawRect(rect, bgPaint)

      // Subtle glow orb decoration
      if (config.widgetStyle != WidgetSurfaceStyle.MINIMAL_CLEAR) {
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = ColorUtils.setAlphaComponent(primaryColor, 36)
        }
        canvas.drawCircle(rect.right - rect.width() * 0.12f, rect.top + rect.height() * 0.2f, rect.height() * 0.52f, glowPaint)
      }

      // Draw Widget Content inside padded area
      drawWidgetContent(
        context = context,
        canvas = canvas,
        rect = rect,
        config = config,
        battery = battery,
        primaryColor = primaryColor,
        secondaryColor = secondaryColor,
        rawTextColor = textColor,
      )
      canvas.restore()

      // Border stroke
      if (config.widgetBorderWidthDp > 0.05f) {
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          style = Paint.Style.STROKE
          strokeWidth = (config.widgetBorderWidthDp * 2.1f).coerceIn(1f, 8f)
          shader = LinearGradient(
            rect.left,
            rect.top,
            rect.right,
            rect.bottom,
            ColorUtils.setAlphaComponent(primaryColor, 230),
            ColorUtils.setAlphaComponent(secondaryColor, 210),
            Shader.TileMode.CLAMP,
          )
        }
        canvas.drawPath(shapePath, borderPaint)
      }

      return bitmap
    }

    private fun drawWidgetContent(
      context: Context,
      canvas: Canvas,
      rect: RectF,
      config: LockScreenConfig,
      battery: DeviceBatteryInfo,
      primaryColor: Int,
      secondaryColor: Int,
      rawTextColor: Int,
    ) {
      val effectiveTextColor =
        if (config.widgetStyle == WidgetSurfaceStyle.SOFT_PASTEL && rawTextColor == 0xFFF4F6FB.toInt()) {
          0xFF16202A.toInt()
        } else {
          rawTextColor
        }
      val mutedTextColor = ColorUtils.setAlphaComponent(effectiveTextColor, 185)
      val typeface = resolveTypeface(context, config.widgetFont)

      val padX = rect.width() * 0.08f
      val padY = rect.height() * 0.15f
      val contentLeft = rect.left + padX
      val contentRight = rect.right - padX
      val contentTop = rect.top + padY
      val contentBottom = rect.bottom - padY
      val contentW = (contentRight - contentLeft).coerceAtLeast(40f)
      val contentH = (contentBottom - contentTop).coerceAtLeast(40f)

      val now = Date()
      val timeStr = SimpleDateFormat(
        if (config.widgetIs24Hour) "HH:mm" else "h:mm a",
        Locale.getDefault(),
      ).format(now)
      val dateStr = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now)
      val cal = Calendar.getInstance()
      val dayFraction =
        ((cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)) / 1440f).coerceIn(0f, 1f)

      val headlineText: String
      val metricText: String
      val subText: String
      val badgeText: String
      val progressFraction: Float

      when (config.widgetKind) {
        WidgetKind.QUICK_STATS -> {
          headlineText = if (config.widgetShowTitle) config.widgetCustomTitle.ifBlank { "Dashboard" } else dateStr
          metricText = timeStr
          subText = "${battery.levelPercent}% Battery • ${config.widgetFocusMinutes}m Focus"
          badgeText = if (battery.isCharging) "CHG" else "LIVE"
          progressFraction = battery.levelPercent / 100f
        }
        WidgetKind.DIGITAL_CLOCK_DATE -> {
          headlineText = dateStr
          metricText = timeStr
          subText = config.widgetCustomSubtitle.ifBlank { "Every moment counts" }
          badgeText = if (config.widgetIs24Hour) "24H" else "NOW"
          progressFraction = dayFraction
        }
        WidgetKind.BATTERY_POWER -> {
          headlineText = if (config.widgetShowTitle) "Battery Health" else "Power"
          metricText = "${battery.levelPercent}%"
          subText = if (battery.isCharging) "Fast Charging Active" else "Device Power Normal"
          badgeText = if (battery.isCharging) "⚡" else "PWR"
          progressFraction = battery.levelPercent / 100f
        }
        WidgetKind.WEATHER_SKY -> {
          headlineText = if (config.widgetShowTitle) "Clear Sky" else "Weather"
          metricText = "27°C"
          subText = "Feels 28° • High 31° / Low 21°"
          badgeText = "SUN"
          progressFraction = 0.72f
        }
        WidgetKind.FOCUS_TIMER -> {
          headlineText = config.widgetCustomTitle.ifBlank { "Deep Focus" }
          metricText = "${config.widgetFocusMinutes}:00"
          subText = config.widgetCustomSubtitle.ifBlank { "Mindful uninterrupted session" }
          badgeText = "ZEN"
          progressFraction = (config.widgetFocusMinutes / 60f).coerceIn(0.15f, 1f)
        }
        WidgetKind.MUSIC_NOW -> {
          val track = LockCraftCatalog.nowBarTracks.first()
          headlineText = track.title
          metricText = "Now Playing"
          subText = track.artist
          badgeText = "♫"
          progressFraction = 0.42f
        }
        WidgetKind.CUSTOM_NOTE -> {
          headlineText = config.widgetCustomTitle.ifBlank { "Note" }
          metricText = config.widgetCustomSubtitle.ifBlank { "Stay focused, stay curious" }
          subText = dateStr
          badgeText = "★"
          progressFraction = 1f
        }
        WidgetKind.COUNTDOWN_DAY -> {
          headlineText = "Day Progress"
          metricText = "${(dayFraction * 100).toInt()}%"
          subText = config.widgetCustomSubtitle.ifBlank { dateStr }
          badgeText = "DAY"
          progressFraction = dayFraction
        }
      }

      val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = mutedTextColor
        textSize = (contentH * 0.16f).coerceIn(16f, 28f)
        this.typeface = Typeface.create(typeface, Typeface.BOLD)
      }
      val metricPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = effectiveTextColor
        val metricSize =
          if (config.widgetKind == WidgetKind.CUSTOM_NOTE || config.widgetKind == WidgetKind.MUSIC_NOW) {
            (contentH * 0.23f).coerceIn(20f, 36f)
          } else {
            (contentH * 0.34f).coerceIn(26f, 56f)
          }
        textSize = metricSize
        this.typeface = Typeface.create(typeface, Typeface.BOLD)
      }
      val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = mutedTextColor
        textSize = (contentH * 0.145f).coerceIn(14f, 24f)
        this.typeface = typeface
      }

      var cursorY = contentTop
      if (config.widgetShowTitle) {
        val headerFm = titlePaint.fontMetrics
        val textStartX =
          if (config.widgetShowIcon) {
            val pillR = (contentH * 0.14f).coerceIn(14f, 26f)
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color = ColorUtils.setAlphaComponent(primaryColor, 58)
            }
            canvas.drawCircle(contentLeft + pillR, cursorY + pillR, pillR, pillPaint)
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
              color = primaryColor
              textSize = pillR * 0.72f
              textAlign = Paint.Align.CENTER
              this.typeface = Typeface.create(typeface, Typeface.BOLD)
            }
            val bFm = badgePaint.fontMetrics
            canvas.drawText(
              badgeText,
              contentLeft + pillR,
              cursorY + pillR - (bFm.ascent + bFm.descent) / 2f,
              badgePaint,
            )
            contentLeft + pillR * 2f + 14f
          } else {
            contentLeft
          }

        canvas.drawText(
          headlineText.take(26),
          textStartX,
          cursorY - headerFm.ascent + 2f,
          titlePaint,
        )
        cursorY += (headerFm.descent - headerFm.ascent) + contentH * 0.08f
      }

      val metricFm = metricPaint.fontMetrics
      canvas.drawText(
        metricText.take(24),
        contentLeft,
        cursorY - metricFm.ascent,
        metricPaint,
      )
      cursorY += (metricFm.descent - metricFm.ascent) + contentH * 0.06f

      if (config.widgetShowSubtitle) {
        val subFm = subPaint.fontMetrics
        canvas.drawText(
          subText.take(38),
          contentLeft,
          cursorY - subFm.ascent,
          subPaint,
        )
      }

      if (config.widgetShowProgressBar) {
        val barH = (contentH * 0.09f).coerceIn(8f, 16f)
        val barTop = contentBottom - barH
        val barRect = RectF(contentLeft, barTop, contentRight, contentBottom)
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = ColorUtils.setAlphaComponent(effectiveTextColor, 42)
        }
        canvas.drawRoundRect(barRect, barH / 2f, barH / 2f, trackPaint)

        val fillW = (contentW * progressFraction.coerceIn(0.05f, 1f))
        val fillRect = RectF(contentLeft, barTop, contentLeft + fillW, contentBottom)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          shader = LinearGradient(
            fillRect.left,
            fillRect.top,
            fillRect.right,
            fillRect.bottom,
            primaryColor,
            secondaryColor,
            Shader.TileMode.CLAMP,
          )
        }
        canvas.drawRoundRect(fillRect, barH / 2f, barH / 2f, fillPaint)
      }
    }

    private fun buildWidgetShapePath(
      rect: RectF,
      shape: WidgetShape,
      customRadiusPx: Float,
    ): Path {
      val path = Path()
      val r = customRadiusPx.coerceIn(0f, rect.height() / 2f)
      when (shape) {
        WidgetShape.RECTANGLE -> path.addRect(rect, Path.Direction.CW)
        WidgetShape.SHARP_TECH -> {
          val techR = r.coerceAtMost(14f)
          path.addRoundRect(rect, techR, techR, Path.Direction.CW)
        }
        WidgetShape.SQUIRCLE -> path.addRoundRect(rect, r, r, Path.Direction.CW)
        WidgetShape.CAPSULE -> {
          val pillR = rect.height() / 2f
          path.addRoundRect(rect, pillR, pillR, Path.Direction.CW)
        }
        WidgetShape.NOTCH_CARD -> {
          val big = (r * 1.35f).coerceAtMost(rect.height() * 0.45f)
          val small = (r * 0.35f).coerceAtLeast(6f)
          path.addRoundRect(
            rect,
            floatArrayOf(big, big, small, small, big, big, small, small),
            Path.Direction.CW,
          )
        }
        WidgetShape.HEX_BEVEL -> {
          val cut = (rect.height() * 0.18f).coerceIn(10f, 36f)
          path.moveTo(rect.left + cut, rect.top)
          path.lineTo(rect.right - cut, rect.top)
          path.lineTo(rect.right, rect.top + cut)
          path.lineTo(rect.right, rect.bottom - cut)
          path.lineTo(rect.right - cut, rect.bottom)
          path.lineTo(rect.left + cut, rect.bottom)
          path.lineTo(rect.left, rect.bottom - cut)
          path.lineTo(rect.left, rect.top + cut)
          path.close()
        }
      }
      return path
    }

    private fun resolveTypeface(context: Context, font: ClockFont): Typeface {
      val fontRes = when (font) {
        ClockFont.OUTFIT -> R.font.outfit
        ClockFont.PLAYFAIR -> R.font.playfair_display
        ClockFont.SPACE_GROTESK -> R.font.space_grotesk
        ClockFont.JETBRAINS_MONO -> R.font.jetbrains_mono
        ClockFont.PLUS_JAKARTA -> R.font.plus_jakarta_sans
        ClockFont.BEBAS_NEUE -> R.font.bebas_neue
        ClockFont.PACIFICO -> R.font.pacifico
      }
      return runCatching { ResourcesCompat.getFont(context, fontRes) }.getOrNull() ?: Typeface.DEFAULT
    }
  }
}
