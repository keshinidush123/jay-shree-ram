package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.example.model.LockScreenConfig
import com.example.model.WallpaperWakeAnimation
import com.example.wallpaper.LockScreenWallpaperApplier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

fun WallpaperWakeAnimation.usesPieceBitmapCanvas(): Boolean =
  this == WallpaperWakeAnimation.SHATTER_ASSEMBLE ||
    this == WallpaperWakeAnimation.SPIRAL_COIL ||
    this == WallpaperWakeAnimation.SERPENTINE_WAVE ||
    this == WallpaperWakeAnimation.HEX_HONEYCOMB

@Composable
fun rememberBackdropImageBitmap(config: LockScreenConfig): ImageBitmap? {
  val context = LocalContext.current
  var cachedBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

  LaunchedEffect(
    config.wallpaperKind,
    config.curatedWallpaperId,
    config.gradientWallpaperId,
    config.customPhotoUri,
  ) {
    val bmp = withContext(Dispatchers.IO) {
      runCatching {
        val raw = LockScreenWallpaperApplier.renderWallpaperBitmap(
          context = context,
          config = config.copy(
            backdropBlurDp = 0f,
            backdropDimAlpha = 0f,
            vignetteEnabled = false,
            tintColorHex = 0L,
          ),
          width = 540,
          height = 1140,
          includeClockAndQuote = false,
        )
        raw.asImageBitmap()
      }.getOrNull()
    }
    if (bmp != null) {
      cachedBitmap = bmp
    }
  }

  return cachedBitmap
}

@Composable
fun WakePieceBackdropCanvas(
  animation: WallpaperWakeAnimation,
  imageBitmap: ImageBitmap,
  progress: Float,
  alpha: Float,
  accentColor: Color,
  modifier: Modifier = Modifier,
) {
  val p = progress.coerceIn(0f, 1f)
  Canvas(modifier = modifier.fillMaxSize()) {
    when (animation) {
      WallpaperWakeAnimation.SHATTER_ASSEMBLE ->
        drawShatterPieces(imageBitmap, p, alpha, accentColor)
      WallpaperWakeAnimation.SPIRAL_COIL ->
        drawSpiralCoil(imageBitmap, p, alpha, accentColor)
      WallpaperWakeAnimation.SERPENTINE_WAVE ->
        drawSerpentineWave(imageBitmap, p, alpha, accentColor)
      WallpaperWakeAnimation.HEX_HONEYCOMB ->
        drawHexHoneycomb(imageBitmap, p, alpha, accentColor)
      else -> drawCroppedBackdrop(imageBitmap, alpha)
    }
  }
}

private fun DrawScope.drawCroppedBackdrop(
  image: ImageBitmap,
  alpha: Float,
) {
  val cw = size.width
  val ch = size.height
  val scale = maxOf(cw / image.width.toFloat(), ch / image.height.toFloat())
  val dstW = (image.width * scale).roundToInt()
  val dstH = (image.height * scale).roundToInt()
  val left = ((cw - dstW) / 2f).roundToInt()
  val top = ((ch - dstH) / 2f).roundToInt()
  drawImage(
    image = image,
    srcOffset = IntOffset.Zero,
    srcSize = IntSize(image.width, image.height),
    dstOffset = IntOffset(left, top),
    dstSize = IntSize(dstW, dstH),
    alpha = alpha.coerceIn(0f, 1f),
  )
}

