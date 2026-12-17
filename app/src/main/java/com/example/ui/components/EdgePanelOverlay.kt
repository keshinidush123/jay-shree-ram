package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EdgeHandleShape
import com.example.model.EdgePanelPreset
import com.example.model.EdgePanelStyle
import com.example.model.EdgeSide
import com.example.model.EdgeTriggerMode
import com.example.model.LockCraftCatalog
import com.example.model.LockScreenConfig
import com.example.model.SmartSelectShape
import kotlin.math.roundToInt

@Immutable
data class EdgePanelStudioActions(
  val onToggleEnabled: (Boolean) -> Unit,
  val onApplyPreset: (EdgePanelPreset) -> Unit,
  val onRandomize: () -> Unit,
  val onSelectSide: (EdgeSide) -> Unit,
  val onSelectStyle: (EdgePanelStyle) -> Unit,
  val onSelectHandleShape: (EdgeHandleShape) -> Unit,
  val onSelectTriggerMode: (EdgeTriggerMode) -> Unit,
  val onSelectSmartSelectShape: (SmartSelectShape) -> Unit,
  val onUpdateHandlePosY: (Float) -> Unit,
  val onUpdateHandleWidth: (Float) -> Unit,
  val onUpdateHandleHeight: (Float) -> Unit,
  val onUpdateHandleOpacity: (Float) -> Unit,
  val onUpdatePanelWidth: (Float) -> Unit,
  val onUpdatePanelCornerRadius: (Float) -> Unit,
  val onUpdatePanelOpacity: (Float) -> Unit,
  val onSelectPrimaryColor: (Long) -> Unit,
  val onSelectSecondaryColor: (Long) -> Unit,
  val onToggleShowLabels: (Boolean) -> Unit,
  val onToggleShowSmartSelect: (Boolean) -> Unit,
  val onToggleShowOcrCopy: (Boolean) -> Unit,
  val onToggleShowScreenshotPick: (Boolean) -> Unit,
  val onToggleShowQuickTools: (Boolean) -> Unit,
  val onResetGeometry: () -> Unit,
  val onPinEdgePanelToHome: () -> Unit,
  val onSyncEdgePanel: () -> Unit,
  val onOpenSmartSelect: () -> Unit,
  val onOpenOcrCopy: () -> Unit,
  val onPickScreenshot: () -> Unit,
)

