package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallet
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.BatteryChargingFull
import androidx.compose.material.icons.outlined.BatteryStd
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DoNotDisturbOn
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.VolumeDown
import androidx.compose.material.icons.outlined.VolumeMute
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Wallet
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeMute
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.sharp.BatteryChargingFull
import androidx.compose.material.icons.sharp.BatteryStd
import androidx.compose.material.icons.sharp.Calculate
import androidx.compose.material.icons.sharp.CameraAlt
import androidx.compose.material.icons.sharp.DoNotDisturbOn
import androidx.compose.material.icons.sharp.FlashlightOn
import androidx.compose.material.icons.sharp.Lock
import androidx.compose.material.icons.sharp.Notifications
import androidx.compose.material.icons.sharp.QrCodeScanner
import androidx.compose.material.icons.sharp.SelfImprovement
import androidx.compose.material.icons.sharp.VolumeDown
import androidx.compose.material.icons.sharp.VolumeMute
import androidx.compose.material.icons.sharp.VolumeOff
import androidx.compose.material.icons.sharp.VolumeUp
import androidx.compose.material.icons.sharp.Wallet
import androidx.compose.material.icons.sharp.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.IconPackStyle
import com.example.model.LockIconShape
import com.example.model.LockScreenConfig
import com.example.model.ShortcutAction
import com.example.model.VolumePanelEffect
import com.example.model.VolumePanelOrientation
import com.example.model.VolumePanelPreset
import com.example.model.VolumePanelShape
import com.example.model.VolumePanelStyle
import com.example.model.VolumeRingerMode
import com.example.model.VolumeTrackStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Immutable
data class IconPackColors(
  val containerColor: Color,
  val borderColor: Color,
  val borderWidthDp: Float,
  val iconTint: Color,
  val hasNeonGlow: Boolean,
)

fun lockIconShapeFor(shape: LockIconShape): Shape =
  when (shape) {
    LockIconShape.CIRCLE -> CircleShape
    LockIconShape.SQUIRCLE -> RoundedCornerShape(percent = 32)
    LockIconShape.ROUNDED_BOX -> RoundedCornerShape(percent = 20)
    LockIconShape.HEXAGON -> LockPolygonShape(sides = 6, rotationDeg = -90f)
    LockIconShape.DIAMOND -> LockPolygonShape(sides = 4, rotationDeg = 0f)
    LockIconShape.PILL -> RoundedCornerShape(percent = 50)
  }

fun iconPackColorsFor(
  pack: IconPackStyle,
  baseTint: Color,
  accentColor: Color,
  isActive: Boolean,
): IconPackColors {
  if (isActive) {
    return IconPackColors(
      containerColor = Color.White,
      borderColor = accentColor,
      borderWidthDp = 1.4f,
      iconTint = Color(0xFF11131E),
      hasNeonGlow = pack == IconPackStyle.NEON_GLOW,
    )
  }
  return when (pack) {
    IconPackStyle.ROUNDED_CLASSIC ->
      IconPackColors(
        containerColor = Color.Black.copy(alpha = 0.36f),
        borderColor = baseTint.copy(alpha = 0.30f),
        borderWidthDp = 0.9f,
        iconTint = baseTint,
        hasNeonGlow = false,
      )
    IconPackStyle.OUTLINE_LINE ->
      IconPackColors(
        containerColor = Color.Black.copy(alpha = 0.14f),
        borderColor = baseTint.copy(alpha = 0.72f),
        borderWidthDp = 1.4f,
        iconTint = baseTint,
        hasNeonGlow = false,
      )
    IconPackStyle.DUOTONE_FILLED ->
      IconPackColors(
        containerColor = accentColor.copy(alpha = 0.32f),
        borderColor = accentColor.copy(alpha = 0.65f),
        borderWidthDp = 1.1f,
        iconTint = Color.White,
        hasNeonGlow = false,
      )
    IconPackStyle.NEON_GLOW ->
      IconPackColors(
        containerColor = Color(0xBB090D1A),
        borderColor = accentColor.copy(alpha = 0.95f),
        borderWidthDp = 1.6f,
        iconTint = accentColor,
        hasNeonGlow = true,
      )
    IconPackStyle.PASTEL_SOFT ->
      IconPackColors(
        containerColor = Color(0xD8E8EEF9),
        borderColor = Color.White.copy(alpha = 0.75f),
        borderWidthDp = 1.0f,
        iconTint = Color(0xFF1A2238),
        hasNeonGlow = false,
      )
    IconPackStyle.RETRO_MONO ->
      IconPackColors(
        containerColor = Color(0xDF10141F),
        borderColor = baseTint.copy(alpha = 0.55f),
        borderWidthDp = 1.2f,
        iconTint = Color(0xFF8FF5C5),
        hasNeonGlow = false,
      )
  }
}

fun resolveShortcutIcon(action: ShortcutAction, pack: IconPackStyle): ImageVector =
  when (pack) {
    IconPackStyle.OUTLINE_LINE -> when (action) {
      ShortcutAction.FLASHLIGHT -> Icons.Outlined.FlashlightOn
      ShortcutAction.CAMERA -> Icons.Outlined.CameraAlt
      ShortcutAction.CALCULATOR -> Icons.Outlined.Calculate
      ShortcutAction.DND -> Icons.Outlined.DoNotDisturbOn
      ShortcutAction.WALLET -> Icons.Outlined.Wallet
      ShortcutAction.QR_SCAN -> Icons.Outlined.QrCodeScanner
      ShortcutAction.NONE -> Icons.Outlined.Lock
    }
    IconPackStyle.DUOTONE_FILLED, IconPackStyle.PASTEL_SOFT -> when (action) {
      ShortcutAction.FLASHLIGHT -> Icons.Filled.FlashlightOn
      ShortcutAction.CAMERA -> Icons.Filled.CameraAlt
      ShortcutAction.CALCULATOR -> Icons.Filled.Calculate
      ShortcutAction.DND -> Icons.Filled.DoNotDisturbOn
      ShortcutAction.WALLET -> Icons.Filled.Wallet
      ShortcutAction.QR_SCAN -> Icons.Filled.QrCodeScanner
      ShortcutAction.NONE -> Icons.Filled.Lock
    }
    IconPackStyle.RETRO_MONO -> when (action) {
      ShortcutAction.FLASHLIGHT -> Icons.Sharp.FlashlightOn
      ShortcutAction.CAMERA -> Icons.Sharp.CameraAlt
      ShortcutAction.CALCULATOR -> Icons.Sharp.Calculate
      ShortcutAction.DND -> Icons.Sharp.DoNotDisturbOn
      ShortcutAction.WALLET -> Icons.Sharp.Wallet
      ShortcutAction.QR_SCAN -> Icons.Sharp.QrCodeScanner
      ShortcutAction.NONE -> Icons.Sharp.Lock
    }
    IconPackStyle.ROUNDED_CLASSIC, IconPackStyle.NEON_GLOW -> when (action) {
      ShortcutAction.FLASHLIGHT -> Icons.Rounded.FlashlightOn
      ShortcutAction.CAMERA -> Icons.Rounded.CameraAlt
      ShortcutAction.CALCULATOR -> Icons.Rounded.Calculate
      ShortcutAction.DND -> Icons.Rounded.DoNotDisturbOn
      ShortcutAction.WALLET -> Icons.Rounded.Wallet
      ShortcutAction.QR_SCAN -> Icons.Rounded.QrCodeScanner
      ShortcutAction.NONE -> Icons.Rounded.Lock
    }
  }

fun resolveLockGlyph(pack: IconPackStyle): ImageVector =
  when (pack) {
    IconPackStyle.OUTLINE_LINE -> Icons.Outlined.Lock
    IconPackStyle.DUOTONE_FILLED, IconPackStyle.PASTEL_SOFT -> Icons.Filled.Lock
    IconPackStyle.RETRO_MONO -> Icons.Sharp.Lock
    IconPackStyle.ROUNDED_CLASSIC, IconPackStyle.NEON_GLOW -> Icons.Rounded.Lock
  }

