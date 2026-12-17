package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Brightness3
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MotionPhotosAuto
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.ui.platform.LocalView
import com.example.MainActivity
import com.example.model.ShortcutAction
import com.example.ui.components.CustomWidgetStudioActions
import com.example.ui.components.EdgeFloatingHandleAndDrawer
import com.example.ui.components.EdgePanelStudioActions
import com.example.ui.components.LockScreenCanvas
import com.example.ui.components.PinnedSmartClipOverlay
import com.example.ui.components.SmartSelectOverlay
import com.example.ui.components.StudioControlsPanel
import com.example.ui.components.VolumeHudActions
import com.example.ui.components.VolumePanelStudioActions
import com.example.ui.components.VolumeStreamLevels
import com.example.wallpaper.ApplyTargetMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LockCraftScreen(
  viewModel: LockCraftViewModel,
  pendingEdgeAction: String? = null,
  onEdgeActionHandled: () -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val hostView = LocalView.current

  val photoPickerLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
      if (uri != null) {
        viewModel.selectCustomPhoto(uri)
        viewModel.showTransientMessage("Photo loaded into lock screen")
      }
    }

  val smartSelectPhotoLauncher =
    rememberLauncherForActivityResult(
      contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
      if (uri != null) {
        viewModel.launchSmartSelectFromUri(uri, ocrOnly = false)
      }
    }

  fun openDisplaySmartSelect(ocrOnly: Boolean) {
    val captured = captureViewBitmapForSmartSelect(hostView)
    if (captured != null) {
      viewModel.launchSmartSelectWithBitmap(captured, ocrOnly = ocrOnly)
    } else {
      smartSelectPhotoLauncher.launch(
        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
      )
    }
  }

  LaunchedEffect(pendingEdgeAction) {
    when (pendingEdgeAction) {
      MainActivity.EDGE_ACTION_SMART_SELECT -> {
        openDisplaySmartSelect(ocrOnly = false)
        onEdgeActionHandled()
      }
      MainActivity.EDGE_ACTION_OCR_PICK -> {
        smartSelectPhotoLauncher.launch(
          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
        onEdgeActionHandled()
      }
      MainActivity.EDGE_ACTION_EDGE_STUDIO -> {
        viewModel.selectTab(StudioTab.EDGE_PANEL)
        onEdgeActionHandled()
      }
    }
  }

  LaunchedEffect(uiState.statusMessage) {
    val msg = uiState.statusMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      viewModel.clearStatusMessage()
    }
  }

  val onShortcutTap: (ShortcutAction) -> Unit = { action ->
    if (action == ShortcutAction.FLASHLIGHT) {
      viewModel.toggleFlashlightPreview()
    } else if (action != ShortcutAction.NONE) {
      viewModel.showTransientMessage("${action.label} shortcut tapped")
    }
  }

  val volumeStreams = VolumeStreamLevels(
    media = uiState.volumeLevel,
    ring = uiState.ringVolumeLevel,
    notif = uiState.notifVolumeLevel,
    alarm = uiState.alarmVolumeLevel,
    isMuted = uiState.isVolumeMuted,
    ringerMode = uiState.volumeRingerMode,
  )

  val volumeHudActions = remember(viewModel) {
    VolumeHudActions(
      onMediaVolumeChange = viewModel::updateVolumeLevel,
      onRingVolumeChange = viewModel::updateRingVolume,
      onNotifVolumeChange = viewModel::updateNotifVolume,
      onAlarmVolumeChange = viewModel::updateAlarmVolume,
      onSelectRingerMode = viewModel::selectVolumeRingerMode,
      onToggleMute = viewModel::toggleVolumeMute,
      onMoveBy = viewModel::moveVolumePanelBy,
      onToggleExpand = { viewModel.toggleVolumePanelExpanded() },
    )
  }

  val volumeStudioActions = remember(viewModel) {
    VolumePanelStudioActions(
      onToggleVolumePanel = viewModel::toggleVolumePanel,
      onApplyPreset = viewModel::applyVolumePanelPreset,
      onRandomize = viewModel::randomizeVolumePanel,
      onSelectStyle = viewModel::selectVolumePanelStyle,
      onSelectShape = viewModel::selectVolumePanelShape,
      onSelectEffect = viewModel::selectVolumePanelEffect,
      onSelectTrackStyle = viewModel::selectVolumeTrackStyle,
      onSelectOrientation = viewModel::selectVolumePanelOrientation,
      onUpdateScale = viewModel::updateVolumePanelScale,
      onUpdateLength = viewModel::updateVolumePanelLength,
      onUpdateTrackThickness = viewModel::updateVolumeTrackThickness,
      onUpdateOpacity = viewModel::updateVolumePanelOpacity,
      onUpdateBorderWidth = viewModel::updateVolumeBorderWidth,
      onUpdateRotation = viewModel::updateVolumePanelRotation,
      onUpdatePosX = viewModel::updateVolumePanelPosX,
      onUpdatePosY = viewModel::updateVolumePanelPosY,
      onSnapDock = viewModel::snapVolumePanelToDock,
      onResetPosition = viewModel::resetVolumePanelPosition,
      onSelectAccentColor = viewModel::selectVolumeAccentColor,
      onSelectSecondaryColor = viewModel::selectVolumeSecondaryColor,
      onToggleShowPercentage = viewModel::toggleVolumeShowPercentage,
      onToggleShowMuteButton = viewModel::toggleVolumeShowMuteButton,
      onToggleShowDragHandle = viewModel::toggleVolumeShowDragHandle,
      onToggleShowExpandBtn = viewModel::toggleVolumeShowExpandBtn,
      onToggleLockedPos = viewModel::toggleVolumePanelLockedPos,
      onToggleExpandMixer = { viewModel.toggleVolumePanelExpanded() },
    )
  }

  val customWidgetActions = remember(viewModel) {
    CustomWidgetStudioActions(
      onToggleShowOnLock = viewModel::toggleLockCustomWidget,
      onApplyPreset = viewModel::applyCustomWidgetPreset,
      onRandomize = viewModel::randomizeCustomWidget,
      onSelectKind = viewModel::selectWidgetKind,
      onSelectStyle = viewModel::selectWidgetStyle,
      onSelectShape = viewModel::selectWidgetShape,
      onSelectFont = viewModel::selectWidgetFont,
      onSelectPrimaryColor = viewModel::selectWidgetPrimaryColor,
      onSelectSecondaryColor = viewModel::selectWidgetSecondaryColor,
      onSelectTextColor = viewModel::selectWidgetTextColor,
      onUpdateOpacity = viewModel::updateWidgetOpacity,
      onUpdateBorderWidth = viewModel::updateWidgetBorderWidth,
      onUpdateCornerRadius = viewModel::updateWidgetCornerRadius,
      onUpdateScale = viewModel::updateWidgetScale,
      onUpdateWidthFraction = viewModel::updateWidgetWidthFraction,
      onUpdatePosX = viewModel::updateWidgetPosX,
      onUpdatePosY = viewModel::updateWidgetPosY,
      onToggleShowTitle = viewModel::toggleWidgetShowTitle,
      onToggleShowSubtitle = viewModel::toggleWidgetShowSubtitle,
      onToggleShowIcon = viewModel::toggleWidgetShowIcon,
      onToggleShowProgressBar = viewModel::toggleWidgetShowProgressBar,
      onUpdateCustomTitle = viewModel::updateWidgetCustomTitle,
      onUpdateCustomSubtitle = viewModel::updateWidgetCustomSubtitle,
      onUpdateFocusMinutes = viewModel::updateWidgetFocusMinutes,
      onToggle24Hour = viewModel::toggleWidget24Hour,
      onResetPosition = viewModel::resetCustomWidgetTransform,
      onPinToHomeScreen = viewModel::pinWidgetToHomeScreen,
      onSyncHomeWidgets = viewModel::syncHomeScreenWidgets,
    )
  }

  val edgePanelActions = remember(viewModel, hostView) {
    EdgePanelStudioActions(
      onToggleEnabled = viewModel::toggleEdgePanelEnabled,
      onApplyPreset = viewModel::applyEdgePanelPreset,
      onRandomize = viewModel::randomizeEdgePanel,
      onSelectSide = viewModel::selectEdgeSide,
      onSelectStyle = viewModel::selectEdgePanelStyle,
      onSelectHandleShape = viewModel::selectEdgeHandleShape,
      onSelectTriggerMode = viewModel::selectEdgeTriggerMode,
      onSelectSmartSelectShape = viewModel::selectSmartSelectShape,
      onUpdateHandlePosY = viewModel::updateEdgeHandlePosY,
      onUpdateHandleWidth = viewModel::updateEdgeHandleWidth,
      onUpdateHandleHeight = viewModel::updateEdgeHandleHeight,
      onUpdateHandleOpacity = viewModel::updateEdgeHandleOpacity,
      onUpdatePanelWidth = viewModel::updateEdgePanelWidth,
      onUpdatePanelCornerRadius = viewModel::updateEdgePanelCornerRadius,
      onUpdatePanelOpacity = viewModel::updateEdgePanelOpacity,
      onSelectPrimaryColor = viewModel::selectEdgePrimaryColor,
      onSelectSecondaryColor = viewModel::selectEdgeSecondaryColor,
      onToggleShowLabels = viewModel::toggleEdgeShowLabels,
      onToggleShowSmartSelect = viewModel::toggleEdgeShowSmartSelect,
      onToggleShowOcrCopy = viewModel::toggleEdgeShowOcrCopy,
      onToggleShowScreenshotPick = viewModel::toggleEdgeShowScreenshotPick,
      onToggleShowQuickTools = viewModel::toggleEdgeShowQuickTools,
      onResetGeometry = viewModel::resetEdgePanelGeometry,
      onPinEdgePanelToHome = viewModel::pinEdgePanelToHomeScreen,
      onSyncEdgePanel = viewModel::syncEdgePanelWidgets,
      onOpenSmartSelect = { openDisplaySmartSelect(ocrOnly = false) },
      onOpenOcrCopy = { openDisplaySmartSelect(ocrOnly = true) },
      onPickScreenshot = {
        smartSelectPhotoLauncher.launch(
          PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
        )
      },
    )
  }

  val studioPrimary = MaterialTheme.colorScheme.primary
  val studioSecondary = MaterialTheme.colorScheme.secondary

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .drawBehind {
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(studioPrimary.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(size.width * 0.22f, size.height * 0.16f),
            radius = size.maxDimension * 0.52f,
          ),
          radius = size.maxDimension * 0.52f,
          center = Offset(size.width * 0.22f, size.height * 0.16f),
        )
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(studioSecondary.copy(alpha = 0.12f), Color.Transparent),
            center = Offset(size.width * 0.82f, size.height * 0.24f),
            radius = size.maxDimension * 0.48f,
          ),
          radius = size.maxDimension * 0.48f,
          center = Offset(size.width * 0.82f, size.height * 0.24f),
        )
      },
  ) {
    Scaffold(
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        TopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                  width = 1.dp,
                  brush = Brush.linearGradient(listOf(studioPrimary, studioSecondary)),
                ),
                modifier = Modifier.size(34.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = studioPrimary,
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Text(
                  text = stringResource(R.string.app_name),
                  style = MaterialTheme.typography.headlineMedium,
                  fontSize = 21.sp,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Surface(
                  color = studioPrimary.copy(alpha = 0.14f),
                  shape = RoundedCornerShape(50),
                  border = BorderStroke(0.8.dp, studioPrimary.copy(alpha = 0.35f)),
                ) {
                  Text(
                    text = "STUDIO",
                    style = MaterialTheme.typography.labelSmall,
                    color = studioPrimary,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                  )
                }
              }
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
          ),
          actions = {
            IconButton(
              onClick = {
                photoPickerLauncher.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
              },
              modifier = Modifier.testTag("top_right_gallery_button"),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(38.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = stringResource(R.string.add_gallery_photo),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp),
                  )
                }
              }
            }
            IconButton(
              onClick = { viewModel.toggleFullscreenPreview(true) },
              modifier = Modifier.testTag("fullscreen_preview_button"),
            ) {
              Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                shape = CircleShape,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(38.dp),
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Rounded.Fullscreen,
                    contentDescription = stringResource(R.string.preview_fullscreen),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp),
                  )
                }
              }
            }
            Button(
              onClick = { viewModel.setApplySheetVisible(true) },
              enabled = !uiState.isApplyingWallpaper,
              shape = RoundedCornerShape(50),
              contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
              ),
              modifier = Modifier
                .padding(end = 10.dp)
                .testTag("apply_lockscreen_button"),
            ) {
              if (uiState.isApplyingWallpaper) {
                CircularProgressIndicator(
                  modifier = Modifier.size(16.dp),
                  strokeWidth = 2.dp,
                  color = MaterialTheme.colorScheme.onPrimary,
                )
              } else {
                Icon(
                  imageVector = Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  modifier = Modifier.size(16.dp),
                )
              }
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = stringResource(R.string.apply_lock_screen),
                style = MaterialTheme.typography.labelLarge,
              )
            }
          },
        )
      },
    ) { innerPadding ->
      BoxWithConstraints(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding),
      ) {
        val isWideLayout = maxWidth >= 700.dp

        if (isWideLayout) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
          ) {
            Column(
              modifier = Modifier
                .weight(0.45f)
                .fillMaxHeight(),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.Center,
            ) {
              PhonePreviewFrame(
                uiState = uiState,
                volumeStreams = volumeStreams,
                onOpenFullscreen = { viewModel.toggleFullscreenPreview(true) },
                onShortcutTap = onShortcutTap,
                onToggleMediaPlay = viewModel::toggleMediaPlaying,
                onNowBarToggleExpand = { viewModel.toggleNowBarExpanded() },
                onNowBarContinueOrPause = viewModel::continueOrPauseNowBar,
                onNowBarStop = viewModel::stopNowBar,
                onNowBarPrev = viewModel::prevNowBarTrack,
                onNowBarNext = viewModel::nextNowBarTrack,
                onNowBarSeek = viewModel::seekNowBarProgress,
                volumeHudActions = volumeHudActions,
                onMoveCustomWidget = viewModel::moveCustomWidgetBy,
                onTapCustomWidget = { viewModel.selectTab(StudioTab.WIDGETS) },
                onClockTransform = viewModel::transformClockByGesture,
                onTextItemTap = {
                  viewModel.selectTextItem(it)
                  viewModel.selectTab(StudioTab.TEXT)
                },
                onTextItemTransform = viewModel::transformCustomTextByGesture,
                modifier = Modifier
                  .weight(1f)
                  .aspectRatio(9f / 19.2f),
              )
              Spacer(modifier = Modifier.height(10.dp))
              StudioStageQuickBar(
                isHorizontal = true,
                isAmbientDim = uiState.isAmbientDimMode,
                onTestWake = viewModel::simulateSleepAndWake,
                onToggleAmbient = viewModel::toggleAmbientDim,
                onOpenFullscreen = { viewModel.toggleFullscreenPreview(true) },
              )
            }
            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.96f),
              shape = RoundedCornerShape(28.dp),
              border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                  listOf(
                    studioPrimary.copy(alpha = 0.28f),
                    MaterialTheme.colorScheme.outlineVariant,
                  ),
                ),
              ),
              tonalElevation = 2.dp,
              modifier = Modifier
                .weight(0.55f)
                .fillMaxHeight(),
            ) {
              StudioControlsPanel(
                uiState = uiState,
                onSelectTab = viewModel::selectTab,
                onPickPhoto = {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                  )
                },
                onSelectGalleryPhoto = viewModel::selectGalleryPhotoPath,
                onRemoveGalleryPhoto = viewModel::removeGalleryPhotoPath,
                onSelectCuratedWallpaper = viewModel::selectCuratedWallpaper,
                onSelectGradientWallpaper = viewModel::selectGradientWallpaper,
                onSelectWakeAnimation = viewModel::selectWakeAnimation,
                onUpdateWakeDuration = viewModel::updateWakeDuration,
                onUpdateWakeStartDelay = viewModel::updateWakeStartDelay,
                onUpdateClockWakeDelay = viewModel::updateClockWakeDelay,
                onUpdateClockWakeDuration = viewModel::updateClockWakeDuration,
                onApplyWakeTimingPreset = viewModel::applyWakeTimingPreset,
                onResetWakeTiming = viewModel::resetWakeTiming,
                onSelectClockWakeAnimation = viewModel::selectClockWakeAnimation,
                onSelectWakeEasingStyle = viewModel::selectWakeEasingStyle,
                onSelectWakeFlashEffect = viewModel::selectWakeFlashEffect,
                onSelectWakeFlashColor = viewModel::selectWakeFlashColor,
                onToggleWakeFromBlack = viewModel::toggleWakeFromBlack,
                onToggleWakeStaggerWidgets = viewModel::toggleWakeStaggerWidgets,
                onRandomizeWakeCombo = viewModel::randomizeWakeCombo,
                onTriggerWakePreview = viewModel::triggerWakeAnimationPreview,
                onSimulateSleepWake = viewModel::simulateSleepAndWake,
                onOpenApplySheet = { viewModel.setApplySheetVisible(true) },
                onUpdateBlur = viewModel::updateBackdropBlur,
                onUpdateDim = viewModel::updateBackdropDim,
                onToggleVignette = viewModel::toggleVignette,
                onSelectTint = viewModel::selectTintColor,
                onSelectClockLayout = viewModel::selectClockLayout,
                onSelectClockFrameShape = viewModel::selectClockFrameShape,
                onSelectClockFrameStyle = viewModel::selectClockFrameStyle,
                onUpdateClockFrameOpacity = viewModel::updateClockFrameOpacity,
                onSelectClockFont = viewModel::selectClockFont,
                onSelectClockColor = viewModel::selectClockColor,
                onSelectClockFillMode = viewModel::selectClockFillMode,
                onUpdateClockScale = viewModel::updateClockScale,
                onUpdateClockPosX = viewModel::updateClockPosX,
                onUpdateClockPosY = viewModel::updateClockPosY,
                onUpdateClockRotation = viewModel::updateClockRotation,
                onUpdateClockAlpha = viewModel::updateClockAlpha,
                onToggleAttachDateToClock = viewModel::toggleAttachDateToClock,
                onResetClockTransform = viewModel::resetClockTransform,
                onUpdateClockLetterSpacing = viewModel::updateClockLetterSpacing,
                onUpdateClockGlow = viewModel::updateClockGlowIntensity,
                onSelectClockVerticalAlign = viewModel::selectClockVerticalAlign,
                onToggleAnalogNumbers = viewModel::toggleAnalogNumbers,
                onRandomizeClock = viewModel::randomizeClockStyle,
                onToggle24Hour = viewModel::toggle24HourFormat,
                onToggleSeconds = viewModel::toggleShowSeconds,
                onToggleDatePill = viewModel::toggleDatePill,
                onToggleBattery = viewModel::toggleBatteryWidget,
                onToggleWeather = viewModel::toggleWeatherWidget,
                onToggleFocus = viewModel::toggleFocusWidget,
                onToggleMediaCard = viewModel::toggleMediaCard,
                onToggleNowBar = viewModel::toggleNowBar,
                onSelectNowBarStyle = viewModel::selectNowBarStyle,
                onUpdateNowBarScale = viewModel::updateNowBarScale,
                onUpdateNowBarWidth = viewModel::updateNowBarWidth,
                onApplyNowBarSizePreset = viewModel::applyNowBarSizePreset,
                onNowBarToggleExpand = { viewModel.toggleNowBarExpanded() },
                onNowBarContinueOrPause = viewModel::continueOrPauseNowBar,
                onNowBarStop = viewModel::stopNowBar,
                onNowBarNext = viewModel::nextNowBarTrack,
                onToggleSampleNotifs = viewModel::toggleSampleNotifs,
                onToggleQuotePill = viewModel::toggleQuotePill,
                onUpdateQuoteText = viewModel::updateQuoteText,
                onSelectIconPack = viewModel::selectIconPackStyle,
                onSelectIconShape = viewModel::selectIconShape,
                onUpdateIconScale = viewModel::updateIconScale,
                volumeHudActions = volumeHudActions,
                volumeStudioActions = volumeStudioActions,
                customWidgetActions = customWidgetActions,
                edgePanelActions = edgePanelActions,
                onSelectTextItem = viewModel::selectTextItem,
                onAddCustomText = viewModel::addCustomText,
                onUpdateCustomTextContent = viewModel::updateCustomTextContent,
                onUpdateCustomTextFont = viewModel::updateCustomTextFont,
                onUpdateCustomTextColor = viewModel::updateCustomTextColor,
                onUpdateCustomTextStyle = viewModel::updateCustomTextStyle,
                onUpdateCustomTextSize = viewModel::updateCustomTextSize,
                onUpdateCustomTextPosX = viewModel::updateCustomTextPosX,
                onUpdateCustomTextPosY = viewModel::updateCustomTextPosY,
                onUpdateCustomTextRotation = viewModel::updateCustomTextRotation,
                onResetCustomTextTransform = viewModel::resetCustomTextTransform,
                onDeleteCustomText = viewModel::deleteCustomText,
                onSelectLeftShortcut = viewModel::selectLeftShortcut,
                onSelectRightShortcut = viewModel::selectRightShortcut,
                onApplyPreset = viewModel::applyPreset,
                onOpenSavePresetDialog = { viewModel.setSavePresetDialogVisible(true) },
                onDeletePreset = viewModel::deleteCustomPreset,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
        } else {
          Column(modifier = Modifier.fillMaxSize()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .weight(0.46f)
                .padding(horizontal = 16.dp, vertical = 6.dp),
              contentAlignment = Alignment.Center,
            ) {
              PhonePreviewFrame(
                uiState = uiState,
                volumeStreams = volumeStreams,
                onOpenFullscreen = { viewModel.toggleFullscreenPreview(true) },
                onShortcutTap = onShortcutTap,
                onToggleMediaPlay = viewModel::toggleMediaPlaying,
                onNowBarToggleExpand = { viewModel.toggleNowBarExpanded() },
                onNowBarContinueOrPause = viewModel::continueOrPauseNowBar,
                onNowBarStop = viewModel::stopNowBar,
                onNowBarPrev = viewModel::prevNowBarTrack,
                onNowBarNext = viewModel::nextNowBarTrack,
                onNowBarSeek = viewModel::seekNowBarProgress,
                volumeHudActions = volumeHudActions,
                onMoveCustomWidget = viewModel::moveCustomWidgetBy,
                onTapCustomWidget = { viewModel.selectTab(StudioTab.WIDGETS) },
                onClockTransform = viewModel::transformClockByGesture,
                onTextItemTap = {
                  viewModel.selectTextItem(it)
                  viewModel.selectTab(StudioTab.TEXT)
                },
                onTextItemTransform = viewModel::transformCustomTextByGesture,
                modifier = Modifier
                  .fillMaxHeight()
                  .aspectRatio(9f / 19.2f),
              )

              StudioStageQuickBar(
                isHorizontal = false,
                isAmbientDim = uiState.isAmbientDimMode,
                onTestWake = viewModel::simulateSleepAndWake,
                onToggleAmbient = viewModel::toggleAmbientDim,
                onOpenFullscreen = { viewModel.toggleFullscreenPreview(true) },
                modifier = Modifier.align(Alignment.CenterEnd),
              )
            }

            Surface(
              color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.96f),
              shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
              border = BorderStroke(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                  listOf(
                    studioPrimary.copy(alpha = 0.25f),
                    studioSecondary.copy(alpha = 0.22f),
                    MaterialTheme.colorScheme.outlineVariant,
                  ),
                ),
              ),
              tonalElevation = 2.dp,
              modifier = Modifier
                .fillMaxWidth()
                .weight(0.54f),
            ) {
              StudioControlsPanel(
                uiState = uiState,
                onSelectTab = viewModel::selectTab,
                onPickPhoto = {
                  photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                  )
                },
                onSelectGalleryPhoto = viewModel::selectGalleryPhotoPath,
                onRemoveGalleryPhoto = viewModel::removeGalleryPhotoPath,
                onSelectCuratedWallpaper = viewModel::selectCuratedWallpaper,
                onSelectGradientWallpaper = viewModel::selectGradientWallpaper,
                onSelectWakeAnimation = viewModel::selectWakeAnimation,
                onUpdateWakeDuration = viewModel::updateWakeDuration,
                onUpdateWakeStartDelay = viewModel::updateWakeStartDelay,
                onUpdateClockWakeDelay = viewModel::updateClockWakeDelay,
                onUpdateClockWakeDuration = viewModel::updateClockWakeDuration,
                onApplyWakeTimingPreset = viewModel::applyWakeTimingPreset,
                onResetWakeTiming = viewModel::resetWakeTiming,
                onSelectClockWakeAnimation = viewModel::selectClockWakeAnimation,
                onSelectWakeEasingStyle = viewModel::selectWakeEasingStyle,
                onSelectWakeFlashEffect = viewModel::selectWakeFlashEffect,
                onSelectWakeFlashColor = viewModel::selectWakeFlashColor,
                onToggleWakeFromBlack = viewModel::toggleWakeFromBlack,
                onToggleWakeStaggerWidgets = viewModel::toggleWakeStaggerWidgets,
                onRandomizeWakeCombo = viewModel::randomizeWakeCombo,
                onTriggerWakePreview = viewModel::triggerWakeAnimationPreview,
                onSimulateSleepWake = viewModel::simulateSleepAndWake,
                onOpenApplySheet = { viewModel.setApplySheetVisible(true) },
                onUpdateBlur = viewModel::updateBackdropBlur,
                onUpdateDim = viewModel::updateBackdropDim,
                onToggleVignette = viewModel::toggleVignette,
                onSelectTint = viewModel::selectTintColor,
                onSelectClockLayout = viewModel::selectClockLayout,
                onSelectClockFrameShape = viewModel::selectClockFrameShape,
                onSelectClockFrameStyle = viewModel::selectClockFrameStyle,
                onUpdateClockFrameOpacity = viewModel::updateClockFrameOpacity,
                onSelectClockFont = viewModel::selectClockFont,
                onSelectClockColor = viewModel::selectClockColor,
                onSelectClockFillMode = viewModel::selectClockFillMode,
                onUpdateClockScale = viewModel::updateClockScale,
                onUpdateClockPosX = viewModel::updateClockPosX,
                onUpdateClockPosY = viewModel::updateClockPosY,
                onUpdateClockRotation = viewModel::updateClockRotation,
                onUpdateClockAlpha = viewModel::updateClockAlpha,
                onToggleAttachDateToClock = viewModel::toggleAttachDateToClock,
                onResetClockTransform = viewModel::resetClockTransform,
                onUpdateClockLetterSpacing = viewModel::updateClockLetterSpacing,
                onUpdateClockGlow = viewModel::updateClockGlowIntensity,
                onSelectClockVerticalAlign = viewModel::selectClockVerticalAlign,
                onToggleAnalogNumbers = viewModel::toggleAnalogNumbers,
                onRandomizeClock = viewModel::randomizeClockStyle,
                onToggle24Hour = viewModel::toggle24HourFormat,
                onToggleSeconds = viewModel::toggleShowSeconds,
                onToggleDatePill = viewModel::toggleDatePill,
                onToggleBattery = viewModel::toggleBatteryWidget,
                onToggleWeather = viewModel::toggleWeatherWidget,
                onToggleFocus = viewModel::toggleFocusWidget,
                onToggleMediaCard = viewModel::toggleMediaCard,
                onToggleNowBar = viewModel::toggleNowBar,
                onSelectNowBarStyle = viewModel::selectNowBarStyle,
                onUpdateNowBarScale = viewModel::updateNowBarScale,
                onUpdateNowBarWidth = viewModel::updateNowBarWidth,
                onApplyNowBarSizePreset = viewModel::applyNowBarSizePreset,
                onNowBarToggleExpand = { viewModel.toggleNowBarExpanded() },
                onNowBarContinueOrPause = viewModel::continueOrPauseNowBar,
                onNowBarStop = viewModel::stopNowBar,
                onNowBarNext = viewModel::nextNowBarTrack,
                onToggleSampleNotifs = viewModel::toggleSampleNotifs,
                onToggleQuotePill = viewModel::toggleQuotePill,
                onUpdateQuoteText = viewModel::updateQuoteText,
                onSelectIconPack = viewModel::selectIconPackStyle,
                onSelectIconShape = viewModel::selectIconShape,
                onUpdateIconScale = viewModel::updateIconScale,
                volumeHudActions = volumeHudActions,
                volumeStudioActions = volumeStudioActions,
                customWidgetActions = customWidgetActions,
                edgePanelActions = edgePanelActions,
                onSelectTextItem = viewModel::selectTextItem,
                onAddCustomText = viewModel::addCustomText,
                onUpdateCustomTextContent = viewModel::updateCustomTextContent,
                onUpdateCustomTextFont = viewModel::updateCustomTextFont,
                onUpdateCustomTextColor = viewModel::updateCustomTextColor,
                onUpdateCustomTextStyle = viewModel::updateCustomTextStyle,
                onUpdateCustomTextSize = viewModel::updateCustomTextSize,
                onUpdateCustomTextPosX = viewModel::updateCustomTextPosX,
                onUpdateCustomTextPosY = viewModel::updateCustomTextPosY,
                onUpdateCustomTextRotation = viewModel::updateCustomTextRotation,
                onResetCustomTextTransform = viewModel::resetCustomTextTransform,
                onDeleteCustomText = viewModel::deleteCustomText,
                onSelectLeftShortcut = viewModel::selectLeftShortcut,
                onSelectRightShortcut = viewModel::selectRightShortcut,
                onApplyPreset = viewModel::applyPreset,
                onOpenSavePresetDialog = { viewModel.setSavePresetDialogVisible(true) },
                onDeletePreset = viewModel::deleteCustomPreset,
                modifier = Modifier.fillMaxSize(),
              )
            }
          }
        }
      }
    }

    // Fullscreen Interactive Lock Screen Preview Overlay
    AnimatedVisibility(
      visible = uiState.isFullscreenPreview,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      BackHandler {
        viewModel.toggleFullscreenPreview(false)
      }

      Box(modifier = Modifier.fillMaxSize()) {
        LockScreenCanvas(
          config = uiState.config,
          batteryInfo = uiState.batteryInfo,
          isAmbientDimMode = uiState.isAmbientDimMode,
          isFlashlightActive = uiState.isFlashlightActive,
          isMediaPlaying = uiState.isMediaPlaying,
          isFullscreen = true,
          wakePlaybackNonce = uiState.wakePlaybackNonce,
          selectedTextId = uiState.selectedTextId,
          nowBarTrack = uiState.currentNowBarTrack,
          nowBarStatus = uiState.nowBarPlaybackStatus,
          nowBarElapsedSec = uiState.nowBarElapsedSec,
          isNowBarExpanded = uiState.isNowBarExpanded,
          volumeStreams = volumeStreams,
          isVolumePanelExpanded = uiState.isVolumePanelExpanded,
          onShortcutTap = onShortcutTap,
          onToggleMediaPlay = viewModel::toggleMediaPlaying,
          onNowBarToggleExpand = { viewModel.toggleNowBarExpanded() },
          onNowBarContinueOrPause = viewModel::continueOrPauseNowBar,
          onNowBarStop = viewModel::stopNowBar,
          onNowBarPrev = viewModel::prevNowBarTrack,
          onNowBarNext = viewModel::nextNowBarTrack,
          onNowBarSeek = viewModel::seekNowBarProgress,
          volumeHudActions = volumeHudActions,
          onMoveCustomWidget = viewModel::moveCustomWidgetBy,
          onClockTransform = viewModel::transformClockByGesture,
          onTextItemTransform = viewModel::transformCustomTextByGesture,
          onSwipeUnlock = { viewModel.toggleFullscreenPreview(false) },
          modifier = Modifier.fillMaxSize(),
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
              color = Color.Black.copy(alpha = 0.45f),
              shape = RoundedCornerShape(50),
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { viewModel.toggleAmbientDim() }
                .testTag("ambient_dim_toggle"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Brightness3,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text =
                    if (uiState.isAmbientDimMode) "AOD On"
                    else stringResource(R.string.aod_toggle_label),
                  color = Color.White,
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }

            Surface(
              color = Color.Black.copy(alpha = 0.45f),
              shape = RoundedCornerShape(50),
              modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { viewModel.simulateSleepAndWake() }
                .testTag("fullscreen_wake_button"),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.PlayArrow,
                  contentDescription = null,
                  tint = Color.White,
                  modifier = Modifier.size(16.dp),
                )
                Text(
                  text = stringResource(R.string.test_wake_animation),
                  color = Color.White,
                  style = MaterialTheme.typography.labelLarge,
                )
              }
            }
          }

          Surface(
            color = Color.Black.copy(alpha = 0.45f),
            shape = CircleShape,
          ) {
            IconButton(
              onClick = { viewModel.toggleFullscreenPreview(false) },
              modifier = Modifier.testTag("close_fullscreen_button"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Exit full preview",
                tint = Color.White,
              )
            }
          }
        }
      }
    }

    // Apply Wallpaper Bottom Sheet
    if (uiState.showApplySheet) {
      ModalBottomSheet(
        onDismissRequest = { viewModel.setApplySheetVisible(false) },
        containerColor = MaterialTheme.colorScheme.surface,
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Text(
            text = stringResource(R.string.apply_dialog_title),
            style = MaterialTheme.typography.headlineMedium,
          )
          Text(
            text = stringResource(R.string.apply_dialog_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          ApplyOptionCard(
            icon = Icons.Rounded.MotionPhotosAuto,
            title = stringResource(R.string.apply_live_wallpaper),
            subtitle = "Runs \"${uiState.config.wakeAnimation.label}\" animation every time you turn on your phone",
            onClick = { viewModel.openLiveWallpaperChooser() },
            testTag = "apply_live_wallpaper_option",
          )

          ApplyOptionCard(
            icon = Icons.Rounded.Wallpaper,
            title = stringResource(R.string.apply_clean_backdrop),
            subtitle = "Applies your wallpaper, blur, dim & tint cleanly behind Android's system clock",
            onClick = { viewModel.applyWallpaperToDevice(ApplyTargetMode.LOCK_CLEAN_BACKDROP) },
            testTag = "apply_clean_lock_option",
          )

          ApplyOptionCard(
            icon = Icons.Rounded.AutoFixHigh,
            title = stringResource(R.string.apply_with_design),
            subtitle = "Renders your custom clock, date, added text & quote directly onto the lock screen wallpaper",
            onClick = { viewModel.applyWallpaperToDevice(ApplyTargetMode.LOCK_DESIGNED) },
            testTag = "apply_designed_lock_option",
          )

          ApplyOptionCard(
            icon = Icons.Rounded.Layers,
            title = stringResource(R.string.apply_both_screens),
            subtitle = "Sets the styled backdrop on both Home & Lock screens",
            onClick = { viewModel.applyWallpaperToDevice(ApplyTargetMode.BOTH_CLEAN_BACKDROP) },
            testTag = "apply_both_option",
          )

          OutlinedButton(
            onClick = {
              viewModel.setApplySheetVisible(false)
              viewModel.openSystemLockSettings()
            },
            modifier = Modifier.fillMaxWidth(),
          ) {
            Icon(
              imageVector = Icons.Rounded.Settings,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.open_system_lock_settings))
          }

          Spacer(modifier = Modifier.height(8.dp))
        }
      }
    }

    // Save Custom Theme Dialog
    if (uiState.showSavePresetDialog) {
      var themeName by rememberSaveable { mutableStateOf("") }
      AlertDialog(
        onDismissRequest = { viewModel.setSavePresetDialogVisible(false) },
        title = { Text("Save Custom Theme") },
        text = {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
              text = "Give this lock screen look a name so you can switch back anytime.",
              style = MaterialTheme.typography.bodyMedium,
            )
            OutlinedTextField(
              value = themeName,
              onValueChange = { themeName = it.take(28) },
              label = { Text("Theme name") },
              singleLine = true,
              modifier = Modifier.fillMaxWidth(),
            )
          }
        },
        confirmButton = {
          Button(onClick = { viewModel.saveCurrentAsPreset(themeName) }) {
            Text("Save")
          }
        },
        dismissButton = {
          TextButton(onClick = { viewModel.setSavePresetDialogVisible(false) }) {
            Text("Cancel")
          }
        },
      )
    }

    // Floating Edge Handle & Slide-Out Edge AI Panel
    if (uiState.smartSelectBitmap == null) {
      EdgeFloatingHandleAndDrawer(
        config = uiState.config,
        isDrawerOpen = uiState.isEdgeDrawerOpen,
        lastExtractedText = uiState.lastExtractedText,
        onSetDrawerOpen = viewModel::setEdgeDrawerOpen,
        onOpenSmartSelect = { openDisplaySmartSelect(ocrOnly = false) },
        onOpenOcrCopy = { openDisplaySmartSelect(ocrOnly = true) },
        onPickScreenshot = {
          smartSelectPhotoLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
          )
        },
        onCopyLastText = { text ->
          viewModel.showTransientMessage("Copied: ${text.take(28)}")
        },
        onAddLastTextToLock = { text ->
          viewModel.addCustomText(text.take(90))
          viewModel.selectTab(StudioTab.TEXT)
          viewModel.showTransientMessage("Added extracted text to Lock Screen")
        },
        onOpenEdgeStudio = {
          viewModel.toggleFullscreenPreview(false)
          viewModel.selectTab(StudioTab.EDGE_PANEL)
        },
        onPinToHome = viewModel::pinEdgePanelToHomeScreen,
        modifier = Modifier.fillMaxSize(),
      )
    }

    // Floating Pinned Selection Card (if user pinned a crop to screen)
    val pinnedClip = uiState.pinnedClipBitmap
    if (pinnedClip != null && uiState.smartSelectBitmap == null) {
      PinnedSmartClipOverlay(
        bitmap = pinnedClip,
        onSave = { bmp -> viewModel.saveSmartSelectScreenshot(bmp, circular = false, rounded = false) },
        onShare = { bmp -> viewModel.shareSmartSelectScreenshot(bmp, circular = false, rounded = false) },
        onDismiss = viewModel::dismissPinnedClip,
      )
    }

    // Smart Select Overlay (Text OCR, QR, Screenshot Save/Share, Color Picker & Pin Clip)
    val capturedBitmap = uiState.smartSelectBitmap
    if (capturedBitmap != null) {
      SmartSelectOverlay(
        bitmap = capturedBitmap,
        config = uiState.config,
        smartSelectState = uiState.smartSelectState,
        initialOcrOnly = uiState.smartSelectOcrMode,
        onExtractTextBitmap = viewModel::extractTextFromRegion,
        onSaveScreenshot = viewModel::saveSmartSelectScreenshot,
        onShareScreenshot = viewModel::shareSmartSelectScreenshot,
        onShareText = viewModel::shareExtractedText,
        onUseAsLockWallpaper = viewModel::useSmartSelectAsWallpaper,
        onPinClipToScreen = viewModel::pinSmartSelectClip,
        onApplyClockColor = viewModel::applyPickedColorToClock,
        onApplyEdgeColor = viewModel::applyPickedColorToEdge,
        onPickScreenshot = {
          smartSelectPhotoLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
          )
        },
        onCopyTextFeedback = { msg -> viewModel.showTransientMessage(msg) },
        onAddTextToLockScreen = { extracted ->
          viewModel.addCustomText(extracted.take(90))
          viewModel.dismissSmartSelect()
          viewModel.selectTab(StudioTab.TEXT)
          viewModel.showTransientMessage("Extracted text added to Lock Screen")
        },
        onResetResult = viewModel::resetSmartSelectResult,
        onDismiss = viewModel::dismissSmartSelect,
      )
    }
  }
}

