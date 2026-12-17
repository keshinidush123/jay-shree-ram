package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.NowBarPlaybackStatus
import com.example.model.NowBarStyle
import com.example.model.NowBarTrack
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun LockScreenNowBar(
  track: NowBarTrack,
  status: NowBarPlaybackStatus,
  elapsedSec: Int,
  isExpanded: Boolean,
  style: NowBarStyle,
  scaleFactor: Float,
  isFullscreen: Boolean,
  onToggleExpand: () -> Unit,
  onContinueOrPause: () -> Unit,
  onStop: () -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onSeekFraction: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val isPlaying = status == NowBarPlaybackStatus.PLAYING
  val startAccent = Color(track.accentStartHex)
  val endAccent = Color(track.accentEndHex)

  val infinite = rememberInfiniteTransition(label = "now_bar_live")
  val wavePhase by infinite.animateFloat(
    initialValue = 0f,
    targetValue = (2.0 * PI).toFloat(),
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1500, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "wave_phase",
  )
  val glowPulse by infinite.animateFloat(
    initialValue = 0.55f,
    targetValue = 1.0f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "glow_pulse",
  )

  // Continuous smooth disc rotation when playing
  var vinylAngle by remember { mutableFloatStateOf(0f) }
  LaunchedEffect(isPlaying) {
    while (isPlaying) {
      delay(16L)
      vinylAngle = (vinylAngle + 1.4f) % 360f
    }
  }

  val activeLevel by animateFloatAsState(
    targetValue = if (isPlaying) 1f else 0.14f,
    animationSpec = spring(stiffness = Spring.StiffnessLow),
    label = "active_level",
  )

  val smoothScale by animateFloatAsState(
    targetValue = scaleFactor.coerceIn(0.50f, 1.50f),
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioNoBouncy,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "now_bar_scale",
  )

  val cornerDp by animateDpAsState(
    targetValue = if (isExpanded) (24 * smoothScale).dp else (50 * smoothScale).dp,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "corner_radius",
  )

  val containerColor by animateColorAsState(
    targetValue = when (style) {
      NowBarStyle.AURORA_GLOW -> Color(0xCC111728)
      NowBarStyle.FROSTED_GLASS -> Color(0x781A2236)
      NowBarStyle.AMOLED_DARK -> Color(0xF005070C)
      NowBarStyle.NEON_WAVE -> Color(0xDC0B1020)
    },
    label = "now_bar_bg",
  )

  val borderBrush = when (style) {
    NowBarStyle.AURORA_GLOW ->
      Brush.linearGradient(
        listOf(
          startAccent.copy(alpha = if (isPlaying) 0.78f * glowPulse else 0.35f),
          endAccent.copy(alpha = if (isPlaying) 0.72f * glowPulse else 0.30f),
        ),
      )
    NowBarStyle.FROSTED_GLASS ->
      Brush.linearGradient(
        listOf(
          Color.White.copy(alpha = 0.42f),
          Color.White.copy(alpha = 0.14f),
        ),
      )
    NowBarStyle.AMOLED_DARK ->
      Brush.linearGradient(
        listOf(
          startAccent.copy(alpha = 0.28f),
          Color.White.copy(alpha = 0.12f),
        ),
      )
    NowBarStyle.NEON_WAVE ->
      Brush.linearGradient(
        listOf(
          startAccent.copy(alpha = if (isPlaying) 0.95f else 0.45f),
          Color(0xFFFFD180).copy(alpha = if (isPlaying) 0.85f * glowPulse else 0.35f),
          endAccent.copy(alpha = if (isPlaying) 0.95f else 0.45f),
        ),
      )
  }

  val shape = RoundedCornerShape(cornerDp)
  val borderWidth =
    if (style == NowBarStyle.NEON_WAVE || (style == NowBarStyle.AURORA_GLOW && isExpanded)) {
      (1.5 * smoothScale).dp
    } else {
      (1.0 * smoothScale).dp
    }

  Surface(
    color = containerColor,
    shape = shape,
    tonalElevation = if (isExpanded) 8.dp else 2.dp,
    shadowElevation = if (isExpanded) 12.dp else 4.dp,
    modifier = modifier
      .testTag("now_bar_root")
      .animateContentSize(
        animationSpec = spring(
          dampingRatio = Spring.DampingRatioMediumBouncy,
          stiffness = Spring.StiffnessMediumLow,
        ),
      )
      .border(width = borderWidth, brush = borderBrush, shape = shape)
      .clip(shape)
      .clickable(onClick = onToggleExpand),
  ) {
    AnimatedContent(
      targetState = isExpanded,
      transitionSpec = {
        (fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)))
          .togetherWith(fadeOut(tween(150)) + scaleOut(targetScale = 0.96f))
          .using(SizeTransform(clip = false))
      },
      label = "now_bar_expand_morph",
    ) { expanded ->
      if (!expanded) {
        CompactNowBarContent(
          track = track,
          status = status,
          startAccent = startAccent,
          endAccent = endAccent,
          vinylAngle = vinylAngle,
          wavePhase = wavePhase,
          activeLevel = activeLevel,
          scaleFactor = smoothScale,
          isFullscreen = isFullscreen,
          onContinueOrPause = onContinueOrPause,
          onStop = onStop,
        )
      } else {
        ExpandedNowBarContent(
          track = track,
          status = status,
          elapsedSec = elapsedSec,
          startAccent = startAccent,
          endAccent = endAccent,
          vinylAngle = vinylAngle,
          wavePhase = wavePhase,
          activeLevel = activeLevel,
          scaleFactor = smoothScale,
          isFullscreen = isFullscreen,
          onCollapse = onToggleExpand,
          onContinueOrPause = onContinueOrPause,
          onStop = onStop,
          onPrevious = onPrevious,
          onNext = onNext,
          onSeekFraction = onSeekFraction,
        )
      }
    }
  }
}

