package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockLayout
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RomanLuxuryClockFace(
  calendar: Calendar,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  showSeconds: Boolean,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val dialSize = (156 * sizeMult).dp
  val hour = calendar.get(Calendar.HOUR)
  val minute = calendar.get(Calendar.MINUTE)
  val second = calendar.get(Calendar.SECOND)
  val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)

  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier.size(dialSize),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val cx = size.width / 2f
      val cy = size.height / 2f
      val radius = size.minDimension / 2f - 4.dp.toPx()

      // Outer & inner luxury bezel rings
      drawCircle(
        color = clockColor.copy(alpha = 0.10f),
        radius = radius,
        center = Offset(cx, cy),
      )
      drawCircle(
        color = clockColor.copy(alpha = 0.55f),
        radius = radius,
        style = Stroke(width = (2.2 * scaleFactor).dp.toPx()),
      )
      drawCircle(
        color = clockColor.copy(alpha = 0.24f),
        radius = radius * 0.88f,
        style = Stroke(width = (1.0 * scaleFactor).dp.toPx()),
      )

      // 60 minute ticks
      for (i in 0 until 60) {
        val angle = (i * 6.0 - 90.0) * PI / 180.0
        val isMajor = i % 5 == 0
        val innerR = if (isMajor) radius * 0.89f else radius * 0.93f
        val outerR = radius * 0.97f
        drawLine(
          color = clockColor.copy(alpha = if (isMajor) 0.90f else 0.35f),
          start = Offset(
            cx + (innerR * cos(angle)).toFloat(),
            cy + (innerR * sin(angle)).toFloat(),
          ),
          end = Offset(
            cx + (outerR * cos(angle)).toFloat(),
            cy + (outerR * sin(angle)).toFloat(),
          ),
          strokeWidth = (if (isMajor) 2.2f else 1.0f) * scaleFactor.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      // Hands
      val hourAngle = ((hour + minute / 60f) * 30.0 - 90.0) * PI / 180.0
      drawLine(
        color = clockColor,
        start = Offset(cx, cy),
        end = Offset(
          cx + (radius * 0.48f * cos(hourAngle)).toFloat(),
          cy + (radius * 0.48f * sin(hourAngle)).toFloat(),
        ),
        strokeWidth = (4.2f * scaleFactor).dp.toPx(),
        cap = StrokeCap.Round,
      )

      val minAngle = ((minute + second / 60f) * 6.0 - 90.0) * PI / 180.0
      drawLine(
        color = clockColor.copy(alpha = 0.94f),
        start = Offset(cx, cy),
        end = Offset(
          cx + (radius * 0.70f * cos(minAngle)).toFloat(),
          cy + (radius * 0.70f * sin(minAngle)).toFloat(),
        ),
        strokeWidth = (2.6f * scaleFactor).dp.toPx(),
        cap = StrokeCap.Round,
      )

      if (showSeconds) {
        val secAngle = (second * 6.0 - 90.0) * PI / 180.0
        drawLine(
          color = accentColor,
          start = Offset(
            cx - (radius * 0.16f * cos(secAngle)).toFloat(),
            cy - (radius * 0.16f * sin(secAngle)).toFloat(),
          ),
          end = Offset(
            cx + (radius * 0.78f * cos(secAngle)).toFloat(),
            cy + (radius * 0.78f * sin(secAngle)).toFloat(),
          ),
          strokeWidth = (1.6f * scaleFactor).dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      drawCircle(
        color = accentColor,
        radius = (4.5f * scaleFactor).dp.toPx(),
        center = Offset(cx, cy),
      )
    }

    // Roman numerals at cardinal points
    val numeralSize = (13 * sizeMult).sp
    Text(
      text = "XII",
      fontFamily = fontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = numeralSize,
      color = clockColor,
      modifier = Modifier
        .align(Alignment.TopCenter)
        .padding(top = (15 * sizeMult).dp),
    )
    Text(
      text = "VI",
      fontFamily = fontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = numeralSize,
      color = clockColor,
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = (15 * sizeMult).dp),
    )
    Text(
      text = "IX",
      fontFamily = fontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = numeralSize,
      color = clockColor,
      modifier = Modifier
        .align(Alignment.CenterStart)
        .padding(start = (16 * sizeMult).dp),
    )
    Surface(
      color = clockColor.copy(alpha = 0.16f),
      shape = RoundedCornerShape((4 * scaleFactor).dp),
      modifier = Modifier
        .align(Alignment.CenterEnd)
        .padding(end = (16 * sizeMult).dp)
        .border(
          width = 0.8.dp,
          color = accentColor.copy(alpha = 0.7f),
          shape = RoundedCornerShape((4 * scaleFactor).dp),
        ),
    ) {
      Text(
        text = dayOfMonth.toString(),
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (9.5 * sizeMult).sp,
        color = clockColor,
        modifier = Modifier.padding(horizontal = (5 * scaleFactor).dp, vertical = (2 * scaleFactor).dp),
      )
    }
  }
}

