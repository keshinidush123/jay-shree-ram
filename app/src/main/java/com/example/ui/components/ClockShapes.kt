package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.model.ClockFrameShape
import com.example.model.ClockFrameStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

val HexagonShape: Shape = object : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val path = Path()
    val cx = size.width / 2f
    val cy = size.height / 2f
    val rx = size.width / 2f
    val ry = size.height / 2f
    for (i in 0 until 6) {
      val angle = (PI / 3.0) * i - PI / 2.0
      val x = cx + (rx * cos(angle)).toFloat()
      val y = cy + (ry * sin(angle)).toFloat()
      if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return Outline.Generic(path)
  }
}

val DiamondCutShape: Shape = object : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val cut = min(size.width, size.height) * 0.22f
    val path = Path().apply {
      moveTo(cut, 0f)
      lineTo(size.width - cut, 0f)
      lineTo(size.width, cut)
      lineTo(size.width, size.height - cut)
      lineTo(size.width - cut, size.height)
      lineTo(cut, size.height)
      lineTo(0f, size.height - cut)
      lineTo(0f, cut)
      close()
    }
    return Outline.Generic(path)
  }
}

val TicketNotchShape: Shape = object : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val notch = min(size.width, size.height) * 0.14f
    val path = Path().apply {
      moveTo(notch, 0f)
      lineTo(size.width - notch, 0f)
      arcTo(
        rect = Rect(size.width - notch, -notch, size.width + notch, notch),
        startAngleDegrees = 180f,
        sweepAngleDegrees = -90f,
        forceMoveTo = false,
      )
      lineTo(size.width, size.height - notch)
      arcTo(
        rect = Rect(size.width - notch, size.height - notch, size.width + notch, size.height + notch),
        startAngleDegrees = 270f,
        sweepAngleDegrees = -90f,
        forceMoveTo = false,
      )
      lineTo(notch, size.height)
      arcTo(
        rect = Rect(-notch, size.height - notch, notch, size.height + notch),
        startAngleDegrees = 0f,
        sweepAngleDegrees = -90f,
        forceMoveTo = false,
      )
      lineTo(0f, notch)
      arcTo(
        rect = Rect(-notch, -notch, notch, notch),
        startAngleDegrees = 90f,
        sweepAngleDegrees = -90f,
        forceMoveTo = false,
      )
      close()
    }
    return Outline.Generic(path)
  }
}

val ArchFrameShape: Shape = object : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val topRadius = size.width / 2f
    val bottomRadius = min(size.width, size.height) * 0.14f
    val path = Path().apply {
      addRoundRect(
        RoundRect(
          left = 0f,
          top = 0f,
          right = size.width,
          bottom = size.height,
          topLeftCornerRadius = CornerRadius(topRadius, topRadius),
          topRightCornerRadius = CornerRadius(topRadius, topRadius),
          bottomLeftCornerRadius = CornerRadius(bottomRadius, bottomRadius),
          bottomRightCornerRadius = CornerRadius(bottomRadius, bottomRadius),
        ),
      )
    }
    return Outline.Generic(path)
  }
}

fun resolveClockComposeShape(shape: ClockFrameShape, scaleFactor: Float): Shape =
  when (shape) {
    ClockFrameShape.NONE -> RoundedCornerShape(0.dp)
    ClockFrameShape.CAPSULE -> RoundedCornerShape(percent = 50)
    ClockFrameShape.ORB -> CircleShape
    ClockFrameShape.SQUIRCLE -> RoundedCornerShape((30 * scaleFactor).dp)
    ClockFrameShape.ARCH -> ArchFrameShape
    ClockFrameShape.HEXAGON -> HexagonShape
    ClockFrameShape.DIAMOND -> DiamondCutShape
    ClockFrameShape.TICKET -> TicketNotchShape
  }