private fun captureViewBitmapForSmartSelect(view: View): Bitmap? {
  val width = view.width
  val height = view.height
  if (width <= 0 || height <= 0) return null
  return runCatching {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    view.draw(canvas)
    bmp
  }.getOrNull()
}

@Composable
private fun StudioStageQuickBar(
  isHorizontal: Boolean,
  isAmbientDim: Boolean,
  onTestWake: () -> Unit,
  onToggleAmbient: () -> Unit,
  onOpenFullscreen: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.88f),
    shape = RoundedCornerShape(50),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    tonalElevation = 3.dp,
    modifier = modifier,
  ) {
    if (isHorizontal) {
      Row(
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        StageQuickIcon(
          icon = Icons.Rounded.PlayArrow,
          contentDescription = stringResource(R.string.test_wake_animation),
          active = false,
          onClick = onTestWake,
          testTag = "stage_quick_wake_button",
        )
        StageQuickIcon(
          icon = Icons.Rounded.Brightness3,
          contentDescription = stringResource(R.string.aod_toggle_label),
          active = isAmbientDim,
          onClick = onToggleAmbient,
          testTag = "stage_quick_aod_button",
        )
        StageQuickIcon(
          icon = Icons.Rounded.Fullscreen,
          contentDescription = stringResource(R.string.preview_fullscreen),
          active = false,
          onClick = onOpenFullscreen,
          testTag = "stage_quick_fullscreen_button",
        )
      }
    } else {
      Column(
        modifier = Modifier.padding(vertical = 4.dp, horizontal = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        StageQuickIcon(
          icon = Icons.Rounded.PlayArrow,
          contentDescription = stringResource(R.string.test_wake_animation),
          active = false,
          onClick = onTestWake,
          testTag = "stage_quick_wake_button",
        )
        StageQuickIcon(
          icon = Icons.Rounded.Brightness3,
          contentDescription = stringResource(R.string.aod_toggle_label),
          active = isAmbientDim,
          onClick = onToggleAmbient,
          testTag = "stage_quick_aod_button",
        )
        StageQuickIcon(
          icon = Icons.Rounded.Fullscreen,
          contentDescription = stringResource(R.string.preview_fullscreen),
          active = false,
          onClick = onOpenFullscreen,
          testTag = "stage_quick_fullscreen_button",
        )
      }
    }
  }
}