@Composable
fun ChronoSportClockFace(
  calendar: Calendar,
  formattedTime: String,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  showSeconds: Boolean,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val dialSize = (164 * sizeMult).dp
  val hour = calendar.get(Calendar.HOUR)
  val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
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
      val bezelR = outerR * 0.86f

      // Dark chronograph dial disc
      drawCircle(
        color = Color(0xFF0A0E19).copy(alpha = 0.52f),
        radius = outerR,
        center = Offset(cx, cy),
      )
      drawCircle(
        color = clockColor.copy(alpha = 0.45f),
        radius = outerR,
        style = Stroke(width = (2.4f * scaleFactor).dp.toPx()),
      )
      drawCircle(
        color = clockColor.copy(alpha = 0.25f),
        radius = bezelR,
        style = Stroke(width = (1.2f * scaleFactor).dp.toPx()),
      )

      // 12 o'clock accent triangle pip
      val pipTop = cy - outerR * 0.96f
      val pipBot = cy - bezelR * 0.96f
      val pipHalf = 5.dp.toPx() * scaleFactor
      val pipPath = Path().apply {
        moveTo(cx - pipHalf, pipTop)
        lineTo(cx + pipHalf, pipTop)
        lineTo(cx, pipBot)
        close()
      }
      drawPath(pipPath, color = accentColor)

      // Chapter ticks
      for (i in 0 until 60) {
        val angle = (i * 6.0 - 90.0) * PI / 180.0
        val isFive = i % 5 == 0
        val r0 = if (isFive) bezelR * 0.86f else bezelR * 0.92f
        val r1 = bezelR * 0.99f
        drawLine(
          color =
            if (isFive) clockColor.copy(alpha = 0.95f)
            else clockColor.copy(alpha = 0.35f),
          start = Offset(cx + (r0 * cos(angle)).toFloat(), cy + (r0 * sin(angle)).toFloat()),
          end = Offset(cx + (r1 * cos(angle)).toFloat(), cy + (r1 * sin(angle)).toFloat()),
          strokeWidth = (if (isFive) 2.5f else 1.0f) * scaleFactor.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      // Left sub-dial (24H progress)
      val subR = bezelR * 0.24f
      val leftCx = cx - bezelR * 0.42f
      drawCircle(
        color = clockColor.copy(alpha = 0.14f),
        radius = subR,
        center = Offset(leftCx, cy),
      )
      drawCircle(
        color = clockColor.copy(alpha = 0.45f),
        radius = subR,
        center = Offset(leftCx, cy),
        style = Stroke(width = 1.2.dp.toPx()),
      )
      val h24Angle = ((hour24 / 24f) * 360.0 - 90.0) * PI / 180.0
      drawLine(
        color = accentColor,
        start = Offset(leftCx, cy),
        end = Offset(
          leftCx + (subR * 0.72f * cos(h24Angle)).toFloat(),
          cy + (subR * 0.72f * sin(h24Angle)).toFloat(),
        ),
        strokeWidth = (1.8 * scaleFactor).dp.toPx(),
        cap = StrokeCap.Round,
      )

      // Right sub-dial (60-sec counter)
      val rightCx = cx + bezelR * 0.42f
      drawCircle(
        color = clockColor.copy(alpha = 0.14f),
        radius = subR,
        center = Offset(rightCx, cy),
      )
      drawCircle(
        color = clockColor.copy(alpha = 0.45f),
        radius = subR,
        center = Offset(rightCx, cy),
        style = Stroke(width = 1.2.dp.toPx()),
      )
      val subSecAngle = (second * 6.0 - 90.0) * PI / 180.0
      drawLine(
        color = clockColor,
        start = Offset(rightCx, cy),
        end = Offset(
          rightCx + (subR * 0.72f * cos(subSecAngle)).toFloat(),
          cy + (subR * 0.72f * sin(subSecAngle)).toFloat(),
        ),
        strokeWidth = (1.8 * scaleFactor).dp.toPx(),
        cap = StrokeCap.Round,
      )

      // Main luminous hands
      val hourAngle = ((hour + minute / 60f) * 30.0 - 90.0) * PI / 180.0
      drawLine(
        color = clockColor,
        start = Offset(cx, cy),
        end = Offset(
          cx + (bezelR * 0.52f * cos(hourAngle)).toFloat(),
          cy + (bezelR * 0.52f * sin(hourAngle)).toFloat(),
        ),
        strokeWidth = (4.5f * scaleFactor).dp.toPx(),
        cap = StrokeCap.Round,
      )

      val minAngle = ((minute + second / 60f) * 6.0 - 90.0) * PI / 180.0
      drawLine(
        color = clockColor,
        start = Offset(cx, cy),
        end = Offset(
          cx + (bezelR * 0.78f * cos(minAngle)).toFloat(),
          cy + (bezelR * 0.78f * sin(minAngle)).toFloat(),
        ),
        strokeWidth = (3.0f * scaleFactor).dp.toPx(),
        cap = StrokeCap.Round,
      )

      if (showSeconds) {
        val secAngle = (second * 6.0 - 90.0) * PI / 180.0
        drawLine(
          color = accentColor,
          start = Offset(
            cx - (bezelR * 0.18f * cos(secAngle)).toFloat(),
            cy - (bezelR * 0.18f * sin(secAngle)).toFloat(),
          ),
          end = Offset(
            cx + (bezelR * 0.88f * cos(secAngle)).toFloat(),
            cy + (bezelR * 0.88f * sin(secAngle)).toFloat(),
          ),
          strokeWidth = (1.6f * scaleFactor).dp.toPx(),
          cap = StrokeCap.Round,
        )
      }

      drawCircle(
        color = accentColor,
        radius = (4.8f * scaleFactor).dp.toPx(),
        center = Offset(cx, cy),
      )
    }

    // Small crisp digital window at 6 o'clock
    Surface(
      color = Color.Black.copy(alpha = 0.45f),
      shape = RoundedCornerShape((6 * scaleFactor).dp),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .padding(bottom = (26 * sizeMult).dp)
        .border(
          width = 0.75.dp,
          color = clockColor.copy(alpha = 0.35f),
          shape = RoundedCornerShape((6 * scaleFactor).dp),
        ),
    ) {
      Text(
        text = formattedTime.substringBeforeLast(":").let {
          if (formattedTime.count { c -> c == ':' } >= 2) it else formattedTime
        },
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (9.5 * sizeMult).sp,
        color = clockColor,
        modifier = Modifier.padding(horizontal = (6 * scaleFactor).dp, vertical = (2 * scaleFactor).dp),
      )
    }
  }
}

