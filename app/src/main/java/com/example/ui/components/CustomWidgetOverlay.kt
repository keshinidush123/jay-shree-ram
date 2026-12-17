package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeviceBatteryInfo
import com.example.model.ClockFont
import com.example.model.CustomWidgetPreset
import com.example.model.LockCraftCatalog
import com.example.model.LockScreenConfig
import com.example.model.NowBarTrack
import com.example.model.WidgetKind
import com.example.model.WidgetShape
import com.example.model.WidgetSurfaceStyle
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Immutable
data class CustomWidgetStudioActions(
  val onToggleShowOnLock: (Boolean) -> Unit,
  val onApplyPreset: (CustomWidgetPreset) -> Unit,
  val onRandomize: () -> Unit,
  val onSelectKind: (WidgetKind) -> Unit,
  val onSelectStyle: (WidgetSurfaceStyle) -> Unit,
  val onSelectShape: (WidgetShape) -> Unit,
  val onSelectFont: (ClockFont) -> Unit,
  val onSelectPrimaryColor: (Long) -> Unit,
  val onSelectSecondaryColor: (Long) -> Unit,
  val onSelectTextColor: (Long) -> Unit,
  val onUpdateOpacity: (Float) -> Unit,
  val onUpdateBorderWidth: (Float) -> Unit,
  val onUpdateCornerRadius: (Float) -> Unit,
  val onUpdateScale: (Float) -> Unit,
  val onUpdateWidthFraction: (Float) -> Unit,
  val onUpdatePosX: (Float) -> Unit,
  val onUpdatePosY: (Float) -> Unit,
  val onToggleShowTitle: (Boolean) -> Unit,
  val onToggleShowSubtitle: (Boolean) -> Unit,
  val onToggleShowIcon: (Boolean) -> Unit,
  val onToggleShowProgressBar: (Boolean) -> Unit,
  val onUpdateCustomTitle: (String) -> Unit,
  val onUpdateCustomSubtitle: (String) -> Unit,
  val onUpdateFocusMinutes: (Int) -> Unit,
  val onToggle24Hour: (Boolean) -> Unit,
  val onResetPosition: () -> Unit,
  val onPinToHomeScreen: () -> Unit,
  val onSyncHomeWidgets: () -> Unit,
)

fun resolveWidgetComposeShape(
  shape: WidgetShape,
  cornerRadiusDp: Float,
  scale: Float,
): Shape {
  val r = (cornerRadiusDp * scale).coerceIn(0f, 44f).dp
  return when (shape) {
    WidgetShape.SQUIRCLE -> RoundedCornerShape(r)
    WidgetShape.CAPSULE -> RoundedCornerShape(50)
    WidgetShape.SHARP_TECH -> RoundedCornerShape((cornerRadiusDp.coerceAtMost(10f) * scale).dp)
    WidgetShape.NOTCH_CARD -> RoundedCornerShape(
      topStart = (cornerRadiusDp * 1.25f * scale).coerceIn(4f, 40f).dp,
      topEnd = (4f * scale).dp,
      bottomStart = (4f * scale).dp,
      bottomEnd = (cornerRadiusDp * 1.25f * scale).coerceIn(4f, 40f).dp,
    )
    WidgetShape.HEX_BEVEL -> CutCornerShape((cornerRadiusDp * 0.68f * scale).coerceIn(4f, 22f).dp)
    WidgetShape.RECTANGLE -> RoundedCornerShape(0.dp)
  }
}