fun resolveBatteryGlyph(isCharging: Boolean, pack: IconPackStyle): ImageVector =
  when (pack) {
    IconPackStyle.OUTLINE_LINE ->
      if (isCharging) Icons.Outlined.BatteryChargingFull else Icons.Outlined.BatteryStd
    IconPackStyle.DUOTONE_FILLED, IconPackStyle.PASTEL_SOFT ->
      if (isCharging) Icons.Filled.BatteryChargingFull else Icons.Filled.BatteryStd
    IconPackStyle.RETRO_MONO ->
      if (isCharging) Icons.Sharp.BatteryChargingFull else Icons.Sharp.BatteryStd
    IconPackStyle.ROUNDED_CLASSIC, IconPackStyle.NEON_GLOW ->
      if (isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd
  }

fun resolveWeatherGlyph(pack: IconPackStyle): ImageVector =
  when (pack) {
    IconPackStyle.OUTLINE_LINE -> Icons.Outlined.WbSunny
    IconPackStyle.DUOTONE_FILLED, IconPackStyle.PASTEL_SOFT -> Icons.Filled.WbSunny
    IconPackStyle.RETRO_MONO -> Icons.Sharp.WbSunny
    IconPackStyle.ROUNDED_CLASSIC, IconPackStyle.NEON_GLOW -> Icons.Rounded.WbSunny
  }

fun resolveFocusGlyph(pack: IconPackStyle): ImageVector =
  when (pack) {
    IconPackStyle.OUTLINE_LINE -> Icons.Outlined.SelfImprovement
    IconPackStyle.DUOTONE_FILLED, IconPackStyle.PASTEL_SOFT -> Icons.Filled.SelfImprovement
    IconPackStyle.RETRO_MONO -> Icons.Sharp.SelfImprovement
    IconPackStyle.ROUNDED_CLASSIC, IconPackStyle.NEON_GLOW -> Icons.Rounded.SelfImprovement
  }

fun resolveNotificationGlyph(pack: IconPackStyle): ImageVector =
  when (pack) {
    IconPackStyle.OUTLINE_LINE -> Icons.Outlined.Notifications
    IconPackStyle.DUOTONE_FILLED, IconPackStyle.PASTEL_SOFT -> Icons.Filled.Notifications
    IconPackStyle.RETRO_MONO -> Icons.Sharp.Notifications
    IconPackStyle.ROUNDED_CLASSIC, IconPackStyle.NEON_GLOW -> Icons.Rounded.Notifications
  }

fun resolveVolumeGlyph(level: Float, isMuted: Boolean, pack: IconPackStyle): ImageVector =
  when (pack) {
    IconPackStyle.OUTLINE_LINE -> when {
      isMuted || level <= 0.02f -> Icons.Outlined.VolumeOff
      level < 0.35f -> Icons.Outlined.VolumeMute
      level < 0.7f -> Icons.Outlined.VolumeDown
      else -> Icons.Outlined.VolumeUp
    }
    IconPackStyle.DUOTONE_FILLED, IconPackStyle.PASTEL_SOFT -> when {
      isMuted || level <= 0.02f -> Icons.Filled.VolumeOff
      level < 0.35f -> Icons.Filled.VolumeMute
      level < 0.7f -> Icons.Filled.VolumeDown
      else -> Icons.Filled.VolumeUp
    }
    IconPackStyle.RETRO_MONO -> when {
      isMuted || level <= 0.02f -> Icons.Sharp.VolumeOff
      level < 0.35f -> Icons.Sharp.VolumeMute
      level < 0.7f -> Icons.Sharp.VolumeDown
      else -> Icons.Sharp.VolumeUp
    }
    IconPackStyle.ROUNDED_CLASSIC, IconPackStyle.NEON_GLOW -> when {
      isMuted || level <= 0.02f -> Icons.Rounded.VolumeOff
      level < 0.35f -> Icons.Rounded.VolumeMute
      level < 0.7f -> Icons.Rounded.VolumeDown
      else -> Icons.Rounded.VolumeUp
    }
  }

class LockPolygonShape(
  private val sides: Int,
  private val rotationDeg: Float = -90f,
) : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension / 2f
    val path = Path()
    for (i in 0 until sides) {
      val angle = (rotationDeg + i * (360f / sides)) * PI / 180.0
      val x = cx + (r * cos(angle)).toFloat()
      val y = cy + (r * sin(angle)).toFloat()
      if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return Outline.Generic(path)
  }
}

@Immutable
data class VolumeStreamLevels(
  val media: Float = 0.68f,
  val ring: Float = 0.75f,
  val notif: Float = 0.70f,
  val alarm: Float = 0.85f,
  val isMuted: Boolean = false,
  val ringerMode: VolumeRingerMode = VolumeRingerMode.SOUND,
)

@Immutable
data class VolumeHudActions(
  val onMediaVolumeChange: (Float) -> Unit = {},
  val onRingVolumeChange: (Float) -> Unit = {},
  val onNotifVolumeChange: (Float) -> Unit = {},
  val onAlarmVolumeChange: (Float) -> Unit = {},
  val onSelectRingerMode: (VolumeRingerMode) -> Unit = {},
  val onToggleMute: () -> Unit = {},
  val onMoveBy: (deltaXFrac: Float, deltaYFrac: Float) -> Unit = { _, _ -> },
  val onToggleExpand: () -> Unit = {},
)

@Immutable
data class VolumePanelStudioActions(
  val onToggleVolumePanel: (Boolean) -> Unit,
  val onApplyPreset: (VolumePanelPreset) -> Unit,
  val onRandomize: () -> Unit,
  val onSelectStyle: (VolumePanelStyle) -> Unit,
  val onSelectShape: (VolumePanelShape) -> Unit,
  val onSelectEffect: (VolumePanelEffect) -> Unit,
  val onSelectTrackStyle: (VolumeTrackStyle) -> Unit,
  val onSelectOrientation: (VolumePanelOrientation) -> Unit,
  val onUpdateScale: (Float) -> Unit,
  val onUpdateLength: (Float) -> Unit,
  val onUpdateTrackThickness: (Float) -> Unit,
  val onUpdateOpacity: (Float) -> Unit,
  val onUpdateBorderWidth: (Float) -> Unit,
  val onUpdateRotation: (Float) -> Unit,
  val onUpdatePosX: (Float) -> Unit,
  val onUpdatePosY: (Float) -> Unit,
  val onSnapDock: (Float, Float) -> Unit,
  val onResetPosition: () -> Unit,
  val onSelectAccentColor: (Long) -> Unit,
  val onSelectSecondaryColor: (Long) -> Unit,
  val onToggleShowPercentage: (Boolean) -> Unit,
  val onToggleShowMuteButton: (Boolean) -> Unit,
  val onToggleShowDragHandle: (Boolean) -> Unit,
  val onToggleShowExpandBtn: (Boolean) -> Unit,
  val onToggleLockedPos: (Boolean) -> Unit,
  val onToggleExpandMixer: () -> Unit,
)