private fun DrawScope.drawShatterPieces(
  image: ImageBitmap,
  p: Float,
  alpha: Float,
  accentColor: Color,
) {
  val cols = 4
  val rows = 6
  val cellW = size.width / cols
  val cellH = size.height / rows
  val cx = size.width / 2f
  val cy = size.height / 2f
  val inv = 1f - p
  val maxDim = maxOf(size.width, size.height)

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
              moveTo(x0, y0)
              lineTo(x1, y0)
              lineTo(x0, y1)
              close()
            } else {
              moveTo(x1, y0)
              lineTo(x1, y1)
              lineTo(x0, y1)
              close()
            }
          } else {
            if (tri == 0) {
              moveTo(x0, y0)
              lineTo(x1, y0)
              lineTo(x1, y1)
              close()
            } else {
              moveTo(x0, y0)
              lineTo(x1, y1)
              lineTo(x0, y1)
              close()
            }
          }
        }

        val shardCenterX = x0 + cellW * (if (tri == 0) 0.35f else 0.65f)
        val shardCenterY = y0 + cellH * (if (tri == 0) 0.35f else 0.65f)
        val dx = shardCenterX - cx
        val dy = shardCenterY - cy
        val dist = hypot(dx, dy).coerceAtLeast(1f)
        val seed = ((r * 7 + c * 13 + tri * 19) % 11) / 10f
        val scatter = inv * maxDim * (0.28f + seed * 0.36f)
        val tx = (dx / dist) * scatter + inv * (seed - 0.5f) * cellW * 0.7f
        val ty = (dy / dist) * scatter + inv * (0.5f - seed) * cellH * 0.7f
        val sign = if ((r + c + tri) % 2 == 0) 1f else -1f
        val rot = inv * sign * (24f + seed * 48f)
        val pieceScale = 0.52f + 0.48f * p

        withTransform({
          translate(left = tx, top = ty)
          rotate(degrees = rot, pivot = Offset(shardCenterX, shardCenterY))
          scale(scaleX = pieceScale, scaleY = pieceScale, pivot = Offset(shardCenterX, shardCenterY))
        }) {
          clipPath(triPath) {
            drawCroppedBackdrop(image, alpha)
          }
          if (p < 0.96f) {
            drawPath(
              path = triPath,
              color = accentColor.copy(alpha = 0.38f * inv),
              style = Stroke(width = 1.5f),
            )
          }
        }
      }
    }
  }
}

private fun DrawScope.drawSpiralCoil(
  image: ImageBitmap,
  p: Float,
  alpha: Float,
  accentColor: Color,
) {
  val cx = size.width / 2f
  val cy = size.height / 2f
  val maxR = hypot(cx, cy) * 1.06f
  val ringCount = 7
  val ringWidth = maxR / ringCount
  val inv = 1f - p

  withTransform({
    rotate(degrees = inv * -54f, pivot = Offset(cx, cy))
  }) {
    for (i in 0 until ringCount) {
      val ringDelay = (i.toFloat() / ringCount) * 0.42f
      val bandP = ((p - ringDelay) / (1f - ringDelay)).coerceIn(0f, 1f)
      if (bandP <= 0.005f) continue

      val rIn = (i * ringWidth - 1.5f).coerceAtLeast(0f)
      val rOut = (i + 1) * ringWidth + 2f
      val startDeg = -90f + i * 52f - (1f - bandP) * 180f
      val sweepDeg = (362f * bandP).coerceIn(1f, 362f)

      val bandPath = Path().apply {
        if (sweepDeg >= 360f) {
          addOval(Rect(center = Offset(cx, cy), radius = rOut))
        } else {
          val rectOut = Rect(center = Offset(cx, cy), radius = rOut)
          if (rIn <= 0.5f) {
            moveTo(cx, cy)
            arcTo(rectOut, startDeg, sweepDeg, false)
            close()
          } else {
            val rectIn = Rect(center = Offset(cx, cy), radius = rIn)
            arcTo(rectOut, startDeg, sweepDeg, true)
            arcTo(rectIn, startDeg + sweepDeg, -sweepDeg, false)
            close()
          }
        }
      }

      clipPath(bandPath) {
        drawCroppedBackdrop(image, alpha)
      }
      if (p < 0.95f) {
        drawPath(
          path = bandPath,
          color = accentColor.copy(alpha = 0.25f * inv),
          style = Stroke(width = 1.6f),
        )
      }
    }
  }
}

private fun DrawScope.drawSerpentineWave(
  image: ImageBitmap,
  p: Float,
  alpha: Float,
  accentColor: Color,
) {
  val bands = 9
  val bandH = size.height / bands
  val inv = 1f - p
  val waveAmp = bandH * 0.34f * inv
  val steps = 16

  for (b in 0 until bands) {
    val stagger = (b.toFloat() / bands) * 0.26f
    val bandP = ((p - stagger) / (1f - stagger)).coerceIn(0f, 1f)
    val bandInv = 1f - bandP
    val dir = if (b % 2 == 0) -1f else 1f
    val shiftX = dir * bandInv * size.width * 0.55f

    val topY = b * bandH - 1.5f
    val botY = (b + 1) * bandH + 1.5f

    val stripPath = Path().apply {
      moveTo(-4f, topY)
      for (s in 0..steps) {
        val frac = s.toFloat() / steps
        val x = -4f + (size.width + 8f) * frac
        val wave = if (b == 0) 0f else sin(frac * PI * 3.0 + b * 0.8).toFloat() * waveAmp
        lineTo(x, topY + wave)
      }
      for (s in steps downTo 0) {
        val frac = s.toFloat() / steps
        val x = -4f + (size.width + 8f) * frac
        val wave = if (b == bands - 1) 0f else sin(frac * PI * 3.0 + (b + 1) * 0.8).toFloat() * waveAmp
        lineTo(x, botY + wave)
      }
      close()
    }

    withTransform({
      translate(left = shiftX, top = 0f)
    }) {
      clipPath(stripPath) {
        drawCroppedBackdrop(image, alpha * (0.25f + 0.75f * bandP))
      }
      if (p < 0.96f) {
        drawPath(
          path = stripPath,
          color = accentColor.copy(alpha = 0.28f * bandInv),
          style = Stroke(width = 1.4f),
        )
      }
    }
  }
}

