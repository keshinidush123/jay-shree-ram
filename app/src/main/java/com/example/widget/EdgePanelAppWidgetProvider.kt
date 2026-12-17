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
import com.example.data.LockScreenRepository
import com.example.model.EdgePanelStyle
import com.example.model.EdgeSide
import com.example.model.LockScreenConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class EdgePanelAppWidgetProvider : AppWidgetProvider() {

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
      val ids = manager.getAppWidgetIds(ComponentName(appCtx, EdgePanelAppWidgetProvider::class.java))
      if (ids.isEmpty()) return
      CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        renderAndPush(appCtx, manager, ids)
      }
    }

    fun requestPinToHomeScreen(context: Context): Boolean {
      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
      val appCtx = context.applicationContext
      val manager = AppWidgetManager.getInstance(appCtx) ?: return false
      if (!manager.isRequestPinAppWidgetSupported) return false
      val provider = ComponentName(appCtx, EdgePanelAppWidgetProvider::class.java)
      return manager.requestPinAppWidget(provider, null, null)
    }

    private suspend fun renderAndPush(
      context: Context,
      appWidgetManager: AppWidgetManager,
      appWidgetIds: IntArray,
    ) {
      val repo = LockScreenRepository(context)
      val config = repo.activeConfigFlow.first()

      val smartIntent = createActionPendingIntent(context, 301, MainActivity.EDGE_ACTION_SMART_SELECT)
      val ocrPickIntent = createActionPendingIntent(context, 302, MainActivity.EDGE_ACTION_OCR_PICK)
      val studioIntent = createActionPendingIntent(context, 303, MainActivity.EDGE_ACTION_EDGE_STUDIO)

      appWidgetIds.forEach { widgetId ->
        val options = appWidgetManager.getAppWidgetOptions(widgetId)
        val minWidthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 88).coerceAtLeast(60)
        val minHeightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 240).coerceAtLeast(150)

        val widthPx = (minWidthDp * 2.5f).toInt().coerceIn(180, 420)
        val heightPx = (minHeightDp * 2.5f).toInt().coerceIn(380, 760)

        val bitmap = renderEdgeBitmap(context, config, widthPx, heightPx)
        val views = RemoteViews(context.packageName, R.layout.widget_edge_panel).apply {
          setImageViewBitmap(R.id.edge_widget_rendered_image, bitmap)
          setOnClickPendingIntent(R.id.edge_widget_hit_smart_select, smartIntent)
          setOnClickPendingIntent(R.id.edge_widget_hit_ocr_pick, ocrPickIntent)
          setOnClickPendingIntent(R.id.edge_widget_hit_studio, studioIntent)
        }
        appWidgetManager.updateAppWidget(widgetId, views)
      }
    }

    private fun createActionPendingIntent(
      context: Context,
      requestCode: Int,
      action: String,
    ): PendingIntent {
      val intent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(MainActivity.EXTRA_EDGE_ACTION, action)
      }
      return PendingIntent.getActivity(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    }

    private fun renderEdgeBitmap(
      context: Context,
      config: LockScreenConfig,
      widthPx: Int,
      heightPx: Int,
    ): Bitmap {
      val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)

      val primary = config.edgePrimaryColorHex.toInt()
      val secondary = config.edgeSecondaryColorHex.toInt()
      val alphaByte = (config.edgePanelOpacity.coerceIn(0.4f, 1.0f) * 255).toInt().coerceIn(90, 255)
      val corner = (config.edgePanelCornerRadiusDp * 1.9f).coerceIn(18f, 64f)

      val pad = 8f
      val rect = RectF(pad, pad, widthPx - pad, heightPx - pad)

      val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        when (config.edgePanelStyle) {
          EdgePanelStyle.FROSTED_GLASS -> {
            shader = LinearGradient(
              rect.left, rect.top, rect.right, rect.bottom,
              ColorUtils.setAlphaComponent(0xFF192238.toInt(), alphaByte),
              ColorUtils.setAlphaComponent(0xFF0F1524.toInt(), (alphaByte * 0.92f).toInt()),
              Shader.TileMode.CLAMP,
            )
          }
          EdgePanelStyle.AURORA_NEON -> {
            shader = LinearGradient(
              rect.left, rect.top, rect.right, rect.bottom,
              ColorUtils.setAlphaComponent(ColorUtils.blendARGB(0xFF101526.toInt(), primary, 0.25f), alphaByte),
              ColorUtils.setAlphaComponent(ColorUtils.blendARGB(0xFF121528.toInt(), secondary, 0.25f), alphaByte),
              Shader.TileMode.CLAMP,
            )
          }
          EdgePanelStyle.AMOLED_DARK -> {
            color = ColorUtils.setAlphaComponent(0xFF05070B.toInt(), alphaByte)
          }
          EdgePanelStyle.LIQUID_CHROME -> {
            shader = LinearGradient(
              rect.left, rect.top, rect.right, rect.bottom,
              ColorUtils.setAlphaComponent(0xFF283148.toInt(), alphaByte),
              ColorUtils.setAlphaComponent(0xFF141826.toInt(), alphaByte),
              Shader.TileMode.CLAMP,
            )
          }
          EdgePanelStyle.SOFT_PASTEL -> {
            shader = LinearGradient(
              rect.left, rect.top, rect.right, rect.bottom,
              ColorUtils.setAlphaComponent(0xFFF3F6FE.toInt(), alphaByte),
              ColorUtils.setAlphaComponent(0xFFE3ECFB.toInt(), alphaByte),
              Shader.TileMode.CLAMP,
            )
          }
          EdgePanelStyle.CYBER_GRID -> {
            color = ColorUtils.setAlphaComponent(0xFF070C17.toInt(), alphaByte)
          }
        }
      }
      canvas.drawRoundRect(rect, corner, corner, bgPaint)

      val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.2f
        shader = LinearGradient(
          rect.left, rect.top, rect.right, rect.bottom,
          ColorUtils.setAlphaComponent(primary, 225),
          ColorUtils.setAlphaComponent(secondary, 210),
          Shader.TileMode.CLAMP,
        )
      }
      canvas.drawRoundRect(rect, corner, corner, borderPaint)

      // Edge Side indicator handle bar
      val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
          0f, rect.centerY() - 36f, 0f, rect.centerY() + 36f,
          primary,
          secondary,
          Shader.TileMode.CLAMP,
        )
      }
      val handleX = if (config.edgeSide == EdgeSide.RIGHT) rect.right - 9f else rect.left + 4f
      val handleRect = RectF(handleX, rect.centerY() - 36f, handleX + 5f, rect.centerY() + 36f)
      canvas.drawRoundRect(handleRect, 4f, 4f, handlePaint)

      val isLightSurface = config.edgePanelStyle == EdgePanelStyle.SOFT_PASTEL
      val textColor = if (isLightSurface) 0xFF151E28.toInt() else Color.WHITE
      val typeface = ResourcesCompat.getFont(context, R.font.outfit) ?: Typeface.DEFAULT_BOLD

      val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textColor
        textAlign = Paint.Align.CENTER
        textSize = (widthPx * 0.11f).coerceIn(18f, 26f)
        this.typeface = Typeface.create(typeface, Typeface.BOLD)
      }
      val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = primary
        textAlign = Paint.Align.CENTER
        textSize = (widthPx * 0.16f).coerceIn(24f, 38f)
        this.typeface = Typeface.create(typeface, Typeface.BOLD)
      }

      val slots = listOf(
        Triple("SEL", "Smart Select", primary),
        Triple("TXT", "Text / Shot", secondary),
        Triple("⚙", "Customize", textColor),
      )

      val slotH = rect.height() / 3f
      slots.forEachIndexed { idx, (glyph, title, tint) ->
        val cy = rect.top + slotH * idx + slotH / 2f
        val pillR = (minOf(rect.width(), slotH) * 0.25f).coerceIn(24f, 42f)
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = ColorUtils.setAlphaComponent(tint, if (isLightSurface) 38 else 48)
        }
        val circleY = if (config.edgeShowLabels) cy - 12f else cy
        canvas.drawCircle(rect.centerX(), circleY, pillR, circlePaint)

        glyphPaint.color = tint
        val gFm = glyphPaint.fontMetrics
        canvas.drawText(
          glyph,
          rect.centerX(),
          circleY - (gFm.ascent + gFm.descent) / 2f,
          glyphPaint,
        )

        if (config.edgeShowLabels) {
          val lFm = labelPaint.fontMetrics
          canvas.drawText(
            title,
            rect.centerX(),
            circleY + pillR + 18f - lFm.ascent * 0.2f,
            labelPaint,
          )
        }
      }

      return bitmap
    }
  }
}