@Composable
fun EdgeFloatingHandleAndDrawer(
  config: LockScreenConfig,
  isDrawerOpen: Boolean,
  lastExtractedText: String,
  onSetDrawerOpen: (Boolean) -> Unit,
  onOpenSmartSelect: () -> Unit,
  onOpenOcrCopy: () -> Unit,
  onPickScreenshot: () -> Unit,
  onCopyLastText: (String) -> Unit,
  onAddLastTextToLock: (String) -> Unit,
  onOpenEdgeStudio: () -> Unit,
  onPinToHome: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (!config.edgePanelEnabled) return

  BackHandler(enabled = isDrawerOpen) {
    onSetDrawerOpen(false)
  }

  val clipboardManager = LocalClipboardManager.current
  val primaryColor = Color(config.edgePrimaryColorHex)
  val secondaryColor = Color(config.edgeSecondaryColorHex)
  val isRight = config.edgeSide == EdgeSide.RIGHT
  val density = LocalDensity.current

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val containerH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
    val handleHeightPx = with(density) { config.edgeHandleHeightDp.dp.toPx() }
    val touchTargetMinPx = with(density) { 48.dp.toPx() }
    val visualZoneH = maxOf(handleHeightPx, touchTargetMinPx)
    val maxTopPx = (containerH - visualZoneH - with(density) { 24.dp.toPx() }).coerceAtLeast(0f)
    val minTopPx = with(density) { 64.dp.toPx() }.coerceAtMost(maxTopPx)
    val targetTopPx = (minTopPx + (maxTopPx - minTopPx) * config.edgeHandlePosY.coerceIn(0f, 1f)).roundToInt()

    // Scrim when Edge Drawer is open
    AnimatedVisibility(
      visible = isDrawerOpen,
      enter = fadeIn(),
      exit = fadeOut(),
      modifier = Modifier.fillMaxSize(),
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.34f))
          .clickable { onSetDrawerOpen(false) },
      )
    }

    // Floating Edge Handle on screen border
    if (!isDrawerOpen) {
      val allowTap = config.edgeTriggerMode != EdgeTriggerMode.SWIPE_ONLY
      val allowSwipe = config.edgeTriggerMode != EdgeTriggerMode.TAP_ONLY

      Box(
        contentAlignment = if (isRight) Alignment.CenterEnd else Alignment.CenterStart,
        modifier = Modifier
          .align(if (isRight) Alignment.TopEnd else Alignment.TopStart)
          .offset { IntOffset(0, targetTopPx) }
          .minimumInteractiveComponentSize()
          .width(maxOf(48.dp, (config.edgeHandleWidthDp + 18f).dp))
          .height(maxOf(48.dp, config.edgeHandleHeightDp.dp))
          .testTag("edge_floating_handle")
          .pointerInput(config.edgeSide, config.edgeTriggerMode) {
            if (allowSwipe) {
              var accumulatedX = 0f
              detectHorizontalDragGestures(
                onDragStart = { accumulatedX = 0f },
                onHorizontalDrag = { change, dragAmount ->
                  change.consume()
                  accumulatedX += dragAmount
                  val opened = if (isRight) accumulatedX < -28f else accumulatedX > 28f
                  if (opened) {
                    onSetDrawerOpen(true)
                    accumulatedX = 0f
                  }
                },
              )
            }
          }
          .then(
            if (allowTap) {
              Modifier.clickable { onSetDrawerOpen(true) }
            } else {
              Modifier
            },
          ),
      ) {
        EdgeHandleVisual(
          shape = config.edgeHandleShape,
          isRightSide = isRight,
          widthDp = config.edgeHandleWidthDp,
          heightDp = config.edgeHandleHeightDp,
          opacity = config.edgeHandleOpacity,
          primaryColor = primaryColor,
          secondaryColor = secondaryColor,
        )
      }
    }

    // Slide-Out Edge Panel Drawer
    AnimatedVisibility(
      visible = isDrawerOpen,
      enter = slideInHorizontally(initialOffsetX = { if (isRight) it else -it }) + fadeIn(),
      exit = slideOutHorizontally(targetOffsetX = { if (isRight) it else -it }) + fadeOut(),
      modifier = Modifier
        .align(if (isRight) Alignment.CenterEnd else Alignment.CenterStart)
        .padding(
          start = if (isRight) 0.dp else 10.dp,
          end = if (isRight) 10.dp else 0.dp,
          top = 64.dp,
          bottom = 28.dp,
        ),
    ) {
      EdgePanelDrawerSurface(
        config = config,
        lastExtractedText = lastExtractedText,
        onClose = { onSetDrawerOpen(false) },
        onOpenSmartSelect = {
          onSetDrawerOpen(false)
          onOpenSmartSelect()
        },
        onOpenOcrCopy = {
          onSetDrawerOpen(false)
          onOpenOcrCopy()
        },
        onPickScreenshot = {
          onSetDrawerOpen(false)
          onPickScreenshot()
        },
        onCopyLastText = {
          if (lastExtractedText.isNotBlank()) {
            clipboardManager.setText(AnnotatedString(lastExtractedText))
            onCopyLastText(lastExtractedText)
          }
        },
        onAddLastTextToLock = {
          if (lastExtractedText.isNotBlank()) {
            onSetDrawerOpen(false)
            onAddLastTextToLock(lastExtractedText)
          }
        },
        onOpenEdgeStudio = {
          onSetDrawerOpen(false)
          onOpenEdgeStudio()
        },
        onPinToHome = {
          onSetDrawerOpen(false)
          onPinToHome()
        },
      )
    }
  }
}