private val DOT_FONT_5X7: Map<Char, List<String>> = mapOf(
  '0' to listOf("01110", "10001", "10011", "10101", "11001", "10001", "01110"),
  '1' to listOf("00100", "01100", "00100", "00100", "00100", "00100", "01110"),
  '2' to listOf("01110", "10001", "00001", "00110", "01000", "10000", "11111"),
  '3' to listOf("11110", "00001", "00001", "01110", "00001", "00001", "11110"),
  '4' to listOf("00010", "00110", "01010", "10010", "11111", "00010", "00010"),
  '5' to listOf("11111", "10000", "11110", "00001", "00001", "10001", "01110"),
  '6' to listOf("01110", "10000", "10000", "11110", "10001", "10001", "01110"),
  '7' to listOf("11111", "00001", "00010", "00100", "01000", "01000", "01000"),
  '8' to listOf("01110", "10001", "10001", "01110", "10001", "10001", "01110"),
  '9' to listOf("01110", "10001", "10001", "01111", "00001", "00001", "01110"),
  ':' to listOf("00", "00", "11", "00", "11", "00", "00"),
)

@Composable
fun MatrixDotClockFace(
  formattedTime: String,
  clockColor: Color,
  accentColor: Color,
  sizeMult: Float,
) {
  val cleanDigits = formattedTime.substringBefore(" ")
  val totalCols = cleanDigits.sumOf { ch -> (if (ch == ':') 2 else 5) + 1 } - 1
  val dotUnit = (6.6f * sizeMult).dp
  val canvasW = dotUnit * totalCols.coerceAtLeast(18)
  val canvasH = dotUnit * 7.2f

  Canvas(
    modifier = Modifier
      .width(canvasW)
      .height(canvasH),
  ) {
    val rows = 7
    val cellW = size.width / totalCols.coerceAtLeast(1)
    val cellH = size.height / rows
    val dotR = minOf(cellW, cellH) * 0.36f
    val colonIdx = cleanDigits.indexOf(':')
    var colCursor = 0

    cleanDigits.forEachIndexed { charIndex, ch ->
      val pattern = DOT_FONT_5X7[ch] ?: DOT_FONT_5X7['0']!!
      val cols = pattern.first().length
      val isAfterColon = colonIdx >= 0 && charIndex > colonIdx
      val activeColor = if (ch == ':' || isAfterColon) accentColor else clockColor

      for (r in 0 until rows) {
        val rowStr = pattern[r]
        for (c in 0 until cols) {
          val lit = rowStr[c] == '1'
          val cx = (colCursor + c + 0.5f) * cellW
          val cy = (r + 0.5f) * cellH
          if (lit) {
            drawCircle(
              color = activeColor.copy(alpha = 0.25f),
              radius = dotR * 1.45f,
              center = Offset(cx, cy),
            )
            drawCircle(
              color = activeColor,
              radius = dotR,
              center = Offset(cx, cy),
            )
          } else {
            drawCircle(
              color = clockColor.copy(alpha = 0.13f),
              radius = dotR * 0.72f,
              center = Offset(cx, cy),
            )
          }
        }
      }
      colCursor += cols + 1
    }
  }
}

