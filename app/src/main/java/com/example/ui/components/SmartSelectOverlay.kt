package com.example.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.LockScreenConfig
import com.example.model.SmartSelectShape
import com.example.smartselect.SmartSelectState
import com.example.smartselect.extractDominantPalette
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private enum class DragTarget {
  NONE,
  NEW_RECT,
  MOVE,
  TOP_LEFT,
  TOP_RIGHT,
  BOTTOM_LEFT,
  BOTTOM_RIGHT,
}

enum class SmartSelectToolTab(val label: String) {
  TEXT_OCR("Text & QR"),
  SCREENSHOT("Screenshot"),
  COLORS_PIN("Colors & Pin"),
}

enum class CropMaskMode(val label: String) {
  RECTANGLE("Rectangle"),
  ROUNDED("Rounded"),
  CIRCLE("Oval / Circle"),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartSelectOverlay(
  bitmap: Bitmap,
  config: LockScreenConfig,
  smartSelectState: SmartSelectState,
  initialOcrOnly: Boolean,
  onExtractTextBitmap: (cropped: Bitmap) -> Unit,
  onSaveScreenshot: (cropped: Bitmap, circular: Boolean, rounded: Boolean) -> Unit,
  onShareScreenshot: (cropped: Bitmap, circular: Boolean, rounded: Boolean) -> Unit,
  onShareText: (String) -> Unit,
  onUseAsLockWallpaper: (cropped: Bitmap) -> Unit,
  onPinClipToScreen: (cropped: Bitmap, circular: Boolean, rounded: Boolean) -> Unit,
  onApplyClockColor: (Long) -> Unit,
  onApplyEdgeColor: (Long) -> Unit,
  onPickScreenshot: () -> Unit,
  onCopyTextFeedback: (String) -> Unit,
  onAddTextToLockScreen: (String) -> Unit,
  onResetResult: () -> Unit,
  onDismiss: () -> Unit,
) {
  BackHandler(onBack = onDismiss)

  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val primaryColor = Color(config.edgePrimaryColorHex)
  val secondaryColor = Color(config.edgeSecondaryColorHex)
  val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }

  var activeTool by remember(initialOcrOnly) {
    mutableStateOf(
      if (initialOcrOnly) SmartSelectToolTab.TEXT_OCR else SmartSelectToolTab.SCREENSHOT,
    )
  }
  var cropMaskMode by remember { mutableStateOf(CropMaskMode.RECTANGLE) }

  var normLeft by remember(bitmap) { mutableFloatStateOf(0.10f) }
  var normTop by remember(bitmap) { mutableFloatStateOf(0.16f) }
  var normRight by remember(bitmap) { mutableFloatStateOf(0.90f) }
  var normBottom by remember(bitmap) { mutableFloatStateOf(0.54f) }
  var activeDrag by remember { mutableStateOf(DragTarget.NONE) }

