package com.example.wallpaper

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import com.example.data.LockScreenRepository
import com.example.model.LockScreenConfig
import com.example.model.WakeEasingStyle
import com.example.model.WakeFlashEffect
import com.example.model.WallpaperWakeAnimation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

class LockCraftLiveWallpaperService : WallpaperService() {

  override fun onCreateEngine(): Engine = LockCraftWallpaperEngine()

  inner class LockCraftWallpaperEngine : Engine() {
    private val handler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
    private val repository = LockScreenRepository(applicationContext)
    private val smoothInterpolator = DecelerateInterpolator(2.2f)
    private val snappyInterpolator = DecelerateInterpolator(3.4f)
    private val cinematicInterpolator = DecelerateInterpolator(1.3f)
    private val bouncyInterpolator = OvershootInterpolator(1.35f)

    private var config: LockScreenConfig = LockScreenConfig()
    private var baseBitmap: Bitmap? = null
    private var blurredBitmap: Bitmap? = null
    private var surfaceW = 0
    private var surfaceH = 0
    private var isVisibleNow = false
    private var wakeStartUptimeMs = SystemClock.uptimeMillis()

    private val drawRunnable = Runnable { drawFrame() }

    override fun onCreate(surfaceHolder: SurfaceHolder?) {
      super.onCreate(surfaceHolder)
      serviceScope.launch {
        repository.activeConfigFlow.collectLatest { latest ->
          config = latest
          rebuildBitmaps()
          if (isVisibleNow) {
            wakeStartUptimeMs = SystemClock.uptimeMillis()
            scheduleNextFrame(0L)
          }
        }
      }
    }

    override fun onSurfaceChanged(
      holder: SurfaceHolder?,
      format: Int,
      width: Int,
      height: Int,
    ) {
      super.onSurfaceChanged(holder, format, width, height)
      surfaceW = width
      surfaceH = height
      serviceScope.launch {
        rebuildBitmaps()
        if (isVisibleNow) {
          wakeStartUptimeMs = SystemClock.uptimeMillis()
          scheduleNextFrame(0L)
        }
      }
    }

    override fun onVisibilityChanged(visible: Boolean) {
      super.onVisibilityChanged(visible)
      isVisibleNow = visible
      handler.removeCallbacks(drawRunnable)
      if (visible) {
        wakeStartUptimeMs = SystemClock.uptimeMillis()
        scheduleNextFrame(0L)
      }
    }

    override fun onDestroy() {
      handler.removeCallbacks(drawRunnable)
      serviceScope.cancel()
      recycleBitmaps()
      super.onDestroy()
    }

    private suspend fun rebuildBitmaps() {
      val w = surfaceW.coerceAtLeast(1)
      val h = surfaceH.coerceAtLeast(1)
      if (surfaceW <= 0 || surfaceH <= 0) return

      val (sharp, soft) = withContext(Dispatchers.IO) {
        val rendered = LockScreenWallpaperApplier.renderWallpaperBitmap(
          context = applicationContext,
          config = config,
          width = w.coerceAtMost(1280),
          height = h.coerceAtMost(2600),
          includeClockAndQuote = false,
        )
        val tinyW = (rendered.width * 0.08f).toInt().coerceAtLeast(24)
        val tinyH = (rendered.height * 0.08f).toInt().coerceAtLeast(24)
        val small = Bitmap.createScaledBitmap(rendered, tinyW, tinyH, true)
        val blurred = Bitmap.createScaledBitmap(small, rendered.width, rendered.height, true)
        if (small !== blurred && !small.isRecycled) small.recycle()
        rendered to blurred
      }

      recycleBitmaps()
      baseBitmap = sharp
      blurredBitmap = soft
    }

    private fun recycleBitmaps() {
      baseBitmap?.let { if (!it.isRecycled) it.recycle() }
      blurredBitmap?.let { if (!it.isRecycled) it.recycle() }
      baseBitmap = null
      blurredBitmap = null
    }

    private fun scheduleNextFrame(delayMs: Long) {
      handler.removeCallbacks(drawRunnable)
      if (isVisibleNow) {
        handler.postDelayed(drawRunnable, delayMs)
      }
    }

    private fun drawFrame() {
      val holder = surfaceHolder ?: return
      val bmp = baseBitmap ?: return
      if (bmp.isRecycled) return

      val rawElapsed = (SystemClock.uptimeMillis() - wakeStartUptimeMs).coerceAtLeast(0L)
      val startDelay = config.wakeStartDelayMs.toLong().coerceAtLeast(0L)
      val activeElapsed = (rawElapsed - startDelay).coerceAtLeast(0L)
      val duration = config.wakeAnimDurationMs.toFloat().coerceAtLeast(250f)
      val rawFraction =
        if (rawElapsed < startDelay) 0f
        else (activeElapsed / duration).coerceIn(0f, 1f)
      val eased = when (config.wakeEasingStyle) {
        WakeEasingStyle.SMOOTH -> smoothInterpolator.getInterpolation(rawFraction)
        WakeEasingStyle.BOUNCY -> bouncyInterpolator.getInterpolation(rawFraction)
        WakeEasingStyle.SNAPPY -> snappyInterpolator.getInterpolation(rawFraction)
        WakeEasingStyle.CINEMATIC -> cinematicInterpolator.getInterpolation(rawFraction)
      }

      var canvas: Canvas? = null
      try {
        canvas = holder.lockCanvas()
        if (canvas != null) {
          renderAnimatedFrame(canvas, bmp, blurredBitmap, eased, rawFraction, activeElapsed)
        }
      } finally {
        if (canvas != null) {
          runCatching { holder.unlockCanvasAndPost(canvas) }
        }
      }

      if (isVisibleNow) {
        val hasAnyMotion =
          config.wakeAnimation != WallpaperWakeAnimation.NONE ||
            config.wakeFlashEffect != WakeFlashEffect.NONE
        when {
          config.wakeAnimation == WallpaperWakeAnimation.AMBIENT_BREATHE -> scheduleNextFrame(16L)
          rawFraction < 1f && hasAnyMotion -> scheduleNextFrame(16L)
        }
      }
    }

    private fun renderAnimatedFrame(
      canvas: Canvas,
      sharp: Bitmap,
      blurred: Bitmap?,
      rawEased: Float,
      rawFraction: Float,
      elapsedMs: Long,
    ) {
      val cw = canvas.width.toFloat()
      val ch = canvas.height.toFloat()
      val p = rawEased.coerceIn(0f, 1f)
      val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
      canvas.drawColor(Color.BLACK)

      val wakeAlpha =
        if (config.wakeAnimation == WallpaperWakeAnimation.NONE ||
          config.wakeAnimation == WallpaperWakeAnimation.AMBIENT_BREATHE
        ) {
          255
        } else if (config.wakeFromBlack) {
          (255 * p).toInt().coerceIn(0, 255)
        } else {
          (75 + 180 * p).toInt().coerceIn(0, 255)
        }

      val flashBase = config.wakeFlashColorHex.toInt()
      when (config.wakeAnimation) {
        WallpaperWakeAnimation.NONE -> {
          drawScaledToCanvas(canvas, sharp, cw, ch, 1f, 0f, paint)
        }
        WallpaperWakeAnimation.SHATTER_ASSEMBLE -> {
          if (p >= 0.995f) {
            drawScaledToCanvas(canvas, sharp, cw, ch, 1f, 0f, paint)
          } else {
            drawShatterPiecesCanvas(canvas, sharp, cw, ch, p, wakeAlpha, flashBase)
          }
        }
        WallpaperWakeAnimation.SPIRAL_COIL -> {
          if (p >= 0.995f) {
            drawScaledToCanvas(canvas, sharp, cw, ch, 1f, 0f, paint)
          } else {
            drawSpiralCoilCanvas(canvas, sharp, cw, ch, p, wakeAlpha, flashBase)
          }
        }
        WallpaperWakeAnimation.ROTATE_VORTEX -> {
          if (p >= 0.995f) {
            drawScaledToCanvas(canvas, sharp, cw, ch, 1f, 0f, paint)
          } else {
            drawRotateVortexCanvas(canvas, sharp, cw, ch, p, rawEased, wakeAlpha)
          }
        }
        WallpaperWakeAnimation.SERPENTINE_WAVE -> {
          if (p >= 0.995f) {
            drawScaledToCanvas(canvas, sharp, cw, ch, 1f, 0f, paint)
          } else {
            drawSerpentineCanvas(canvas, sharp, cw, ch, p, wakeAlpha, flashBase)
          }
        }
        WallpaperWakeAnimation.HEX_HONEYCOMB -> {
          if (p >= 0.995f) {
            drawScaledToCanvas(canvas, sharp, cw, ch, 1f, 0f, paint)
          } else {
            drawHexHoneycombCanvas(canvas, sharp, cw, ch, p, wakeAlpha, flashBase)
          }
        }
        WallpaperWakeAnimation.STAR_BLOOM -> {
          if (p >= 0.995f) {
            drawScaledToCanvas(canvas, sharp, cw, ch, 1f, 0f, paint)
          } else {
            drawStarBloomCanvas(canvas, sharp, cw, ch, p, wakeAlpha)
          }
        }
        WallpaperWakeAnimation.ZOOM_REVEAL -> {
          val scale = (1.20f - (0.20f * rawEased)).coerceAtLeast(0.95f)
          paint.alpha = wakeAlpha
          drawScaledToCanvas(canvas, sharp, cw, ch, scale, 0f, paint)
        }
        WallpaperWakeAnimation.IRIS_BLOOM -> {
          val maxRadius = hypot(cw / 2f, ch / 2f) * 1.08f
          val radius = maxRadius * p.coerceAtLeast(0.04f)
          canvas.save()
          val clipPath = Path().apply {
            addCircle(cw / 2f, ch * 0.56f, radius, Path.Direction.CW)
          }
          canvas.clipPath(clipPath)
          paint.alpha = wakeAlpha
          drawScaledToCanvas(canvas, sharp, cw, ch, 1.08f - 0.08f * p, 0f, paint)
          canvas.restore()
        }
        WallpaperWakeAnimation.CURTAIN_RISE -> {
          val offsetY = (1f - p) * ch * 0.10f
          paint.alpha = wakeAlpha
          drawScaledToCanvas(canvas, sharp, cw, ch, 1.10f - 0.10f * p, offsetY, paint)
        }
        WallpaperWakeAnimation.BLUR_SHARPEN -> {
          if (blurred != null && !blurred.isRecycled && p < 0.99f) {
            paint.alpha = if (config.wakeFromBlack) wakeAlpha else 255
            drawScaledToCanvas(canvas, blurred, cw, ch, 1.06f - 0.06f * p, 0f, paint)
          }
          paint.alpha = (255 * p).toInt().coerceIn(0, 255)
          drawScaledToCanvas(canvas, sharp, cw, ch, 1.06f - 0.06f * p, 0f, paint)
        }
        WallpaperWakeAnimation.AMBIENT_BREATHE -> {
          val wave = ((sin(elapsedMs / 1800.0) + 1.0) / 2.0).toFloat()
          val scale = 1.02f + 0.05f * wave
          paint.alpha = 255
          drawScaledToCanvas(canvas, sharp, cw, ch, scale, 0f, paint)
        }
        WallpaperWakeAnimation.SHUTTER_SPLIT -> {
          val halfW = (cw / 2f) * p.coerceAtLeast(0.03f)
          canvas.save()
          canvas.clipRect(cw / 2f - halfW, 0f, cw / 2f + halfW, ch)
          paint.alpha = wakeAlpha
          drawScaledToCanvas(canvas, sharp, cw, ch, 1.08f - 0.08f * p, 0f, paint)
          canvas.restore()
        }
        WallpaperWakeAnimation.TILT_DROPS -> {
          val scale = (1.16f - 0.16f * rawEased).coerceAtLeast(0.95f)
          val offsetY = -(1f - p) * ch * 0.04f
          paint.alpha = wakeAlpha
          drawScaledToCanvas(canvas, sharp, cw, ch, scale, offsetY, paint)
        }
        WallpaperWakeAnimation.RADIANT_BURST -> {
          val scale = (1.14f - 0.14f * rawEased).coerceAtLeast(0.95f)
          paint.alpha = wakeAlpha
          drawScaledToCanvas(canvas, sharp, cw, ch, scale, 0f, paint)
        }
        WallpaperWakeAnimation.RIPPLE_WAVE -> {
          paint.alpha = wakeAlpha
          drawScaledToCanvas(canvas, sharp, cw, ch, 1.08f - 0.08f * p, 0f, paint)
        }
      }

      if (rawFraction < 0.995f) {
        val flashBase = config.wakeFlashColorHex.toInt()
        val pulse = sin(p * PI).toFloat().coerceIn(0f, 1f)
        val effectPaint = Paint(Paint.ANTI_ALIAS_FLAG)

        if (config.wakeAnimation == WallpaperWakeAnimation.RADIANT_BURST) {
          val r = maxOf(cw, ch) * (0.2f + 0.75f * p)
          val c0 = withAlpha(flashBase, (0.42f * pulse))
          val c1 = withAlpha(flashBase, (0.14f * pulse))
          effectPaint.shader = RadialGradient(
            cw * 0.5f,
            ch * 0.42f,
            r.coerceAtLeast(8f),
            intArrayOf(c0, c1, Color.TRANSPARENT),
            null,
            Shader.TileMode.CLAMP,
          )
          canvas.drawRect(0f, 0f, cw, ch, effectPaint)
          effectPaint.shader = null
        }

        if (config.wakeAnimation == WallpaperWakeAnimation.RIPPLE_WAVE) {
          effectPaint.style = Paint.Style.STROKE
          effectPaint.color = withAlpha(flashBase, 0.36f * (1f - p))
          effectPaint.strokeWidth = 36f * (1f - p * 0.6f)
          canvas.drawCircle(cw / 2f, ch * 0.48f, (maxOf(cw, ch) * 0.75f * p).coerceAtLeast(4f), effectPaint)
        }

        when (config.wakeFlashEffect) {
          WakeFlashEffect.NONE -> Unit
          WakeFlashEffect.CENTER_HALO -> {
            val r = cw * (0.45f + 0.35f * p)
            effectPaint.style = Paint.Style.FILL
            effectPaint.shader = RadialGradient(
              cw * config.clockPosX,
              ch * config.clockPosY,
              r.coerceAtLeast(8f),
              intArrayOf(withAlpha(flashBase, 0.45f * pulse), Color.TRANSPARENT),
              null,
              Shader.TileMode.CLAMP,
            )
            canvas.drawRect(0f, 0f, cw, ch, effectPaint)
          }
          WakeFlashEffect.EDGE_GLOW -> {
            effectPaint.style = Paint.Style.STROKE
            effectPaint.color = withAlpha(flashBase, 0.65f * pulse)
            effectPaint.strokeWidth = 42f * (1f - p * 0.45f)
            canvas.drawRect(0f, 0f, cw, ch, effectPaint)
          }
          WakeFlashEffect.TOP_SHIMMER -> {
            val sx = cw * (-0.5f + 1.8f * p)
            val sy = ch * (-0.2f + 1.2f * p)
            effectPaint.style = Paint.Style.FILL
            effectPaint.shader = LinearGradient(
              sx,
              sy,
              sx + cw * 0.45f,
              sy + ch * 0.35f,
              intArrayOf(
                Color.TRANSPARENT,
                withAlpha(flashBase, 0.34f * pulse),
                withAlpha(Color.WHITE, 0.26f * pulse),
                Color.TRANSPARENT,
              ),
              null,
              Shader.TileMode.CLAMP,
            )
            canvas.drawRect(0f, 0f, cw, ch, effectPaint)
          }
          WakeFlashEffect.RAINBOW_BORDER -> {
            effectPaint.style = Paint.Style.STROKE
            effectPaint.strokeWidth = 38f
            effectPaint.shader = SweepGradient(
              cw / 2f,
              ch / 2f,
              intArrayOf(
                withAlpha(0xFF56E0E0.toInt(), 0.72f * pulse),
                withAlpha(0xFFB79CFF.toInt(), 0.72f * pulse),
                withAlpha(0xFFFF8E72.toInt(), 0.72f * pulse),
                withAlpha(0xFFFFD180.toInt(), 0.72f * pulse),
                withAlpha(0xFF56E0E0.toInt(), 0.72f * pulse),
              ),
              null,
            )
            canvas.drawRect(0f, 0f, cw, ch, effectPaint)
          }
        }
      }
    }

    private fun withAlpha(colorInt: Int, alphaFraction: Float): Int {
      val a = (alphaFraction.coerceIn(0f, 1f) * 255).toInt()
      return (colorInt and 0x00FFFFFF) or (a shl 24)
    }

    private fun drawShatterPiecesCanvas(
      canvas: Canvas,
      bitmap: Bitmap,
      cw: Float,
      ch: Float,
      p: Float,
      wakeAlpha: Int,
      flashBase: Int,
    ) {
      val cols = 4
      val rows = 6
      val cellW = cw / cols
      val cellH = ch / rows
      val cx = cw / 2f
      val cy = ch / 2f
      val inv = 1f - p
      val maxDim = maxOf(cw, ch)
      val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = wakeAlpha }
      val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = withAlpha(flashBase, 0.38f * inv)
      }