@Composable
fun RetroFlipClockFace(
  formattedTime: String,
  amPmText: String,
  is24Hour: Boolean,
  showSeconds: Boolean,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val parts = formattedTime.substringBefore(" ").split(":")
  val hh = parts.getOrElse(0) { "09" }.padStart(2, '0')
  val mm = parts.getOrElse(1) { "41" }.padStart(2, '0')
  val ss = parts.getOrNull(2)

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy((8 * scaleFactor).dp),
  ) {
    FlipTileCard(
      value = hh,
      badge = if (!is24Hour) amPmText else null,
      textColor = clockColor,
      accentColor = accentColor,
      fontFamily = fontFamily,
      sizeMult = sizeMult,
      scaleFactor = scaleFactor,
    )
    FlipTileCard(
      value = mm,
      badge = null,
      textColor = clockColor,
      accentColor = accentColor,
      fontFamily = fontFamily,
      sizeMult = sizeMult,
      scaleFactor = scaleFactor,
    )
    if (showSeconds && ss != null) {
      Surface(
        color = Color(0xFF141A28).copy(alpha = 0.85f),
        shape = RoundedCornerShape((10 * scaleFactor).dp),
        modifier = Modifier.border(
          width = 0.9.dp,
          color = accentColor.copy(alpha = 0.55f),
          shape = RoundedCornerShape((10 * scaleFactor).dp),
        ),
      ) {
        Text(
          text = ss,
          fontFamily = fontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = (18 * sizeMult).sp,
          color = accentColor,
          modifier = Modifier.padding(
            horizontal = (8 * scaleFactor).dp,
            vertical = (6 * scaleFactor).dp,
          ),
        )
      }
    }
  }
}