@Composable
private fun CompactNowBarContent(
  track: NowBarTrack,
  status: NowBarPlaybackStatus,
  startAccent: Color,
  endAccent: Color,
  vinylAngle: Float,
  wavePhase: Float,
  activeLevel: Float,
  scaleFactor: Float,
  isFullscreen: Boolean,
  onContinueOrPause: () -> Unit,
  onStop: () -> Unit,
) {
  val isPlaying = status == NowBarPlaybackStatus.PLAYING
  Row(
    modifier = Modifier
      .testTag("now_bar_compact_pill")
      .padding(
        horizontal = (8 * scaleFactor).dp,
        vertical = (5 * scaleFactor).dp,
      ),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy((7 * scaleFactor).dp),
  ) {
    VinylDiscThumb(
      startAccent = startAccent,
      endAccent = endAccent,
      rotationDeg = vinylAngle,
      sizeDp = (26 * scaleFactor).coerceIn(16f, 44f),
    )

    Column(modifier = Modifier.weight(1f, fill = false)) {
      AnimatedContent(
        targetState = track.title,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "compact_track_title",
      ) { title ->
        Text(
          text = title,
          color = Color.White,
          fontWeight = FontWeight.SemiBold,
          fontSize = (11.5 * scaleFactor).sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Text(
        text = when (status) {
          NowBarPlaybackStatus.PLAYING -> "Playing • Tap to expand"
          NowBarPlaybackStatus.PAUSED -> "Paused • Tap Continue"
          NowBarPlaybackStatus.STOPPED -> "Stopped • Tap Continue"
        },
        color = startAccent.copy(alpha = 0.92f),
        fontSize = (9.5 * scaleFactor).sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }

    MiniSpectrumBars(
      phase = wavePhase,
      activeLevel = activeLevel,
      barCount = 4,
      startColor = startAccent,
      endColor = endAccent,
      modifier = Modifier
        .width((18 * scaleFactor).dp)
        .height((14 * scaleFactor).dp),
    )

    // Quick Continue / Pause icon button right on the Now Bar pill
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .testTag("now_bar_compact_continue_pause")
        .minimumInteractiveComponentSize()
        .size((28 * scaleFactor).coerceIn(20f, 44f).dp)
        .clip(CircleShape)
        .background(startAccent.copy(alpha = 0.22f))
        .clickable(onClick = onContinueOrPause),
    ) {
      Icon(
        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
        contentDescription = if (isPlaying) "Pause music" else "Continue music",
        tint = Color.White,
        modifier = Modifier.size((16 * scaleFactor).coerceIn(12f, 26f).dp),
      )
    }

    // Quick Stop button on compact Now Bar in fullscreen when playing or paused
    if (isFullscreen && status != NowBarPlaybackStatus.STOPPED) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .testTag("now_bar_compact_stop")
          .minimumInteractiveComponentSize()
          .size(34.dp)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.12f))
          .clickable(onClick = onStop),
      ) {
        Icon(
          imageVector = Icons.Rounded.Stop,
          contentDescription = "Stop music",
          tint = Color(0xFFFF8E72),
          modifier = Modifier.size(16.dp),
        )
      }
    }
  }
}