@Composable
private fun EdgeHandleVisual(
  shape: EdgeHandleShape,
  isRightSide: Boolean,
  widthDp: Float,
  heightDp: Float,
  opacity: Float,
  primaryColor: Color,
  secondaryColor: Color,
) {
  val clampedW = widthDp.coerceIn(4f, 18f).dp
  val clampedH = heightDp.coerceIn(44f, 160f).dp
  val brush = Brush.verticalGradient(listOf(primaryColor, secondaryColor))

  Canvas(
    modifier = Modifier
      .width(clampedW)
      .height(clampedH)
      .alpha(opacity.coerceIn(0.25f, 1.0f)),
  ) {
    when (shape) {
      EdgeHandleShape.PILL_BAR -> {
        val barW = size.width * 0.72f
        val left = if (isRightSide) size.width - barW else 0f
        drawRoundRect(
          brush = brush,
          topLeft = Offset(left, 0f),
          size = Size(barW, size.height),
          cornerRadius = CornerRadius(barW / 2f, barW / 2f),
        )
      }
      EdgeHandleShape.CURVED_TAB -> {
        val path = Path().apply {
          if (isRightSide) {
            moveTo(size.width, 0f)
            cubicTo(0f, size.height * 0.14f, 0f, size.height * 0.86f, size.width, size.height)
            close()
          } else {
            moveTo(0f, 0f)
            cubicTo(size.width, size.height * 0.14f, size.width, size.height * 0.86f, 0f, size.height)
            close()
          }
        }
        drawPath(path, brush = brush)
      }
      EdgeHandleShape.GLOW_LINE -> {
        val x = if (isRightSide) size.width - 2.5.dp.toPx() else 2.5.dp.toPx()
        drawLine(
          brush = brush,
          start = Offset(x, 4.dp.toPx()),
          end = Offset(x, size.height - 4.dp.toPx()),
          strokeWidth = (size.width * 0.85f).coerceAtLeast(3.dp.toPx()),
          alpha = 0.38f,
          cap = StrokeCap.Round,
        )
        drawLine(
          color = Color.White,
          start = Offset(x, 6.dp.toPx()),
          end = Offset(x, size.height - 6.dp.toPx()),
          strokeWidth = 2.dp.toPx(),
          cap = StrokeCap.Round,
        )
      }
      EdgeHandleShape.DOT_CAPSULE -> {
        val cx = size.width / 2f
        val count = 5
        val step = size.height / (count + 1)
        val dotR = (size.width * 0.32f).coerceIn(2f, 4.5f.dp.toPx())
        for (i in 1..count) {
          val c = if (i % 2 == 1) primaryColor else secondaryColor
          drawCircle(color = c, radius = dotR, center = Offset(cx, step * i))
        }
      }
      EdgeHandleShape.NOTCH_WING -> {
        val path = Path().apply {
          if (isRightSide) {
            moveTo(size.width, 0f)
            lineTo(size.width * 0.15f, size.height * 0.18f)
            lineTo(size.width * 0.15f, size.height * 0.82f)
            lineTo(size.width, size.height)
            close()
          } else {
            moveTo(0f, 0f)
            lineTo(size.width * 0.85f, size.height * 0.18f)
            lineTo(size.width * 0.85f, size.height * 0.82f)
            lineTo(0f, size.height)
            close()
          }
        }
        drawPath(path, brush = brush)
      }
    }
  }
}