@Composable
fun LockScreenVolumePanel(
  config: LockScreenConfig,
  streams: VolumeStreamLevels,
  isExpanded: Boolean,
  actions: VolumeHudActions,
  scaleFactor: Float,
  containerWidthPx: Float,
  containerHeightPx: Float,
  modifier: Modifier = Modifier,
) {
  val accentColor = Color(config.volumeAccentColorHex)
  val secondaryColor = Color(config.volumeSecondaryColorHex)
  val style = config.volumePanelStyle
  val shape = config.volumePanelShape
  val effect = config.volumePanelEffect
  val trackStyle = config.volumeTrackStyle
  val orientation = config.volumePanelOrientation
  val panelOpacity = config.volumePanelOpacity.coerceIn(0.25f, 1.0f)

  val effectiveLevel = if (streams.isMuted) 0f else streams.media.coerceIn(0f, 1f)
  val animatedLevel by animateFloatAsState(
    targetValue = effectiveLevel,
    animationSpec = spring(
      dampingRatio = if (effect == VolumePanelEffect.RIPPLE_BOUNCE) 0.52f else 0.85f,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "volume_level_anim",
  )

  var isDraggingPanel by remember { mutableStateOf(false) }
  val dragScale by animateFloatAsState(
    targetValue = if (isDraggingPanel) 1.05f else 1f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "volume_drag_scale",
  )

  val smoothPanelScale by animateFloatAsState(
    targetValue = (scaleFactor * config.volumePanelScale.coerceIn(0.72f, 1.40f)).coerceIn(0.54f, 1.50f),
    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
    label = "volume_panel_scale",
  )
  val lengthScale = config.volumePanelLengthScale.coerceIn(0.72f, 1.45f)
  val trackThickness = config.volumeTrackThickness.coerceIn(0.65f, 1.45f)

  val rippleProgress = remember { Animatable(1f) }
  LaunchedEffect(streams.media, streams.isMuted, streams.ring, streams.notif, streams.alarm) {
    if (effect == VolumePanelEffect.RIPPLE_BOUNCE || effect == VolumePanelEffect.GLOW_PULSE) {
      rippleProgress.snapTo(0f)
      rippleProgress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
      )
    }
  }

  val infinite = rememberInfiniteTransition(label = "volume_effects")
  val effectPhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1700, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "effect_phase",
  )
  val glowPulse by infinite.animateFloat(
    initialValue = 0.45f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "volume_glow_pulse",
  )

  val panelShape: Shape = resolveVolumePanelShape(
    shape = shape,
    scale = smoothPanelScale,
    isExpanded = isExpanded,
  )

  val baseBgColor = when (style) {
    VolumePanelStyle.FROSTED_GLASS -> Color(0xFF1A2236)
    VolumePanelStyle.NEON_CYBER -> Color(0xFF090E1C)
    VolumePanelStyle.OBSIDIAN_DARK -> Color(0xFF04060A)
    VolumePanelStyle.AURORA_PRISM -> Color(0xFF161B33)
    VolumePanelStyle.MINIMAL_LINE -> Color(0xFF0D121D)
    VolumePanelStyle.LIQUID_CHROME -> Color(0xFF212938)
    VolumePanelStyle.SOFT_PASTEL -> Color(0xFFEDF2FC)
  }
  val effectiveOpacity =
    if (style == VolumePanelStyle.MINIMAL_LINE) (panelOpacity * 0.45f).coerceIn(0.16f, 0.72f)
    else panelOpacity
  val containerColor by animateColorAsState(
    targetValue = baseBgColor.copy(alpha = effectiveOpacity),
    label = "volume_panel_bg",
  )

  val isLightSurface = style == VolumePanelStyle.SOFT_PASTEL
  val contentInkColor = if (isLightSurface) Color(0xFF182032) else Color.White
  val trackBgColor =
    if (isLightSurface) Color(0xFF182032).copy(alpha = 0.14f)
    else Color.White.copy(alpha = 0.14f)

  val borderBrush =
    if (effect == VolumePanelEffect.NEON_SPECTRUM) {
      val shift = effectPhase * 220f
      Brush.linearGradient(
        colors = listOf(accentColor, secondaryColor, Color(0xFF8FF5C5), Color(0xFFFF8E72), accentColor),
        start = Offset(shift, 0f),
        end = Offset(shift + 180f, 180f),
      )
    } else {
      when (style) {
        VolumePanelStyle.FROSTED_GLASS ->
          Brush.linearGradient(
            listOf(
              Color.White.copy(alpha = if (isDraggingPanel) 0.75f else 0.40f),
              Color.White.copy(alpha = 0.14f),
            ),
          )
        VolumePanelStyle.NEON_CYBER ->
          Brush.linearGradient(
            listOf(accentColor.copy(alpha = 0.96f), secondaryColor.copy(alpha = 0.90f)),
          )
        VolumePanelStyle.OBSIDIAN_DARK ->
          Brush.linearGradient(
            listOf(accentColor.copy(alpha = 0.36f), Color.White.copy(alpha = 0.12f)),
          )
        VolumePanelStyle.AURORA_PRISM ->
          Brush.linearGradient(
            listOf(
              accentColor.copy(alpha = 0.92f),
              Color(0xFF8FF5C5).copy(alpha = 0.85f),
              secondaryColor.copy(alpha = 0.92f),
            ),
          )
        VolumePanelStyle.MINIMAL_LINE ->
          Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.10f)),
          )
        VolumePanelStyle.LIQUID_CHROME ->
          Brush.linearGradient(
            listOf(
              Color.White.copy(alpha = 0.85f),
              Color(0xFF90A4AE).copy(alpha = 0.55f),
              accentColor.copy(alpha = 0.78f),
            ),
          )
        VolumePanelStyle.SOFT_PASTEL ->
          Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.92f), accentColor.copy(alpha = 0.45f)),
          )
      }
    }

  val trackFillBrush = when (style) {
    VolumePanelStyle.AURORA_PRISM ->
      Brush.linearGradient(listOf(accentColor, Color(0xFF8FF5C5), secondaryColor))
    VolumePanelStyle.NEON_CYBER ->
      Brush.linearGradient(listOf(accentColor, secondaryColor))
    VolumePanelStyle.LIQUID_CHROME ->
      Brush.linearGradient(listOf(Color.White, accentColor, secondaryColor))
    VolumePanelStyle.MINIMAL_LINE ->
      Brush.linearGradient(listOf(Color.White, accentColor.copy(alpha = 0.9f)))
    else ->
      Brush.linearGradient(listOf(accentColor, secondaryColor.copy(alpha = 0.86f)))
  }

  val borderWidth =
    if (isDraggingPanel) (config.volumeBorderWidthDp + 0.7f).coerceIn(1.4f, 4.0f).dp
    else (config.volumeBorderWidthDp * smoothPanelScale.coerceIn(0.7f, 1.25f)).dp

  val volumeIcon = resolveVolumeGlyph(effectiveLevel, streams.isMuted, config.iconPackStyle)

  Box(
    modifier = modifier
      .testTag("lock_volume_panel")
      .graphicsLayer {
        scaleX = dragScale
        scaleY = dragScale
        rotationZ = config.volumePanelRotationDeg
      }
      .drawBehind {
        if (effect == VolumePanelEffect.GLOW_PULSE || effect == VolumePanelEffect.NEON_SPECTRUM) {
          val haloAlpha = (0.20f + 0.30f * animatedLevel) * glowPulse
          val haloColor =
            if (effect == VolumePanelEffect.NEON_SPECTRUM && effectPhase > 0.5f) secondaryColor
            else accentColor
          drawRoundRect(
            color = haloColor.copy(alpha = haloAlpha),
            topLeft = Offset(-7.dp.toPx(), -7.dp.toPx()),
            size = Size(size.width + 14.dp.toPx(), size.height + 14.dp.toPx()),
            cornerRadius = CornerRadius(28.dp.toPx(), 28.dp.toPx()),
          )
        }
        if (effect == VolumePanelEffect.RIPPLE_BOUNCE && rippleProgress.value < 0.99f) {
          val rp = rippleProgress.value
          val expand = rp * 18.dp.toPx()
          drawRoundRect(
            color = accentColor.copy(alpha = (1f - rp) * 0.65f),
            topLeft = Offset(-expand / 2f, -expand / 2f),
            size = Size(size.width + expand, size.height + expand),
            cornerRadius = CornerRadius(32.dp.toPx(), 32.dp.toPx()),
            style = Stroke(width = 2.dp.toPx() * (1f - rp * 0.5f)),
          )
        }
      }
      .pointerInput(config.volumePanelLockedPos, containerWidthPx, containerHeightPx) {
        if (!config.volumePanelLockedPos) {
          detectDragGestures(
            onDragStart = { isDraggingPanel = true },
            onDragEnd = { isDraggingPanel = false },
            onDragCancel = { isDraggingPanel = false },
            onDrag = { change, dragAmount ->
              change.consume()
              actions.onMoveBy(
                dragAmount.x / containerWidthPx.coerceAtLeast(1f),
                dragAmount.y / containerHeightPx.coerceAtLeast(1f),
              )
            },
          )
        }
      },
  ) {
    Surface(
      color = containerColor,
      shape = panelShape,
      tonalElevation = if (style == VolumePanelStyle.MINIMAL_LINE) 0.dp else 6.dp,
      shadowElevation = if (isDraggingPanel) 14.dp else 6.dp,
      modifier = Modifier
        .animateContentSize(spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow))
        .then(
          if (config.volumeBorderWidthDp > 0.05f || isDraggingPanel) {
            Modifier.border(width = borderWidth, brush = borderBrush, shape = panelShape)
          } else {
            Modifier
          },
        )
        .clip(panelShape)
        .drawBehind {
          if (effect == VolumePanelEffect.SHIMMER_SWEEP) {
            val sweepX = size.width * (-0.5f + 2.0f * effectPhase)
            drawRect(
              brush = Brush.linearGradient(
                colors = listOf(
                  Color.Transparent,
                  Color.White.copy(alpha = 0.24f),
                  Color.Transparent,
                ),
                start = Offset(sweepX, 0f),
                end = Offset(sweepX + size.width * 0.65f, size.height),
              ),
            )
          } else if (effect == VolumePanelEffect.SPARKLE_MIST) {
            for (p in 0 until 7) {
              val px = ((0.18f * p + effectPhase * 0.45f) % 1f) * size.width
              val py = ((0.27f * p + effectPhase * (0.35f + p * 0.08f)) % 1f) * size.height
              val pr = (1.6f + (p % 3) * 0.9f).dp.toPx()
              drawCircle(
                color = (if (p % 2 == 0) accentColor else secondaryColor).copy(alpha = 0.45f),
                radius = pr,
                center = Offset(px, py),
              )
            }
          }
        },
    ) {
      AnimatedContent(
        targetState = isExpanded,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
        label = "volume_expand_content",
      ) { expanded ->
        if (expanded) {
          ExpandedMixerBody(
            config = config,
            streams = streams,
            trackFillBrush = trackFillBrush,
            trackBgColor = trackBgColor,
            contentInkColor = contentInkColor,
            accentColor = accentColor,
            secondaryColor = secondaryColor,
            effect = effect,
            effectPhase = effectPhase,
            scale = smoothPanelScale,
            actions = actions,
          )
        } else if (orientation == VolumePanelOrientation.VERTICAL) {
          VerticalVolumePanelBody(
            config = config,
            animatedLevel = animatedLevel,
            isMuted = streams.isMuted,
            effect = effect,
            effectPhase = effectPhase,
            trackStyle = trackStyle,
            accentColor = accentColor,
            secondaryColor = secondaryColor,
            trackFillBrush = trackFillBrush,
            trackBgColor = trackBgColor,
            contentInkColor = contentInkColor,
            volumeIcon = volumeIcon,
            scale = smoothPanelScale,
            lengthScale = lengthScale,
            trackThickness = trackThickness,
            onVolumeChange = actions.onMediaVolumeChange,
            onToggleMute = actions.onToggleMute,
            onToggleExpand = actions.onToggleExpand,
          )
        } else {
          HorizontalVolumePanelBody(
            config = config,
            animatedLevel = animatedLevel,
            isMuted = streams.isMuted,
            effect = effect,
            effectPhase = effectPhase,
            trackStyle = trackStyle,
            accentColor = accentColor,
            secondaryColor = secondaryColor,
            trackFillBrush = trackFillBrush,
            trackBgColor = trackBgColor,
            contentInkColor = contentInkColor,
            volumeIcon = volumeIcon,
            scale = smoothPanelScale,
            lengthScale = lengthScale,
            trackThickness = trackThickness,
            onVolumeChange = actions.onMediaVolumeChange,
            onToggleMute = actions.onToggleMute,
            onToggleExpand = actions.onToggleExpand,
          )
        }
      }
    }
  }
}

