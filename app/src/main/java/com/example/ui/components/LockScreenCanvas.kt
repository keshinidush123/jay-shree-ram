package com.example.ui.components

import android.net.Uri
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.DeviceBatteryInfo
import com.example.model.ClockFillMode
import com.example.model.ClockLayout
import com.example.model.ClockWakeAnimation
import com.example.model.IconPackStyle
import com.example.model.LockCraftCatalog
import com.example.model.LockIconShape
import com.example.model.LockScreenConfig
import com.example.model.LockScreenTextItem
import com.example.model.LockTextStyle
import com.example.model.NowBarPlaybackStatus
import com.example.model.NowBarTrack
import com.example.model.ShortcutAction
import com.example.model.WakeEasingStyle
import com.example.model.WakeFlashEffect
import com.example.model.WallpaperKind
import com.example.model.WallpaperWakeAnimation
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LockScreenCanvas(
  config: LockScreenConfig,
  batteryInfo: DeviceBatteryInfo,
  isAmbientDimMode: Boolean,
  isFlashlightActive: Boolean,
  isMediaPlaying: Boolean,
  isFullscreen: Boolean,
  wakePlaybackNonce: Int = 0,
  selectedTextId: String? = null,
  nowBarTrack: NowBarTrack = LockCraftCatalog.nowBarTracks.first(),
  nowBarStatus: NowBarPlaybackStatus = NowBarPlaybackStatus.PLAYING,
  nowBarElapsedSec: Int = 46,
  isNowBarExpanded: Boolean = false,
  volumeStreams: VolumeStreamLevels = VolumeStreamLevels(),
  isVolumePanelExpanded: Boolean = false,
  onShortcutTap: (ShortcutAction) -> Unit,
  onToggleMediaPlay: () -> Unit,
  onNowBarToggleExpand: () -> Unit = {},
  onNowBarContinueOrPause: () -> Unit = {},
  onNowBarStop: () -> Unit = {},
  onNowBarPrev: () -> Unit = {},
  onNowBarNext: () -> Unit = {},
  onNowBarSeek: (Float) -> Unit = {},
  volumeHudActions: VolumeHudActions = VolumeHudActions(),
  onMoveCustomWidget: (Float, Float) -> Unit = { _, _ -> },
  onTapCustomWidget: (() -> Unit)? = null,
  onClockTransform: ((deltaXFrac: Float, deltaYFrac: Float, zoom: Float, rotationDeg: Float) -> Unit)? = null,
  onTextItemTap: ((id: String) -> Unit)? = null,
  onTextItemTransform: ((id: String, deltaXFrac: Float, deltaYFrac: Float, zoom: Float, rotationDeg: Float) -> Unit)? = null,
  onSwipeUnlock: (() -> Unit)? = null,
  modifier: Modifier = Modifier,
) {
  var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(Unit) {
    while (true) {
      currentTimeMillis = System.currentTimeMillis()
      delay(1000L)
    }
  }

  val nowDate = remember(currentTimeMillis) { Date(currentTimeMillis) }
  val calendar = remember(currentTimeMillis) {
    Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
  }
  val timePattern =
    when {
      config.is24HourFormat && config.showSeconds -> "HH:mm:ss"
      config.is24HourFormat -> "HH:mm"
      config.showSeconds -> "h:mm:ss"
      else -> "h:mm"
    }
  val formattedTime = remember(nowDate, timePattern) {
    SimpleDateFormat(timePattern, Locale.getDefault()).format(nowDate)
  }
  val amPmText = remember(nowDate) {
    SimpleDateFormat("a", Locale.getDefault()).format(nowDate)
  }
  val formattedDate = remember(nowDate) {
    SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(nowDate)
  }

  val clockColor = Color(config.clockColorHex)
  val ambientAlpha by animateFloatAsState(
    targetValue = if (isAmbientDimMode) 0.12f else 1f,
    animationSpec = spring(),
    label = "ambient_alpha",
  )

  var swipeOffset by remember { mutableFloatStateOf(0f) }
  var showSnapCrosshair by remember { mutableStateOf(false) }

  LaunchedEffect(config.clockPosX, config.clockPosY, config.clockRotationDeg) {
    if (showSnapCrosshair) {
      delay(900L)
      showSnapCrosshair = false
    }
  }

  val wakeEasing: Easing = remember(config.wakeEasingStyle) {
    when (config.wakeEasingStyle) {
      WakeEasingStyle.SMOOTH -> FastOutSlowInEasing
      WakeEasingStyle.BOUNCY -> Easing { x ->
        val c1 = 1.70158f
        val c3 = c1 + 1f
        val xm = x - 1f
        1f + c3 * xm * xm * xm + c1 * xm * xm
      }
      WakeEasingStyle.SNAPPY -> CubicBezierEasing(0.12f, 0.92f, 0.22f, 1.0f)
      WakeEasingStyle.CINEMATIC -> LinearOutSlowInEasing
    }
  }

  val wakeProgress = remember { Animatable(1f) }
  val clockWakeProgress = remember { Animatable(1f) }
  LaunchedEffect(
    wakePlaybackNonce,
    config.wakeAnimation,
    config.clockWakeAnimation,
    config.wakeFlashEffect,
    config.wakeEasingStyle,
  ) {
    val hasAnyWakeMotion =
      config.wakeAnimation != WallpaperWakeAnimation.NONE ||
        config.clockWakeAnimation != ClockWakeAnimation.NONE ||
        config.wakeFlashEffect != WakeFlashEffect.NONE
    if (wakePlaybackNonce > 0 && hasAnyWakeMotion) {
      wakeProgress.snapTo(0f)
      clockWakeProgress.snapTo(0f)
      coroutineScope {
        launch {
          if (config.wakeStartDelayMs > 0) {
            delay(config.wakeStartDelayMs.toLong())
          }
          wakeProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
              durationMillis = config.wakeAnimDurationMs.coerceAtLeast(250),
              easing = wakeEasing,
            ),
          )
        }
        launch {
          val totalClockDelay = (config.wakeStartDelayMs + config.clockWakeDelayMs).toLong()
          if (totalClockDelay > 0L) {
            delay(totalClockDelay)
          }
          clockWakeProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
              durationMillis = config.clockWakeDurationMs.coerceAtLeast(250),
              easing = wakeEasing,
            ),
          )
        }
      }
    } else {
      wakeProgress.snapTo(1f)
      clockWakeProgress.snapTo(1f)
    }
  }

  val infiniteTransition = rememberInfiniteTransition(label = "ambient_breathe")
  val breatheWave by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "breathe_wave",
  )

  val cachedBackdrop = rememberBackdropImageBitmap(config)

  val rawP = wakeProgress.value
  val p = rawP.coerceIn(0f, 1f)
  val clockRawP = clockWakeProgress.value
  val clockP = clockRawP.coerceIn(0f, 1f)
  val clockOvershoot = clockRawP - 1f
  val wallScale =
    when (config.wakeAnimation) {
      WallpaperWakeAnimation.NONE -> 1f
      WallpaperWakeAnimation.SHATTER_ASSEMBLE -> 1f
      WallpaperWakeAnimation.SPIRAL_COIL -> 1f
      WallpaperWakeAnimation.ROTATE_VORTEX -> (0.28f + 0.72f * rawP).coerceIn(0.25f, 1.12f)
      WallpaperWakeAnimation.SERPENTINE_WAVE -> 1f
      WallpaperWakeAnimation.HEX_HONEYCOMB -> 1f
      WallpaperWakeAnimation.STAR_BLOOM -> 1.10f - 0.10f * p
      WallpaperWakeAnimation.ZOOM_REVEAL -> 1.20f - 0.20f * rawP
      WallpaperWakeAnimation.IRIS_BLOOM -> 1.08f - 0.08f * p
      WallpaperWakeAnimation.CURTAIN_RISE -> 1.10f - 0.10f * p
      WallpaperWakeAnimation.BLUR_SHARPEN -> 1.06f - 0.06f * p
      WallpaperWakeAnimation.AMBIENT_BREATHE -> 1.01f + 0.06f * breatheWave
      WallpaperWakeAnimation.SHUTTER_SPLIT -> 1.08f - 0.08f * p
      WallpaperWakeAnimation.TILT_DROPS -> 1.16f - 0.16f * rawP
      WallpaperWakeAnimation.RADIANT_BURST -> 1.14f - 0.14f * rawP
      WallpaperWakeAnimation.RIPPLE_WAVE -> 1.08f - 0.08f * p
    }
  val wallTranslateYFrac =
    if (config.wakeAnimation == WallpaperWakeAnimation.CURTAIN_RISE) (1f - p) * 0.10f
    else 0f
  val wallRotationX =
    if (config.wakeAnimation == WallpaperWakeAnimation.TILT_DROPS) (1f - rawP) * 18f
    else 0f
  val wallRotationZ =
    if (config.wakeAnimation == WallpaperWakeAnimation.ROTATE_VORTEX && p < 0.995f) (1f - p) * -180f
    else 0f
  val wallWakeAlpha =
    if (config.wakeAnimation == WallpaperWakeAnimation.NONE ||
      config.wakeAnimation == WallpaperWakeAnimation.AMBIENT_BREATHE
    ) {
      1f
    } else if (config.wakeFromBlack) {
      p
    } else {
      0.32f + 0.68f * p
    }
  val extraWakeBlurDp =
    if (config.wakeAnimation == WallpaperWakeAnimation.BLUR_SHARPEN) (1f - p) * 20f
    else 0f
  val effectiveBlurDp = config.backdropBlurDp + extraWakeBlurDp

  val scaleFactor = if (isFullscreen) 1.0f else 0.72f
  val usePieceCanvas =
    config.wakeAnimation.usesPieceBitmapCanvas() &&
      p < 0.995f &&
      cachedBackdrop != null &&
      !isAmbientDimMode

  Box(
    modifier = modifier
      .background(Color.Black)
      .then(
        if (onSwipeUnlock != null) {
          Modifier.pointerInput(Unit) {
            detectVerticalDragGestures(
              onDragEnd = {
                if (swipeOffset < -110f) {
                  onSwipeUnlock()
                }
                swipeOffset = 0f
              },
              onDragCancel = { swipeOffset = 0f },
              onVerticalDrag = { _, dragAmount ->
                if (dragAmount < 0 || swipeOffset < 0f) {
                  swipeOffset = (swipeOffset + dragAmount).coerceAtMost(0f)
                }
              },
            )
          }
        } else {
          Modifier
        },
      ),
  ) {
    // 1. Wallpaper layer with Wake-up Animation
    Box(
      modifier = Modifier
        .fillMaxSize()
        .alpha(if (usePieceCanvas) ambientAlpha else ambientAlpha * wallWakeAlpha)
        .then(
          when {
            usePieceCanvas -> Modifier
            config.wakeAnimation == WallpaperWakeAnimation.IRIS_BLOOM && p < 0.995f ->
              Modifier.clip(CircleRevealShape(p.coerceAtLeast(0.04f)))
            config.wakeAnimation == WallpaperWakeAnimation.SHUTTER_SPLIT && p < 0.995f ->
              Modifier.clip(SplitRevealShape(p.coerceAtLeast(0.03f)))
            config.wakeAnimation == WallpaperWakeAnimation.STAR_BLOOM && p < 0.995f ->
              Modifier.clip(StarRevealShape(p.coerceAtLeast(0.04f)))
            config.wakeAnimation == WallpaperWakeAnimation.ROTATE_VORTEX && p < 0.995f ->
              Modifier.clip(VortexPolygonRevealShape(p.coerceAtLeast(0.05f)))
            else -> Modifier
          },
        )
        .graphicsLayer {
          val safeScale =
            if (config.wakeAnimation == WallpaperWakeAnimation.ROTATE_VORTEX) wallScale
            else wallScale.coerceAtLeast(0.92f)
          scaleX = safeScale
          scaleY = safeScale
          translationY = size.height * wallTranslateYFrac
          rotationX = wallRotationX
          rotationZ = wallRotationZ
          cameraDistance = 14f * density
        }
        .then(
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && effectiveBlurDp > 0.5f) {
            Modifier.blur(effectiveBlurDp.dp)
          } else {
            Modifier
          },
        ),
    ) {
      if (usePieceCanvas && cachedBackdrop != null) {
        WakePieceBackdropCanvas(
          animation = config.wakeAnimation,
          imageBitmap = cachedBackdrop,
          progress = p,
          alpha = wallWakeAlpha,
          accentColor = Color(config.wakeFlashColorHex),
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        when (config.wallpaperKind) {
          WallpaperKind.CURATED_IMAGE -> {
            val curated = LockCraftCatalog.findCurated(config.curatedWallpaperId)
            Image(
              painter = painterResource(id = curated.drawableRes),
              contentDescription = curated.title,
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
          }
          WallpaperKind.GRADIENT_MESH -> {
            val gradient = LockCraftCatalog.findGradient(config.gradientWallpaperId)
            Canvas(modifier = Modifier.fillMaxSize()) {
              drawRect(
                brush = Brush.linearGradient(
                  colors = listOf(
                    Color(gradient.topColorHex),
                    Color(gradient.middleColorHex),
                    Color(gradient.bottomColorHex),
                  ),
                  start = Offset.Zero,
                  end = Offset(size.width * 0.35f, size.height),
                ),
              )
              drawCircle(
                brush = Brush.radialGradient(
                  colors = listOf(
                    Color.White.copy(alpha = 0.14f),
                    Color.Transparent,
                  ),
                  center = Offset(size.width * 0.78f, size.height * 0.32f),
                  radius = size.width * 0.65f,
                ),
                center = Offset(size.width * 0.78f, size.height * 0.32f),
                radius = size.width * 0.65f,
              )
            }
          }
          WallpaperKind.CUSTOM_PHOTO -> {
            val raw = config.customPhotoUri
            val model: Any? =
              if (!raw.isNullOrBlank()) {
                val f = File(raw)
                if (f.exists()) f else runCatching { Uri.parse(raw) }.getOrNull()
              } else {
                null
              }
            if (model != null) {
              AsyncImage(
                model = model,
                contentDescription = "Custom lock screen wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              val fallback = LockCraftCatalog.findCurated(config.curatedWallpaperId)
              Image(
                painter = painterResource(id = fallback.drawableRes),
                contentDescription = fallback.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
        }
      }

      if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && effectiveBlurDp > 1f) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = (effectiveBlurDp / 70f).coerceAtMost(0.42f))),
        )
      }
    }

    // 2. Tint + Dim + Vignette layers
    if (!isAmbientDimMode) {
      val tintColor = Color(config.tintColorHex)
      if (tintColor.alpha > 0f) {
        Box(modifier = Modifier.fillMaxSize().background(tintColor))
      }

      if (config.backdropDimAlpha > 0.005f) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = config.backdropDimAlpha)),
        )
      }

      if (config.vignetteEnabled) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(
              Brush.verticalGradient(
                colorStops = arrayOf(
                  0.0f to Color.Black.copy(alpha = 0.42f),
                  0.40f to Color.Transparent,
                  0.70f to Color.Transparent,
                  1.0f to Color.Black.copy(alpha = 0.56f),
                ),
              ),
            ),
        )
      }
    }

    // 2.5 Wallpaper Wave / Burst + Wake Light Sweep Overlay
    val wakeOverlayActive = p < 0.995f && !isAmbientDimMode
    if (wakeOverlayActive) {
      val flashColor = Color(config.wakeFlashColorHex)
      val flashPulse = sin(p * PI).toFloat().coerceIn(0f, 1f)
      Canvas(modifier = Modifier.fillMaxSize()) {
        if (config.wakeAnimation == WallpaperWakeAnimation.RADIANT_BURST) {
          drawRect(
            brush = Brush.radialGradient(
              colors = listOf(
                flashColor.copy(alpha = 0.42f * flashPulse),
                flashColor.copy(alpha = 0.14f * flashPulse),
                Color.Transparent,
              ),
              center = Offset(size.width * 0.5f, size.height * 0.42f),
              radius = size.maxDimension * (0.2f + 0.75f * p),
            ),
          )
        }

        if (config.wakeAnimation == WallpaperWakeAnimation.RIPPLE_WAVE) {
          val rippleRadius = size.maxDimension * 0.75f * p
          drawCircle(
            color = flashColor.copy(alpha = 0.36f * (1f - p)),
            radius = rippleRadius.coerceAtLeast(4f),
            center = Offset(size.width / 2f, size.height * 0.48f),
            style = Stroke(width = 16.dp.toPx() * (1f - p * 0.6f)),
          )
          if (p > 0.18f) {
            val innerR = size.maxDimension * 0.55f * ((p - 0.18f) / 0.82f)
            drawCircle(
              color = Color.White.copy(alpha = 0.24f * (1f - p)),
              radius = innerR.coerceAtLeast(2f),
              center = Offset(size.width / 2f, size.height * 0.48f),
              style = Stroke(width = 8.dp.toPx() * (1f - p * 0.5f)),
            )
          }
        }

        when (config.wakeFlashEffect) {
          WakeFlashEffect.NONE -> Unit
          WakeFlashEffect.CENTER_HALO -> {
            drawCircle(
              brush = Brush.radialGradient(
                colors = listOf(
                  flashColor.copy(alpha = 0.45f * flashPulse),
                  Color.Transparent,
                ),
                center = Offset(size.width * config.clockPosX, size.height * config.clockPosY),
                radius = size.width * (0.45f + 0.35f * p),
              ),
            )
          }
          WakeFlashEffect.EDGE_GLOW -> {
            drawRect(
              color = flashColor.copy(alpha = 0.65f * flashPulse),
              style = Stroke(width = (18.dp.toPx() * scaleFactor) * (1f - p * 0.45f)),
            )
          }
          WakeFlashEffect.TOP_SHIMMER -> {
            val sweepStart = Offset(size.width * (-0.5f + 1.8f * p), size.height * (-0.2f + 1.2f * p))
            val sweepEnd = Offset(sweepStart.x + size.width * 0.45f, sweepStart.y + size.height * 0.35f)
            drawRect(
              brush = Brush.linearGradient(
                colors = listOf(
                  Color.Transparent,
                  flashColor.copy(alpha = 0.34f * flashPulse),
                  Color.White.copy(alpha = 0.26f * flashPulse),
                  Color.Transparent,
                ),
                start = sweepStart,
                end = sweepEnd,
              ),
            )
          }
          WakeFlashEffect.RAINBOW_BORDER -> {
            drawRect(
              brush = Brush.sweepGradient(
                colors = listOf(
                  Color(0xFF56E0E0).copy(alpha = 0.72f * flashPulse),
                  Color(0xFFB79CFF).copy(alpha = 0.72f * flashPulse),
                  Color(0xFFFF8E72).copy(alpha = 0.72f * flashPulse),
                  Color(0xFFFFD180).copy(alpha = 0.72f * flashPulse),
                  Color(0xFF56E0E0).copy(alpha = 0.72f * flashPulse),
                ),
              ),
              style = Stroke(width = (16.dp.toPx() * scaleFactor)),
            )
          }
        }
      }
    }

    // 3. Interactive Flashlight Beam
    AnimatedVisibility(
      visible = isFlashlightActive,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.radialGradient(
              colors = listOf(
                Color(0x66FFF4CC),
                Color.Transparent,
              ),
              center = Offset(120f, 1800f),
              radius = 1200f,
            ),
          ),
      )
    }

    // 4. Center alignment crosshair guides when dragging/adjusting clock
    AnimatedVisibility(
      visible = showSnapCrosshair,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Canvas(modifier = Modifier.fillMaxSize()) {
        val xCentered = abs(config.clockPosX - 0.5f) < 0.03f
        val yCentered = abs(config.clockPosY - 0.5f) < 0.03f
        drawLine(
          color = Color(0xFF56E0E0).copy(alpha = if (xCentered) 0.85f else 0.25f),
          start = Offset(size.width / 2f, 0f),
          end = Offset(size.width / 2f, size.height),
          strokeWidth = if (xCentered) 1.5.dp.toPx() else 0.8.dp.toPx(),
        )
        drawLine(
          color = Color(0xFF56E0E0).copy(alpha = if (yCentered) 0.85f else 0.25f),
          start = Offset(0f, size.height / 2f),
          end = Offset(size.width, size.height / 2f),
          strokeWidth = if (yCentered) 1.5.dp.toPx() else 0.8.dp.toPx(),
        )
      }
    }

    // 5. Freeform Movable / Rotatable / Scalable Clock Cluster
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val containerW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
      val containerH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
      var clockBoxSize by remember { mutableStateOf(IntSize.Zero) }

      val targetOffsetX = (config.clockPosX * containerW - clockBoxSize.width / 2f).roundToInt()
      val targetOffsetY = (config.clockPosY * containerH - clockBoxSize.height / 2f).roundToInt()

      val clockWakeScale =
        when (config.clockWakeAnimation) {
          ClockWakeAnimation.NONE -> 1f
          ClockWakeAnimation.FADE_FLOAT -> 0.96f + 0.04f * clockP
          ClockWakeAnimation.BOUNCE_POP -> 0.76f + 0.24f * clockRawP + (clockOvershoot * 0.14f)
          ClockWakeAnimation.INK_EXPAND -> 0.82f + 0.18f * clockRawP
          ClockWakeAnimation.TILT_FLIP -> 0.94f + 0.06f * clockP
          ClockWakeAnimation.GLITCH_PULSE -> if (clockP < 0.45f) 1.06f else 1.0f
        }.coerceIn(0.70f, 1.15f)
      val clockWakeOffsetY =
        when (config.clockWakeAnimation) {
          ClockWakeAnimation.FADE_FLOAT -> (1f - clockP) * 26.dp.value
          ClockWakeAnimation.BOUNCE_POP -> (1f - clockRawP) * 18.dp.value
          else -> 0f
        }
      val clockWakeAlpha =
        when (config.clockWakeAnimation) {
          ClockWakeAnimation.NONE -> if (config.wakeFromBlack && p < 0.05f) p * 20f else 1f
          ClockWakeAnimation.GLITCH_PULSE ->
            when {
              clockP <= 0.01f -> 0f
              clockP < 0.20f -> 0.25f
              clockP < 0.35f -> 0.92f
              clockP < 0.50f -> 0.38f
              else -> 1f
            }
          else -> if (clockP <= 0.005f) 0f else (0.08f + 0.92f * clockP).coerceIn(0f, 1f)
        }
      val clockWakeRotX =
        if (config.clockWakeAnimation == ClockWakeAnimation.TILT_FLIP) (1f - clockP) * -42f
        else 0f
      val widgetWakeAlpha =
        if (!config.wakeStaggerWidgets || config.clockWakeAnimation == ClockWakeAnimation.NONE) {
          clockWakeAlpha
        } else {
          ((clockP - 0.18f) / 0.82f).coerceIn(0f, 1f)
        }

      Column(
        horizontalAlignment =
          if (config.clockLayout == ClockLayout.SIDE_EDITORIAL) Alignment.Start
          else Alignment.CenterHorizontally,
        modifier = Modifier
          .wrapContentSize(unbounded = true)
          .offset { IntOffset(targetOffsetX, targetOffsetY) }
          .onSizeChanged { clockBoxSize = it }
          .graphicsLayer {
            rotationZ = config.clockRotationDeg
            rotationX = clockWakeRotX
            cameraDistance = 12f * density
            scaleX = clockWakeScale
            scaleY = clockWakeScale
            translationY = clockWakeOffsetY * density
            alpha = config.clockAlpha * clockWakeAlpha
          }
          .then(
            if (onClockTransform != null) {
              Modifier.pointerInput(containerW, containerH) {
                detectTransformGestures { _, pan, zoom, rotation ->
                  showSnapCrosshair = true
                  onClockTransform(
                    pan.x / containerW,
                    pan.y / containerH,
                    zoom,
                    rotation,
                  )
                }
              }
            } else {
              Modifier
            },
          )
          .testTag("freeform_clock_container"),
      ) {
        if (config.attachDateToClock && config.showDatePill) {
          Box(modifier = Modifier.alpha(widgetWakeAlpha)) {
            DatePillChip(
              formattedDate = formattedDate,
              clockColor = clockColor,
              fontFamily = config.clockFont.fontFamily,
              scaleFactor = scaleFactor,
            )
          }
          Spacer(modifier = Modifier.height((8 * scaleFactor).dp))
        }

        ClockFrameContainer(
          frameShape = config.clockFrameShape,
          frameStyle = config.clockFrameStyle,
          frameOpacity = config.clockFrameOpacity,
          accentColor = clockColor,
          scaleFactor = scaleFactor,
        ) {
          LockClockSection(
            config = config,
            calendar = calendar,
            formattedTime = formattedTime,
            amPmText = amPmText,
            clockColor = clockColor,
            scaleFactor = scaleFactor,
          )
        }

        if (config.attachDateToClock &&
          (config.showBatteryWidget || config.showWeatherWidget || config.showFocusWidget)
        ) {
          Spacer(modifier = Modifier.height((10 * scaleFactor).dp))
          Box(modifier = Modifier.alpha(widgetWakeAlpha)) {
            WidgetsStatusRow(
              config = config,
              batteryInfo = batteryInfo,
              clockColor = clockColor,
              scaleFactor = scaleFactor,
            )
          }
        }
      }
    }

    // 5.5 Freeform Custom Lock Screen Texts
    val chromeWakeAlpha =
      if (!config.wakeStaggerWidgets || config.clockWakeAnimation == ClockWakeAnimation.NONE) {
        if (config.wakeFromBlack && p < 0.05f) (p * 20f).coerceIn(0f, 1f) else (0.08f + 0.92f * clockP).coerceIn(0f, 1f)
      } else {
        ((clockP - 0.22f) / 0.78f).coerceIn(0f, 1f)
      }

    if (config.customTexts.isNotEmpty()) {
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxSize()
          .alpha(chromeWakeAlpha),
      ) {
        val textContainerW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val textContainerH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        config.customTexts.forEach { item ->
          key(item.id) {
            val displayText = item.text.ifBlank {
              if (!isFullscreen && item.id == selectedTextId) "Type text..." else ""
            }
            if (displayText.isNotEmpty()) {
              var textBoxSize by remember { mutableStateOf(IntSize.Zero) }
              val tx = (item.posX * textContainerW - textBoxSize.width / 2f).roundToInt()
              val ty = (item.posY * textContainerH - textBoxSize.height / 2f).roundToInt()
              val isSelectedInStudio = !isFullscreen && item.id == selectedTextId

              CustomLockTextSticker(
                item = item,
                displayText = displayText,
                scaleFactor = scaleFactor,
                isAmbientDimMode = isAmbientDimMode,
                isSelectedHighlight = isSelectedInStudio,
                modifier = Modifier
                  .wrapContentSize(unbounded = true)
                  .offset { IntOffset(tx, ty) }
                  .onSizeChanged { textBoxSize = it }
                  .graphicsLayer {
                    rotationZ = item.rotationDeg
                  }
                  .minimumInteractiveComponentSize()
                  .then(
                    if (onTextItemTap != null) {
                      Modifier.clickable { onTextItemTap(item.id) }
                    } else {
                      Modifier
                    },
                  )
                  .then(
                    if (onTextItemTransform != null) {
                      Modifier.pointerInput(item.id, textContainerW, textContainerH) {
                        detectTransformGestures { _, pan, zoom, rotation ->
                          onTextItemTransform(
                            item.id,
                            pan.x / textContainerW,
                            pan.y / textContainerH,
                            zoom,
                            rotation,
                          )
                        }
                      }
                    } else {
                      Modifier
                    },
                  )
                  .testTag("lock_custom_text_${item.id}"),
              )
            }
          }
        }
      }
    }

    // 6. Top & Bottom Lock Screen Chrome (Lock icon, detached date/widgets if unlinked, media, notifs, quote, shortcuts)
    Column(
      modifier = Modifier
        .fillMaxSize()
        .alpha(chromeWakeAlpha)
        .padding(
          horizontal = (22 * scaleFactor).dp,
          vertical = (if (isFullscreen) 44 else 18).dp,
        ),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Top lock glyph
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = resolveLockGlyph(config.iconPackStyle),
          contentDescription = "Locked",
          tint = clockColor.copy(alpha = 0.85f),
          modifier = Modifier.size((15 * scaleFactor * config.iconScale).dp),
        )
      }

      if (!config.attachDateToClock) {
        Spacer(modifier = Modifier.height((12 * scaleFactor).dp))
        if (config.showDatePill) {
          DatePillChip(
            formattedDate = formattedDate,
            clockColor = clockColor,
            fontFamily = config.clockFont.fontFamily,
            scaleFactor = scaleFactor,
          )
          Spacer(modifier = Modifier.height((8 * scaleFactor).dp))
        }
        if (config.showBatteryWidget || config.showWeatherWidget || config.showFocusWidget) {
          WidgetsStatusRow(
            config = config,
            batteryInfo = batteryInfo,
            clockColor = clockColor,
            scaleFactor = scaleFactor,
          )
        }
      }

      Spacer(modifier = Modifier.weight(1f))

      // Media Player Preview Card
      if (config.showMediaCard && !isAmbientDimMode) {
        Surface(
          color = Color(0x55121521),
          shape = RoundedCornerShape((20 * scaleFactor).dp),
          modifier = Modifier
            .fillMaxWidth()
            .border(
              width = 0.8.dp,
              color = Color.White.copy(alpha = 0.22f),
              shape = RoundedCornerShape((20 * scaleFactor).dp),
            ),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(
                horizontal = (12 * scaleFactor).dp,
                vertical = (10 * scaleFactor).dp,
              ),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .size((34 * scaleFactor).dp)
                .clip(RoundedCornerShape((10 * scaleFactor).dp))
                .background(
                  Brush.linearGradient(
                    listOf(Color(0xFF56E0E0), Color(0xFF6B4BFF)),
                  ),
                ),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size((18 * scaleFactor).dp),
              )
            }
            Spacer(modifier = Modifier.width((10 * scaleFactor).dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Midnight Echoes",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = (13 * scaleFactor).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              Text(
                text = "Ambient Sessions",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = (11 * scaleFactor).sp,
                maxLines = 1,
              )
            }
            Box(
              modifier = Modifier
                .minimumInteractiveComponentSizeSafe(isFullscreen)
                .clip(CircleShape)
                .clickable(onClick = onToggleMediaPlay)
                .padding((6 * scaleFactor).dp),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = if (isMediaPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = if (isMediaPlaying) "Pause preview" else "Play preview",
                tint = Color.White,
                modifier = Modifier.size((20 * scaleFactor).dp),
              )
            }
            Icon(
              imageVector = Icons.Rounded.SkipNext,
              contentDescription = null,
              tint = Color.White.copy(alpha = 0.78f),
              modifier = Modifier.size((20 * scaleFactor).dp),
            )
          }
        }
        Spacer(modifier = Modifier.height((8 * scaleFactor).dp))
      }

      // Sample Notifications Preview
      if (config.showSampleNotifs && !isAmbientDimMode) {
        SampleNotifCard(
          title = "Messages • Aarav",
          subtitle = "Ready for the studio session at 6 PM?",
          time = "2m",
          iconPackStyle = config.iconPackStyle,
          scaleFactor = scaleFactor,
        )
        Spacer(modifier = Modifier.height((6 * scaleFactor).dp))
        SampleNotifCard(
          title = "Calendar",
          subtitle = "Design Review in 25 mins",
          time = "18m",
          iconPackStyle = config.iconPackStyle,
          scaleFactor = scaleFactor,
        )
        Spacer(modifier = Modifier.height((10 * scaleFactor).dp))
      }

      // Custom Signature / Quote Pill
      if (config.showQuotePill && config.quoteText.isNotBlank()) {
        Surface(
          color = Color.Black.copy(alpha = if (isAmbientDimMode) 0.1f else 0.28f),
          shape = RoundedCornerShape(50),
          modifier = Modifier
            .border(
              width = 0.75.dp,
              color = clockColor.copy(alpha = 0.25f),
              shape = RoundedCornerShape(50),
            ),
        ) {
          Text(
            text = config.quoteText,
            color = clockColor.copy(alpha = 0.95f),
            fontFamily = config.clockFont.fontFamily,
            fontSize = (12 * scaleFactor).sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(
              horizontal = (14 * scaleFactor).dp,
              vertical = (6 * scaleFactor).dp,
            ),
          )
        }
        Spacer(modifier = Modifier.height((10 * scaleFactor).dp))
      }

      // Animated Expandable Now Bar Pill (Music Playback + Continue/Stop)
      if (config.showNowBar && !isAmbientDimMode) {
        val configuredWidth = config.nowBarWidthFraction.coerceIn(0.58f, 1.00f)
        val nowBarWidthFrac by animateFloatAsState(
          targetValue = when {
            isNowBarExpanded -> maxOf(configuredWidth, if (isFullscreen) 0.92f else 0.96f)
            isFullscreen -> configuredWidth
            else -> (configuredWidth * 1.04f).coerceIn(0.62f, 1f)
          },
          animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
          ),
          label = "now_bar_width_frac",
        )
        val effectiveNowBarScale = scaleFactor * config.nowBarScale.coerceIn(0.72f, 1.40f)
        LockScreenNowBar(
          track = nowBarTrack,
          status = nowBarStatus,
          elapsedSec = nowBarElapsedSec,
          isExpanded = isNowBarExpanded,
          style = config.nowBarStyle,
          scaleFactor = effectiveNowBarScale,
          isFullscreen = isFullscreen,
          onToggleExpand = onNowBarToggleExpand,
          onContinueOrPause = onNowBarContinueOrPause,
          onStop = onNowBarStop,
          onPrevious = onNowBarPrev,
          onNext = onNowBarNext,
          onSeekFraction = onNowBarSeek,
          modifier = Modifier.fillMaxWidth(nowBarWidthFrac),
        )
        Spacer(modifier = Modifier.height((10 * scaleFactor).dp))
      }

      // Bottom Quick Shortcuts & Swipe Hint
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        ShortcutPillButton(
          action = config.leftShortcut,
          isActive = config.leftShortcut == ShortcutAction.FLASHLIGHT && isFlashlightActive,
          tint = clockColor,
          iconPackStyle = config.iconPackStyle,
          iconShape = config.iconShape,
          iconScale = config.iconScale,
          accentColor = Color(config.volumeAccentColorHex),
          scaleFactor = scaleFactor,
          isFullscreen = isFullscreen,
          onClick = { onShortcutTap(config.leftShortcut) },
          testTag = "lock_left_shortcut",
        )

        if (isFullscreen) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
              text = stringResource(R.string.swipe_to_unlock_hint),
              color = clockColor.copy(alpha = 0.72f),
              fontSize = 11.sp,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
              modifier = Modifier
                .width(96.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(50))
                .background(clockColor.copy(alpha = 0.7f)),
            )
          }
        } else {
          Box(
            modifier = Modifier
              .width(58.dp)
              .height(3.5.dp)
              .clip(RoundedCornerShape(50))
              .background(clockColor.copy(alpha = 0.55f)),
          )
        }

        ShortcutPillButton(
          action = config.rightShortcut,
          isActive = config.rightShortcut == ShortcutAction.FLASHLIGHT && isFlashlightActive,
          tint = clockColor,
          iconPackStyle = config.iconPackStyle,
          iconShape = config.iconShape,
          iconScale = config.iconScale,
          accentColor = Color(config.volumeAccentColorHex),
          scaleFactor = scaleFactor,
          isFullscreen = isFullscreen,
          onClick = { onShortcutTap(config.rightShortcut) },
          testTag = "lock_right_shortcut",
        )
      }
    }

    // 6.5 Movable Floating Lock Screen Custom Widget
    if (config.showLockCustomWidget && !isAmbientDimMode) {
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxSize()
          .alpha(chromeWakeAlpha),
      ) {
        val widgetContainerW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val widgetContainerH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        var widgetBoxSize by remember { mutableStateOf(IntSize.Zero) }

        val targetWidgetX = (config.widgetPosX * widgetContainerW - widgetBoxSize.width / 2f)
          .roundToInt()
          .coerceIn(0, (widgetContainerW - widgetBoxSize.width).roundToInt().coerceAtLeast(0))
        val targetWidgetY = (config.widgetPosY * widgetContainerH - widgetBoxSize.height / 2f)
          .roundToInt()
          .coerceIn(0, (widgetContainerH - widgetBoxSize.height).roundToInt().coerceAtLeast(0))

        CustomWidgetCard(
          config = config,
          batteryInfo = batteryInfo,
          nowBarTrack = nowBarTrack,
          scaleFactor = scaleFactor,
          isDraggable = true,
          containerWidthPx = widgetContainerW,
          containerHeightPx = widgetContainerH,
          onMoveBy = onMoveCustomWidget,
          onTapWidget = onTapCustomWidget,
          modifier = Modifier
            .offset { IntOffset(targetWidgetX, targetWidgetY) }
            .fillMaxWidth(config.widgetWidthFraction.coerceIn(0.42f, 0.96f))
            .onSizeChanged { widgetBoxSize = it },
        )
      }
    }

    // 7. Movable Floating Volume Panel HUD
    if (config.showVolumePanel && !isAmbientDimMode) {
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxSize()
          .alpha(chromeWakeAlpha),
      ) {
        val volContainerW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val volContainerH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        var panelBoxSize by remember { mutableStateOf(IntSize.Zero) }

        val targetVolX = (config.volumePanelPosX * volContainerW - panelBoxSize.width / 2f)
          .roundToInt()
          .coerceIn(0, (volContainerW - panelBoxSize.width).roundToInt().coerceAtLeast(0))
        val targetVolY = (config.volumePanelPosY * volContainerH - panelBoxSize.height / 2f)
          .roundToInt()
          .coerceIn(0, (volContainerH - panelBoxSize.height).roundToInt().coerceAtLeast(0))

        LockScreenVolumePanel(
          config = config,
          streams = volumeStreams,
          isExpanded = isVolumePanelExpanded,
          actions = volumeHudActions,
          scaleFactor = scaleFactor,
          containerWidthPx = volContainerW,
          containerHeightPx = volContainerH,
          modifier = Modifier
            .offset { IntOffset(targetVolX, targetVolY) }
            .onSizeChanged { panelBoxSize = it },
        )
      }
    }
  }
}