@Composable
private fun FlipTileCard(
  value: String,
  badge: String?,
  textColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val tileW = (76 * sizeMult).dp
  val tileH = (82 * sizeMult).dp
  val shape = RoundedCornerShape((14 * scaleFactor).dp)

  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .width(tileW)
      .height(tileH)
      .clip(shape)
      .background(
        Brush.verticalGradient(
          listOf(
            Color(0xFF1B2235),
            Color(0xFF111624),
            Color(0xFF0C101B),
          ),
        ),
      )
      .border(1.dp, textColor.copy(alpha = 0.25f), shape),
  ) {
    Text(
      text = value,
      style = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (42 * sizeMult).sp,
        color = textColor,
        shadow = Shadow(
          color = Color.Black.copy(alpha = 0.45f),
          offset = Offset(0f, 3f),
          blurRadius = 8f,
        ),
      ),
    )

    // Split-flap horizontal seam + hinge dots
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .height((1.8 * scaleFactor).dp)
        .background(Color.Black.copy(alpha = 0.72f)),
    )
    Box(
      modifier = Modifier
        .align(Alignment.CenterStart)
        .size((4 * scaleFactor).dp)
        .background(accentColor.copy(alpha = 0.65f)),
    )
    Box(
      modifier = Modifier
        .align(Alignment.CenterEnd)
        .size((4 * scaleFactor).dp)
        .background(accentColor.copy(alpha = 0.65f)),
    )

    if (badge != null) {
      Text(
        text = badge,
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = (8.5 * sizeMult).sp,
        color = accentColor,
        modifier = Modifier
          .align(Alignment.TopStart)
          .padding(start = (7 * scaleFactor).dp, top = (5 * scaleFactor).dp),
      )
    }
  }
}

@Composable
fun SolarOrbitClockFace(
  calendar: Calendar,
  formattedTime: String,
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
      val maxR = size.minDimension / 2f - 10.dp.toPx()
      val hourR = maxR * 0.96f
      val minR = maxR * 0.72f
      val secR = maxR * 0.50f

      // Orbit tracks
      drawCircle(
        color = accentColor.copy(alpha = 0.30f),
        radius = hourR,
        style = Stroke(width = (1.4 * scaleFactor).dp.toPx()),
      )
      drawCircle(
        color = clockColor.copy(alpha = 0.25f),
        radius = minR,
        style = Stroke(width = (1.1 * scaleFactor).dp.toPx()),
      )
      if (showSeconds) {
        drawCircle(
          color = clockColor.copy(alpha = 0.14f),
          radius = secR,
          style = Stroke(width = (0.9 * scaleFactor).dp.toPx()),
        )
      }

      // Hour planet
      val hAng = ((hour + minute / 60f) * 30.0 - 90.0) * PI / 180.0
      val hx = cx + (hourR * cos(hAng)).toFloat()
      val hy = cy + (hourR * sin(hAng)).toFloat()
      drawCircle(
        color = accentColor.copy(alpha = 0.28f),
        radius = (11 * scaleFactor).dp.toPx(),
        center = Offset(hx, hy),
      )
      drawCircle(
        color = accentColor,
        radius = (6 * scaleFactor).dp.toPx(),
        center = Offset(hx, hy),
      )

      // Minute moon
      val mAng = ((minute + second / 60f) * 6.0 - 90.0) * PI / 180.0
      val mx = cx + (minR * cos(mAng)).toFloat()
      val my = cy + (minR * sin(mAng)).toFloat()
      drawCircle(
        color = clockColor,
        radius = (4.2 * scaleFactor).dp.toPx(),
        center = Offset(mx, my),
      )

      // Seconds comet
      if (showSeconds) {
        val sAng = (second * 6.0 - 90.0) * PI / 180.0
        val sx = cx + (secR * cos(sAng)).toFloat()
        val sy = cy + (secR * sin(sAng)).toFloat()
        drawCircle(
          color = accentColor.copy(alpha = 0.9f),
          radius = (2.6 * scaleFactor).dp.toPx(),
          center = Offset(sx, sy),
        )
      }
    }

    Text(
      text = formattedTime.substringBeforeLast(":").let {
        if (formattedTime.count { c -> c == ':' } >= 2) it else formattedTime
      },
      style = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (24 * sizeMult).sp,
        color = clockColor,
        shadow = Shadow(
          color = accentColor.copy(alpha = 0.45f),
          offset = Offset.Zero,
          blurRadius = 14f,
        ),
      ),
    )
  }
}

