package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NeonRadarClockFace(
  calendar: Calendar,
  formattedTime: String,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  showSeconds: Boolean,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val dialSize = (160 * sizeMult).dp
  val hour = calendar.get(Calendar.HOUR)
  val minute = calendar.get(Calendar.MINUTE)
  val second = calendar.get(Calendar.SECOND)

  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier.size(dialSize),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val outerR = size.minDimension / 2f - 4.dp.toPx()

      drawCircle(
        color = Color(0xFF07111A).copy(alpha = 0.56f),
        radius = outerR,
        center = Offset(cx, cy),
      )

      // Sweep radar cone linked to seconds
      val sweepAngle = second * 6f - 90f
      rotate(degrees = sweepAngle, pivot = Offset(cx, cy)) {
        drawCircle(
          brush = Brush.sweepGradient(
            0.0f to Color.Transparent,
            0.78f to Color.Transparent,
            0.94f to accentColor.copy(alpha = 0.14f),
            1.0f to accentColor.copy(alpha = 0.55f),
            center = Offset(cx, cy),
          ),
          radius = outerR,
          center = Offset(cx, cy),
        )
        drawLine(
          color = accentColor.copy(alpha = 0.9f),
          start = Offset(cx, cy),
          end = Offset(cx + outerR * 0.96f, cy),
          strokeWidth = (1.6 * scaleFactor).dp.toPx(),
        )
      }

      // Concentric sonar rings & crosshairs
      listOf(1.0f, 0.72f, 0.44f).forEachIndexed { idx, frac ->
        drawCircle(
          color = accentColor.copy(alpha = if (idx == 0) 0.55f else 0.24f),
          radius = outerR * frac,
          style = Stroke(width = (if (idx == 0) 1.6f else 1.0f) * scaleFactor.dp.toPx()),
        )
      }
      drawLine(
        color = accentColor.copy(alpha = 0.20f),
        start = Offset(cx - outerR, cy),
        end = Offset(cx + outerR, cy),
        strokeWidth = 1.dp.toPx(),
      )
      drawLine(
        color = accentColor.copy(alpha = 0.20f),
        start = Offset(cx, cy - outerR),
        end = Offset(cx, cy + outerR),
        strokeWidth = 1.dp.toPx(),
      )

      // Hour & Minute radar blips
      val hAng = ((hour + minute / 60f) * 30.0 - 90.0) * PI / 180.0
      val hBlip = Offset(
        cx + (outerR * 0.44f * cos(hAng)).toFloat(),
        cy + (outerR * 0.44f * sin(hAng)).toFloat(),
      )
      drawCircle(color = clockColor.copy(alpha = 0.35f), radius = (8 * scaleFactor).dp.toPx(), center = hBlip)
      drawCircle(color = clockColor, radius = (4.2 * scaleFactor).dp.toPx(), center = hBlip)

      val mAng = (minute * 6.0 - 90.0) * PI / 180.0
      val mBlip = Offset(
        cx + (outerR * 0.72f * cos(mAng)).toFloat(),
        cy + (outerR * 0.72f * sin(mAng)).toFloat(),
      )
      drawCircle(color = accentColor.copy(alpha = 0.35f), radius = (7.5 * scaleFactor).dp.toPx(), center = mBlip)
      drawCircle(color = accentColor, radius = (3.8 * scaleFactor).dp.toPx(), center = mBlip)
    }

    Surface(
      color = Color(0xAA071018),
      shape = RoundedCornerShape(50),
      modifier = Modifier.border(
        width = 0.8.dp,
        color = accentColor.copy(alpha = 0.55f),
        shape = RoundedCornerShape(50),
      ),
    ) {
      Text(
        text = if (showSeconds) formattedTime else formattedTime.substringBefore(" "),
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (18 * sizeMult).sp,
        color = clockColor,
        modifier = Modifier.padding(horizontal = (10 * scaleFactor).dp, vertical = (4 * scaleFactor).dp),
      )
    }
  }
}

private val SEVEN_SEG_MASK = mapOf(
  '0' to 0x3F,
  '1' to 0x06,
  '2' to 0x5B,
  '3' to 0x4F,
  '4' to 0x66,
  '5' to 0x6D,
  '6' to 0x7D,
  '7' to 0x07,
  '8' to 0x7F,
  '9' to 0x6F,
)