@Composable
private fun VerticalVolumePanelBody(
  config: LockScreenConfig,
  animatedLevel: Float,
  isMuted: Boolean,
  effect: VolumePanelEffect,
  effectPhase: Float,
  trackStyle: VolumeTrackStyle,
  accentColor: Color,
  secondaryColor: Color,
  trackFillBrush: Brush,
  trackBgColor: Color,
  contentInkColor: Color,
  volumeIcon: ImageVector,
  scale: Float,
  lengthScale: Float,
  trackThickness: Float,
  onVolumeChange: (Float) -> Unit,
  onToggleMute: () -> Unit,
  onToggleExpand: () -> Unit,
) {
  var latestLevel by remember { mutableFloatStateOf(animatedLevel) }
  latestLevel = animatedLevel

  val trackW = (24f * scale * trackThickness).coerceIn(16f, 44f).dp
  val panelW = (trackW.value + 18f * scale).coerceIn(34f, 76f).dp
  val trackH = (112f * scale * lengthScale).coerceIn(68f, 210f).dp

  Column(
    modifier = Modifier
      .width(panelW)
      .padding(horizontal = (6f * scale).dp, vertical = (7f * scale).dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy((5f * scale).dp),
  ) {
    if (config.volumeShowDragHandle) {
      Icon(
        imageVector = if (config.volumePanelLockedPos) Icons.Rounded.Lock else Icons.Rounded.DragHandle,
        contentDescription =
          if (config.volumePanelLockedPos) "Volume panel position locked"
          else "Drag to move volume panel",
        tint = contentInkColor.copy(alpha = 0.58f),
        modifier = Modifier.size((13f * scale).coerceIn(9f, 18f).dp),
      )
    }

    if (config.volumeShowPercentage) {
      Text(
        text = if (isMuted) "MUTE" else "${(animatedLevel * 100f).roundToInt()}",
        color = if (isMuted) Color(0xFFFF8E72) else contentInkColor,
        fontWeight = FontWeight.Bold,
        fontSize = (9.5f * scale).coerceIn(8f, 14f).sp,
        maxLines = 1,
      )
    }

    VerticalCustomVolumeTrack(
      animatedLevel = animatedLevel,
      trackStyle = trackStyle,
      effect = effect,
      effectPhase = effectPhase,
      accentColor = accentColor,
      secondaryColor = secondaryColor,
      trackFillBrush = trackFillBrush,
      trackBgColor = trackBgColor,
      thumbInkColor = contentInkColor,
      trackWidth = trackW,
      trackHeight = trackH,
      onVolumeChange = onVolumeChange,
      latestLevelProvider = { latestLevel },
    )

    if (config.volumeShowMuteButton) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .testTag("volume_panel_mute_btn")
          .minimumInteractiveComponentSize()
          .size((27f * scale).coerceIn(21f, 40f).dp)
          .clip(CircleShape)
          .background(accentColor.copy(alpha = if (isMuted) 0.14f else 0.24f))
          .clickable(onClick = onToggleMute),
      ) {
        Icon(
          imageVector = volumeIcon,
          contentDescription = if (isMuted) "Unmute volume" else "Mute volume",
          tint = if (isMuted) Color(0xFFFF8E72) else contentInkColor,
          modifier = Modifier.size((15f * scale).coerceIn(12f, 22f).dp),
        )
      }
    }

    if (config.volumeShowExpandBtn) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .testTag("volume_panel_expand_btn")
          .minimumInteractiveComponentSize()
          .size((24f * scale).coerceIn(20f, 36f).dp)
          .clip(CircleShape)
          .background(contentInkColor.copy(alpha = 0.12f))
          .clickable(onClick = onToggleExpand),
      ) {
        Icon(
          imageVector = Icons.Rounded.Tune,
          contentDescription = "Expand multi-stream volume mixer",
          tint = contentInkColor.copy(alpha = 0.88f),
          modifier = Modifier.size((13f * scale).coerceIn(11f, 19f).dp),
        )
      }
    }
  }
}