@Composable
fun WordTypoClockFace(
  calendar: Calendar,
  formattedTime: String,
  clockColor: Color,
  accentColor: Color,
  fontFamily: FontFamily,
  sizeMult: Float,
  scaleFactor: Float,
) {
  val (modifierPhrase, hourWord) = formatClockInWords(calendar)
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy((2 * scaleFactor).dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy((5 * scaleFactor).dp),
    ) {
      Box(
        modifier = Modifier
          .size((6 * scaleFactor).dp)
          .clip(CircleShape)
          .background(accentColor),
      )
      Text(
        text = "IT IS $modifierPhrase",
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = (13 * sizeMult).sp,
        letterSpacing = 1.6.sp,
        color = accentColor,
        textAlign = TextAlign.Center,
      )
    }
    Text(
      text = hourWord,
      style = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = (36 * sizeMult).sp,
        letterSpacing = 1.sp,
        color = clockColor,
        textAlign = TextAlign.Center,
        shadow = Shadow(
          color = Color.Black.copy(alpha = 0.45f),
          offset = Offset(0f, 4f),
          blurRadius = 12f,
        ),
      ),
    )
    Surface(
      color = clockColor.copy(alpha = 0.14f),
      shape = RoundedCornerShape(50),
    ) {
      Text(
        text = formattedTime,
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = (11 * sizeMult).sp,
        color = clockColor.copy(alpha = 0.85f),
        modifier = Modifier.padding(horizontal = (10 * scaleFactor).dp, vertical = (3 * scaleFactor).dp),
      )
    }
  }
}

fun formatClockInWords(calendar: Calendar): Pair<String, String> {
  val min = calendar.get(Calendar.MINUTE)
  val rawHour12 = calendar.get(Calendar.HOUR).let { if (it == 0) 12 else it }
  val nextHour12 = if (rawHour12 == 12) 1 else rawHour12 + 1
  val hourNames = listOf(
    "", "ONE", "TWO", "THREE", "FOUR", "FIVE", "SIX",
    "SEVEN", "EIGHT", "NINE", "TEN", "ELEVEN", "TWELVE",
  )

  return when {
    min < 3 -> "EXACTLY" to hourNames[rawHour12]
    min < 8 -> "FIVE PAST" to hourNames[rawHour12]
    min < 13 -> "TEN PAST" to hourNames[rawHour12]
    min < 18 -> "QUARTER PAST" to hourNames[rawHour12]
    min < 23 -> "TWENTY PAST" to hourNames[rawHour12]
    min < 28 -> "TWENTY FIVE PAST" to hourNames[rawHour12]
    min < 33 -> "HALF PAST" to hourNames[rawHour12]
    min < 38 -> "TWENTY FIVE TO" to hourNames[nextHour12]
    min < 43 -> "TWENTY TO" to hourNames[nextHour12]
    min < 48 -> "QUARTER TO" to hourNames[nextHour12]
    min < 53 -> "TEN TO" to hourNames[nextHour12]
    min < 58 -> "FIVE TO" to hourNames[nextHour12]
    else -> "ALMOST" to hourNames[nextHour12]
  }
}