@Composable
fun SevenSegmentClockFace(
  formattedTime: String,
  amPmText: String,
  is24Hour: Boolean,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val clean = formattedTime.substringBefore(" ")
  val digitW = (28 * sizeMult).dp
  val digitH = (50 * sizeMult).dp

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy((6 * scaleFactor).dp),
  ) {
    clean.forEachIndexed { idx, ch ->
      if (ch == ':') {
        Column(
          verticalArrangement = Arrangement.spacedBy((10 * sizeMult).dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.padding(horizontal = (2 * scaleFactor).dp),
        ) {
          Box(
            modifier = Modifier
              .size((5.5 * sizeMult).dp)
              .clip(CircleShape)
              .background(accentColor),
          )
          Box(
            modifier = Modifier
              .size((5.5 * sizeMult).dp)
              .clip(CircleShape)
              .background(accentColor),
          )
        }
      } else {
        val mask = SEVEN_SEG_MASK[ch] ?: 0
        val segColor = if (idx > clean.indexOf(':').takeIf { it >= 0 } ?: 99) accentColor else clockColor
        Canvas(
          modifier = Modifier
            .width(digitW)
            .height(digitH),
        ) {
          val w = size.width
          val h = size.height
          val t = minOf(w * 0.22f, h * 0.12f)
          val g = t * 0.22f
          val radius = CornerRadius(t * 0.45f, t * 0.45f)

          fun drawSeg(on: Boolean, topLeft: Offset, segSize: Size) {
            drawRoundRect(
              color = if (on) segColor else clockColor.copy(alpha = 0.11f),
              topLeft = topLeft,
              size = segSize,
              cornerRadius = radius,
            )
          }

          val hLen = w - t * 2 - g * 2
          val vLen = (h - t * 3 - g * 4) / 2f
          // A (top)
          drawSeg((mask and 0x01) != 0, Offset(t + g, 0f), Size(hLen, t))
          // B (top-right)
          drawSeg((mask and 0x02) != 0, Offset(w - t, t + g), Size(t, vLen))
          // C (bottom-right)
          drawSeg((mask and 0x04) != 0, Offset(w - t, t * 2 + g * 3 + vLen), Size(t, vLen))
          // D (bottom)
          drawSeg((mask and 0x08) != 0, Offset(t + g, h - t), Size(hLen, t))
          // E (bottom-left)
          drawSeg((mask and 0x10) != 0, Offset(0f, t * 2 + g * 3 + vLen), Size(t, vLen))
          // F (top-left)
          drawSeg((mask and 0x20) != 0, Offset(0f, t + g), Size(t, vLen))
          // G (middle)
          drawSeg((mask and 0x40) != 0, Offset(t + g, (h - t) / 2f), Size(hLen, t))
        }
      }
    }

    if (!is24Hour) {
      Text(
        text = amPmText,
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (11 * sizeMult).sp,
        color = accentColor,
        modifier = Modifier.align(Alignment.Bottom).padding(bottom = (4 * sizeMult).dp),
      )
    }
  }
}