@Composable
private fun HorizontalVolumePanelBody(
  config: LockScreenConfig,
  animatedLevel: Float,
  isMuted: Boolean,
  effect: VolumePanelEffect,
  effectPhase: Float,
  trackStyle: VolumeTrackStyle,
  accentColor: Color,
  secondaryColor: Color,
  trackFillBrush: Brush,
  trackBgColor: Color,
  contentInkColor: Color,
  volumeIcon: ImageVector,
  scale: Float,
  lengthScale: Float,
  trackThickness: Float,
  onVolumeChange: (Float) -> Unit,
  onToggleMute: () -> Unit,
  onToggleExpand: () -> Unit,
) {
  var latestLevel by remember { mutableFloatStateOf(animatedLevel) }
  latestLevel = animatedLevel

  val panelW = (188f * scale * lengthScale).coerceIn(135f, 300f).dp
  val trackH = (19f * scale * trackThickness).coerceIn(13f, 34f).dp

  Row(
    modifier = Modifier
      .width(panelW)
      .padding(horizontal = (9f * scale).dp, vertical = (7f * scale).dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy((6f * scale).dp),
  ) {
    if (config.volumeShowDragHandle) {
      Icon(
        imageVector = if (config.volumePanelLockedPos) Icons.Rounded.Lock else Icons.Rounded.DragIndicator,
        contentDescription =
          if (config.volumePanelLockedPos) "Volume panel position locked"
          else "Drag to move volume panel",
        tint = contentInkColor.copy(alpha = 0.58f),
        modifier = Modifier.size((13f * scale).coerceIn(9f, 18f).dp),
      )
    }

    if (config.volumeShowMuteButton) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .testTag("volume_panel_mute_btn")
          .minimumInteractiveComponentSize()
          .size((25f * scale).coerceIn(21f, 38f).dp)
          .clip(CircleShape)
          .background(accentColor.copy(alpha = if (isMuted) 0.14f else 0.24f))
          .clickable(onClick = onToggleMute),
      ) {
        Icon(
          imageVector = volumeIcon,
          contentDescription = if (isMuted) "Unmute volume" else "Mute volume",
          tint = if (isMuted) Color(0xFFFF8E72) else contentInkColor,
          modifier = Modifier.size((14f * scale).coerceIn(11f, 21f).dp),
        )
      }
    }

    HorizontalCustomVolumeTrack(
      animatedLevel = animatedLevel,
      trackStyle = trackStyle,
      effect = effect,
      effectPhase = effectPhase,
      accentColor = accentColor,
      secondaryColor = secondaryColor,
      trackFillBrush = trackFillBrush,
      trackBgColor = trackBgColor,
      thumbInkColor = contentInkColor,
      trackHeight = trackH,
      onVolumeChange = onVolumeChange,
      latestLevelProvider = { latestLevel },
      modifier = Modifier
        .weight(1f)
        .testTag("volume_panel_slider_track"),
    )

    if (config.volumeShowPercentage) {
      Text(
        text = if (isMuted) "MUTE" else "${(animatedLevel * 100f).roundToInt()}%",
        color = if (isMuted) Color(0xFFFF8E72) else contentInkColor,
        fontWeight = FontWeight.Bold,
        fontSize = (9.5f * scale).coerceIn(8f, 13f).sp,
        maxLines = 1,
      )
    }

    if (config.volumeShowExpandBtn) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .testTag("volume_panel_expand_btn")
          .minimumInteractiveComponentSize()
          .size((23f * scale).coerceIn(19f, 34f).dp)
          .clip(CircleShape)
          .background(contentInkColor.copy(alpha = 0.12f))
          .clickable(onClick = onToggleExpand),
      ) {
        Icon(
          imageVector = Icons.Rounded.Tune,
          contentDescription = "Expand multi-stream volume mixer",
          tint = contentInkColor.copy(alpha = 0.88f),
          modifier = Modifier.size((13f * scale).coerceIn(10f, 18f).dp),
        )
      }
    }
  }
}

@Composable
private fun ExpandedMixerBody(
  config: LockScreenConfig,
  streams: VolumeStreamLevels,
  trackFillBrush: Brush,
  trackBgColor: Color,
  contentInkColor: Color,
  accentColor: Color,
  secondaryColor: Color,
  effect: VolumePanelEffect,
  effectPhase: Float,
  scale: Float,
  actions: VolumeHudActions,
) {
  val panelW = (206f * scale).coerceIn(148f, 290f).dp
  val trackH = (16f * scale * config.volumeTrackThickness.coerceIn(0.75f, 1.3f)).coerceIn(12f, 24f).dp

  Column(
    modifier = Modifier
      .width(panelW)
      .padding(horizontal = (10f * scale).dp, vertical = (9f * scale).dp),
    verticalArrangement = Arrangement.spacedBy((7f * scale).dp),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((5f * scale).dp),
      ) {
        Icon(
          imageVector = Icons.Rounded.Tune,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size((14f * scale).coerceIn(11f, 18f).dp),
        )
        Text(
          text = "Audio Mixer",
          color = contentInkColor,
          fontWeight = FontWeight.Bold,
          fontSize = (11f * scale).coerceIn(9.5f, 14f).sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .testTag("volume_panel_collapse_btn")
          .minimumInteractiveComponentSize()
          .size((24f * scale).coerceIn(20f, 34f).dp)
          .clip(CircleShape)
          .background(contentInkColor.copy(alpha = 0.14f))
          .clickable(onClick = actions.onToggleExpand),
      ) {
        Icon(
          imageVector = Icons.Rounded.Close,
          contentDescription = "Collapse audio mixer",
          tint = contentInkColor,
          modifier = Modifier.size((13f * scale).coerceIn(10f, 18f).dp),
        )
      }
    }

    // Ringer mode quick selector (Sound / Vibrate / Silent)
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy((4f * scale).dp),
    ) {
      VolumeRingerMode.entries.forEach { mode ->
        val selected = streams.ringerMode == mode
        val modeIcon = when (mode) {
          VolumeRingerMode.SOUND -> Icons.Rounded.NotificationsActive
          VolumeRingerMode.VIBRATE -> Icons.Rounded.Vibration
          VolumeRingerMode.SILENT -> Icons.Rounded.NotificationsOff
        }
        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .weight(1f)
            .testTag("volume_hud_ringer_${mode.name.lowercase()}")
            .clip(RoundedCornerShape(50))
            .background(
              if (selected) accentColor.copy(alpha = 0.30f)
              else contentInkColor.copy(alpha = 0.08f),
            )
            .border(
              width = 0.8.dp,
              color = if (selected) accentColor else Color.Transparent,
              shape = RoundedCornerShape(50),
            )
            .clickable { actions.onSelectRingerMode(mode) }
            .padding(vertical = (4f * scale).dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy((3f * scale).dp),
          ) {
            Icon(
              imageVector = modeIcon,
              contentDescription = mode.label,
              tint = if (selected) accentColor else contentInkColor.copy(alpha = 0.78f),
              modifier = Modifier.size((11f * scale).coerceIn(9f, 15f).dp),
            )
            Text(
              text = mode.label,
              color = if (selected) contentInkColor else contentInkColor.copy(alpha = 0.78f),
              fontSize = (8.5f * scale).coerceIn(7.5f, 11.5f).sp,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
            )
          }
        }
      }
    }

    MixerStreamRow(
      label = "Media",
      icon = Icons.Rounded.MusicNote,
      level = if (streams.isMuted) 0f else streams.media,
      isMuted = streams.isMuted,
      trackStyle = config.volumeTrackStyle,
      effect = effect,
      effectPhase = effectPhase,
      accentColor = accentColor,
      secondaryColor = secondaryColor,
      trackFillBrush = trackFillBrush,
      trackBgColor = trackBgColor,
      contentInkColor = contentInkColor,
      trackHeight = trackH,
      scale = scale,
      onValueChange = actions.onMediaVolumeChange,
    )
    MixerStreamRow(
      label = "Ring",
      icon = Icons.Rounded.PhoneAndroid,
      level = streams.ring,
      isMuted = streams.ringerMode != VolumeRingerMode.SOUND,
      trackStyle = config.volumeTrackStyle,
      effect = effect,
      effectPhase = effectPhase,
      accentColor = accentColor,
      secondaryColor = secondaryColor,
      trackFillBrush = trackFillBrush,
      trackBgColor = trackBgColor,
      contentInkColor = contentInkColor,
      trackHeight = trackH,
      scale = scale,
      onValueChange = actions.onRingVolumeChange,
    )
    MixerStreamRow(
      label = "Notif",
      icon = Icons.Rounded.Notifications,
      level = streams.notif,
      isMuted = streams.ringerMode == VolumeRingerMode.SILENT,
      trackStyle = config.volumeTrackStyle,
      effect = effect,
      effectPhase = effectPhase,
      accentColor = accentColor,
      secondaryColor = secondaryColor,
      trackFillBrush = trackFillBrush,
      trackBgColor = trackBgColor,
      contentInkColor = contentInkColor,
      trackHeight = trackH,
      scale = scale,
      onValueChange = actions.onNotifVolumeChange,
    )
    MixerStreamRow(
      label = "Alarm",
      icon = Icons.Rounded.Alarm,
      level = streams.alarm,
      isMuted = false,
      trackStyle = config.volumeTrackStyle,
      effect = effect,
      effectPhase = effectPhase,
      accentColor = accentColor,
      secondaryColor = secondaryColor,
      trackFillBrush = trackFillBrush,
      trackBgColor = trackBgColor,
      contentInkColor = contentInkColor,
      trackHeight = trackH,
      scale = scale,
      onValueChange = actions.onAlarmVolumeChange,
    )
  }
}