@Composable
fun ClockFaceMiniGlyph(
  layout: ClockLayout,
  tint: Color,
  accent: Color,
  fontFamily: FontFamily,
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier.size(34.dp),
  ) {
    when (layout) {
      ClockLayout.ANALOG_MINIMAL,
      ClockLayout.ROMAN_LUXURY,
      ClockLayout.CHRONO_SPORT,
      ClockLayout.SOLAR_ORBIT,
      ClockLayout.ANALOG_HYBRID,
      -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val r = size.minDimension / 2f - 2.dp.toPx()
          drawCircle(
            color = tint.copy(alpha = 0.7f),
            radius = r,
            style = Stroke(width = 1.6.dp.toPx()),
          )
          when (layout) {
            ClockLayout.ANALOG_HYBRID -> {
              drawArc(
                color = accent,
                startAngle = -90f,
                sweepAngle = 220f,
                useCenter = false,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round),
              )
            }
            ClockLayout.CHRONO_SPORT -> {
              drawCircle(color = accent.copy(alpha = 0.7f), radius = r * 0.24f, center = Offset(cx - r * 0.42f, cy), style = Stroke(1.2.dp.toPx()))
              drawCircle(color = tint.copy(alpha = 0.7f), radius = r * 0.24f, center = Offset(cx + r * 0.42f, cy), style = Stroke(1.2.dp.toPx()))
              drawLine(tint, Offset(cx, cy), Offset(cx + r * 0.5f, cy - r * 0.45f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
            }
            ClockLayout.SOLAR_ORBIT -> {
              drawCircle(color = tint.copy(alpha = 0.3f), radius = r * 0.62f, style = Stroke(1.dp.toPx()))
              drawCircle(color = accent, radius = 3.2.dp.toPx(), center = Offset(cx + r * 0.75f, cy - r * 0.65f))
              drawCircle(color = tint, radius = 2.4.dp.toPx(), center = Offset(cx - r * 0.45f, cy + r * 0.42f))
            }
            else -> {
              drawLine(tint, Offset(cx, cy), Offset(cx, cy - r * 0.55f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
              drawLine(accent, Offset(cx, cy), Offset(cx + r * 0.62f, cy + r * 0.15f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
              if (layout == ClockLayout.ROMAN_LUXURY) {
                drawCircle(color = accent, radius = 2.2.dp.toPx(), center = Offset(cx, cy))
              }
            }
          }
        }
        if (layout == ClockLayout.ROMAN_LUXURY) {
          Text(
            text = "XII",
            fontSize = 6.sp,
            fontWeight = FontWeight.Bold,
            color = accent,
            modifier = Modifier
              .align(Alignment.TopCenter)
              .padding(top = 4.dp),
          )
        }
      }
      ClockLayout.MATRIX_DOT -> {
        Canvas(modifier = Modifier.size(28.dp)) {
          val cols = 5
          val rows = 4
          val stepX = size.width / cols
          val stepY = size.height / rows
          for (r in 0 until rows) {
            for (c in 0 until cols) {
              val lit = (r + c) % 2 == 0 || c == 2
              drawCircle(
                color = if (lit) accent else tint.copy(alpha = 0.25f),
                radius = 1.9.dp.toPx(),
                center = Offset((c + 0.5f) * stepX, (r + 0.5f) * stepY),
              )
            }
          }
        }
      }
      ClockLayout.RETRO_FLIP -> {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
          repeat(2) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .width(14.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(tint.copy(alpha = 0.22f))
                .border(0.8.dp, tint.copy(alpha = 0.5f), RoundedCornerShape(3.dp)),
            ) {
              Text(
                text = if (it == 0) "09" else "41",
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold,
                color = tint,
              )
            }
          }
        }
      }
      ClockLayout.WORD_TYPO -> {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("IT IS", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, color = accent)
          Text("NINE", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, color = tint)
        }
      }
      ClockLayout.BOLD_STACKED -> {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text("09", fontSize = 11.sp, lineHeight = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily, color = tint)
          Text("41", fontSize = 11.sp, lineHeight = 11.sp, fontWeight = FontWeight.Bold, fontFamily = fontFamily, color = accent)
        }
      }
      ClockLayout.OUTLINE_HOLLOW -> {
        Text(
          text = "09",
          style = TextStyle(
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = fontFamily,
            color = tint,
            drawStyle = Stroke(width = 2f),
          ),
        )
      }
      ClockLayout.DUOTONE_SPLIT -> {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text("09", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = tint)
          Spacer(modifier = Modifier.width(2.dp))
          Box(modifier = Modifier.width(1.5.dp).height(11.dp).background(accent))
          Spacer(modifier = Modifier.width(2.dp))
          Text("41", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = accent)
        }
      }
      ClockLayout.SIDE_EDITORIAL -> {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(modifier = Modifier.width(2.dp).height(15.dp).background(accent))
          Spacer(modifier = Modifier.width(3.dp))
          Text("9:41", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = tint)
        }
      }
      ClockLayout.NEON_RADAR -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val r = size.minDimension / 2f - 2.dp.toPx()
          drawCircle(color = accent.copy(alpha = 0.7f), radius = r, style = Stroke(1.3.dp.toPx()))
          drawCircle(color = tint.copy(alpha = 0.4f), radius = r * 0.55f, style = Stroke(1.dp.toPx()))
          drawLine(accent, Offset(cx, cy), Offset(cx + r * 0.7f, cy - r * 0.5f), strokeWidth = 1.6.dp.toPx())
          drawCircle(color = accent, radius = 2.dp.toPx(), center = Offset(cx + r * 0.35f, cy - r * 0.25f))
        }
      }
      ClockLayout.SEVEN_SEGMENT -> {
        Text(
          text = "8:08",
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.ExtraBold,
          fontSize = 10.sp,
          color = accent,
        )
      }
      ClockLayout.COMPASS_ASTRO -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val r = size.minDimension / 2f - 2.dp.toPx()
          drawCircle(color = tint.copy(alpha = 0.65f), radius = r, style = Stroke(1.4.dp.toPx()))
          drawLine(accent, Offset(cx, cy - r * 0.75f), Offset(cx, cy + r * 0.75f), strokeWidth = 1.4.dp.toPx())
          drawLine(tint, Offset(cx - r * 0.6f, cy), Offset(cx + r * 0.6f, cy), strokeWidth = 1.2.dp.toPx())
        }
      }
      ClockLayout.WATER_WAVE -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val r = size.minDimension / 2f - 2.dp.toPx()
          drawArc(
            color = accent.copy(alpha = 0.55f),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = true,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2, r * 2),
          )
          drawCircle(color = tint.copy(alpha = 0.75f), radius = r, style = Stroke(1.5.dp.toPx()))
        }
      }
      ClockLayout.BINARY_GEEK -> {
        Canvas(modifier = Modifier.size(26.dp)) {
          val cols = 4
          val rows = 3
          val stepX = size.width / cols
          val stepY = size.height / rows
          for (r in 0 until rows) {
            for (c in 0 until cols) {
              val on = (r * 3 + c) % 2 == 1
              drawRoundRect(
                color = if (on) accent else tint.copy(alpha = 0.25f),
                topLeft = Offset(c * stepX + 1.5f, r * stepY + 1.5f),
                size = Size(stepX - 3f, stepY - 3f),
                cornerRadius = CornerRadius(2f, 2f),
              )
            }
          }
        }
      }
      ClockLayout.KALEIDO_MANDALA -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = size.width / 2f
          val cy = size.height / 2f
          val r = size.minDimension / 2f - 2.dp.toPx()
          for (i in 0 until 8) {
            val ang = i * 45.0 * PI / 180.0
            drawCircle(
              color = if (i % 2 == 0) accent.copy(alpha = 0.8f) else tint.copy(alpha = 0.6f),
              radius = 2.2.dp.toPx(),
              center = Offset(cx + (r * 0.72f * cos(ang)).toFloat(), cy + (r * 0.72f * sin(ang)).toFloat()),
            )
          }
          drawCircle(color = tint.copy(alpha = 0.7f), radius = r * 0.42f, style = Stroke(1.2.dp.toPx()))
        }
      }
      ClockLayout.ARC_GAUGE -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val r = size.minDimension / 2f - 3.dp.toPx()
          val cx = size.width / 2f
          val cy = size.height / 2f
          drawArc(
            color = tint.copy(alpha = 0.75f),
            startAngle = 135f,
            sweepAngle = 210f,
            useCenter = false,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2, r * 2),
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
          )
          drawArc(
            color = accent,
            startAngle = 135f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.62f, cy - r * 0.62f),
            size = Size(r * 1.24f, r * 1.24f),
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
          )
        }
      }
      ClockLayout.VERTICAL_RAIL -> {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(modifier = Modifier.width(2.dp).height(18.dp).background(accent))
          Spacer(modifier = Modifier.width(3.dp))
          Column {
            Text("09", fontSize = 9.sp, lineHeight = 9.sp, fontWeight = FontWeight.Black, color = tint)
            Box(
              modifier = Modifier
                .background(accent, RoundedCornerShape(3.dp))
                .padding(horizontal = 3.dp),
            ) {
              Text("41", fontSize = 6.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF101420))
            }
          }
        }
      }
      else -> {
        Text(
          text = "9:41",
          fontFamily = fontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 11.sp,
          color = tint,
        )
      }
    }
  }
}