@Composable
fun CompassAstroClockFace(
  calendar: Calendar,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  showSeconds: Boolean,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val dialSize = (162 * sizeMult).dp
  val hour = calendar.get(Calendar.HOUR)
  val minute = calendar.get(Calendar.MINUTE)
  val second = calendar.get(Calendar.SECOND)

  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier.size(dialSize),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val radius = size.minDimension / 2f - 4.dp.toPx()

      drawCircle(
        color = Color(0xFF0E1522).copy(alpha = 0.45f),
        radius = radius,
      )
      drawCircle(
        color = clockColor.copy(alpha = 0.55f),
        radius = radius,
        style = Stroke(width = (1.8 * scaleFactor).dp.toPx()),
      )

      // 36 degree bezel ticks
      for (i in 0 until 36) {
        val deg = i * 10.0 - 90.0
        val ang = deg * PI / 180.0
        val cardinal = i % 9 == 0
        val rIn = if (cardinal) radius * 0.80f else radius * 0.90f
        drawLine(
          color = if (cardinal) accentColor else clockColor.copy(alpha = 0.42f),
          start = Offset(cx + (rIn * cos(ang)).toFloat(), cy + (rIn * sin(ang)).toFloat()),
          end = Offset(cx + (radius * 0.98f * cos(ang)).toFloat(), cy + (radius * 0.98f * sin(ang)).toFloat()),
          strokeWidth = (if (cardinal) 2.4f else 1.1f) * scaleFactor.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      // Inner crosshair ring
      drawCircle(
        color = clockColor.copy(alpha = 0.18f),
        radius = radius * 0.56f,
        style = Stroke(width = 1.dp.toPx()),
      )

      // Compass / Pilot hands
      val hAng = ((hour + minute / 60f) * 30.0 - 90.0) * PI / 180.0
      drawLine(
        color = clockColor,
        start = Offset(cx, cy),
        end = Offset(cx + (radius * 0.46f * cos(hAng)).toFloat(), cy + (radius * 0.46f * sin(hAng)).toFloat()),
        strokeWidth = (4.2 * scaleFactor).dp.toPx(),
        cap = StrokeCap.Round,
      )

      val mAng = ((minute + second / 60f) * 6.0 - 90.0) * PI / 180.0
      drawLine(
        color = clockColor.copy(alpha = 0.9f),
        start = Offset(cx, cy),
        end = Offset(cx + (radius * 0.72f * cos(mAng)).toFloat(), cy + (radius * 0.72f * sin(mAng)).toFloat()),
        strokeWidth = (2.6 * scaleFactor).dp.toPx(),
        cap = StrokeCap.Round,
      )

      if (showSeconds) {
        val sAng = (second * 6.0 - 90.0) * PI / 180.0
        drawLine(
          color = accentColor,
          start = Offset(cx - (radius * 0.2f * cos(sAng)).toFloat(), cy - (radius * 0.2f * sin(sAng)).toFloat()),
          end = Offset(cx + (radius * 0.80f * cos(sAng)).toFloat(), cy + (radius * 0.80f * sin(sAng)).toFloat()),
          strokeWidth = (1.5 * scaleFactor).dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      drawCircle(color = accentColor, radius = (4.4 * scaleFactor).dp.toPx(), center = Offset(cx, cy))
    }

    val dirStyle = TextStyle(
      fontFamily = fontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = (10.5 * sizeMult).sp,
    )
    Text("N", style = dirStyle.copy(color = accentColor), modifier = Modifier.align(Alignment.TopCenter).padding(top = (18 * sizeMult).dp))
    Text("S", style = dirStyle.copy(color = clockColor.copy(alpha = 0.85f)), modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = (18 * sizeMult).dp))
    Text("W", style = dirStyle.copy(color = clockColor.copy(alpha = 0.85f)), modifier = Modifier.align(Alignment.CenterStart).padding(start = (18 * sizeMult).dp))
    Text("E", style = dirStyle.copy(color = clockColor.copy(alpha = 0.85f)), modifier = Modifier.align(Alignment.CenterEnd).padding(end = (18 * sizeMult).dp))
  }
}

@Composable
fun WaterWaveClockFace(
  calendar: Calendar,
  formattedTime: String,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val dialSize = (156 * sizeMult).dp
  val minute = calendar.get(Calendar.MINUTE)
  val fillFrac = (0.24f + (minute / 60f) * 0.60f).coerceIn(0.24f, 0.84f)
  val infinite = rememberInfiniteTransition(label = "liquid_tide")
  val phase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2.0 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3600, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "wave_phase",
  )

  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier.size(dialSize),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val r = size.minDimension / 2f - 4.dp.toPx()

      val circleClip = Path().apply {
        addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
      }

      drawCircle(
        color = Color(0xFF0A1220).copy(alpha = 0.45f),
        radius = r,
      )

      clipPath(circleClip) {
        val baseTop = cy + r - (2f * r * fillFrac)
        val amp = r * 0.08f
        val wavePath1 = Path().apply {
          moveTo(cx - r, cy + r)
          val steps = 32
          for (s in 0..steps) {
            val frac = s.toFloat() / steps
            val x = (cx - r) + (2f * r) * frac
            val y = baseTop + sin(frac * PI * 2.2 + phase).toFloat() * amp
            lineTo(x, y)
          }
          lineTo(cx + r, cy + r)
          close()
        }
        drawPath(
          path = wavePath1,
          brush = Brush.verticalGradient(
            listOf(
              accentColor.copy(alpha = 0.62f),
              clockColor.copy(alpha = 0.36f),
            ),
          ),
        )

        val wavePath2 = Path().apply {
          moveTo(cx - r, cy + r)
          val steps = 32
          for (s in 0..steps) {
            val frac = s.toFloat() / steps
            val x = (cx - r) + (2f * r) * frac
            val y = baseTop + cos(frac * PI * 2.6 - phase).toFloat() * (amp * 0.85f)
            lineTo(x, y)
          }
          lineTo(cx + r, cy + r)
          close()
        }
        drawPath(
          path = wavePath2,
          color = accentColor.copy(alpha = 0.34f),
        )
      }

      drawCircle(
        color = clockColor.copy(alpha = 0.55f),
        radius = r,
        style = Stroke(width = (2.0 * scaleFactor).dp.toPx()),
      )
    }

    Text(
      text = formattedTime.substringBefore(" "),
      style = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = (28 * sizeMult).sp,
        color = Color.White,
        shadow = Shadow(
          color = Color.Black.copy(alpha = 0.6f),
          offset = Offset(0f, 3f),
          blurRadius = 10f,
        ),
      ),
    )
  }
}