@Composable
fun CustomWidgetCard(
  config: LockScreenConfig,
  batteryInfo: DeviceBatteryInfo,
  nowBarTrack: NowBarTrack,
  scaleFactor: Float,
  isDraggable: Boolean,
  containerWidthPx: Float = 1f,
  containerHeightPx: Float = 1f,
  onMoveBy: (deltaXFrac: Float, deltaYFrac: Float) -> Unit = { _, _ -> },
  onTapWidget: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  val primaryColor = Color(config.widgetPrimaryColorHex)
  val secondaryColor = Color(config.widgetSecondaryColorHex)
  val rawTextColor = Color(config.widgetTextColorHex)
  val textColor =
    if (config.widgetStyle == WidgetSurfaceStyle.SOFT_PASTEL && config.widgetTextColorHex == 0xFFF4F6FBL) {
      Color(0xFF16202A)
    } else {
      rawTextColor
    }
  val mutedTextColor = textColor.copy(alpha = 0.74f)
  val opacity = config.widgetOpacity.coerceIn(0.25f, 1.0f)

  val smoothScale by animateFloatAsState(
    targetValue = (scaleFactor * config.widgetScale.coerceIn(0.75f, 1.35f)).coerceIn(0.54f, 1.45f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "custom_widget_scale",
  )

  var isDragging by remember { mutableStateOf(false) }
  val dragScale by animateFloatAsState(
    targetValue = if (isDragging) 1.03f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "custom_widget_drag_scale",
  )

  val widgetShape = resolveWidgetComposeShape(
    shape = config.widgetShape,
    cornerRadiusDp = config.widgetCornerRadiusDp,
    scale = smoothScale,
  )

  val bgBrush = when (config.widgetStyle) {
    WidgetSurfaceStyle.FROSTED_GLASS ->
      Brush.linearGradient(
        listOf(
          Color(0xFF1A2238).copy(alpha = (opacity * 0.84f).coerceIn(0.20f, 0.96f)),
          Color(0xFF111626).copy(alpha = (opacity * 0.78f).coerceIn(0.20f, 0.94f)),
        ),
      )
    WidgetSurfaceStyle.AMOLED_DARK ->
      Brush.linearGradient(
        listOf(
          Color(0xFF04060A).copy(alpha = opacity),
          Color(0xFF090D16).copy(alpha = opacity),
        ),
      )
    WidgetSurfaceStyle.AURORA_GRADIENT ->
      Brush.linearGradient(
        listOf(
          primaryColor.copy(alpha = (opacity * 0.34f).coerceIn(0.16f, 0.55f)),
          Color(0xFF161B33).copy(alpha = opacity),
          secondaryColor.copy(alpha = (opacity * 0.36f).coerceIn(0.16f, 0.55f)),
        ),
      )
    WidgetSurfaceStyle.NEON_CYBER ->
      Brush.linearGradient(
        listOf(
          Color(0xFF090E1C).copy(alpha = opacity),
          Color(0xFF12182D).copy(alpha = opacity),
        ),
      )
    WidgetSurfaceStyle.SOFT_PASTEL ->
      Brush.linearGradient(
        listOf(
          Color(0xFFF3F6FE).copy(alpha = opacity),
          Color(0xFFE4ECFA).copy(alpha = opacity),
        ),
      )
    WidgetSurfaceStyle.MINIMAL_CLEAR ->
      Brush.linearGradient(
        listOf(
          Color(0xFF0D121D).copy(alpha = (opacity * 0.45f).coerceIn(0.14f, 0.65f)),
          Color(0xFF0D121D).copy(alpha = (opacity * 0.38f).coerceIn(0.12f, 0.60f)),
        ),
      )
  }

  val borderColor by animateColorAsState(
    targetValue = if (isDragging) primaryColor else primaryColor.copy(alpha = 0.78f),
    label = "widget_border_color",
  )

  val borderBrush = Brush.linearGradient(
    listOf(borderColor, secondaryColor.copy(alpha = 0.72f)),
  )

  val now = remember { Date() }
  val timeText = SimpleDateFormat(
    if (config.widgetIs24Hour) "HH:mm" else "h:mm a",
    Locale.getDefault(),
  ).format(now)
  val dateText = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(now)
  val cal = Calendar.getInstance()
  val dayFraction =
    ((cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)) / 1440f).coerceIn(0f, 1f)

  val iconVector = when (config.widgetKind) {
    WidgetKind.QUICK_STATS -> Icons.Rounded.Dashboard
    WidgetKind.DIGITAL_CLOCK_DATE -> Icons.Rounded.Schedule
    WidgetKind.BATTERY_POWER ->
      if (batteryInfo.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd
    WidgetKind.WEATHER_SKY -> Icons.Rounded.WbSunny
    WidgetKind.FOCUS_TIMER -> Icons.Rounded.SelfImprovement
    WidgetKind.MUSIC_NOW -> Icons.Rounded.MusicNote
    WidgetKind.CUSTOM_NOTE -> Icons.Rounded.FormatQuote
    WidgetKind.COUNTDOWN_DAY -> Icons.Rounded.CalendarToday
  }

  val headlineText: String
  val metricText: String
  val subtitleText: String
  val progressFraction: Float

  when (config.widgetKind) {
    WidgetKind.QUICK_STATS -> {
      headlineText = config.widgetCustomTitle.ifBlank { "Dashboard" }
      metricText = timeText
      subtitleText = "${batteryInfo.levelPercent}% Battery • ${config.widgetFocusMinutes}m Focus"
      progressFraction = batteryInfo.levelPercent / 100f
    }
    WidgetKind.DIGITAL_CLOCK_DATE -> {
      headlineText = dateText
      metricText = timeText
      subtitleText = config.widgetCustomSubtitle.ifBlank { "Every moment counts" }
      progressFraction = dayFraction
    }
    WidgetKind.BATTERY_POWER -> {
      headlineText = "Battery Health"
      metricText = "${batteryInfo.levelPercent}%"
      subtitleText = if (batteryInfo.isCharging) "Fast Charging Active" else "Device Power Normal"
      progressFraction = batteryInfo.levelPercent / 100f
    }
    WidgetKind.WEATHER_SKY -> {
      headlineText = "Clear Sky"
      metricText = "27°C"
      subtitleText = "Feels 28° • High 31° / Low 21°"
      progressFraction = 0.72f
    }
    WidgetKind.FOCUS_TIMER -> {
      headlineText = config.widgetCustomTitle.ifBlank { "Deep Focus" }
      metricText = "${config.widgetFocusMinutes}:00"
      subtitleText = config.widgetCustomSubtitle.ifBlank { "Mindful uninterrupted session" }
      progressFraction = (config.widgetFocusMinutes / 60f).coerceIn(0.15f, 1f)
    }
    WidgetKind.MUSIC_NOW -> {
      headlineText = nowBarTrack.title
      metricText = "Now Playing"
      subtitleText = nowBarTrack.artist
      progressFraction = 0.42f
    }
    WidgetKind.CUSTOM_NOTE -> {
      headlineText = config.widgetCustomTitle.ifBlank { "Note" }
      metricText = config.widgetCustomSubtitle.ifBlank { "Stay focused, stay curious" }
      subtitleText = dateText
      progressFraction = 1f
    }
    WidgetKind.COUNTDOWN_DAY -> {
      headlineText = "Day Progress"
      metricText = "${(dayFraction * 100).roundToInt()}%"
      subtitleText = config.widgetCustomSubtitle.ifBlank { dateText }
      progressFraction = dayFraction
    }
  }

  Surface(
    color = Color.Transparent,
    shape = widgetShape,
    shadowElevation = if (isDragging) 12.dp else 4.dp,
    modifier = modifier
      .testTag("lock_custom_widget")
      .graphicsLayer {
        scaleX = dragScale
        scaleY = dragScale
      }
      .clip(widgetShape)
      .background(bgBrush, shape = widgetShape)
      .then(
        if (config.widgetBorderWidthDp > 0.05f || isDragging) {
          Modifier.border(
            width = (if (isDragging) config.widgetBorderWidthDp + 0.6f else config.widgetBorderWidthDp)
              .coerceIn(0.5f, 4f).dp,
            brush = borderBrush,
            shape = widgetShape,
          )
        } else {
          Modifier
        },
      )
      .then(
        if (isDraggable) {
          Modifier.pointerInput(containerWidthPx, containerHeightPx) {
            detectDragGestures(
              onDragStart = { isDragging = true },
              onDragEnd = { isDragging = false },
              onDragCancel = { isDragging = false },
              onDrag = { change, dragAmount ->
                change.consume()
                onMoveBy(
                  dragAmount.x / containerWidthPx.coerceAtLeast(1f),
                  dragAmount.y / containerHeightPx.coerceAtLeast(1f),
                )
              },
            )
          }
        } else {
          Modifier
        },
      )
      .then(
        if (onTapWidget != null) Modifier.clickable(onClick = onTapWidget) else Modifier,
      ),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(
          horizontal = (14f * smoothScale).coerceIn(10f, 22f).dp,
          vertical = (11f * smoothScale).coerceIn(8f, 18f).dp,
        ),
      verticalArrangement = Arrangement.spacedBy((4f * smoothScale).coerceIn(2f, 8f).dp),
    ) {
      if (config.widgetShowTitle) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy((7f * smoothScale).dp),
        ) {
          if (config.widgetShowIcon) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size((24f * smoothScale).coerceIn(18f, 34f).dp)
                .clip(CircleShape)
                .background(primaryColor.copy(alpha = 0.22f)),
            ) {
              Icon(
                imageVector = iconVector,
                contentDescription = config.widgetKind.label,
                tint = primaryColor,
                modifier = Modifier.size((14f * smoothScale).coerceIn(11f, 20f).dp),
              )
            }
          }
          Text(
            text = headlineText,
            color = mutedTextColor,
            fontFamily = config.widgetFont.fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (12f * smoothScale).coerceIn(9.5f, 16f).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }
      }

      val isLongTextMetric =
        config.widgetKind == WidgetKind.CUSTOM_NOTE || config.widgetKind == WidgetKind.MUSIC_NOW
      Text(
        text = metricText,
        color = textColor,
        fontFamily = config.widgetFont.fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (
          if (isLongTextMetric) 16f * smoothScale else 24f * smoothScale
          ).coerceIn(13f, 36f).sp,
        maxLines = if (isLongTextMetric) 2 else 1,
        overflow = TextOverflow.Ellipsis,
      )

      if (config.widgetShowSubtitle) {
        Text(
          text = subtitleText,
          color = mutedTextColor,
          fontFamily = config.widgetFont.fontFamily,
          fontSize = (11f * smoothScale).coerceIn(8.5f, 15f).sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      if (config.widgetShowProgressBar) {
        Spacer(modifier = Modifier.height((2f * smoothScale).dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height((6f * smoothScale).coerceIn(4f, 10f).dp)
            .clip(RoundedCornerShape(50))
            .background(textColor.copy(alpha = 0.16f)),
        ) {
          Box(
            modifier = Modifier
              .fillMaxHeight()
              .fillMaxWidth(progressFraction.coerceIn(0.05f, 1f))
              .clip(RoundedCornerShape(50))
              .background(Brush.linearGradient(listOf(primaryColor, secondaryColor))),
          )
        }
      }
    }
  }
}