@Composable
private fun StageQuickIcon(
  icon: ImageVector,
  contentDescription: String,
  active: Boolean,
  onClick: () -> Unit,
  testTag: String,
) {
  IconButton(
    onClick = onClick,
    modifier = Modifier.testTag(testTag),
  ) {
    Surface(
      color = if (active) {
        MaterialTheme.colorScheme.primaryContainer
      } else {
        Color.Transparent
      },
      shape = CircleShape,
      modifier = Modifier.size(34.dp),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = icon,
          contentDescription = contentDescription,
          tint = if (active) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
          modifier = Modifier.size(19.dp),
        )
      }
    }
  }
}

@Composable
private fun PhonePreviewFrame(
  uiState: LockCraftUiState,
  volumeStreams: VolumeStreamLevels,
  onOpenFullscreen: () -> Unit,
  onShortcutTap: (ShortcutAction) -> Unit,
  onToggleMediaPlay: () -> Unit,
  onNowBarToggleExpand: () -> Unit,
  onNowBarContinueOrPause: () -> Unit,
  onNowBarStop: () -> Unit,
  onNowBarPrev: () -> Unit,
  onNowBarNext: () -> Unit,
  onNowBarSeek: (Float) -> Unit,
  volumeHudActions: VolumeHudActions,
  onMoveCustomWidget: (Float, Float) -> Unit,
  onTapCustomWidget: () -> Unit,
  onClockTransform: (Float, Float, Float, Float) -> Unit,
  onTextItemTap: (String) -> Unit,
  onTextItemTransform: (String, Float, Float, Float, Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val frameAccent = MaterialTheme.colorScheme.primary
  Surface(
    color = Color.Transparent,
    shape = RoundedCornerShape(34.dp),
    shadowElevation = 14.dp,
    modifier = modifier
      .clip(RoundedCornerShape(34.dp))
      .background(
        Brush.linearGradient(
          listOf(
            Color(0xFF3E496B),
            Color(0xFF1A2033),
            Color(0xFF28314D),
          ),
        ),
      )
      .border(
        width = 2.dp,
        brush = Brush.linearGradient(
          listOf(
            frameAccent.copy(alpha = 0.45f),
            Color(0xFF56628A),
            Color(0xFF2D354E),
          ),
        ),
        shape = RoundedCornerShape(34.dp),
      )
      .padding(6.dp),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .clip(RoundedCornerShape(28.dp))
        .clickable(onClick = onOpenFullscreen),
    ) {
      LockScreenCanvas(
        config = uiState.config,
        batteryInfo = uiState.batteryInfo,
        isAmbientDimMode = uiState.isAmbientDimMode,
        isFlashlightActive = uiState.isFlashlightActive,
        isMediaPlaying = uiState.isMediaPlaying,
        isFullscreen = false,
        wakePlaybackNonce = uiState.wakePlaybackNonce,
        selectedTextId = uiState.selectedTextId,
        nowBarTrack = uiState.currentNowBarTrack,
        nowBarStatus = uiState.nowBarPlaybackStatus,
        nowBarElapsedSec = uiState.nowBarElapsedSec,
        isNowBarExpanded = uiState.isNowBarExpanded,
        volumeStreams = volumeStreams,
        isVolumePanelExpanded = uiState.isVolumePanelExpanded,
        onShortcutTap = onShortcutTap,
        onToggleMediaPlay = onToggleMediaPlay,
        onNowBarToggleExpand = onNowBarToggleExpand,
        onNowBarContinueOrPause = onNowBarContinueOrPause,
        onNowBarStop = onNowBarStop,
        onNowBarPrev = onNowBarPrev,
        onNowBarNext = onNowBarNext,
        onNowBarSeek = onNowBarSeek,
        volumeHudActions = volumeHudActions,
        onMoveCustomWidget = onMoveCustomWidget,
        onTapCustomWidget = onTapCustomWidget,
        onClockTransform = onClockTransform,
        onTextItemTap = onTextItemTap,
        onTextItemTransform = onTextItemTransform,
        modifier = Modifier.fillMaxSize(),
      )

      // Top camera punch-hole pill detail
      Box(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(top = 6.dp)
          .width(24.dp)
          .height(7.dp)
          .clip(RoundedCornerShape(50))
          .background(Color.Black.copy(alpha = 0.92f))
          .border(0.5.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50)),
      )
    }
  }
}

@Composable
private fun ApplyOptionCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  onClick: () -> Unit,
  testTag: String,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh,
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .testTag(testTag)
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.size(44.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(21.dp),
          )
        }
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Icon(
        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}