@Composable
fun BinaryGeekClockFace(
  calendar: Calendar,
  formattedTime: String,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  is24Hour: Boolean,
  showSeconds: Boolean,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val hr = if (is24Hour) calendar.get(Calendar.HOUR_OF_DAY) else calendar.get(Calendar.HOUR).let { if (it == 0) 12 else it }
  val min = calendar.get(Calendar.MINUTE)
  val sec = calendar.get(Calendar.SECOND)
  val digits = buildList {
    add(hr / 10); add(hr % 10)
    add(min / 10); add(min % 10)
    if (showSeconds) {
      add(sec / 10); add(sec % 10)
    }
  }

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy((8 * scaleFactor).dp),
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy((8 * scaleFactor).dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      digits.forEachIndexed { colIdx, digit ->
        if (colIdx == 2 || colIdx == 4) {
          Spacer(modifier = Modifier.width((4 * scaleFactor).dp))
        }
        val activeCol = if (colIdx >= 2) accentColor else clockColor
        Column(verticalArrangement = Arrangement.spacedBy((5 * scaleFactor).dp)) {
          for (bit in 3 downTo 0) {
            val isOn = ((digit shr bit) and 1) == 1
            Box(
              modifier = Modifier
                .size(width = (14 * sizeMult).dp, height = (14 * sizeMult).dp)
                .clip(RoundedCornerShape((4 * scaleFactor).dp))
                .background(if (isOn) activeCol else clockColor.copy(alpha = 0.14f))
                .border(
                  width = 0.8.dp,
                  color = if (isOn) activeCol else clockColor.copy(alpha = 0.24f),
                  shape = RoundedCornerShape((4 * scaleFactor).dp),
                ),
            )
          }
        }
      }
    }
    Text(
      text = formattedTime,
      fontFamily = fontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (12 * sizeMult).sp,
      letterSpacing = 2.sp,
      color = clockColor.copy(alpha = 0.85f),
    )
  }
}

@Composable
fun KaleidoMandalaClockFace(
  calendar: Calendar,
  formattedTime: String,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val dialSize = (166 * sizeMult).dp
  val hour = calendar.get(Calendar.HOUR)
  val minute = calendar.get(Calendar.MINUTE)

  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier.size(dialSize),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val r = size.minDimension / 2f - 4.dp.toPx()

      // 12 outer mandala petals
      for (i in 0 until 12) {
        rotate(degrees = i * 30f, pivot = Offset(cx, cy)) {
          val petalPath = Path().apply {
            moveTo(cx, cy - r * 0.50f)
            quadraticTo(cx + r * 0.19f, cy - r * 0.78f, cx, cy - r * 0.98f)
            quadraticTo(cx - r * 0.19f, cy - r * 0.78f, cx, cy - r * 0.50f)
            close()
          }
          drawPath(
            path = petalPath,
            color = (if (i % 2 == 0) accentColor else clockColor).copy(alpha = 0.18f),
          )
          drawPath(
            path = petalPath,
            color = (if (i % 2 == 0) accentColor else clockColor).copy(alpha = 0.68f),
            style = Stroke(width = (1.3 * scaleFactor).dp.toPx()),
          )
        }
      }

      // Inner lotus ring + current hour jewel
      drawCircle(
        color = Color(0xFF0E121E).copy(alpha = 0.56f),
        radius = r * 0.54f,
        center = Offset(cx, cy),
      )
      drawCircle(
        color = accentColor.copy(alpha = 0.65f),
        radius = r * 0.54f,
        style = Stroke(width = (1.6 * scaleFactor).dp.toPx()),
      )

      val hAng = ((hour + minute / 60f) * 30.0 - 90.0) * PI / 180.0
      drawCircle(
        color = accentColor,
        radius = (4.2 * scaleFactor).dp.toPx(),
        center = Offset(
          cx + (r * 0.54f * cos(hAng)).toFloat(),
          cy + (r * 0.54f * sin(hAng)).toFloat(),
        ),
      )
    }

    Text(
      text = formattedTime.substringBefore(" "),
      style = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (22 * sizeMult).sp,
        color = clockColor,
        shadow = Shadow(
          color = accentColor.copy(alpha = 0.55f),
          offset = Offset.Zero,
          blurRadius = 12f,
        ),
      ),
    )
  }
}