@Composable
private fun EdgePanelDrawerSurface(
  config: LockScreenConfig,
  lastExtractedText: String,
  onClose: () -> Unit,
  onOpenSmartSelect: () -> Unit,
  onOpenOcrCopy: () -> Unit,
  onPickScreenshot: () -> Unit,
  onCopyLastText: () -> Unit,
  onAddLastTextToLock: () -> Unit,
  onOpenEdgeStudio: () -> Unit,
  onPinToHome: () -> Unit,
) {
  val primaryColor = Color(config.edgePrimaryColorHex)
  val secondaryColor = Color(config.edgeSecondaryColorHex)
  val alpha = config.edgePanelOpacity.coerceIn(0.45f, 1.0f)
  val corner = RoundedCornerShape(config.edgePanelCornerRadiusDp.coerceIn(10f, 36f).dp)
  val panelWidth = config.edgePanelWidthDp.coerceIn(104f, 220f).dp
  val isLight = config.edgePanelStyle == EdgePanelStyle.SOFT_PASTEL
  val contentColor = if (isLight) Color(0xFF151E28) else Color(0xFFF3F6FD)

  val backgroundBrush = when (config.edgePanelStyle) {
    EdgePanelStyle.FROSTED_GLASS -> Brush.verticalGradient(
      listOf(Color(0xFF1C243B).copy(alpha = alpha), Color(0xFF101626).copy(alpha = alpha)),
    )
    EdgePanelStyle.AURORA_NEON -> Brush.verticalGradient(
      listOf(
        Color(0xFF10172B).copy(alpha = alpha),
        primaryColor.copy(alpha = alpha * 0.22f),
        Color(0xFF111528).copy(alpha = alpha),
      ),
    )
    EdgePanelStyle.AMOLED_DARK -> Brush.verticalGradient(
      listOf(Color(0xFF04060A).copy(alpha = alpha), Color(0xFF090D14).copy(alpha = alpha)),
    )
    EdgePanelStyle.LIQUID_CHROME -> Brush.verticalGradient(
      listOf(
        Color(0xFF2B344D).copy(alpha = alpha),
        Color(0xFF171C2B).copy(alpha = alpha),
        Color(0xFF242D42).copy(alpha = alpha),
      ),
    )
    EdgePanelStyle.SOFT_PASTEL -> Brush.verticalGradient(
      listOf(Color(0xFFF5F8FF).copy(alpha = alpha), Color(0xFFE5EEFC).copy(alpha = alpha)),
    )
    EdgePanelStyle.CYBER_GRID -> Brush.verticalGradient(
      listOf(Color(0xFF070D19).copy(alpha = alpha), Color(0xFF0B162B).copy(alpha = alpha)),
    )
  }

  Surface(
    color = Color.Transparent,
    shape = corner,
    border = BorderStroke(
      width = 1.25.dp,
      brush = Brush.linearGradient(
        listOf(primaryColor.copy(alpha = 0.72f), secondaryColor.copy(alpha = 0.52f)),
      ),
    ),
    shadowElevation = 14.dp,
    modifier = Modifier
      .width(panelWidth)
      .clip(corner)
      .background(backgroundBrush)
      .testTag("edge_panel_drawer"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 10.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "EDGE PANEL",
          style = MaterialTheme.typography.labelSmall,
          color = primaryColor,
          fontWeight = FontWeight.Bold,
          letterSpacing = 0.8.sp,
          modifier = Modifier.padding(start = 4.dp),
        )
        IconButton(
          onClick = onClose,
          modifier = Modifier.testTag("edge_drawer_close_button"),
        ) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Close Edge Panel",
            tint = contentColor.copy(alpha = 0.8f),
            modifier = Modifier.size(18.dp),
          )
        }
      }

      if (config.edgeShowSmartSelect) {
        EdgeDrawerTile(
          icon = Icons.Rounded.CropFree,
          label = "Smart Select",
          showLabel = config.edgeShowLabels,
          tint = primaryColor,
          contentColor = contentColor,
          isLight = isLight,
          testTag = "edge_smart_select_tile",
          onClick = onOpenSmartSelect,
        )
      }

      if (config.edgeShowOcrCopy) {
        EdgeDrawerTile(
          icon = Icons.Rounded.TextFields,
          label = "Extract Text",
          showLabel = config.edgeShowLabels,
          tint = secondaryColor,
          contentColor = contentColor,
          isLight = isLight,
          testTag = "edge_ocr_copy_tile",
          onClick = onOpenOcrCopy,
        )
      }

      if (config.edgeShowScreenshotPick) {
        EdgeDrawerTile(
          icon = Icons.Rounded.PhotoLibrary,
          label = "Pick Screen",
          showLabel = config.edgeShowLabels,
          tint = Color(0xFF8FF5C5),
          contentColor = contentColor,
          isLight = isLight,
          testTag = "edge_pick_screenshot_tile",
          onClick = onPickScreenshot,
        )
      }

      if (config.edgeShowQuickTools) {
        if (lastExtractedText.isNotBlank()) {
          EdgeDrawerTile(
            icon = Icons.Rounded.ContentCopy,
            label = "Copy Last",
            showLabel = config.edgeShowLabels,
            tint = Color(0xFFFFD180),
            contentColor = contentColor,
            isLight = isLight,
            testTag = "edge_copy_last_tile",
            onClick = onCopyLastText,
          )
          EdgeDrawerTile(
            icon = Icons.Rounded.Add,
            label = "To Lock",
            showLabel = config.edgeShowLabels,
            tint = Color(0xFFFF8E72),
            contentColor = contentColor,
            isLight = isLight,
            testTag = "edge_add_to_lock_tile",
            onClick = onAddLastTextToLock,
          )
        }
        EdgeDrawerTile(
          icon = Icons.Rounded.AddToHomeScreen,
          label = "Pin Home",
          showLabel = config.edgeShowLabels,
          tint = primaryColor,
          contentColor = contentColor,
          isLight = isLight,
          testTag = "edge_pin_home_tile",
          onClick = onPinToHome,
        )
      }

      EdgeDrawerTile(
        icon = Icons.Rounded.Tune,
        label = "Customize",
        showLabel = config.edgeShowLabels,
        tint = contentColor,
        contentColor = contentColor,
        isLight = isLight,
        testTag = "edge_customize_tile",
        onClick = onOpenEdgeStudio,
      )
    }
  }
}