@Composable
private fun CustomLockTextSticker(
  item: LockScreenTextItem,
  displayText: String,
  scaleFactor: Float,
  isAmbientDimMode: Boolean,
  isSelectedHighlight: Boolean,
  modifier: Modifier = Modifier,
) {
  val itemColor = Color(item.colorHex)
  val cornerRadius = (16 * scaleFactor).dp
  val shape = RoundedCornerShape(cornerRadius)
  val padH = (14 * scaleFactor).dp
  val padV = (7 * scaleFactor).dp

  val bgColor =
    when (item.style) {
      LockTextStyle.CLEAN -> Color.Transparent
      LockTextStyle.FROSTED_PILL -> Color.Black.copy(alpha = if (isAmbientDimMode) 0.12f else 0.34f)
      LockTextStyle.NEON_TAG -> Color(0xFF0A0E1B).copy(alpha = if (isAmbientDimMode) 0.16f else 0.56f)
      LockTextStyle.OUTLINE_TAG -> Color.Transparent
      LockTextStyle.SOLID_BADGE -> itemColor.copy(alpha = if (isAmbientDimMode) 0.35f else 0.95f)
    }

  val borderColor =
    when {
      isSelectedHighlight -> Color(0xFF56E0E0)
      item.style == LockTextStyle.FROSTED_PILL -> itemColor.copy(alpha = 0.28f)
      item.style == LockTextStyle.NEON_TAG -> itemColor.copy(alpha = 0.88f)
      item.style == LockTextStyle.OUTLINE_TAG -> itemColor.copy(alpha = 0.82f)
      else -> Color.Transparent
    }

  val textColor =
    if (item.style == LockTextStyle.SOLID_BADGE) {
      if (itemColor.luminance() > 0.52f) Color(0xFF101420) else Color.White
    } else {
      itemColor
    }

  val shadow =
    when (item.style) {
      LockTextStyle.NEON_TAG ->
        Shadow(color = itemColor.copy(alpha = 0.78f), offset = Offset.Zero, blurRadius = 18f)
      LockTextStyle.CLEAN, LockTextStyle.OUTLINE_TAG ->
        Shadow(color = Color.Black.copy(alpha = 0.65f), offset = Offset(0f, 3f), blurRadius = 10f)
      else -> null
    }

  Surface(
    color = bgColor,
    shape = shape,
    modifier = modifier.then(
      if (borderColor.alpha > 0f) {
        Modifier.border(
          width = if (isSelectedHighlight) 1.4.dp else 1.dp,
          color = borderColor,
          shape = shape,
        )
      } else {
        Modifier
      },
    ),
  ) {
    Text(
      text = displayText,
      style = TextStyle(
        fontFamily = item.font.fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = (item.sizeSp * scaleFactor).sp,
        lineHeight = (item.sizeSp * 1.25f * scaleFactor).sp,
        color = textColor,
        textAlign = TextAlign.Center,
        shadow = shadow,
      ),
      modifier = Modifier.padding(horizontal = padH, vertical = padV),
    )
  }
}