  val scanTransition = rememberInfiniteTransition(label = "smart_select_scan")
  val scanProgress by scanTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1350, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "scan_sweep",
  )

  fun cropCurrentSelection(): Bitmap {
    val l = min(normLeft, normRight).coerceIn(0f, 0.96f)
    val r = max(normLeft, normRight).coerceIn(l + 0.04f, 1f)
    val t = min(normTop, normBottom).coerceIn(0f, 0.96f)
    val b = max(normTop, normBottom).coerceIn(t + 0.04f, 1f)

    val cropX = (l * bitmap.width).roundToInt().coerceIn(0, (bitmap.width - 2).coerceAtLeast(0))
    val cropY = (t * bitmap.height).roundToInt().coerceIn(0, (bitmap.height - 2).coerceAtLeast(0))
    val cropW = ((r - l) * bitmap.width).roundToInt().coerceIn(1, bitmap.width - cropX)
    val cropH = ((b - t) * bitmap.height).roundToInt().coerceIn(1, bitmap.height - cropY)
    return Bitmap.createBitmap(bitmap, cropX, cropY, cropW, cropH)
  }

  val livePalette = remember(normLeft, normTop, normRight, normBottom, activeTool) {
    if (activeTool == SmartSelectToolTab.COLORS_PIN) {
      extractDominantPalette(cropCurrentSelection())
    } else {
      emptyList()
    }
  }

  val isCircularCrop = cropMaskMode == CropMaskMode.CIRCLE
  val isRoundedCrop = cropMaskMode == CropMaskMode.ROUNDED

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xFF05070D)),
  ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
      val boxW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
      val boxH = constraints.maxHeight.toFloat().coerceAtLeast(1f)

      Image(
        bitmap = imageBitmap,
        contentDescription = "Captured display for Smart Select",
        contentScale = ContentScale.FillBounds,
        modifier = Modifier.fillMaxSize(),
      )

      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .pointerInput(boxW, boxH) {
            detectDragGestures(
              onDragStart = { offset ->
                val nx = (offset.x / boxW).coerceIn(0f, 1f)
                val ny = (offset.y / boxH).coerceIn(0f, 1f)
                val l = min(normLeft, normRight)
                val r = max(normLeft, normRight)
                val t = min(normTop, normBottom)
                val b = max(normTop, normBottom)
                val cornerTol = 0.065f

                activeDrag = when {
                  abs(nx - l) < cornerTol && abs(ny - t) < cornerTol -> DragTarget.TOP_LEFT
                  abs(nx - r) < cornerTol && abs(ny - t) < cornerTol -> DragTarget.TOP_RIGHT
                  abs(nx - l) < cornerTol && abs(ny - b) < cornerTol -> DragTarget.BOTTOM_LEFT
                  abs(nx - r) < cornerTol && abs(ny - b) < cornerTol -> DragTarget.BOTTOM_RIGHT
                  nx in l..r && ny in t..b -> DragTarget.MOVE
                  else -> {
                    normLeft = nx
                    normTop = ny
                    normRight = (nx + 0.05f).coerceAtMost(1f)
                    normBottom = (ny + 0.05f).coerceAtMost(1f)
                    DragTarget.NEW_RECT
                  }
                }
              },
              onDragEnd = { activeDrag = DragTarget.NONE },
              onDragCancel = { activeDrag = DragTarget.NONE },
              onDrag = { change, dragAmount ->
                change.consume()
                val dx = dragAmount.x / boxW
                val dy = dragAmount.y / boxH
                val minSpan = 0.08f

                when (activeDrag) {
                  DragTarget.MOVE -> {
                    val w = normRight - normLeft
                    val h = normBottom - normTop
                    val nl = (normLeft + dx).coerceIn(0f, 1f - w)
                    val nt = (normTop + dy).coerceIn(0f, 1f - h)
                    normLeft = nl
                    normRight = nl + w
                    normTop = nt
                    normBottom = nt + h
                  }
                  DragTarget.TOP_LEFT -> {
                    normLeft = (normLeft + dx).coerceIn(0f, normRight - minSpan)
                    normTop = (normTop + dy).coerceIn(0f, normBottom - minSpan)
                  }
                  DragTarget.TOP_RIGHT -> {
                    normRight = (normRight + dx).coerceIn(normLeft + minSpan, 1f)
                    normTop = (normTop + dy).coerceIn(0f, normBottom - minSpan)
                  }
                  DragTarget.BOTTOM_LEFT -> {
                    normLeft = (normLeft + dx).coerceIn(0f, normRight - minSpan)
                    normBottom = (normBottom + dy).coerceIn(normTop + minSpan, 1f)
                  }
                  DragTarget.BOTTOM_RIGHT -> {
                    normRight = (normRight + dx).coerceIn(normLeft + minSpan, 1f)
                    normBottom = (normBottom + dy).coerceIn(normTop + minSpan, 1f)
                  }
                  DragTarget.NEW_RECT -> {
                    normRight = (normRight + dx).coerceIn(0.02f, 1f)
                    normBottom = (normBottom + dy).coerceIn(0.02f, 1f)
                  }
                  DragTarget.NONE -> Unit
                }
              },
            )
          },
      ) {
        val l = min(normLeft, normRight) * size.width
        val r = max(normLeft, normRight) * size.width
        val t = min(normTop, normBottom) * size.height
        val b = max(normTop, normBottom) * size.height
        val selRect = Rect(l, t, r, b)

        val maskColor = Color.Black.copy(alpha = 0.56f)
        drawRect(maskColor, topLeft = Offset.Zero, size = Size(size.width, t))
        drawRect(maskColor, topLeft = Offset(0f, b), size = Size(size.width, size.height - b))
        drawRect(maskColor, topLeft = Offset(0f, t), size = Size(l, selRect.height))
        drawRect(maskColor, topLeft = Offset(r, t), size = Size(size.width - r, selRect.height))

        val frameBrush = Brush.linearGradient(listOf(primaryColor, secondaryColor))

        if (isCircularCrop) {
          drawOval(
            brush = frameBrush,
            topLeft = Offset(l, t),
            size = selRect.size,
            style = Stroke(width = 3.dp.toPx()),
          )
        } else {
          when (config.edgeSmartSelectShape) {
            SmartSelectShape.CORNER_BRACKETS -> {
              drawRoundRect(
                brush = frameBrush,
                topLeft = Offset(l, t),
                size = selRect.size,
                cornerRadius = CornerRadius(14.dp.toPx()),
                alpha = 0.35f,
                style = Stroke(width = 1.5.dp.toPx()),
              )
              val cornerLen = min(28.dp.toPx(), min(selRect.width, selRect.height) * 0.35f)
              val bracketStroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
              val bracketPath = Path().apply {
                moveTo(l, t + cornerLen); lineTo(l, t); lineTo(l + cornerLen, t)
                moveTo(r - cornerLen, t); lineTo(r, t); lineTo(r, t + cornerLen)
                moveTo(l, b - cornerLen); lineTo(l, b); lineTo(l + cornerLen, b)
                moveTo(r - cornerLen, b); lineTo(r, b); lineTo(r, b - cornerLen)
              }
              drawPath(bracketPath, brush = frameBrush, style = bracketStroke)
            }
            SmartSelectShape.ROUNDED_BOX -> {
              drawRoundRect(
                brush = frameBrush,
                topLeft = Offset(l, t),
                size = selRect.size,
                cornerRadius = CornerRadius(20.dp.toPx()),
                style = Stroke(width = 3.dp.toPx()),
              )
            }
            SmartSelectShape.AURORA_GLOW -> {
              drawRoundRect(
                brush = frameBrush,
                topLeft = Offset(l - 4.dp.toPx(), t - 4.dp.toPx()),
                size = Size(selRect.width + 8.dp.toPx(), selRect.height + 8.dp.toPx()),
                cornerRadius = CornerRadius(22.dp.toPx()),
                alpha = 0.32f,
                style = Stroke(width = 8.dp.toPx()),
              )
              drawRoundRect(
                brush = frameBrush,
                topLeft = Offset(l, t),
                size = selRect.size,
                cornerRadius = CornerRadius(18.dp.toPx()),
                style = Stroke(width = 2.5.dp.toPx()),
              )
            }
            SmartSelectShape.CYBER_RETICLE -> {
              drawRect(
                brush = frameBrush,
                topLeft = Offset(l, t),
                size = selRect.size,
                style = Stroke(
                  width = 2.2.dp.toPx(),
                  pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f),
                ),
              )
              val cx = selRect.center.x
              val cy = selRect.center.y
              drawLine(primaryColor.copy(alpha = 0.65f), Offset(cx - 12.dp.toPx(), cy), Offset(cx + 12.dp.toPx(), cy), 1.5.dp.toPx())
              drawLine(primaryColor.copy(alpha = 0.65f), Offset(cx, cy - 12.dp.toPx()), Offset(cx, cy + 12.dp.toPx()), 1.5.dp.toPx())
            }
          }
        }

        val dotR = 5.5.dp.toPx()
        listOf(Offset(l, t), Offset(r, t), Offset(l, b), Offset(r, b)).forEach { pt ->
          drawCircle(Color.White, radius = dotR, center = pt)
          drawCircle(primaryColor, radius = dotR - 2.dp.toPx(), center = pt)
        }

        if (smartSelectState is SmartSelectState.Analyzing) {
          val sweepY = t + selRect.height * scanProgress
          drawLine(
            brush = Brush.horizontalGradient(listOf(Color.Transparent, primaryColor, secondaryColor, Color.Transparent)),
            start = Offset(l, sweepY),
            end = Offset(r, sweepY),
            strokeWidth = 3.dp.toPx(),
          )
        }
      }
    }

    // Top Floating Toolbar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .statusBarsPadding()
        .padding(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = Color(0xCC0D121F),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.45f)),
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.CropFree,
            contentDescription = null,
            tint = primaryColor,
            modifier = Modifier.size(16.dp),
          )
          Text(
            text = "Smart Select",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
          )
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
          color = Color(0xCC0D121F),
          shape = CircleShape,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        ) {
          IconButton(
            onClick = {
              normLeft = 0.03f
              normTop = 0.06f
              normRight = 0.97f
              normBottom = 0.88f
              onResetResult()
            },
          ) {
            Icon(
              imageVector = Icons.Rounded.SelectAll,
              contentDescription = "Select full screen",
              tint = Color.White,
            )
          }
        }
        Surface(
          color = Color(0xCC0D121F),
          shape = CircleShape,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        ) {
          IconButton(onClick = onPickScreenshot) {
            Icon(
              imageVector = Icons.Rounded.PhotoLibrary,
              contentDescription = "Pick image or screenshot",
              tint = primaryColor,
            )
          }
        }
        Surface(
          color = Color(0xCC0D121F),
          shape = CircleShape,
          border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        ) {
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_smart_select_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Close Smart Select",
              tint = Color.White,
            )
          }
        }
      }
    }

    // Bottom Interactive Sheet
    Column(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      // Text & QR Result Card (shown on TEXT_OCR tab when active)
      AnimatedVisibility(
        visible = activeTool == SmartSelectToolTab.TEXT_OCR && smartSelectState !is SmartSelectState.Idle,
        enter = fadeIn(),
        exit = fadeOut(),
      ) {
        Surface(
          color = Color(0xEE101524),
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(
            1.2.dp,
            Brush.linearGradient(listOf(primaryColor.copy(alpha = 0.65f), secondaryColor.copy(alpha = 0.55f))),
          ),
          modifier = Modifier.fillMaxWidth(),
        ) {
          when (smartSelectState) {
            is SmartSelectState.Analyzing -> {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                CircularProgressIndicator(
                  color = primaryColor,
                  strokeWidth = 2.5.dp,
                  modifier = Modifier.size(22.dp),
                )
                Column {
                  Text(
                    text = "Scanning text & QR offline...",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = "Using on-device OCR & barcode reader (no internet needed)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                  )
                }
              }
            }
            is SmartSelectState.Error -> {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = Color(0xFFFF8A80),
                  )
                  Text(
                    text = smartSelectState.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                  )
                }
                OutlinedButton(
                  onClick = { onExtractTextBitmap(cropCurrentSelection()) },
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("Retry Scan")
                }
              }
            }
            is SmartSelectState.Success -> {
              val res = smartSelectState.result
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(max = 260.dp)
                  .verticalScroll(rememberScrollState())
                  .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = res.detectedSubject,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Surface(
                    color = primaryColor.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50),
                  ) {
                    Text(
                      text = res.contentType,
                      style = MaterialTheme.typography.labelSmall,
                      color = primaryColor,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                  }
                }

                if (res.extractedText.isNotBlank()) {
                  Surface(
                    color = Color(0xFF0A0E18),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    SelectionContainer {
                      Text(
                        text = res.extractedText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFF3F6FC),
                        modifier = Modifier.padding(12.dp),
                      )
                    }
                  }

                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Button(
                      onClick = {
                        clipboardManager.setText(AnnotatedString(res.extractedText))
                        onCopyTextFeedback("Text copied to clipboard!")
                      },
                      modifier = Modifier
                        .weight(1f)
                        .testTag("smart_select_copy_text_button"),
                    ) {
                      Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Copy", maxLines = 1)
                    }
                    OutlinedButton(
                      onClick = { onShareText(res.extractedText) },
                      modifier = Modifier.weight(0.95f),
                    ) {
                      Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("Share", maxLines = 1)
                    }
                    OutlinedButton(
                      onClick = { onAddTextToLockScreen(res.extractedText) },
                      modifier = Modifier.weight(1.05f),
                    ) {
                      Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                      Spacer(Modifier.width(4.dp))
                      Text("To Lock", maxLines = 1)
                    }
                  }
                } else {
                  Text(
                    text = "No readable English/QR text found in this area. Try Screenshot or Color Picker below!",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                  )
                }

                if (res.detectedItems.isNotEmpty()) {
                  Text(
                    text = "Tap chip to copy (links openable):",
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryColor,
                  )
                  FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    res.detectedItems.forEach { item ->
                      Surface(
                        color = Color(0xFF1A2236),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.35f)),
                        modifier = Modifier
                          .clip(RoundedCornerShape(50))
                          .clickable {
                            clipboardManager.setText(AnnotatedString(item.copyableValue))
                            onCopyTextFeedback("Copied ${item.category}: ${item.copyableValue.take(26)}")
                            if (item.category == "URL" && item.copyableValue.startsWith("http")) {
                              runCatching {
                                context.startActivity(
                                  Intent(Intent.ACTION_VIEW, Uri.parse(item.copyableValue)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                  },
                                )
                              }
                            }
                          },
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                          Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy ${item.label}",
                            tint = primaryColor,
                            modifier = Modifier.size(13.dp),
                          )
                          Text(
                            text = item.copyableValue,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
            SmartSelectState.Idle -> Unit
          }
        }
      }

      // Main Tool Switcher & Action Panel
      Surface(
        color = Color(0xEB0E1320),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            SmartSelectToolTab.entries.forEach { tool ->
              val icon = when (tool) {
                SmartSelectToolTab.TEXT_OCR -> Icons.Rounded.TextFields
                SmartSelectToolTab.SCREENSHOT -> Icons.Rounded.PhotoCamera
                SmartSelectToolTab.COLORS_PIN -> Icons.Rounded.ColorLens
              }
              FilterChip(
                selected = activeTool == tool,
                onClick = { activeTool = tool },
                leadingIcon = {
                  Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp))
                },
                label = {
                  Text(tool.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                modifier = Modifier.weight(1f),
              )
            }
          }

          when (activeTool) {
            SmartSelectToolTab.TEXT_OCR -> {
              Button(
                onClick = { onExtractTextBitmap(cropCurrentSelection()) },
                enabled = smartSelectState !is SmartSelectState.Analyzing,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                  .fillMaxWidth()
                  .testTag("smart_select_analyze_button"),
              ) {
                Icon(Icons.Rounded.TextFields, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Extract Text & Scan QR (Offline)", fontWeight = FontWeight.SemiBold)
              }
            }
            SmartSelectToolTab.SCREENSHOT -> {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                CropMaskMode.entries.forEach { mode ->
                  FilterChip(
                    selected = cropMaskMode == mode,
                    onClick = { cropMaskMode = mode },
                    label = { Text(mode.label, maxLines = 1) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Button(
                  onClick = {
                    onSaveScreenshot(cropCurrentSelection(), isCircularCrop, isRoundedCrop)
                  },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("smart_select_save_shot_button"),
                ) {
                  Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                  Spacer(Modifier.width(5.dp))
                  Text("Save Shot", maxLines = 1)
                }
                OutlinedButton(
                  onClick = {
                    onShareScreenshot(cropCurrentSelection(), isCircularCrop, isRoundedCrop)
                  },
                  modifier = Modifier
                    .weight(1f)
                    .testTag("smart_select_share_shot_button"),
                ) {
                  Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                  Spacer(Modifier.width(5.dp))
                  Text("Share Shot", maxLines = 1)
                }
              }
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  onClick = {
                    onPinClipToScreen(cropCurrentSelection(), isCircularCrop, isRoundedCrop)
                  },
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(5.dp))
                  Text("Pin to Screen", maxLines = 1)
                }
                OutlinedButton(
                  onClick = { onUseAsLockWallpaper(cropCurrentSelection()) },
                  modifier = Modifier.weight(1f),
                ) {
                  Icon(Icons.Rounded.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(Modifier.width(5.dp))
                  Text("As Lock Wall", maxLines = 1)
                }
              }
            }
            SmartSelectToolTab.COLORS_PIN -> {
              Text(
                text = "Picked colors from selection (tap to copy HEX):",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                livePalette.forEach { colorHex ->
                  val hexString = String.format("#%06X", (0xFFFFFF and colorHex.toInt()))
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.weight(1f),
                  ) {
                    Box(
                      modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(colorHex))
                        .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                        .clickable {
                          clipboardManager.setText(AnnotatedString(hexString))
                          onCopyTextFeedback("Copied color $hexString")
                        },
                    )
                    Text(
                      text = hexString,
                      style = MaterialTheme.typography.labelSmall,
                      color = Color.White.copy(alpha = 0.85f),
                      maxLines = 1,
                    )
                  }
                }
              }
              val leadColor = livePalette.firstOrNull() ?: config.edgePrimaryColorHex
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                OutlinedButton(
                  onClick = { onApplyClockColor(leadColor) },
                  modifier = Modifier.weight(1f),
                ) {
                  Text("Set Clock Color", maxLines = 1)
                }
                OutlinedButton(
                  onClick = { onApplyEdgeColor(leadColor) },
                  modifier = Modifier.weight(1f),
                ) {
                  Text("Set Edge Color", maxLines = 1)
                }
              }
              Button(
                onClick = {
                  onPinClipToScreen(cropCurrentSelection(), isCircularCrop, isRoundedCrop)
                },
                shape = RoundedCornerShape(50),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text("Pin Selection as Floating Card")
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun PinnedSmartClipOverlay(
  bitmap: Bitmap,
  onSave: (Bitmap) -> Unit,
  onShare: (Bitmap) -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var offsetX by remember(bitmap) { mutableFloatStateOf(24f) }
  var offsetY by remember(bitmap) { mutableFloatStateOf(220f) }
  var translucent by remember { mutableStateOf(false) }
  val imageBitmap = remember(bitmap) { bitmap.asImageBitmap() }

  Surface(
    color = Color(0xEE101626),
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
    shadowElevation = 12.dp,
    modifier = modifier
      .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
      .width(172.dp)
      .alpha(if (translucent) 0.58f else 1.0f)
      .pointerInput(bitmap) {
        detectDragGestures { change, dragAmount ->
          change.consume()
          offsetX += dragAmount.x
          offsetY += dragAmount.y
        }
      }
      .testTag("pinned_smart_clip_card"),
  ) {
    Column(
      modifier = Modifier.padding(8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Icon(
            imageVector = Icons.Rounded.PushPin,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = "Pinned Clip",
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
          )
        }
        IconButton(onClick = onDismiss) {
          Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Unpin clip",
            tint = Color.White,
            modifier = Modifier.size(16.dp),
          )
        }
      }

      Image(
        bitmap = imageBitmap,
        contentDescription = "Pinned screen selection",
        contentScale = ContentScale.Fit,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 150.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(Color.Black.copy(alpha = 0.35f)),
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
      ) {
        IconButton(onClick = { translucent = !translucent }) {
          Icon(
            imageVector = Icons.Rounded.Opacity,
            contentDescription = "Toggle clip opacity",
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(onClick = { onSave(bitmap) }) {
          Icon(
            imageVector = Icons.Rounded.Download,
            contentDescription = "Save pinned clip",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp),
          )
        }
        IconButton(onClick = { onShare(bitmap) }) {
          Icon(
            imageVector = Icons.Rounded.Share,
            contentDescription = "Share pinned clip",
            tint = Color.White,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }
}