private fun DrawScope.drawHexHoneycomb(
  image: ImageBitmap,
  p: Float,
  alpha: Float,
  accentColor: Color,
) {
  val cols = 5
  val hexR = (size.width / (cols * 1.5f)) * 1.06f
  val hexH = sqrt(3f) * hexR
  val stepX = hexR * 1.5f
  val stepY = hexH
  val cxScreen = size.width / 2f
  val cyScreen = size.height / 2f
  val maxDist = hypot(cxScreen, cyScreen).coerceAtLeast(1f)

  val numCols = (size.width / stepX).toInt() + 2
  val numRows = (size.height / stepY).toInt() + 2

  for (col in -1..numCols) {
    val x = col * stepX
    val yOffset = if (col % 2 != 0) stepY * 0.5f else 0f
    for (row in -1..numRows) {
      val y = row * stepY + yOffset
      val distFrac = (hypot(x - cxScreen, y - cyScreen) / maxDist).coerceIn(0f, 1f)
      val cellP = ((p * 1.45f) - distFrac * 0.45f).coerceIn(0f, 1f)
      if (cellP <= 0.01f) continue

      val cellRadius = hexR * (0.15f + 0.92f * cellP)
      val hexPath = Path().apply {
        for (i in 0 until 6) {
          val angle = (i * 60.0) * PI / 180.0
          val px = x + (cellRadius * cos(angle)).toFloat()
          val py = y + (cellRadius * sin(angle)).toFloat()
          if (i == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
      }

      clipPath(hexPath) {
        drawCroppedBackdrop(image, alpha * (0.2f + 0.8f * cellP))
      }
      if (cellP < 0.96f) {
        drawPath(
          path = hexPath,
          color = accentColor.copy(alpha = 0.42f * (1f - cellP)),
          style = Stroke(width = 1.6f),
        )
      }
    }
  }
}

class StarRevealShape(
  private val progress: Float,
  private val points: Int = 8,
) : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val p = progress.coerceIn(0.02f, 1f)
    val cx = size.width / 2f
    val cy = size.height / 2f
    val maxR = hypot(cx, cy) * 1.48f
    val outerR = maxR * p
    val innerR = outerR * (0.42f + 0.58f * p * p)
    val rotOffset = (1f - p) * (PI / 2.0)

    val path = Path().apply {
      val totalVertices = points * 2
      for (i in 0 until totalVertices) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (i * PI / points) - (PI / 2.0) + rotOffset
        val vx = cx + (r * cos(angle)).toFloat()
        val vy = cy + (r * sin(angle)).toFloat()
        if (i == 0) moveTo(vx, vy) else lineTo(vx, vy)
      }
      close()
    }
    return Outline.Generic(path)
  }
}

class VortexPolygonRevealShape(private val progress: Float) : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val p = progress.coerceIn(0.03f, 1f)
    val cx = size.width / 2f
    val cy = size.height / 2f
    val maxR = hypot(cx, cy) * 1.15f
    val r = maxR * p
    val sides = 8
    val spinRad = (1f - p) * PI
    val path = Path().apply {
      for (i in 0 until sides) {
        val angle = (i * 2.0 * PI / sides) + spinRad
        val vx = cx + (r * cos(angle)).toFloat()
        val vy = cy + (r * sin(angle)).toFloat()
        if (i == 0) moveTo(vx, vy) else lineTo(vx, vy)
      }
      close()
    }
    return Outline.Generic(path)
  }
}