@Composable
fun CustomWidgetStudioSection(
  config: LockScreenConfig,
  batteryInfo: DeviceBatteryInfo,
  nowBarTrack: NowBarTrack,
  actions: CustomWidgetStudioActions,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    WidgetStudioHeading("Home & Lock Screen Custom Widget")

    // Live Launcher / Lock Widget Preview Box
    Surface(
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.linearGradient(
              listOf(
                Color(0xFF0E1528),
                Color(0xFF192340),
                Color(0xFF11192D),
              ),
            ),
          )
          .padding(14.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "LIVE WIDGET PREVIEW",
              style = MaterialTheme.typography.labelSmall,
              color = Color.White.copy(alpha = 0.72f),
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = "${config.widgetKind.label} • ${config.widgetShape.label}",
              style = MaterialTheme.typography.labelSmall,
              color = Color(config.widgetPrimaryColorHex),
              fontWeight = FontWeight.SemiBold,
            )
          }
          CustomWidgetCard(
            config = config,
            batteryInfo = batteryInfo,
            nowBarTrack = nowBarTrack,
            scaleFactor = 0.94f,
            isDraggable = false,
            modifier = Modifier.fillMaxWidth(config.widgetWidthFraction.coerceIn(0.62f, 1.0f)),
          )
        }
      }
    }

    // Pin to Home Screen & Sync & Remix actions
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Button(
        onClick = actions.onPinToHomeScreen,
        modifier = Modifier
          .weight(1.35f)
          .testTag("pin_home_widget_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.AddToHomeScreen,
          contentDescription = null,
          modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text("Pin to Home", maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      OutlinedButton(
        onClick = actions.onSyncHomeWidgets,
        modifier = Modifier
          .weight(1f)
          .testTag("sync_home_widget_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Sync,
          contentDescription = null,
          modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text("Sync", maxLines = 1)
      }
      OutlinedButton(
        onClick = actions.onRandomize,
        modifier = Modifier
          .weight(0.95f)
          .testTag("randomize_widget_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Shuffle,
          contentDescription = null,
          modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text("Mix", maxLines = 1)
      }
    }

    WidgetToggleRow(
      title = "Show on Lock Screen",
      subtitle = "Display & drag custom widget directly on your lock screen",
      checked = config.showLockCustomWidget,
      onCheckedChange = actions.onToggleShowOnLock,
      testTag = "toggle_lock_custom_widget",
    )

    // Presets
    WidgetStudioHeading("Quick Widget Presets")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(LockCraftCatalog.customWidgetPresets, key = { it.id }) { preset ->
        val selected =
          config.widgetKind == preset.kind &&
            config.widgetStyle == preset.style &&
            config.widgetShape == preset.shape
        FilterChip(
          selected = selected,
          onClick = { actions.onApplyPreset(preset) },
          label = { Text(preset.label) },
          modifier = Modifier.testTag("widget_preset_${preset.id}"),
        )
      }
    }

    // Widget Type
    WidgetStudioHeading("Widget Content Type")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(WidgetKind.entries, key = { it.name }) { kind ->
        FilterChip(
          selected = config.widgetKind == kind,
          onClick = { actions.onSelectKind(kind) },
          label = { Text(kind.label) },
          modifier = Modifier.testTag("widget_kind_${kind.name.lowercase()}"),
        )
      }
    }

    // Surface Style
    WidgetStudioHeading("Widget Surface Style")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(WidgetSurfaceStyle.entries, key = { it.name }) { style ->
        FilterChip(
          selected = config.widgetStyle == style,
          onClick = { actions.onSelectStyle(style) },
          label = { Text(style.label) },
          modifier = Modifier.testTag("widget_style_${style.name.lowercase()}"),
        )
      }
    }

    // Shape Cards with Live Visual Outline
    WidgetStudioHeading("Widget Shape")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(WidgetShape.entries, key = { it.name }) { shape ->
        val selected = config.widgetShape == shape
        val previewShape = resolveWidgetComposeShape(
          shape = shape,
          cornerRadiusDp = 14f,
          scale = 1f,
        )
        Surface(
          color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
          } else {
            MaterialTheme.colorScheme.surfaceVariant
          },
          shape = RoundedCornerShape(14.dp),
          border = if (selected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
          } else {
            null
          },
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable { actions.onSelectShape(shape) }
            .testTag("widget_shape_${shape.name.lowercase()}"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Box(
              modifier = Modifier
                .width(42.dp)
                .height(22.dp)
                .clip(previewShape)
                .background(
                  Brush.linearGradient(
                    listOf(
                      Color(config.widgetPrimaryColorHex).copy(alpha = 0.85f),
                      Color(config.widgetSecondaryColorHex).copy(alpha = 0.85f),
                    ),
                  ),
                ),
            )
            Text(
              text = shape.label,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
          }
        }
      }
    }

    // Typography
    WidgetStudioHeading("Widget Font")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(ClockFont.entries, key = { it.name }) { font ->
        val selected = config.widgetFont == font
        Surface(
          color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
          } else {
            MaterialTheme.colorScheme.surfaceVariant
          },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable { actions.onSelectFont(font) }
            .testTag("widget_font_${font.name.lowercase()}"),
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "Aa",
              fontFamily = font.fontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 15.sp,
            )
            Text(
              text = font.label,
              fontSize = 11.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }

    // Custom Text Fields & Focus/Clock options
    WidgetStudioHeading("Widget Text & Data")
    OutlinedTextField(
      value = config.widgetCustomTitle,
      onValueChange = actions.onUpdateCustomTitle,
      label = { Text("Custom Header / Title") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("widget_custom_title_input"),
    )
    OutlinedTextField(
      value = config.widgetCustomSubtitle,
      onValueChange = actions.onUpdateCustomSubtitle,
      label = { Text("Custom Note / Subtitle") },
      singleLine = true,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("widget_custom_subtitle_input"),
    )

    if (config.widgetKind == WidgetKind.FOCUS_TIMER || config.widgetKind == WidgetKind.QUICK_STATS) {
      WidgetSliderRow(
        label = "Focus Duration",
        valueText = "${config.widgetFocusMinutes} min",
        value = config.widgetFocusMinutes.toFloat(),
        valueRange = 5f..90f,
        onValueChange = { actions.onUpdateFocusMinutes(it.roundToInt()) },
      )
    }

    WidgetToggleRow(
      title = "24-Hour Widget Clock",
      subtitle = "Use 24-hour time inside Clock & Dashboard widgets",
      checked = config.widgetIs24Hour,
      onCheckedChange = actions.onToggle24Hour,
      testTag = "toggle_widget_24h",
    )

    // Colors
    WidgetStudioHeading("Primary Accent Color")
    WidgetColorRow(
      selectedHex = config.widgetPrimaryColorHex,
      onSelect = actions.onSelectPrimaryColor,
      prefixTag = "widget_primary_color",
    )

    WidgetStudioHeading("Secondary Gradient Color")
    WidgetColorRow(
      selectedHex = config.widgetSecondaryColorHex,
      onSelect = actions.onSelectSecondaryColor,
      prefixTag = "widget_secondary_color",
    )

    WidgetStudioHeading("Widget Text Color")
    WidgetColorRow(
      selectedHex = config.widgetTextColorHex,
      onSelect = actions.onSelectTextColor,
      prefixTag = "widget_text_color",
    )

    // Element Visibility
    WidgetStudioHeading("Widget Elements")
    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        WidgetToggleRow(
          title = "Show Header Title",
          subtitle = "Top label inside widget",
          checked = config.widgetShowTitle,
          onCheckedChange = actions.onToggleShowTitle,
          testTag = "toggle_widget_title",
        )
        WidgetToggleRow(
          title = "Show Icon Badge",
          subtitle = "Circular glyph next to header",
          checked = config.widgetShowIcon,
          onCheckedChange = actions.onToggleShowIcon,
          testTag = "toggle_widget_icon",
        )
        WidgetToggleRow(
          title = "Show Subtitle",
          subtitle = "Secondary status or quote line",
          checked = config.widgetShowSubtitle,
          onCheckedChange = actions.onToggleShowSubtitle,
          testTag = "toggle_widget_subtitle",
        )
        WidgetToggleRow(
          title = "Show Progress Bar",
          subtitle = "Gradient battery, day, or focus bar",
          checked = config.widgetShowProgressBar,
          onCheckedChange = actions.onToggleShowProgressBar,
          testTag = "toggle_widget_progress",
        )
      }
    }

    // Geometry & Position
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      WidgetStudioHeading("Size, Opacity & Lock Position")
      TextButton(
        onClick = actions.onResetPosition,
        modifier = Modifier.testTag("reset_widget_transform_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text("Reset")
      }
    }

    WidgetSliderRow(
      label = "Widget Text & Icon Scale",
      valueText = "${(config.widgetScale * 100f).roundToInt()}%",
      value = config.widgetScale,
      valueRange = 0.75f..1.35f,
      onValueChange = actions.onUpdateScale,
    )
    WidgetSliderRow(
      label = "Widget Width",
      valueText = "${(config.widgetWidthFraction * 100f).roundToInt()}%",
      value = config.widgetWidthFraction,
      valueRange = 0.45f..0.94f,
      onValueChange = actions.onUpdateWidthFraction,
    )
    WidgetSliderRow(
      label = "Surface Opacity",
      valueText = "${(config.widgetOpacity * 100f).roundToInt()}%",
      value = config.widgetOpacity,
      valueRange = 0.25f..1.0f,
      onValueChange = actions.onUpdateOpacity,
    )
    WidgetSliderRow(
      label = "Border Thickness",
      valueText = String.format(Locale.US, "%.1f dp", config.widgetBorderWidthDp),
      value = config.widgetBorderWidthDp,
      valueRange = 0f..3.5f,
      onValueChange = actions.onUpdateBorderWidth,
    )
    WidgetSliderRow(
      label = "Corner Roundness",
      valueText = "${config.widgetCornerRadiusDp.roundToInt()} dp",
      value = config.widgetCornerRadiusDp,
      valueRange = 4f..36f,
      onValueChange = actions.onUpdateCornerRadius,
    )
    WidgetSliderRow(
      label = "Lock Horizontal (X)",
      valueText = "${(config.widgetPosX * 100f).roundToInt()}%",
      value = config.widgetPosX,
      valueRange = 0.12f..0.88f,
      onValueChange = actions.onUpdatePosX,
    )
    WidgetSliderRow(
      label = "Lock Vertical (Y)",
      valueText = "${(config.widgetPosY * 100f).roundToInt()}%",
      value = config.widgetPosY,
      valueRange = 0.12f..0.85f,
      onValueChange = actions.onUpdatePosY,
    )
  }
}