@Composable
private fun EdgeDrawerTile(
  icon: ImageVector,
  label: String,
  showLabel: Boolean,
  tint: Color,
  contentColor: Color,
  isLight: Boolean,
  testTag: String,
  onClick: () -> Unit,
) {
  Surface(
    color = if (isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.07f),
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(0.9.dp, tint.copy(alpha = 0.32f)),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 8.dp, vertical = 9.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Surface(
        color = tint.copy(alpha = 0.18f),
        shape = CircleShape,
        modifier = Modifier.size(34.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp),
          )
        }
      }
      if (showLabel) {
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = contentColor,
          fontWeight = FontWeight.Medium,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          textAlign = TextAlign.Center,
        )
      }
    }
  }
}

@Composable
fun EdgePanelStudioSection(
  config: LockScreenConfig,
  lastExtractedText: String,
  actions: EdgePanelStudioActions,
) {
  val primaryColor = Color(config.edgePrimaryColorHex)
  val secondaryColor = Color(config.edgeSecondaryColorHex)

  Column(
    modifier = Modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Live Edge Panel & Handle Preview Card
    Surface(
      shape = RoundedCornerShape(22.dp),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(176.dp)
          .background(
            Brush.linearGradient(
              listOf(Color(0xFF0B1120), Color(0xFF17223B), Color(0xFF0F182D)),
            ),
          )
          .padding(14.dp),
      ) {
        Column(
          modifier = Modifier
            .align(
              if (config.edgeSide == EdgeSide.RIGHT) Alignment.CenterStart else Alignment.CenterEnd,
            )
            .fillMaxWidth(0.56f),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Text(
            text = "EDGE STUDIO",
            style = MaterialTheme.typography.labelSmall,
            color = primaryColor,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${config.edgePanelStyle.label} • ${config.edgeSide.label}",
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text = "Handle: ${config.edgeHandleShape.label} • Reticle: ${config.edgeSmartSelectShape.label}",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.72f),
          )
          if (lastExtractedText.isNotBlank()) {
            Text(
              text = "Last OCR: ${lastExtractedText.take(44)}",
              style = MaterialTheme.typography.labelSmall,
              color = secondaryColor,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Mini Edge Drawer Preview
        Surface(
          color = Color(0xFF11182A).copy(alpha = config.edgePanelOpacity.coerceIn(0.45f, 1f)),
          shape = RoundedCornerShape(config.edgePanelCornerRadiusDp.coerceIn(10f, 32f).dp * 0.7f),
          border = BorderStroke(
            1.2.dp,
            Brush.linearGradient(listOf(primaryColor, secondaryColor)),
          ),
          modifier = Modifier
            .align(
              if (config.edgeSide == EdgeSide.RIGHT) Alignment.CenterEnd else Alignment.CenterStart,
            )
            .padding(
              end = if (config.edgeSide == EdgeSide.RIGHT) 14.dp else 0.dp,
              start = if (config.edgeSide == EdgeSide.LEFT) 14.dp else 0.dp,
            )
            .width(92.dp)
            .fillMaxHeight(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxSize()
              .padding(vertical = 10.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            listOf(
              Icons.Rounded.CropFree to "Smart",
              Icons.Rounded.TextFields to "Text",
              Icons.Rounded.PhotoLibrary to "Screen",
            ).forEach { (ico, lbl) ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Icon(ico, contentDescription = null, tint = primaryColor, modifier = Modifier.size(14.dp))
                if (config.edgeShowLabels) {
                  Text(lbl, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                }
              }
            }
          }
        }

        // Mini Handle on Preview Edge
        Box(
          modifier = Modifier
            .align(if (config.edgeSide == EdgeSide.RIGHT) Alignment.CenterEnd else Alignment.CenterStart),
        ) {
          EdgeHandleVisual(
            shape = config.edgeHandleShape,
            isRightSide = config.edgeSide == EdgeSide.RIGHT,
            widthDp = config.edgeHandleWidthDp,
            heightDp = config.edgeHandleHeightDp * 0.65f,
            opacity = config.edgeHandleOpacity,
            primaryColor = primaryColor,
            secondaryColor = secondaryColor,
          )
        }
      }
    }

    // Primary AI Smart Select + Home Pin Actions
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Button(
        onClick = actions.onOpenSmartSelect,
        modifier = Modifier
          .weight(1.25f)
          .testTag("studio_launch_smart_select_button"),
      ) {
        Icon(Icons.Rounded.CropFree, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Smart Select", maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      OutlinedButton(
        onClick = actions.onOpenOcrCopy,
        modifier = Modifier
          .weight(1f)
          .testTag("studio_launch_ocr_button"),
      ) {
        Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(5.dp))
        Text("Extract Text", maxLines = 1)
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Button(
        onClick = actions.onPinEdgePanelToHome,
        modifier = Modifier
          .weight(1.3f)
          .testTag("pin_edge_panel_home_button"),
      ) {
        Icon(Icons.Rounded.AddToHomeScreen, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text("Pin Edge to Home", maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      OutlinedButton(
        onClick = actions.onSyncEdgePanel,
        modifier = Modifier.weight(0.95f),
      ) {
        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Sync", maxLines = 1)
      }
      OutlinedButton(
        onClick = actions.onRandomize,
        modifier = Modifier.weight(0.9f),
      ) {
        Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Mix", maxLines = 1)
      }
    }

    EdgeToggleCard(
      title = "Enable Floating Edge Handle",
      subtitle = "Show interactive Edge Handle for Smart Select & Screenshot",
      checked = config.edgePanelEnabled,
      onCheckedChange = actions.onToggleEnabled,
      testTag = "toggle_edge_panel_enabled",
    )

    // Presets
    EdgeStudioHeading("Edge Panel Presets")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(LockCraftCatalog.edgePanelPresets, key = { it.id }) { preset ->
        val selected = config.edgePanelStyle == preset.style &&
          config.edgeHandleShape == preset.handleShape &&
          config.edgePrimaryColorHex == preset.primaryColorHex
        FilterChip(
          selected = selected,
          onClick = { actions.onApplyPreset(preset) },
          label = { Text(preset.label) },
        )
      }
    }

    // Side & Trigger Mode
    EdgeStudioHeading("Screen Edge Side")
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      EdgeSide.entries.forEach { side ->
        FilterChip(
          selected = config.edgeSide == side,
          onClick = { actions.onSelectSide(side) },
          label = { Text(side.label) },
          modifier = Modifier.weight(1f),
        )
      }
    }

    EdgeStudioHeading("Open Gesture")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(EdgeTriggerMode.entries, key = { it.name }) { mode ->
        FilterChip(
          selected = config.edgeTriggerMode == mode,
          onClick = { actions.onSelectTriggerMode(mode) },
          label = { Text(mode.label) },
        )
      }
    }

    // Panel Surface Style
    EdgeStudioHeading("Edge Panel Surface Style")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(EdgePanelStyle.entries, key = { it.name }) { style ->
        FilterChip(
          selected = config.edgePanelStyle == style,
          onClick = { actions.onSelectStyle(style) },
          label = { Text(style.label) },
        )
      }
    }

    // Handle Shape with visual previews
    EdgeStudioHeading("Edge Handle Shape")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(EdgeHandleShape.entries, key = { it.name }) { shape ->
        val selected = config.edgeHandleShape == shape
        Surface(
          color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(14.dp),
          border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable { actions.onSelectHandleShape(shape) },
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            EdgeHandleVisual(
              shape = shape,
              isRightSide = config.edgeSide == EdgeSide.RIGHT,
              widthDp = 12f,
              heightDp = 34f,
              opacity = 1f,
              primaryColor = primaryColor,
              secondaryColor = secondaryColor,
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

    // Smart Select Reticle Shape
    EdgeStudioHeading("Smart Select Frame Shape")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(SmartSelectShape.entries, key = { it.name }) { reticle ->
        val selected = config.edgeSmartSelectShape == reticle
        Surface(
          color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(14.dp),
          border = if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable { actions.onSelectSmartSelectShape(reticle) },
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Canvas(modifier = Modifier.size(34.dp, 24.dp)) {
              val brush = Brush.linearGradient(listOf(primaryColor, secondaryColor))
              when (reticle) {
                SmartSelectShape.CORNER_BRACKETS -> {
                  val c = 8.dp.toPx()
                  val p = Path().apply {
                    moveTo(0f, c); lineTo(0f, 0f); lineTo(c, 0f)
                    moveTo(size.width - c, 0f); lineTo(size.width, 0f); lineTo(size.width, c)
                    moveTo(0f, size.height - c); lineTo(0f, size.height); lineTo(c, size.height)
                    moveTo(size.width - c, size.height); lineTo(size.width, size.height); lineTo(size.width, size.height - c)
                  }
                  drawPath(p, brush = brush, style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))
                }
                SmartSelectShape.ROUNDED_BOX -> {
                  drawRoundRect(
                    brush = brush,
                    cornerRadius = CornerRadius(7.dp.toPx()),
                    style = Stroke(2.2.dp.toPx()),
                  )
                }
                SmartSelectShape.AURORA_GLOW -> {
                  drawRoundRect(
                    brush = brush,
                    cornerRadius = CornerRadius(7.dp.toPx()),
                    alpha = 0.4f,
                    style = Stroke(5.dp.toPx()),
                  )
                  drawRoundRect(
                    brush = brush,
                    cornerRadius = CornerRadius(7.dp.toPx()),
                    style = Stroke(2.dp.toPx()),
                  )
                }
                SmartSelectShape.CYBER_RETICLE -> {
                  drawRect(
                    brush = brush,
                    style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))),
                  )
                }
              }
            }
            Text(
              text = reticle.label,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
          }
        }
      }
    }

    // Color Swatches
    EdgeStudioHeading("Primary Accent Color")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      items(LockCraftCatalog.clockColorSwatches, key = { "edge_pri_${it.label}" }) { swatch ->
        EdgeColorDot(
          color = Color(swatch.colorHex),
          selected = config.edgePrimaryColorHex == swatch.colorHex,
          contentDescription = "Primary edge color ${swatch.label}",
          onClick = { actions.onSelectPrimaryColor(swatch.colorHex) },
        )
      }
    }

    EdgeStudioHeading("Secondary Gradient Color")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      items(LockCraftCatalog.clockColorSwatches, key = { "edge_sec_${it.label}" }) { swatch ->
        EdgeColorDot(
          color = Color(swatch.colorHex),
          selected = config.edgeSecondaryColorHex == swatch.colorHex,
          contentDescription = "Secondary edge color ${swatch.label}",
          onClick = { actions.onSelectSecondaryColor(swatch.colorHex) },
        )
      }
    }

    // Content & Tools Toggles
    EdgeStudioHeading("Edge Panel Tools & Elements")
    EdgeToggleCard(
      title = "Smart Select (Screenshot & Crop)",
      subtitle = "Select display region, save, share, or pin to screen",
      checked = config.edgeShowSmartSelect,
      onCheckedChange = actions.onToggleShowSmartSelect,
      testTag = "toggle_edge_smart_select",
    )
    EdgeToggleCard(
      title = "Extract & Copy Text (Offline OCR)",
      subtitle = "Convert display writing & QR codes into copyable text",
      checked = config.edgeShowOcrCopy,
      onCheckedChange = actions.onToggleShowOcrCopy,
      testTag = "toggle_edge_ocr_copy",
    )
    EdgeToggleCard(
      title = "Pick Screenshot / Image",
      subtitle = "Select any screenshot from phone for OCR or crop",
      checked = config.edgeShowScreenshotPick,
      onCheckedChange = actions.onToggleShowScreenshotPick,
      testTag = "toggle_edge_pick_screen",
    )
    EdgeToggleCard(
      title = "Show Quick Tools (Copy Last & Pin)",
      subtitle = "Quick actions for recent text & home pinning",
      checked = config.edgeShowQuickTools,
      onCheckedChange = actions.onToggleShowQuickTools,
      testTag = "toggle_edge_quick_tools",
    )
    EdgeToggleCard(
      title = "Show Action Labels",
      subtitle = "Display text titles under Edge Panel icons",
      checked = config.edgeShowLabels,
      onCheckedChange = actions.onToggleShowLabels,
      testTag = "toggle_edge_show_labels",
    )

    // Handle & Panel Geometry Sliders
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      EdgeStudioHeading("Handle & Panel Geometry")
      OutlinedButton(onClick = actions.onResetGeometry) {
        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text("Reset")
      }
    }

    EdgeSliderRow(
      label = "Handle Vertical Position",
      valueText = "${(config.edgeHandlePosY * 100).roundToInt()}%",
      value = config.edgeHandlePosY,
      valueRange = 0.05f..0.95f,
      onValueChange = actions.onUpdateHandlePosY,
    )
    EdgeSliderRow(
      label = "Handle Thickness",
      valueText = "${config.edgeHandleWidthDp.roundToInt()} dp",
      value = config.edgeHandleWidthDp,
      valueRange = 4f..18f,
      onValueChange = actions.onUpdateHandleWidth,
    )
    EdgeSliderRow(
      label = "Handle Length",
      valueText = "${config.edgeHandleHeightDp.roundToInt()} dp",
      value = config.edgeHandleHeightDp,
      valueRange = 48f..150f,
      onValueChange = actions.onUpdateHandleHeight,
    )
    EdgeSliderRow(
      label = "Handle Opacity",
      valueText = "${(config.edgeHandleOpacity * 100).roundToInt()}%",
      value = config.edgeHandleOpacity,
      valueRange = 0.25f..1.0f,
      onValueChange = actions.onUpdateHandleOpacity,
    )
    EdgeSliderRow(
      label = "Panel Width",
      valueText = "${config.edgePanelWidthDp.roundToInt()} dp",
      value = config.edgePanelWidthDp,
      valueRange = 108f..210f,
      onValueChange = actions.onUpdatePanelWidth,
    )
    EdgeSliderRow(
      label = "Panel Corner Radius",
      valueText = "${config.edgePanelCornerRadiusDp.roundToInt()} dp",
      value = config.edgePanelCornerRadiusDp,
      valueRange = 10f..36f,
      onValueChange = actions.onUpdatePanelCornerRadius,
    )
    EdgeSliderRow(
      label = "Panel Opacity",
      valueText = "${(config.edgePanelOpacity * 100).roundToInt()}%",
      value = config.edgePanelOpacity,
      valueRange = 0.45f..1.0f,
      onValueChange = actions.onUpdatePanelOpacity,
    )
  }
}