@Composable
private fun MixerStreamRow(
  label: String,
  icon: ImageVector,
  level: Float,
  isMuted: Boolean,
  trackStyle: VolumeTrackStyle,
  effect: VolumePanelEffect,
  effectPhase: Float,
  accentColor: Color,
  secondaryColor: Color,
  trackFillBrush: Brush,
  trackBgColor: Color,
  contentInkColor: Color,
  trackHeight: Dp,
  scale: Float,
  onValueChange: (Float) -> Unit,
) {
  val animatedStream by animateFloatAsState(
    targetValue = level.coerceIn(0f, 1f),
    animationSpec = spring(stiffness = Spring.StiffnessMedium),
    label = "mixer_stream_$label",
  )
  var latest by remember { mutableFloatStateOf(animatedStream) }
  latest = animatedStream

  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy((5f * scale).dp),
  ) {
    Icon(
      imageVector = icon,
      contentDescription = label,
      tint = if (isMuted) Color(0xFFFF8E72) else contentInkColor.copy(alpha = 0.85f),
      modifier = Modifier.size((13f * scale).coerceIn(10f, 17f).dp),
    )
    Text(
      text = label,
      color = contentInkColor.copy(alpha = 0.85f),
      fontSize = (8.5f * scale).coerceIn(7.5f, 11.5f).sp,
      fontWeight = FontWeight.Medium,
      modifier = Modifier.width((30f * scale).coerceIn(24f, 40f).dp),
      maxLines = 1,
    )
    HorizontalCustomVolumeTrack(
      animatedLevel = animatedStream,
      trackStyle = trackStyle,
      effect = effect,
      effectPhase = effectPhase,
      accentColor = accentColor,
      secondaryColor = secondaryColor,
      trackFillBrush = trackFillBrush,
      trackBgColor = trackBgColor,
      thumbInkColor = contentInkColor,
      trackHeight = trackHeight,
      onVolumeChange = onValueChange,
      latestLevelProvider = { latest },
      modifier = Modifier.weight(1f),
    )
    Text(
      text = "${(animatedStream * 100f).roundToInt()}",
      color = contentInkColor,
      fontSize = (8.5f * scale).coerceIn(7.5f, 11.5f).sp,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
    )
  }
}

@Composable
private fun VerticalCustomVolumeTrack(
  animatedLevel: Float,
  trackStyle: VolumeTrackStyle,
  effect: VolumePanelEffect,
  effectPhase: Float,
  accentColor: Color,
  secondaryColor: Color,
  trackFillBrush: Brush,
  trackBgColor: Color,
  thumbInkColor: Color,
  trackWidth: Dp,
  trackHeight: Dp,
  onVolumeChange: (Float) -> Unit,
  latestLevelProvider: () -> Float,
) {
  Box(
    modifier = Modifier
      .testTag("volume_panel_slider_track")
      .width(trackWidth)
      .height(trackHeight)
      .clip(RoundedCornerShape(50))
      .background(trackBgColor)
      .pointerInput(Unit) {
        detectTapGestures { offset ->
          val frac = 1f - (offset.y / size.height.toFloat()).coerceIn(0f, 1f)
          onVolumeChange(frac)
        }
      }
      .pointerInput(Unit) {
        detectVerticalDragGestures { change, dragAmount ->
          change.consume()
          val delta = -dragAmount / size.height.toFloat()
          onVolumeChange((latestLevelProvider() + delta).coerceIn(0f, 1f))
        }
      },
    contentAlignment = Alignment.BottomCenter,
  ) {
    when (trackStyle) {
      VolumeTrackStyle.SMOOTH_FILL -> {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(animatedLevel.coerceAtLeast(0.03f))
            .clip(RoundedCornerShape(50))
            .background(trackFillBrush),
        )
      }
      VolumeTrackStyle.SEGMENTED_BLOCKS -> {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
          val segments = 10
          val gap = 3.dp.toPx()
          val segH = (size.height - gap * (segments - 1)) / segments
          for (i in 0 until segments) {
            val threshold = (i + 1) / segments.toFloat()
            val prevThreshold = i / segments.toFloat()
            val fillFrac = ((animatedLevel - prevThreshold) / (threshold - prevThreshold)).coerceIn(0f, 1f)
            val y = size.height - (i + 1) * segH - i * gap
            drawRoundRect(
              color = trackBgColor,
              topLeft = Offset(0f, y),
              size = Size(size.width, segH),
              cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
            )
            if (fillFrac > 0.05f) {
              drawRoundRect(
                brush = trackFillBrush,
                topLeft = Offset(0f, y),
                size = Size(size.width, segH * fillFrac.coerceAtLeast(0.25f)),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                alpha = 0.45f + 0.55f * fillFrac,
              )
            }
          }
        }
      }
      VolumeTrackStyle.WAVE_RIBBON -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val fillTop = size.height * (1f - animatedLevel)
          val path = Path().apply {
            moveTo(0f, size.height)
            lineTo(size.width, size.height)
            lineTo(size.width, fillTop)
            val steps = 16
            val amp = (3.dp.toPx()) * (0.25f + 0.75f * animatedLevel)
            for (s in steps downTo 0) {
              val x = (s / steps.toFloat()) * size.width
              val y = (fillTop + sin(effectPhase * 2.0 * PI + s * 0.65).toFloat() * amp)
                .coerceIn(0f, size.height)
              lineTo(x, y)
            }
            close()
          }
          drawPath(path = path, brush = trackFillBrush)
        }
      }
      VolumeTrackStyle.THUMB_PILL -> {
        Box(
          modifier = Modifier
            .width((trackWidth.value * 0.42f).coerceIn(6f, 14f).dp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(50))
            .background(trackBgColor),
          contentAlignment = Alignment.BottomCenter,
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .fillMaxHeight(animatedLevel.coerceAtLeast(0.04f))
              .clip(RoundedCornerShape(50))
              .background(trackFillBrush),
          )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cy = (size.height * (1f - animatedLevel)).coerceIn(7.dp.toPx(), size.height - 7.dp.toPx())
          drawRoundRect(
            color = thumbInkColor,
            topLeft = Offset(2.dp.toPx(), cy - 5.dp.toPx()),
            size = Size(size.width - 4.dp.toPx(), 10.dp.toPx()),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
          )
          drawRoundRect(
            color = accentColor,
            topLeft = Offset(5.dp.toPx(), cy - 2.dp.toPx()),
            size = Size(size.width - 10.dp.toPx(), 4.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
          )
        }
      }
    }

    if (effect == VolumePanelEffect.WAVE_EQ) {
      Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 6.dp)) {
        val bars = 6
        val stepY = size.height / bars
        for (i in 0 until bars) {
          val wave = ((sin(effectPhase * 2f * PI + i * 0.9) + 1.0) * 0.5).toFloat()
          val barW = size.width * (0.28f + 0.62f * wave * animatedLevel)
          val y = size.height - (i + 0.5f) * stepY
          drawLine(
            color = Color.White.copy(alpha = 0.58f),
            start = Offset((size.width - barW) / 2f, y),
            end = Offset((size.width + barW) / 2f, y),
            strokeWidth = 2.dp.toPx(),
          )
        }
      }
    }
  }
}