@Composable
private fun DatePillChip(
  formattedDate: String,
  clockColor: Color,
  fontFamily: androidx.compose.ui.text.font.FontFamily,
  scaleFactor: Float,
) {
  Surface(
    color = clockColor.copy(alpha = 0.14f),
    shape = RoundedCornerShape(50),
    modifier = Modifier.border(
      width = 0.75.dp,
      color = clockColor.copy(alpha = 0.25f),
      shape = RoundedCornerShape(50),
    ),
  ) {
    Text(
      text = formattedDate.uppercase(Locale.getDefault()),
      color = clockColor,
      fontFamily = fontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = (12 * scaleFactor).sp,
      letterSpacing = 1.2.sp,
      modifier = Modifier.padding(
        horizontal = (12 * scaleFactor).dp,
        vertical = (5 * scaleFactor).dp,
      ),
    )
  }
}

@Composable
private fun WidgetsStatusRow(
  config: LockScreenConfig,
  batteryInfo: DeviceBatteryInfo,
  clockColor: Color,
  scaleFactor: Float,
) {
  val iconMult = config.iconScale.coerceIn(0.75f, 1.35f)
  Row(
    horizontalArrangement = Arrangement.spacedBy((8 * scaleFactor).dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (config.showBatteryWidget) {
      LockWidgetChip(
        icon = resolveBatteryGlyph(batteryInfo.isCharging, config.iconPackStyle),
        label =
          if (batteryInfo.isCharging) "${batteryInfo.levelPercent}% ⚡"
          else "${batteryInfo.levelPercent}%",
        tint = clockColor,
        scaleFactor = scaleFactor * (0.9f + 0.1f * iconMult),
      )
    }
    if (config.showWeatherWidget) {
      LockWidgetChip(
        icon = resolveWeatherGlyph(config.iconPackStyle),
        label = "24° Clear",
        tint = clockColor,
        scaleFactor = scaleFactor * (0.9f + 0.1f * iconMult),
      )
    }
    if (config.showFocusWidget) {
      LockWidgetChip(
        icon = resolveFocusGlyph(config.iconPackStyle),
        label = "Focus 45m",
        tint = clockColor,
        scaleFactor = scaleFactor * (0.9f + 0.1f * iconMult),
      )
    }
  }
}

@Composable
private fun LockClockSection(
  config: LockScreenConfig,
  calendar: Calendar,
  formattedTime: String,
  amPmText: String,
  clockColor: Color,
  scaleFactor: Float,
) {
  val fontFamily = config.clockFont.fontFamily
  val sizeMult = config.clockScale * scaleFactor
  val letterSpacing = config.clockLetterSpacingSp.sp

  val shadow = Shadow(
    color =
      if (config.clockGlowIntensity > 0.35f) clockColor.copy(alpha = config.clockGlowIntensity * 0.7f)
      else Color.Black.copy(alpha = 0.32f),
    offset = if (config.clockGlowIntensity > 0.35f) Offset.Zero else Offset(0f, 4f),
    blurRadius = 12f + config.clockGlowIntensity * 28f,
  )

  val textBrush: Brush? =
    if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
      Brush.linearGradient(config.clockFillMode.colors.map { Color(it) })
    } else {
      null
    }

  fun styledClock(
    fontSizeSp: Float,
    lineHeightSp: Float = fontSizeSp * 1.05f,
    fontWeight: FontWeight = FontWeight.Bold,
    extraSpacing: Float = 0f,
    alpha: Float = 1f,
    drawStyle: androidx.compose.ui.graphics.drawscope.DrawStyle? = null,
  ): TextStyle =
    if (textBrush != null) {
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSizeSp.sp,
        lineHeight = lineHeightSp.sp,
        letterSpacing = (config.clockLetterSpacingSp + extraSpacing).sp,
        brush = textBrush,
        alpha = alpha,
        shadow = shadow,
        drawStyle = drawStyle,
      )
    } else {
      TextStyle(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSizeSp.sp,
        lineHeight = lineHeightSp.sp,
        letterSpacing = (config.clockLetterSpacingSp + extraSpacing).sp,
        color = clockColor.copy(alpha = alpha),
        shadow = shadow,
        drawStyle = drawStyle,
      )
    }

  when (config.clockLayout) {
    ClockLayout.BOLD_STACKED -> {
      val cleanTime = formattedTime.substringBefore(" ")
      val parts = cleanTime.split(":")
      val hh = parts.getOrElse(0) { "09" }.padStart(2, '0')
      val mm = parts.getOrElse(1) { "41" }
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = hh,
          style = styledClock(fontSizeSp = 70 * sizeMult, lineHeightSp = 66 * sizeMult, extraSpacing = -2f),
        )
        Text(
          text = mm,
          style = styledClock(
            fontSizeSp = 70 * sizeMult,
            lineHeightSp = 66 * sizeMult,
            extraSpacing = -2f,
            alpha = 0.88f,
          ),
        )
        if (config.showSeconds && parts.size > 2) {
          Text(
            text = ":${parts[2]}",
            fontFamily = fontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = (18 * sizeMult).sp,
            color = clockColor.copy(alpha = 0.8f),
          )
        }
      }
    }
    ClockLayout.EDITORIAL_SERIF -> {
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = formattedTime,
          style = styledClock(
            fontSizeSp = 60 * sizeMult,
            fontWeight = FontWeight.Normal,
            extraSpacing = 1.5f,
          ),
        )
        if (!config.is24HourFormat) {
          Text(
            text = amPmText,
            fontFamily = fontFamily,
            fontSize = (13 * sizeMult).sp,
            letterSpacing = 3.sp,
            color = clockColor.copy(alpha = 0.78f),
          )
        }
      }
    }
    ClockLayout.MINIMAL_PILL -> {
      Row(
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy((6 * scaleFactor).dp),
      ) {
        Text(
          text = formattedTime,
          style = styledClock(fontSizeSp = 46 * sizeMult),
        )
        if (!config.is24HourFormat) {
          Text(
            text = amPmText,
            fontFamily = fontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = (14 * sizeMult).sp,
            color = clockColor.copy(alpha = 0.78f),
            modifier = Modifier.padding(bottom = (7 * scaleFactor).dp),
          )
        }
      }
    }
    ClockLayout.NEON_MONO -> {
      Text(
        text = formattedTime,
        style = styledClock(
          fontSizeSp = 50 * sizeMult,
          extraSpacing = 2f,
        ),
      )
    }
    ClockLayout.SIDE_EDITORIAL -> {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .width((4 * scaleFactor).dp)
            .height((56 * sizeMult).dp)
            .clip(RoundedCornerShape(50))
            .background(textBrush ?: Brush.verticalGradient(listOf(clockColor, clockColor))),
        )
        Spacer(modifier = Modifier.width((12 * scaleFactor).dp))
        Column {
          Text(
            text = formattedTime,
            style = styledClock(fontSizeSp = 52 * sizeMult),
          )
          if (!config.is24HourFormat) {
            Text(
              text = amPmText,
              fontFamily = fontFamily,
              fontSize = (12 * sizeMult).sp,
              letterSpacing = 2.sp,
              color = clockColor.copy(alpha = 0.8f),
            )
          }
        }
      }
    }
    ClockLayout.CLASSIC_CENTER -> {
      Text(
        text = formattedTime,
        style = styledClock(
          fontSizeSp = 60 * sizeMult,
          fontWeight = FontWeight.SemiBold,
          extraSpacing = -1f,
        ),
      )
    }
    ClockLayout.OUTLINE_HOLLOW -> {
      val cleanTime = formattedTime.substringBefore(" ")
      Box(contentAlignment = Alignment.Center) {
        Text(
          text = cleanTime,
          style = styledClock(
            fontSizeSp = 64 * sizeMult,
            alpha = 0.16f,
          ),
        )
        Text(
          text = cleanTime,
          style = styledClock(
            fontSizeSp = 64 * sizeMult,
            drawStyle = Stroke(width = 3.2f * scaleFactor),
          ),
        )
      }
    }
    ClockLayout.DUOTONE_SPLIT -> {
      val cleanTime = formattedTime.substringBefore(" ")
      val parts = cleanTime.split(":")
      val hh = parts.getOrElse(0) { "09" }
      val mm = parts.getOrElse(1) { "41" }
      val accentFill =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFF56E0E0)
        }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((10 * scaleFactor).dp),
      ) {
        Text(
          text = hh,
          style = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (56 * sizeMult).sp,
            letterSpacing = letterSpacing,
            color = clockColor,
            shadow = shadow,
          ),
        )
        Box(
          modifier = Modifier
            .width((3 * scaleFactor).dp)
            .height((42 * sizeMult).dp)
            .clip(RoundedCornerShape(50))
            .background(accentFill),
        )
        Text(
          text = mm,
          style = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = (56 * sizeMult).sp,
            letterSpacing = letterSpacing,
            color = accentFill,
            shadow = shadow,
          ),
        )
      }
    }
    ClockLayout.ANALOG_MINIMAL -> {
      val dialSize = (132 * sizeMult).dp
      AnalogClockDial(
        calendar = calendar,
        clockColor = clockColor,
        accentColor =
          if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
            Color(config.clockFillMode.colors.first())
          } else {
            Color(0xFFFF8E72)
          },
        showSeconds = config.showSeconds,
        showCardinalMarkers = config.analogShowNumbers,
        modifier = Modifier.size(dialSize),
      )
    }
    ClockLayout.ROMAN_LUXURY -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFFFFD180)
        }
      RomanLuxuryClockFace(
        calendar = calendar,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        showSeconds = config.showSeconds,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.CHRONO_SPORT -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFFFF8E72)
        }
      ChronoSportClockFace(
        calendar = calendar,
        formattedTime = formattedTime,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        showSeconds = config.showSeconds,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.MATRIX_DOT -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFF56E0E0)
        }
      MatrixDotClockFace(
        formattedTime = formattedTime,
        clockColor = clockColor,
        accentColor = faceAccent,
        sizeMult = sizeMult,
      )
    }
    ClockLayout.RETRO_FLIP -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFF56E0E0)
        }
      RetroFlipClockFace(
        formattedTime = formattedTime,
        amPmText = amPmText,
        is24Hour = config.is24HourFormat,
        showSeconds = config.showSeconds,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.SOLAR_ORBIT -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFFFFD180)
        }
      SolarOrbitClockFace(
        calendar = calendar,
        formattedTime = formattedTime,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        showSeconds = config.showSeconds,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.WORD_TYPO -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFF56E0E0)
        }
      WordTypoClockFace(
        calendar = calendar,
        formattedTime = formattedTime,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.NEON_RADAR -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFF56E0E0)
        }
      NeonRadarClockFace(
        calendar = calendar,
        formattedTime = formattedTime,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        showSeconds = config.showSeconds,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.SEVEN_SEGMENT -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFF8FF5C5)
        }
      SevenSegmentClockFace(
        formattedTime = formattedTime,
        amPmText = amPmText,
        is24Hour = config.is24HourFormat,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.COMPASS_ASTRO -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFFFF8E72)
        }
      CompassAstroClockFace(
        calendar = calendar,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        showSeconds = config.showSeconds,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.WATER_WAVE -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFF56E0E0)
        }
      WaterWaveClockFace(
        calendar = calendar,
        formattedTime = formattedTime,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.BINARY_GEEK -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFF56E0E0)
        }
      BinaryGeekClockFace(
        calendar = calendar,
        formattedTime = formattedTime,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        is24Hour = config.is24HourFormat,
        showSeconds = config.showSeconds,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.KALEIDO_MANDALA -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFFFFD180)
        }
      KaleidoMandalaClockFace(
        calendar = calendar,
        formattedTime = formattedTime,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.ARC_GAUGE -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFF56E0E0)
        }
      ArcGaugeClockFace(
        calendar = calendar,
        formattedTime = formattedTime,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.VERTICAL_RAIL -> {
      val faceAccent =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFF56E0E0)
        }
      VerticalRailClockFace(
        calendar = calendar,
        formattedTime = formattedTime,
        clockColor = clockColor,
        accentColor = faceAccent,
        fontFamily = fontFamily,
        sizeMult = sizeMult,
        scaleFactor = scaleFactor,
      )
    }
    ClockLayout.ANALOG_HYBRID -> {
      val dialSize = (136 * sizeMult).dp
      val seconds = calendar.get(Calendar.SECOND)
      val sweep = (seconds / 60f) * 360f
      val accentColor =
        if (config.clockFillMode != ClockFillMode.SOLID && config.clockFillMode.colors.isNotEmpty()) {
          Color(config.clockFillMode.colors.first())
        } else {
          Color(0xFF56E0E0)
        }
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(dialSize),
      ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
          val strokeWidth = 5.dp.toPx() * scaleFactor
          val radius = size.minDimension / 2f - strokeWidth
          drawCircle(
            color = clockColor.copy(alpha = 0.2f),
            radius = radius,
            style = Stroke(width = strokeWidth),
          )
          drawArc(
            brush = Brush.sweepGradient(
              listOf(accentColor, clockColor, accentColor),
            ),
            startAngle = -90f,
            sweepAngle = sweep.coerceAtLeast(6f),
            useCenter = false,
            topLeft = Offset(strokeWidth, strokeWidth),
            size = Size(size.width - strokeWidth * 2, size.height - strokeWidth * 2),
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
          )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = formattedTime.substringBeforeLast(":").ifBlank { formattedTime },
            style = styledClock(fontSizeSp = 30 * sizeMult),
          )
          if (config.showSeconds) {
            Text(
              text = "${seconds.toString().padStart(2, '0')}s",
              fontFamily = fontFamily,
              fontWeight = FontWeight.SemiBold,
              fontSize = (11 * sizeMult).sp,
              color = accentColor,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AnalogClockDial(
  calendar: Calendar,
  clockColor: Color,
  accentColor: Color,
  showSeconds: Boolean,
  showCardinalMarkers: Boolean,
  modifier: Modifier = Modifier,
) {
  val hour = calendar.get(Calendar.HOUR)
  val minute = calendar.get(Calendar.MINUTE)
  val second = calendar.get(Calendar.SECOND)

  Canvas(modifier = modifier) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val radius = size.minDimension / 2f - 4.dp.toPx()

    drawCircle(
      color = clockColor.copy(alpha = 0.3f),
      radius = radius,
      style = Stroke(width = 2.dp.toPx()),
    )

    for (i in 0 until 12) {
      val angle = (i * 30.0 - 90.0) * PI / 180.0
      val isCardinal = i % 3 == 0
      val innerRatio = if (isCardinal && showCardinalMarkers) 0.78f else 0.87f
      val start = Offset(
        x = cx + (radius * innerRatio * cos(angle)).toFloat(),
        y = cy + (radius * innerRatio * sin(angle)).toFloat(),
      )
      val end = Offset(
        x = cx + (radius * 0.94f * cos(angle)).toFloat(),
        y = cy + (radius * 0.94f * sin(angle)).toFloat(),
      )
      drawLine(
        color = clockColor.copy(alpha = if (isCardinal) 0.95f else 0.45f),
        start = start,
        end = end,
        strokeWidth = if (isCardinal && showCardinalMarkers) 2.5.dp.toPx() else 1.2.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }

    val hourAngle = ((hour + minute / 60f) * 30.0 - 90.0) * PI / 180.0
    drawLine(
      color = clockColor,
      start = Offset(cx, cy),
      end = Offset(
        cx + (radius * 0.52f * cos(hourAngle)).toFloat(),
        cy + (radius * 0.52f * sin(hourAngle)).toFloat(),
      ),
      strokeWidth = 4.dp.toPx(),
      cap = StrokeCap.Round,
    )

    val minAngle = ((minute + second / 60f) * 6.0 - 90.0) * PI / 180.0
    drawLine(
      color = clockColor.copy(alpha = 0.92f),
      start = Offset(cx, cy),
      end = Offset(
        cx + (radius * 0.74f * cos(minAngle)).toFloat(),
        cy + (radius * 0.74f * sin(minAngle)).toFloat(),
      ),
      strokeWidth = 2.6.dp.toPx(),
      cap = StrokeCap.Round,
    )

    if (showSeconds) {
      val secAngle = (second * 6.0 - 90.0) * PI / 180.0
      drawLine(
        color = accentColor,
        start = Offset(cx, cy),
        end = Offset(
          cx + (radius * 0.82f * cos(secAngle)).toFloat(),
          cy + (radius * 0.82f * sin(secAngle)).toFloat(),
        ),
        strokeWidth = 1.5.dp.toPx(),
        cap = StrokeCap.Round,
      )
    }

    drawCircle(
      color = accentColor,
      radius = 4.dp.toPx(),
      center = Offset(cx, cy),
    )
  }
}

@Composable
private fun LockWidgetChip(
  icon: ImageVector,
  label: String,
  tint: Color,
  scaleFactor: Float,
) {
  Surface(
    color = tint.copy(alpha = 0.14f),
    shape = RoundedCornerShape(50),
    modifier = Modifier.border(
      width = 0.65.dp,
      color = tint.copy(alpha = 0.25f),
      shape = RoundedCornerShape(50),
    ),
  ) {
    Row(
      modifier = Modifier.padding(
        horizontal = (10 * scaleFactor).dp,
        vertical = (5 * scaleFactor).dp,
      ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy((4 * scaleFactor).dp),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size((13 * scaleFactor).dp),
      )
      Text(
        text = label,
        color = tint,
        fontWeight = FontWeight.Medium,
        fontSize = (11 * scaleFactor).sp,
      )
    }
  }
}

@Composable
private fun SampleNotifCard(
  title: String,
  subtitle: String,
  time: String,
  iconPackStyle: IconPackStyle,
  scaleFactor: Float,
) {
  Surface(
    color = Color(0x52121521),
    shape = RoundedCornerShape((16 * scaleFactor).dp),
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = 0.7.dp,
        color = Color.White.copy(alpha = 0.18f),
        shape = RoundedCornerShape((16 * scaleFactor).dp),
      ),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(
          horizontal = (12 * scaleFactor).dp,
          vertical = (8 * scaleFactor).dp,
        ),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = resolveNotificationGlyph(iconPackStyle),
        contentDescription = null,
        tint = Color.White.copy(alpha = 0.9f),
        modifier = Modifier.size((16 * scaleFactor).dp),
      )
      Spacer(modifier = Modifier.width((8 * scaleFactor).dp))
      Column(modifier = Modifier.weight(1f)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Text(
            text = title,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = (11.5 * scaleFactor).sp,
          )
          Text(
            text = time,
            color = Color.White.copy(alpha = 0.65f),
            fontSize = (10 * scaleFactor).sp,
          )
        }
        Text(
          text = subtitle,
          color = Color.White.copy(alpha = 0.8f),
          fontSize = (11 * scaleFactor).sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun ShortcutPillButton(
  action: ShortcutAction,
  isActive: Boolean,
  tint: Color,
  iconPackStyle: IconPackStyle,
  iconShape: LockIconShape,
  iconScale: Float,
  accentColor: Color,
  scaleFactor: Float,
  isFullscreen: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  if (action == ShortcutAction.NONE) {
    Spacer(modifier = Modifier.size((40 * scaleFactor).dp))
    return
  }

  val icon = resolveShortcutIcon(action, iconPackStyle)
  val packColors = iconPackColorsFor(
    pack = iconPackStyle,
    baseTint = tint,
    accentColor = accentColor,
    isActive = isActive,
  )
  val buttonShape = lockIconShapeFor(iconShape)
  val scaleMult = iconScale.coerceIn(0.75f, 1.35f)
  val visualWidth =
    if (iconShape == LockIconShape.PILL) (46 * scaleFactor * scaleMult)
    else (36 * scaleFactor * scaleMult)
  val visualHeight = (36 * scaleFactor * scaleMult)

  Surface(
    color = packColors.containerColor,
    shape = buttonShape,
    modifier = Modifier
      .testTag(testTag)
      .minimumInteractiveComponentSize()
      .drawBehind {
        if (packColors.hasNeonGlow) {
          drawCircle(
            color = accentColor.copy(alpha = 0.34f),
            radius = size.maxDimension * 0.65f,
          )
        }
      }
      .border(
        width = packColors.borderWidthDp.dp,
        color = packColors.borderColor,
        shape = buttonShape,
      )
      .then(
        if (isFullscreen) {
          Modifier.size(
            width = (if (iconShape == LockIconShape.PILL) 56f else 48f * scaleMult).coerceAtLeast(48f).dp,
            height = (48f * scaleMult).coerceAtLeast(48f).dp,
          )
        } else {
          Modifier.size(width = visualWidth.dp, height = visualHeight.dp)
        },
      )
      .clip(buttonShape)
      .clickable(onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
      Icon(
        imageVector = icon,
        contentDescription = action.label,
        tint = packColors.iconTint,
        modifier = Modifier.size((20 * scaleFactor * scaleMult).dp),
      )
    }
  }
}

fun shortcutIconFor(action: ShortcutAction): ImageVector =
  when (action) {
    ShortcutAction.FLASHLIGHT -> Icons.Rounded.FlashlightOn
    ShortcutAction.CAMERA -> Icons.Rounded.CameraAlt
    ShortcutAction.CALCULATOR -> Icons.Rounded.Calculate
    ShortcutAction.DND -> Icons.Rounded.DoNotDisturbOn
    ShortcutAction.WALLET -> Icons.Rounded.Wallet
    ShortcutAction.QR_SCAN -> Icons.Rounded.QrCodeScanner
    ShortcutAction.NONE -> Icons.Rounded.Lock
  }

@Composable
private fun Modifier.minimumInteractiveComponentSizeSafe(isFullscreen: Boolean): Modifier =
  if (isFullscreen) this.size(48.dp) else this.minimumInteractiveComponentSize()

private class CircleRevealShape(private val progress: Float) : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val maxR = hypot(size.width / 2f, size.height / 2f) * 1.15f
    val path = Path().apply {
      addOval(
        Rect(
          center = Offset(size.width / 2f, size.height * 0.56f),
          radius = (maxR * progress).coerceAtLeast(1f),
        ),
      )
    }
    return Outline.Generic(path)
  }
}

private class SplitRevealShape(private val progress: Float) : Shape {
  override fun createOutline(
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
  ): Outline {
    val halfW = (size.width / 2f) * progress.coerceIn(0.02f, 1f)
    val cx = size.width / 2f
    val path = Path().apply {
      addRect(
        Rect(
          left = cx - halfW,
          top = 0f,
          right = cx + halfW,
          bottom = size.height,
        ),
      )
    }
    return Outline.Generic(path)
  }
}