@Composable
private fun WidgetStudioHeading(text: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    Box(
      modifier = Modifier
        .width(3.dp)
        .height(14.dp)
        .clip(RoundedCornerShape(50))
        .background(
          Brush.verticalGradient(
            listOf(
              MaterialTheme.colorScheme.primary,
              MaterialTheme.colorScheme.secondary,
            ),
          ),
        ),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}

@Composable
private fun WidgetToggleRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  val borderColor by animateColorAsState(
    targetValue = if (checked) {
      MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    } else {
      MaterialTheme.colorScheme.outlineVariant
    },
    label = "widget_studio_toggle_border",
  )
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(1.dp, borderColor),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onCheckedChange(!checked) },
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = Modifier.testTag(testTag),
      )
    }
  }
}

@Composable
private fun WidgetSliderRow(
  label: String,
  valueText: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Medium,
      )
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
        shape = RoundedCornerShape(50),
      ) {
        Text(
          text = valueText,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
      }
    }
    Slider(
      value = value.coerceIn(valueRange.start, valueRange.endInclusive),
      onValueChange = onValueChange,
      valueRange = valueRange,
    )
  }
}

@Composable
private fun WidgetColorRow(
  selectedHex: Long,
  onSelect: (Long) -> Unit,
  prefixTag: String,
) {
  LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    items(LockCraftCatalog.clockColorSwatches, key = { it.id }) { swatch ->
      val selected = selectedHex == swatch.colorHex
      Box(
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .size(34.dp)
          .clip(CircleShape)
          .background(Color(swatch.colorHex))
          .border(
            width = if (selected) 2.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
            shape = CircleShape,
          )
          .clickable { onSelect(swatch.colorHex) }
          .testTag("${prefixTag}_${swatch.id}"),
        contentAlignment = Alignment.Center,
      ) {
        if (selected) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = swatch.label,
            tint = if (swatch.id == "ink") Color.White else Color(0xFF11131E),
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}