@Composable
fun ClockFrameContainer(
  frameShape: ClockFrameShape,
  frameStyle: ClockFrameStyle,
  frameOpacity: Float,
  accentColor: Color,
  scaleFactor: Float,
  content: @Composable BoxScope.() -> Unit,
) {
  if (frameShape == ClockFrameShape.NONE) {
    Box(contentAlignment = Alignment.Center, content = content)
    return
  }

  val composeShape = resolveClockComposeShape(frameShape, scaleFactor)
  val isSymmetric =
    frameShape == ClockFrameShape.ORB || frameShape == ClockFrameShape.HEXAGON

  val bgBrush =
    when (frameStyle) {
      ClockFrameStyle.FROSTED ->
        Brush.linearGradient(
          listOf(
            Color.White.copy(alpha = (frameOpacity * 0.65f).coerceIn(0.06f, 0.48f)),
            accentColor.copy(alpha = (frameOpacity * 0.35f).coerceIn(0.04f, 0.3f)),
          ),
        )
      ClockFrameStyle.NEON_BORDER ->
        Brush.linearGradient(
          listOf(
            Color.Black.copy(alpha = frameOpacity.coerceIn(0.15f, 0.65f)),
            Color.Black.copy(alpha = (frameOpacity * 0.8f).coerceIn(0.1f, 0.55f)),
          ),
        )
      ClockFrameStyle.SOLID_DARK ->
        Brush.linearGradient(
          listOf(
            Color(0xFF0E121E).copy(alpha = (frameOpacity + 0.25f).coerceIn(0.3f, 0.85f)),
            Color(0xFF182034).copy(alpha = (frameOpacity + 0.2f).coerceIn(0.25f, 0.8f)),
          ),
        )
      ClockFrameStyle.GRADIENT_GLASS ->
        Brush.linearGradient(
          listOf(
            accentColor.copy(alpha = (frameOpacity * 0.5f).coerceIn(0.08f, 0.45f)),
            Color(0xFF6B4BFF).copy(alpha = (frameOpacity * 0.45f).coerceIn(0.08f, 0.4f)),
          ),
        )
    }

  val borderBrush =
    when (frameStyle) {
      ClockFrameStyle.FROSTED ->
        Brush.linearGradient(
          listOf(
            Color.White.copy(alpha = 0.48f),
            Color.White.copy(alpha = 0.14f),
          ),
        )
      ClockFrameStyle.NEON_BORDER ->
        Brush.linearGradient(
          listOf(
            accentColor,
            accentColor.copy(alpha = 0.6f),
          ),
        )
      ClockFrameStyle.SOLID_DARK ->
        Brush.linearGradient(
          listOf(
            accentColor.copy(alpha = 0.35f),
            Color.White.copy(alpha = 0.12f),
          ),
        )
      ClockFrameStyle.GRADIENT_GLASS ->
        Brush.linearGradient(
          listOf(
            Color(0xFF56E0E0).copy(alpha = 0.85f),
            Color(0xFFFF8E72).copy(alpha = 0.75f),
            Color(0xFFB79CFF).copy(alpha = 0.85f),
          ),
        )
    }

  val borderWidth: Dp = if (frameStyle == ClockFrameStyle.NEON_BORDER) (2.2 * scaleFactor).dp else (1.2 * scaleFactor).dp
  val hPad = (if (isSymmetric) 26 else 22) * scaleFactor
  val vPad = (if (isSymmetric) 26 else 14) * scaleFactor

  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .then(
        if (isSymmetric) {
          Modifier.defaultMinSize(minWidth = (146 * scaleFactor).dp, minHeight = (146 * scaleFactor).dp)
        } else {
          Modifier
        },
      )
      .clip(composeShape)
      .background(bgBrush)
      .drawWithContent {
        drawContent()
        val strokePx = borderWidth.toPx()
        val outline = composeShape.createOutline(size, layoutDirection, this)
        when (outline) {
          is Outline.Generic -> {
            drawPath(outline.path, brush = borderBrush, style = Stroke(width = strokePx))
          }
          is Outline.Rounded -> {
            val rr = outline.roundRect
            drawRoundRect(
              brush = borderBrush,
              topLeft = Offset(strokePx / 2f, strokePx / 2f),
              size = Size(size.width - strokePx, size.height - strokePx),
              cornerRadius = rr.topLeftCornerRadius,
              style = Stroke(width = strokePx),
            )
          }
          is Outline.Rectangle -> {
            drawRect(brush = borderBrush, style = Stroke(width = strokePx))
          }
        }
      }
      .padding(horizontal = hPad.dp, vertical = vPad.dp),
    content = content,
  )
}