@Composable
private fun HorizontalCustomVolumeTrack(
  animatedLevel: Float,
  trackStyle: VolumeTrackStyle,
  effect: VolumePanelEffect,
  effectPhase: Float,
  accentColor: Color,
  secondaryColor: Color,
  trackFillBrush: Brush,
  trackBgColor: Color,
  thumbInkColor: Color,
  trackHeight: Dp,
  onVolumeChange: (Float) -> Unit,
  latestLevelProvider: () -> Float,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .height(trackHeight)
      .clip(RoundedCornerShape(50))
      .background(trackBgColor)
      .pointerInput(Unit) {
        detectTapGestures { offset ->
          val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
          onVolumeChange(frac)
        }
      }
      .pointerInput(Unit) {
        detectHorizontalDragGestures { change, dragAmount ->
          change.consume()
          val delta = dragAmount / size.width.toFloat()
          onVolumeChange((latestLevelProvider() + delta).coerceIn(0f, 1f))
        }
      },
    contentAlignment = Alignment.CenterStart,
  ) {
    when (trackStyle) {
      VolumeTrackStyle.SMOOTH_FILL -> {
        Box(
          modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth(animatedLevel.coerceAtLeast(0.03f))
            .clip(RoundedCornerShape(50))
            .background(trackFillBrush),
        )
      }
      VolumeTrackStyle.SEGMENTED_BLOCKS -> {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
          val segments = 12
          val gap = 2.5.dp.toPx()
          val segW = (size.width - gap * (segments - 1)) / segments
          for (i in 0 until segments) {
            val threshold = (i + 1) / segments.toFloat()
            val prevThreshold = i / segments.toFloat()
            val fillFrac = ((animatedLevel - prevThreshold) / (threshold - prevThreshold)).coerceIn(0f, 1f)
            val x = i * (segW + gap)
            drawRoundRect(
              color = trackBgColor,
              topLeft = Offset(x, 0f),
              size = Size(segW, size.height),
              cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
            )
            if (fillFrac > 0.05f) {
              drawRoundRect(
                brush = trackFillBrush,
                topLeft = Offset(x, 0f),
                size = Size(segW * fillFrac.coerceAtLeast(0.25f), size.height),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                alpha = 0.45f + 0.55f * fillFrac,
              )
            }
          }
        }
      }
      VolumeTrackStyle.WAVE_RIBBON -> {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val fillRight = size.width * animatedLevel
          val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(0f, size.height)
            lineTo(fillRight, size.height)
            val steps = 14
            val amp = (3.dp.toPx()) * (0.25f + 0.75f * animatedLevel)
            for (s in steps downTo 0) {
              val y = (s / steps.toFloat()) * size.height
              val x = (fillRight + sin(effectPhase * 2.0 * PI + s * 0.65).toFloat() * amp)
                .coerceIn(0f, size.width)
              lineTo(x, y)
            }
            close()
          }
          drawPath(path = path, brush = trackFillBrush)
        }
      }
      VolumeTrackStyle.THUMB_PILL -> {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height((trackHeight.value * 0.42f).coerceIn(5f, 12f).dp)
            .clip(RoundedCornerShape(50))
            .background(trackBgColor),
          contentAlignment = Alignment.CenterStart,
        ) {
          Box(
            modifier = Modifier
              .fillMaxHeight()
              .fillMaxWidth(animatedLevel.coerceAtLeast(0.04f))
              .clip(RoundedCornerShape(50))
              .background(trackFillBrush),
          )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
          val cx = (size.width * animatedLevel).coerceIn(6.dp.toPx(), size.width - 6.dp.toPx())
          drawRoundRect(
            color = thumbInkColor,
            topLeft = Offset(cx - 5.dp.toPx(), 2.dp.toPx()),
            size = Size(10.dp.toPx(), size.height - 4.dp.toPx()),
            cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
          )
          drawRoundRect(
            color = accentColor,
            topLeft = Offset(cx - 2.dp.toPx(), 4.dp.toPx()),
            size = Size(4.dp.toPx(), size.height - 8.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
          )
        }
      }
    }

    if (effect == VolumePanelEffect.WAVE_EQ) {
      Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 3.dp)) {
        val bars = 10
        val stepX = size.width / bars
        for (i in 0 until bars) {
          val wave = ((sin(effectPhase * 2f * PI + i * 0.8) + 1.0) * 0.5).toFloat()
          val barH = size.height * (0.28f + 0.62f * wave * animatedLevel)
          val x = (i + 0.5f) * stepX
          drawLine(
            color = Color.White.copy(alpha = 0.58f),
            start = Offset(x, (size.height - barH) / 2f),
            end = Offset(x, (size.height + barH) / 2f),
            strokeWidth = 2.dp.toPx(),
          )
        }
      }
    }
  }
}