@Composable
private fun ExpandedNowBarContent(
  track: NowBarTrack,
  status: NowBarPlaybackStatus,
  elapsedSec: Int,
  startAccent: Color,
  endAccent: Color,
  vinylAngle: Float,
  wavePhase: Float,
  activeLevel: Float,
  scaleFactor: Float,
  isFullscreen: Boolean,
  onCollapse: () -> Unit,
  onContinueOrPause: () -> Unit,
  onStop: () -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onSeekFraction: (Float) -> Unit,
) {
  val isPlaying = status == NowBarPlaybackStatus.PLAYING
  val progressFrac = (elapsedSec.toFloat() / track.durationSec.coerceAtLeast(1)).coerceIn(0f, 1f)

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("now_bar_expanded_card")
      .padding(
        horizontal = (14 * scaleFactor).dp,
        vertical = (12 * scaleFactor).dp,
      ),
    verticalArrangement = Arrangement.spacedBy((10 * scaleFactor).dp),
  ) {
    // Top Header: Spinning Artwork + Title/Artist/Status + Collapse Arrow
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy((10 * scaleFactor).dp),
    ) {
      VinylDiscThumb(
        startAccent = startAccent,
        endAccent = endAccent,
        rotationDeg = vinylAngle,
        sizeDp = (46 * scaleFactor).coerceAtLeast(32f),
      )

      Column(modifier = Modifier.weight(1f)) {
        AnimatedContent(
          targetState = track,
          transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(160)) },
          label = "expanded_track_info",
        ) { current ->
          Column {
            Text(
              text = current.title,
              color = Color.White,
              fontWeight = FontWeight.Bold,
              fontSize = (14.5 * scaleFactor).sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = current.artist,
              color = Color.White.copy(alpha = 0.72f),
              fontSize = (11.5 * scaleFactor).sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
        Spacer(modifier = Modifier.height((3 * scaleFactor).dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy((5 * scaleFactor).dp),
        ) {
          Box(
            modifier = Modifier
              .size((6 * scaleFactor).dp)
              .clip(CircleShape)
              .background(
                when (status) {
                  NowBarPlaybackStatus.PLAYING -> Color(0xFF8FF5C5)
                  NowBarPlaybackStatus.PAUSED -> Color(0xFFFFD180)
                  NowBarPlaybackStatus.STOPPED -> Color(0xFFFF8E72)
                },
              ),
          )
          Text(
            text = when (status) {
              NowBarPlaybackStatus.PLAYING -> "NOW PLAYING"
              NowBarPlaybackStatus.PAUSED -> "PAUSED"
              NowBarPlaybackStatus.STOPPED -> "STOPPED"
            },
            color = startAccent,
            fontWeight = FontWeight.Bold,
            fontSize = (9.5 * scaleFactor).sp,
            letterSpacing = 1.sp,
            maxLines = 1,
          )
        }
      }

      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .testTag("now_bar_collapse_btn")
          .minimumInteractiveComponentSize()
          .size((36 * scaleFactor).coerceAtLeast(28f).dp)
          .clip(CircleShape)
          .background(Color.White.copy(alpha = 0.10f))
          .clickable(onClick = onCollapse),
      ) {
        Icon(
          imageVector = Icons.Rounded.KeyboardArrowDown,
          contentDescription = "Minimize Now Bar",
          tint = Color.White,
          modifier = Modifier.size((20 * scaleFactor).dp),
        )
      }
    }

    // Track Skip Controls + Animated Spectrum Equalizer
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy((6 * scaleFactor).dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .testTag("now_bar_prev_btn")
          .minimumInteractiveComponentSize()
          .size((34 * scaleFactor).coerceAtLeast(26f).dp)
          .clip(CircleShape)
          .clickable(onClick = onPrevious),
      ) {
        Icon(
          imageVector = Icons.Rounded.SkipPrevious,
          contentDescription = "Previous track",
          tint = Color.White,
          modifier = Modifier.size((20 * scaleFactor).dp),
        )
      }

      MiniSpectrumBars(
        phase = wavePhase,
        activeLevel = activeLevel,
        barCount = if (isFullscreen) 18 else 12,
        startColor = startAccent,
        endColor = endAccent,
        modifier = Modifier
          .weight(1f)
          .height((20 * scaleFactor).dp),
      )

      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .testTag("now_bar_next_btn")
          .minimumInteractiveComponentSize()
          .size((34 * scaleFactor).coerceAtLeast(26f).dp)
          .clip(CircleShape)
          .clickable(onClick = onNext),
      ) {
        Icon(
          imageVector = Icons.Rounded.SkipNext,
          contentDescription = "Next track",
          tint = Color.White,
          modifier = Modifier.size((20 * scaleFactor).dp),
        )
      }
    }

    // Interactive Seek Progress Bar + Time Readout
    Column(verticalArrangement = Arrangement.spacedBy((4 * scaleFactor).dp)) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height((14 * scaleFactor).dp)
          .pointerInput(track.id) {
            detectTapGestures { offset ->
              val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
              onSeekFraction(frac)
            }
          },
        contentAlignment = Alignment.Center,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height((4.5 * scaleFactor).dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.16f)),
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth(progressFrac.coerceAtLeast(0.02f))
              .height((4.5 * scaleFactor).dp)
              .clip(RoundedCornerShape(50))
              .background(Brush.horizontalGradient(listOf(startAccent, endAccent))),
          )
        }
      }
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = formatTrackTime(elapsedSec),
          color = Color.White.copy(alpha = 0.7f),
          fontSize = (10 * scaleFactor).sp,
        )
        Text(
          text = formatTrackTime(track.durationSec),
          color = Color.White.copy(alpha = 0.7f),
          fontSize = (10 * scaleFactor).sp,
        )
      }
    }

    // Primary Media Action Pills: Continue / Pause & Stop
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy((8 * scaleFactor).dp),
    ) {
      // Continue / Pause Primary Pill
      Surface(
        color = Color.Transparent,
        shape = RoundedCornerShape(50),
        modifier = Modifier
          .weight(1.15f)
          .testTag("now_bar_continue_pause_btn")
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(50))
          .background(Brush.horizontalGradient(listOf(startAccent, endAccent)))
          .clickable(onClick = onContinueOrPause),
      ) {
        Row(
          modifier = Modifier.padding(
            horizontal = (10 * scaleFactor).dp,
            vertical = (8 * scaleFactor).dp,
          ),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = if (isPlaying) "Pause" else "Continue",
            tint = Color(0xFF0C101C),
            modifier = Modifier.size((17 * scaleFactor).dp),
          )
          Spacer(modifier = Modifier.width((4 * scaleFactor).dp))
          Text(
            text = if (isPlaying) "Pause" else "Continue",
            color = Color(0xFF0C101C),
            fontWeight = FontWeight.Bold,
            fontSize = (11.5 * scaleFactor).sp,
            maxLines = 1,
          )
        }
      }

      // Stop Pill Button
      Surface(
        color = Color(0xFFFF8E72).copy(
          alpha = if (status == NowBarPlaybackStatus.STOPPED) 0.14f else 0.24f,
        ),
        shape = RoundedCornerShape(50),
        modifier = Modifier
          .weight(0.85f)
          .testTag("now_bar_stop_btn")
          .minimumInteractiveComponentSize()
          .border(
            width = 1.dp,
            color = Color(0xFFFF8E72).copy(alpha = 0.65f),
            shape = RoundedCornerShape(50),
          )
          .clip(RoundedCornerShape(50))
          .clickable(onClick = onStop),
      ) {
        Row(
          modifier = Modifier.padding(
            horizontal = (10 * scaleFactor).dp,
            vertical = (8 * scaleFactor).dp,
          ),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Center,
        ) {
          Icon(
            imageVector = Icons.Rounded.Stop,
            contentDescription = "Stop",
            tint = Color(0xFFFF8E72),
            modifier = Modifier.size((16 * scaleFactor).dp),
          )
          Spacer(modifier = Modifier.width((3 * scaleFactor).dp))
          Text(
            text = "Stop",
            color = Color(0xFFFFB29D),
            fontWeight = FontWeight.Bold,
            fontSize = (11.5 * scaleFactor).sp,
            maxLines = 1,
          )
        }
      }
    }
  }
}