@Composable
fun ArcGaugeClockFace(
  calendar: Calendar,
  formattedTime: String,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val dialSize = (160 * sizeMult).dp
  val hour = calendar.get(Calendar.HOUR).let { if (it == 0) 12 else it }
  val minute = calendar.get(Calendar.MINUTE)
  val hourSweep = (hour / 12f) * 260f
  val minSweep = (minute / 60f) * 260f

  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier.size(dialSize),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val pad = 10.dp.toPx() * scaleFactor
      val outerStroke = 8.dp.toPx() * scaleFactor
      val innerStroke = 5.5.dp.toPx() * scaleFactor

      // Outer Hour Track & Active Arc
      drawArc(
        color = clockColor.copy(alpha = 0.16f),
        startAngle = 140f,
        sweepAngle = 260f,
        useCenter = false,
        topLeft = Offset(pad, pad),
        size = Size(size.width - pad * 2, size.height - pad * 2),
        style = Stroke(width = outerStroke, cap = StrokeCap.Round),
      )
      drawArc(
        color = clockColor,
        startAngle = 140f,
        sweepAngle = hourSweep.coerceAtLeast(10f),
        useCenter = false,
        topLeft = Offset(pad, pad),
        size = Size(size.width - pad * 2, size.height - pad * 2),
        style = Stroke(width = outerStroke, cap = StrokeCap.Round),
      )

      // Inner Minute Track & Active Arc
      val inPad = pad + outerStroke + 8.dp.toPx() * scaleFactor
      drawArc(
        color = accentColor.copy(alpha = 0.18f),
        startAngle = 140f,
        sweepAngle = 260f,
        useCenter = false,
        topLeft = Offset(inPad, inPad),
        size = Size(size.width - inPad * 2, size.height - inPad * 2),
        style = Stroke(width = innerStroke, cap = StrokeCap.Round),
      )
      drawArc(
        color = accentColor,
        startAngle = 140f,
        sweepAngle = minSweep.coerceAtLeast(8f),
        useCenter = false,
        topLeft = Offset(inPad, inPad),
        size = Size(size.width - inPad * 2, size.height - inPad * 2),
        style = Stroke(width = innerStroke, cap = StrokeCap.Round),
      )
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      Text(
        text = formattedTime.substringBefore(" "),
        style = TextStyle(
          fontFamily = fontFamily,
          fontWeight = FontWeight.ExtraBold,
          fontSize = (28 * sizeMult).sp,
          color = clockColor,
        ),
      )
      Text(
        text = "HR • MIN",
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = (8.5 * sizeMult).sp,
        letterSpacing = 1.6.sp,
        color = accentColor,
      )
    }
  }
}

@Composable
fun VerticalRailClockFace(
  calendar: Calendar,
  formattedTime: String,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val parts = formattedTime.substringBefore(" ").split(":")
  val hh = parts.getOrElse(0) { "09" }.padStart(2, '0')
  val mm = parts.getOrElse(1) { "41" }.padStart(2, '0')
  val dayShort = SimpleDateFormat("EEE", Locale.getDefault()).format(calendar.time).uppercase(Locale.getDefault())

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy((10 * scaleFactor).dp),
  ) {
    Box(
      modifier = Modifier
        .width((3.5 * scaleFactor).dp)
        .height((112 * sizeMult).dp)
        .clip(RoundedCornerShape(50))
        .background(
          Brush.verticalGradient(listOf(accentColor, clockColor)),
        ),
    )
    Column(horizontalAlignment = Alignment.Start) {
      Text(
        text = hh,
        style = TextStyle(
          fontFamily = fontFamily,
          fontWeight = FontWeight.Black,
          fontSize = (54 * sizeMult).sp,
          lineHeight = (50 * sizeMult).sp,
          color = clockColor,
          shadow = Shadow(
            color = Color.Black.copy(alpha = 0.45f),
            offset = Offset(0f, 4f),
            blurRadius = 10f,
          ),
        ),
      )
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((6 * scaleFactor).dp),
      ) {
        Surface(
          color = accentColor,
          shape = RoundedCornerShape((8 * scaleFactor).dp),
        ) {
          Text(
            text = mm,
            fontFamily = fontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (22 * sizeMult).sp,
            color = Color(0xFF0E1320),
            modifier = Modifier.padding(
              horizontal = (10 * scaleFactor).dp,
              vertical = (2 * scaleFactor).dp,
            ),
          )
        }
        Text(
          text = dayShort,
          fontFamily = fontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = (13 * sizeMult).sp,
          letterSpacing = 1.8.sp,
          color = clockColor.copy(alpha = 0.85f),
        )
      }
    }
  }
}