fun resolveVolumePanelShape(
  shape: VolumePanelShape,
  scale: Float,
  isExpanded: Boolean = false,
): Shape = when (shape) {
  VolumePanelShape.CAPSULE ->
    if (isExpanded) RoundedCornerShape((24f * scale).dp)
    else RoundedCornerShape(50)
  VolumePanelShape.SQUIRCLE -> RoundedCornerShape((18f * scale).dp)
  VolumePanelShape.SHARP_TECH -> RoundedCornerShape((4f * scale).dp)
  VolumePanelShape.RECTANGLE -> RoundedCornerShape(0.dp)
  VolumePanelShape.NOTCH_CARD -> RoundedCornerShape(
    topStart = (22f * scale).dp,
    topEnd = (6f * scale).dp,
    bottomStart = (6f * scale).dp,
    bottomEnd = (22f * scale).dp,
  )
  VolumePanelShape.REVERSE_LEAF -> RoundedCornerShape(
    topStart = (6f * scale).dp,
    topEnd = (22f * scale).dp,
    bottomStart = (22f * scale).dp,
    bottomEnd = (6f * scale).dp,
  )
  VolumePanelShape.PILL_CUTOUT -> CutCornerShape(
    topStart = (14f * scale).dp,
    topEnd = (5f * scale).dp,
    bottomStart = (5f * scale).dp,
    bottomEnd = (14f * scale).dp,
  )
  VolumePanelShape.HEX_BEVEL -> CutCornerShape((11f * scale).dp)
  VolumePanelShape.STADIUM_ARCH -> RoundedCornerShape(
    topStart = (26f * scale).dp,
    topEnd = (26f * scale).dp,
    bottomStart = (5f * scale).dp,
    bottomEnd = (5f * scale).dp,
  )
  VolumePanelShape.INVERTED_ARCH -> RoundedCornerShape(
    topStart = (5f * scale).dp,
    topEnd = (5f * scale).dp,
    bottomStart = (26f * scale).dp,
    bottomEnd = (26f * scale).dp,
  )
  VolumePanelShape.OCTAGON_SHIELD -> VolumeOctagonShape
  VolumePanelShape.DIAMOND_TAG -> VolumeDiamondTagShape
  VolumePanelShape.TICKET_NOTCH -> VolumeTicketShape
  VolumePanelShape.WAVE_SCALLOP -> VolumeWaveShape
  VolumePanelShape.CHEVRON_BLADE -> VolumeAeroBladeShape
  VolumePanelShape.DROPLET_TEAR -> RoundedCornerShape(
    topStart = (26f * scale).dp,
    topEnd = (26f * scale).dp,
    bottomStart = (26f * scale).dp,
    bottomEnd = (3f * scale).dp,
  )
}

private object VolumeOctagonShape : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val w = size.width
    val h = size.height
    val cut = (size.minDimension * 0.25f).coerceAtMost(with(density) { 20.dp.toPx() })
    val path = Path().apply {
      moveTo(cut, 0f)
      lineTo(w - cut, 0f)
      lineTo(w, cut)
      lineTo(w, h - cut)
      lineTo(w - cut, h)
      lineTo(cut, h)
      lineTo(0f, h - cut)
      lineTo(0f, cut)
      close()
    }
    return Outline.Generic(path)
  }
}

private object VolumeDiamondTagShape : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val w = size.width
    val h = size.height
    val tip = (size.minDimension * 0.24f).coerceAtMost(with(density) { 18.dp.toPx() })
    val path = Path().apply {
      if (h >= w) {
        moveTo(w / 2f, 0f)
        lineTo(w, tip)
        lineTo(w, h - tip)
        lineTo(w / 2f, h)
        lineTo(0f, h - tip)
        lineTo(0f, tip)
      } else {
        moveTo(tip, 0f)
        lineTo(w - tip, 0f)
        lineTo(w, h / 2f)
        lineTo(w - tip, h)
        lineTo(tip, h)
        lineTo(0f, h / 2f)
      }
      close()
    }
    return Outline.Generic(path)
  }
}

private object VolumeTicketShape : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val w = size.width
    val h = size.height
    val corner = (size.minDimension * 0.20f).coerceAtMost(with(density) { 12.dp.toPx() })
    val notchR = (size.minDimension * 0.14f).coerceIn(2f, with(density) { 7.dp.toPx() })
    val cx = w / 2f
    val cy = h / 2f
    val path = Path().apply {
      moveTo(corner, 0f)
      if (w > h) {
        lineTo(cx - notchR, 0f)
        arcTo(
          rect = Rect(cx - notchR, -notchR, cx + notchR, notchR),
          startAngleDegrees = 180f,
          sweepAngleDegrees = -180f,
          forceMoveTo = false,
        )
      }
      lineTo(w - corner, 0f)
      arcTo(
        rect = Rect(w - 2f * corner, 0f, w, 2f * corner),
        startAngleDegrees = -90f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false,
      )
      if (h >= w) {
        lineTo(w, cy - notchR)
        arcTo(
          rect = Rect(w - notchR, cy - notchR, w + notchR, cy + notchR),
          startAngleDegrees = -90f,
          sweepAngleDegrees = -180f,
          forceMoveTo = false,
        )
      }
      lineTo(w, h - corner)
      arcTo(
        rect = Rect(w - 2f * corner, h - 2f * corner, w, h),
        startAngleDegrees = 0f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false,
      )
      if (w > h) {
        lineTo(cx + notchR, h)
        arcTo(
          rect = Rect(cx - notchR, h - notchR, cx + notchR, h + notchR),
          startAngleDegrees = 0f,
          sweepAngleDegrees = -180f,
          forceMoveTo = false,
        )
      }
      lineTo(corner, h)
      arcTo(
        rect = Rect(0f, h - 2f * corner, 2f * corner, h),
        startAngleDegrees = 90f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false,
      )
      if (h >= w) {
        lineTo(0f, cy + notchR)
        arcTo(
          rect = Rect(-notchR, cy - notchR, notchR, cy + notchR),
          startAngleDegrees = 90f,
          sweepAngleDegrees = -180f,
          forceMoveTo = false,
        )
      }
      lineTo(0f, corner)
      arcTo(
        rect = Rect(0f, 0f, 2f * corner, 2f * corner),
        startAngleDegrees = 180f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false,
      )
      close()
    }
    return Outline.Generic(path)
  }
}

private object VolumeWaveShape : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val w = size.width
    val h = size.height
    val amp = (size.minDimension * 0.065f).coerceAtMost(with(density) { 3.5.dp.toPx() })
    val cap = (size.minDimension * 0.24f).coerceAtMost(with(density) { 14.dp.toPx() })
    val path = Path().apply {
      if (h >= w) {
        moveTo(cap, 0f)
        lineTo(w - cap, 0f)
        quadraticTo(w - amp, 0f, w - amp, cap)
        val steps = 18
        for (i in 0..steps) {
          val t = i / steps.toFloat()
          val y = cap + t * (h - 2f * cap).coerceAtLeast(1f)
          val wave = sin(t * 4f * PI).toFloat() * amp
          lineTo(w - amp + wave, y)
        }
        quadraticTo(w - amp, h, w - cap, h)
        lineTo(cap, h)
        quadraticTo(amp, h, amp, h - cap)
        for (i in steps downTo 0) {
          val t = i / steps.toFloat()
          val y = cap + t * (h - 2f * cap).coerceAtLeast(1f)
          val wave = sin(t * 4f * PI).toFloat() * amp
          lineTo(amp - wave, y)
        }
        quadraticTo(amp, 0f, cap, 0f)
      } else {
        moveTo(cap, amp)
        val steps = 20
        for (i in 0..steps) {
          val t = i / steps.toFloat()
          val x = cap + t * (w - 2f * cap).coerceAtLeast(1f)
          val wave = sin(t * 4f * PI).toFloat() * amp
          lineTo(x, amp - wave)
        }
        quadraticTo(w, amp, w, cap)
        lineTo(w, h - cap)
        quadraticTo(w, h - amp, w - cap, h - amp)
        for (i in steps downTo 0) {
          val t = i / steps.toFloat()
          val x = cap + t * (w - 2f * cap).coerceAtLeast(1f)
          val wave = sin(t * 4f * PI).toFloat() * amp
          lineTo(x, h - amp + wave)
        }
        quadraticTo(0f, h - amp, 0f, h - cap)
        lineTo(0f, cap)
        quadraticTo(0f, amp, cap, amp)
      }
      close()
    }
    return Outline.Generic(path)
  }
}

private object VolumeAeroBladeShape : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val w = size.width
    val h = size.height
    val skew = (size.minDimension * 0.22f).coerceAtMost(with(density) { 14.dp.toPx() })
    val path = Path().apply {
      if (h >= w) {
        moveTo(0f, skew)
        lineTo(w, 0f)
        lineTo(w, h - skew)
        lineTo(0f, h)
      } else {
        moveTo(skew, 0f)
        lineTo(w, 0f)
        lineTo(w - skew, h)
        lineTo(0f, h)
      }
      close()
    }
    return Outline.Generic(path)
  }
}