      for (r in 0 until rows) {
        for (c in 0 until cols) {
          val x0 = c * cellW
          val y0 = r * cellH
          val x1 = x0 + cellW
          val y1 = y0 + cellH
          val flipDiag = (r + c) % 2 == 0

          for (tri in 0..1) {
            val triPath = Path().apply {
              if (flipDiag) {
                if (tri == 0) {
                  moveTo(x0, y0); lineTo(x1, y0); lineTo(x0, y1); close()
                } else {
                  moveTo(x1, y0); lineTo(x1, y1); lineTo(x0, y1); close()
                }
              } else {
                if (tri == 0) {
                  moveTo(x0, y0); lineTo(x1, y0); lineTo(x1, y1); close()
                } else {
                  moveTo(x0, y0); lineTo(x1, y1); lineTo(x0, y1); close()
                }
              }
            }
            val scx = x0 + cellW * (if (tri == 0) 0.35f else 0.65f)
            val scy = y0 + cellH * (if (tri == 0) 0.35f else 0.65f)
            val dx = scx - cx
            val dy = scy - cy
            val dist = hypot(dx, dy).coerceAtLeast(1f)
            val seed = ((r * 7 + c * 13 + tri * 19) % 11) / 10f
            val scatter = inv * maxDim * (0.28f + seed * 0.36f)
            val tx = (dx / dist) * scatter + inv * (seed - 0.5f) * cellW * 0.7f
            val ty = (dy / dist) * scatter + inv * (0.5f - seed) * cellH * 0.7f
            val sign = if ((r + c + tri) % 2 == 0) 1f else -1f
            val rot = inv * sign * (24f + seed * 48f)
            val pieceScale = 0.52f + 0.48f * p

            canvas.save()
            canvas.translate(tx, ty)
            canvas.rotate(rot, scx, scy)
            canvas.scale(pieceScale, pieceScale, scx, scy)
            canvas.clipPath(triPath)
            drawScaledToCanvas(canvas, bitmap, cw, ch, 1f, 0f, bmpPaint)
            if (p < 0.96f) canvas.drawPath(triPath, strokePaint)
            canvas.restore()
          }
        }
      }
    }

    private fun drawSpiralCoilCanvas(
      canvas: Canvas,
      bitmap: Bitmap,
      cw: Float,
      ch: Float,
      p: Float,
      wakeAlpha: Int,
      flashBase: Int,
    ) {
      val cx = cw / 2f
      val cy = ch / 2f
      val maxR = hypot(cx, cy) * 1.06f
      val ringCount = 7
      val ringWidth = maxR / ringCount
      val inv = 1f - p
      val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = wakeAlpha }
      val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = withAlpha(flashBase, 0.25f * inv)
      }

      canvas.save()
      canvas.rotate(inv * -54f, cx, cy)
      for (i in 0 until ringCount) {
        val ringDelay = (i.toFloat() / ringCount) * 0.42f
        val bandP = ((p - ringDelay) / (1f - ringDelay)).coerceIn(0f, 1f)
        if (bandP <= 0.005f) continue

        val rIn = (i * ringWidth - 2f).coerceAtLeast(0f)
        val rOut = (i + 1) * ringWidth + 2f
        val startDeg = -90f + i * 52f - (1f - bandP) * 180f
        val sweepDeg = (362f * bandP).coerceIn(1f, 362f)

        val bandPath = Path().apply {
          if (sweepDeg >= 360f) {
            addCircle(cx, cy, rOut, Path.Direction.CW)
          } else {
            val rectOut = android.graphics.RectF(cx - rOut, cy - rOut, cx + rOut, cy + rOut)
            if (rIn <= 0.5f) {
              moveTo(cx, cy)
              arcTo(rectOut, startDeg, sweepDeg, false)
              close()
            } else {
              val rectIn = android.graphics.RectF(cx - rIn, cy - rIn, cx + rIn, cy + rIn)
              arcTo(rectOut, startDeg, sweepDeg, true)
              arcTo(rectIn, startDeg + sweepDeg, -sweepDeg, false)
              close()
            }
          }
        }

        canvas.save()
        canvas.clipPath(bandPath)
        drawScaledToCanvas(canvas, bitmap, cw, ch, 1f, 0f, bmpPaint)
        if (p < 0.95f) canvas.drawPath(bandPath, strokePaint)
        canvas.restore()
      }
      canvas.restore()
    }

    private fun drawRotateVortexCanvas(
      canvas: Canvas,
      bitmap: Bitmap,
      cw: Float,
      ch: Float,
      p: Float,
      rawEased: Float,
      wakeAlpha: Int,
    ) {
      val cx = cw / 2f
      val cy = ch / 2f
      val maxR = hypot(cx, cy) * 1.15f
      val r = maxR * p.coerceIn(0.05f, 1f)
      val sides = 8
      val spinRad = (1f - p) * PI
      val clipPath = Path().apply {
        for (i in 0 until sides) {
          val angle = (i * 2.0 * PI / sides) + spinRad
          val vx = cx + (r * cos(angle)).toFloat()
          val vy = cy + (r * sin(angle)).toFloat()
          if (i == 0) moveTo(vx, vy) else lineTo(vx, vy)
        }
        close()
      }
      val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = wakeAlpha }
      val scale = (0.28f + 0.72f * rawEased).coerceIn(0.25f, 1.12f)
      canvas.save()
      canvas.clipPath(clipPath)
      canvas.rotate((1f - p) * -180f, cx, cy)
      drawScaledToCanvas(canvas, bitmap, cw, ch, scale, 0f, bmpPaint)
      canvas.restore()
    }

    private fun drawSerpentineCanvas(
      canvas: Canvas,
      bitmap: Bitmap,
      cw: Float,
      ch: Float,
      p: Float,
      wakeAlpha: Int,
      flashBase: Int,
    ) {
      val bands = 9
      val bandH = ch / bands
      val inv = 1f - p
      val waveAmp = bandH * 0.34f * inv
      val steps = 16
      val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
      val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
      }

      for (b in 0 until bands) {
        val stagger = (b.toFloat() / bands) * 0.26f
        val bandP = ((p - stagger) / (1f - stagger)).coerceIn(0f, 1f)
        val bandInv = 1f - bandP
        val dir = if (b % 2 == 0) -1f else 1f
        val shiftX = dir * bandInv * cw * 0.55f
        val topY = b * bandH - 2f
        val botY = (b + 1) * bandH + 2f

        val stripPath = Path().apply {
          moveTo(-4f, topY)
          for (s in 0..steps) {
            val frac = s.toFloat() / steps
            val x = -4f + (cw + 8f) * frac
            val wave = if (b == 0) 0f else sin(frac * PI * 3.0 + b * 0.8).toFloat() * waveAmp
            lineTo(x, topY + wave)
          }
          for (s in steps downTo 0) {
            val frac = s.toFloat() / steps
            val x = -4f + (cw + 8f) * frac
            val wave = if (b == bands - 1) 0f else sin(frac * PI * 3.0 + (b + 1) * 0.8).toFloat() * waveAmp
            lineTo(x, botY + wave)
          }
          close()
        }

        bmpPaint.alpha = (wakeAlpha * (0.25f + 0.75f * bandP)).toInt().coerceIn(0, 255)
        canvas.save()
        canvas.translate(shiftX, 0f)
        canvas.clipPath(stripPath)
        drawScaledToCanvas(canvas, bitmap, cw, ch, 1f, 0f, bmpPaint)
        if (p < 0.96f) {
          strokePaint.color = withAlpha(flashBase, 0.28f * bandInv)
          canvas.drawPath(stripPath, strokePaint)
        }
        canvas.restore()
      }
    }

    private fun drawHexHoneycombCanvas(
      canvas: Canvas,
      bitmap: Bitmap,
      cw: Float,
      ch: Float,
      p: Float,
      wakeAlpha: Int,
      flashBase: Int,
    ) {
      val cols = 5
      val hexR = (cw / (cols * 1.5f)) * 1.06f
      val hexH = sqrt(3f) * hexR
      val stepX = hexR * 1.5f
      val stepY = hexH
      val cxScreen = cw / 2f
      val cyScreen = ch / 2f
      val maxDist = hypot(cxScreen, cyScreen).coerceAtLeast(1f)
      val numCols = (cw / stepX).toInt() + 2
      val numRows = (ch / stepY).toInt() + 2
      val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
      val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
      }

      for (col in -1..numCols) {
        val x = col * stepX
        val yOffset = if (col % 2 != 0) stepY * 0.5f else 0f
        for (row in -1..numRows) {
          val y = row * stepY + yOffset
          val distFrac = (hypot(x - cxScreen, y - cyScreen) / maxDist).coerceIn(0f, 1f)
          val cellP = ((p * 1.45f) - distFrac * 0.45f).coerceIn(0f, 1f)
          if (cellP <= 0.01f) continue

          val cellR = hexR * (0.15f + 0.92f * cellP)
          val hexPath = Path().apply {
            for (i in 0 until 6) {
              val angle = (i * 60.0) * PI / 180.0
              val px = x + (cellR * cos(angle)).toFloat()
              val py = y + (cellR * sin(angle)).toFloat()
              if (i == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
          }
          bmpPaint.alpha = (wakeAlpha * (0.2f + 0.8f * cellP)).toInt().coerceIn(0, 255)
          canvas.save()
          canvas.clipPath(hexPath)
          drawScaledToCanvas(canvas, bitmap, cw, ch, 1f, 0f, bmpPaint)
          if (cellP < 0.96f) {
            strokePaint.color = withAlpha(flashBase, 0.42f * (1f - cellP))
            canvas.drawPath(hexPath, strokePaint)
          }
          canvas.restore()
        }
      }
    }

    private fun drawStarBloomCanvas(
      canvas: Canvas,
      bitmap: Bitmap,
      cw: Float,
      ch: Float,
      p: Float,
      wakeAlpha: Int,
    ) {
      val cx = cw / 2f
      val cy = ch / 2f
      val safeP = p.coerceIn(0.04f, 1f)
      val maxR = hypot(cx, cy) * 1.48f
      val outerR = maxR * safeP
      val innerR = outerR * (0.42f + 0.58f * safeP * safeP)
      val rotOffset = (1f - safeP) * (PI / 2.0)
      val points = 8
      val starPath = Path().apply {
        for (i in 0 until points * 2) {
          val r = if (i % 2 == 0) outerR else innerR
          val angle = (i * PI / points) - (PI / 2.0) + rotOffset
          val vx = cx + (r * cos(angle)).toFloat()
          val vy = cy + (r * sin(angle)).toFloat()
          if (i == 0) moveTo(vx, vy) else lineTo(vx, vy)
        }
        close()
      }
      val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { alpha = wakeAlpha }
      canvas.save()
      canvas.clipPath(starPath)
      drawScaledToCanvas(canvas, bitmap, cw, ch, 1.10f - 0.10f * safeP, 0f, bmpPaint)
      canvas.restore()
    }

    private fun drawScaledToCanvas(
      canvas: Canvas,
      bitmap: Bitmap,
      cw: Float,
      ch: Float,
      extraScale: Float,
      offsetY: Float,
      paint: Paint,
    ) {
      val baseScale = maxOf(cw / bitmap.width, ch / bitmap.height) * extraScale
      val drawW = bitmap.width * baseScale
      val drawH = bitmap.height * baseScale
      val left = (cw - drawW) / 2f
      val top = (ch - drawH) / 2f + offsetY
      val dest = android.graphics.RectF(left, top, left + drawW, top + drawH)
      canvas.drawBitmap(bitmap, null, dest, paint)
    }
  }
}