@Composable
private fun VinylDiscThumb(
  startAccent: Color,
  endAccent: Color,
  rotationDeg: Float,
  sizeDp: Float,
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .size(sizeDp.dp)
      .graphicsLayer { rotationZ = rotationDeg }
      .clip(CircleShape)
      .background(Brush.sweepGradient(listOf(startAccent, endAccent, Color(0xFF15192B), startAccent)))
      .border(1.dp, Color.White.copy(alpha = 0.38f), CircleShape),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size((sizeDp * 0.44f).dp)
        .clip(CircleShape)
        .background(Color(0xFF0E1322)),
    ) {
      Icon(
        imageVector = Icons.Rounded.MusicNote,
        contentDescription = null,
        tint = Color.White,
        modifier = Modifier.size((sizeDp * 0.28f).dp),
      )
    }
  }
}

@Composable
private fun MiniSpectrumBars(
  phase: Float,
  activeLevel: Float,
  barCount: Int,
  startColor: Color,
  endColor: Color,
  modifier: Modifier = Modifier,
) {
  Canvas(modifier = modifier) {
    val gap = size.width / (barCount * 2f)
    val barW = (size.width - gap * (barCount - 1)) / barCount.coerceAtLeast(1)
    for (i in 0 until barCount) {
      val wave = ((sin(phase + i * 0.85) + 1.0) * 0.5).toFloat()
      val frac = (0.18f + 0.82f * wave) * activeLevel + 0.14f * (1f - activeLevel)
      val barH = (size.height * frac).coerceAtLeast(3.dp.toPx())
      val left = i * (barW + gap)
      val top = (size.height - barH) / 2f
      drawRoundRect(
        brush = Brush.verticalGradient(listOf(startColor, endColor)),
        topLeft = Offset(left, top),
        size = Size(barW.coerceAtLeast(2f), barH),
        cornerRadius = CornerRadius(barW / 2f, barW / 2f),
      )
    }
  }
}

private fun formatTrackTime(seconds: Int): String {
  val clamped = seconds.coerceAtLeast(0)
  val mins = clamped / 60
  val secs = clamped % 60
  return String.format(Locale.US, "%02d:%02d", mins, secs)
}