@Composable
private fun EdgeStudioHeading(text: String) {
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
            listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary),
          ),
        ),
    )
    Text(
      text = text,
      style = MaterialTheme.typography.labelLarge,
      color = MaterialTheme.colorScheme.onSurface,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun EdgeColorDot(
  color: Color,
  selected: Boolean,
  contentDescription: String,
  onClick: () -> Unit,
) {
  Box(
    contentAlignment = Alignment.Center,
    modifier = Modifier
      .minimumInteractiveComponentSize()
      .size(36.dp)
      .clip(CircleShape)
      .background(color)
      .border(
        width = if (selected) 2.5.dp else 1.dp,
        color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.35f),
        shape = CircleShape,
      )
      .clickable(onClick = onClick),
  ) {
    if (selected) {
      Icon(
        imageVector = Icons.Rounded.Check,
        contentDescription = contentDescription,
        tint = if (color == Color.White || color == Color(0xFFFFF3E0) || color == Color(0xFFFFD180)) {
          Color.Black
        } else {
          Color.White
        },
        modifier = Modifier.size(16.dp),
      )
    }
  }
}

@Composable
private fun EdgeToggleCard(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
  testTag: String,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
    shape = RoundedCornerShape(16.dp),
    border = BorderStroke(
      width = 1.dp,
      color = if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant,
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable { onCheckedChange(!checked) }
      .testTag(testTag),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.Medium,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
  }
}

@Composable
private fun EdgeSliderRow(
  label: String,
  valueText: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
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
