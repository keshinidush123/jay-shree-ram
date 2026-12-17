package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MotionPhotosAuto
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.ClockFillMode
import com.example.model.ClockFont
import com.example.model.ClockFrameShape
import com.example.model.ClockFrameStyle
import com.example.model.ClockLayout
import com.example.model.ClockVerticalAlign
import com.example.model.ClockWakeAnimation
import com.example.model.IconPackStyle
import com.example.model.LockCraftCatalog
import com.example.model.LockIconShape
import com.example.model.LockScreenConfig
import com.example.model.LockScreenPreset
import com.example.model.LockScreenTextItem
import com.example.model.LockTextStyle
import com.example.model.NowBarPlaybackStatus
import com.example.model.NowBarStyle
import com.example.model.ShortcutAction
import com.example.model.WakeEasingStyle
import com.example.model.WakeFlashEffect
import com.example.model.WakeTimingPreset
import com.example.model.WallpaperKind
import com.example.model.WallpaperWakeAnimation
import com.example.ui.LockCraftUiState
import com.example.ui.StudioTab
import java.io.File
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun StudioControlsPanel(
  uiState: LockCraftUiState,
  onSelectTab: (StudioTab) -> Unit,
  onPickPhoto: () -> Unit,
  onSelectGalleryPhoto: (String) -> Unit,
  onRemoveGalleryPhoto: (String) -> Unit,
  onSelectCuratedWallpaper: (String) -> Unit,
  onSelectGradientWallpaper: (String) -> Unit,
  onSelectWakeAnimation: (WallpaperWakeAnimation) -> Unit,
  onUpdateWakeDuration: (Int) -> Unit,
  onUpdateWakeStartDelay: (Int) -> Unit,
  onUpdateClockWakeDelay: (Int) -> Unit,
  onUpdateClockWakeDuration: (Int) -> Unit,
  onApplyWakeTimingPreset: (WakeTimingPreset) -> Unit,
  onResetWakeTiming: () -> Unit,
  onSelectClockWakeAnimation: (ClockWakeAnimation) -> Unit,
  onSelectWakeEasingStyle: (WakeEasingStyle) -> Unit,
  onSelectWakeFlashEffect: (WakeFlashEffect) -> Unit,
  onSelectWakeFlashColor: (Long) -> Unit,
  onToggleWakeFromBlack: (Boolean) -> Unit,
  onToggleWakeStaggerWidgets: (Boolean) -> Unit,
  onRandomizeWakeCombo: () -> Unit,
  onTriggerWakePreview: () -> Unit,
  onSimulateSleepWake: () -> Unit,
  onOpenApplySheet: () -> Unit,
  onUpdateBlur: (Float) -> Unit,
  onUpdateDim: (Float) -> Unit,
  onToggleVignette: (Boolean) -> Unit,
  onSelectTint: (Long) -> Unit,
  onSelectClockLayout: (ClockLayout) -> Unit,
  onSelectClockFrameShape: (ClockFrameShape) -> Unit,
  onSelectClockFrameStyle: (ClockFrameStyle) -> Unit,
  onUpdateClockFrameOpacity: (Float) -> Unit,
  onSelectClockFont: (ClockFont) -> Unit,
  onSelectClockColor: (Long) -> Unit,
  onSelectClockFillMode: (ClockFillMode) -> Unit,
  onUpdateClockScale: (Float) -> Unit,
  onUpdateClockPosX: (Float) -> Unit,
  onUpdateClockPosY: (Float) -> Unit,
  onUpdateClockRotation: (Float) -> Unit,
  onUpdateClockAlpha: (Float) -> Unit,
  onToggleAttachDateToClock: (Boolean) -> Unit,
  onResetClockTransform: () -> Unit,
  onUpdateClockLetterSpacing: (Float) -> Unit,
  onUpdateClockGlow: (Float) -> Unit,
  onSelectClockVerticalAlign: (ClockVerticalAlign) -> Unit,
  onToggleAnalogNumbers: (Boolean) -> Unit,
  onRandomizeClock: () -> Unit,
  onToggle24Hour: (Boolean) -> Unit,
  onToggleSeconds: (Boolean) -> Unit,
  onToggleDatePill: (Boolean) -> Unit,
  onToggleBattery: (Boolean) -> Unit,
  onToggleWeather: (Boolean) -> Unit,
  onToggleFocus: (Boolean) -> Unit,
  onToggleMediaCard: (Boolean) -> Unit,
  onToggleNowBar: (Boolean) -> Unit,
  onSelectNowBarStyle: (NowBarStyle) -> Unit,
  onUpdateNowBarScale: (Float) -> Unit,
  onUpdateNowBarWidth: (Float) -> Unit,
  onApplyNowBarSizePreset: (Float, Float) -> Unit,
  onNowBarToggleExpand: () -> Unit,
  onNowBarContinueOrPause: () -> Unit,
  onNowBarStop: () -> Unit,
  onNowBarNext: () -> Unit,
  onToggleSampleNotifs: (Boolean) -> Unit,
  onToggleQuotePill: (Boolean) -> Unit,
  onUpdateQuoteText: (String) -> Unit,
  onSelectIconPack: (IconPackStyle) -> Unit,
  onSelectIconShape: (LockIconShape) -> Unit,
  onUpdateIconScale: (Float) -> Unit,
  volumeHudActions: VolumeHudActions,
  volumeStudioActions: VolumePanelStudioActions,
  customWidgetActions: CustomWidgetStudioActions,
  edgePanelActions: EdgePanelStudioActions,
  onSelectTextItem: (String?) -> Unit,
  onAddCustomText: (String) -> Unit,
  onUpdateCustomTextContent: (String, String) -> Unit,
  onUpdateCustomTextFont: (String, ClockFont) -> Unit,
  onUpdateCustomTextColor: (String, Long) -> Unit,
  onUpdateCustomTextStyle: (String, LockTextStyle) -> Unit,
  onUpdateCustomTextSize: (String, Float) -> Unit,
  onUpdateCustomTextPosX: (String, Float) -> Unit,
  onUpdateCustomTextPosY: (String, Float) -> Unit,
  onUpdateCustomTextRotation: (String, Float) -> Unit,
  onResetCustomTextTransform: (String) -> Unit,
  onDeleteCustomText: (String) -> Unit,
  onSelectLeftShortcut: (ShortcutAction) -> Unit,
  onSelectRightShortcut: (ShortcutAction) -> Unit,
  onApplyPreset: (LockScreenPreset) -> Unit,
  onOpenSavePresetDialog: () -> Unit,
  onDeletePreset: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tabListState = rememberLazyListState()
  val selectedTabIndex = StudioTab.entries.indexOf(uiState.selectedTab).coerceAtLeast(0)

  LaunchedEffect(selectedTabIndex) {
    tabListState.animateScrollToItem(selectedTabIndex)
  }

  Column(modifier = modifier) {
    // Sleek Pill Capsule Studio Navigation Bar
    LazyRow(
      state = tabListState,
      contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      items(StudioTab.entries, key = { it.name }) { tab ->
        val selected = tab == uiState.selectedTab
        val icon = studioTabIcon(tab)
        val pillBg by animateColorAsState(
          targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
          } else {
            MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
          },
          label = "tab_pill_bg",
        )
        val pillBorder by animateColorAsState(
          targetValue = if (selected) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f)
          } else {
            MaterialTheme.colorScheme.outlineVariant
          },
          label = "tab_pill_border",
        )
        val pillContentColor by animateColorAsState(
          targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant
          },
          label = "tab_pill_content",
        )

        Surface(
          color = pillBg,
          shape = RoundedCornerShape(50),
          border = BorderStroke(if (selected) 1.25.dp else 1.dp, pillBorder),
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable { onSelectTab(tab) }
            .testTag("tab_${tab.name.lowercase()}"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = pillContentColor,
              modifier = Modifier.size(17.dp),
            )
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelLarge,
              color = pillContentColor,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            )
          }
        }
      }
    }

    HorizontalDivider(
      color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
      thickness = 1.dp,
    )

    val scrollState = rememberScrollState()
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(scrollState)
        .padding(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      StudioTabHeroBanner(tab = uiState.selectedTab)

      when (uiState.selectedTab) {
        StudioTab.BACKDROP ->
          BackdropControls(
            config = uiState.config,
            userGalleryPaths = uiState.userGalleryPaths,
            onPickPhoto = onPickPhoto,
            onSelectGalleryPhoto = onSelectGalleryPhoto,
            onRemoveGalleryPhoto = onRemoveGalleryPhoto,
            onSelectCurated = onSelectCuratedWallpaper,
            onSelectGradient = onSelectGradientWallpaper,
            onOpenWakeTab = { onSelectTab(StudioTab.WAKE) },
            onTriggerWakePreview = onTriggerWakePreview,
            onUpdateBlur = onUpdateBlur,
            onUpdateDim = onUpdateDim,
            onToggleVignette = onToggleVignette,
            onSelectTint = onSelectTint,
          )
        StudioTab.WAKE ->
          WakeUpControls(
            config = uiState.config,
            onSelectWakeAnimation = onSelectWakeAnimation,
            onUpdateWakeDuration = onUpdateWakeDuration,
            onUpdateWakeStartDelay = onUpdateWakeStartDelay,
            onUpdateClockWakeDelay = onUpdateClockWakeDelay,
            onUpdateClockWakeDuration = onUpdateClockWakeDuration,
            onApplyWakeTimingPreset = onApplyWakeTimingPreset,
            onResetWakeTiming = onResetWakeTiming,
            onSelectClockWakeAnimation = onSelectClockWakeAnimation,
            onSelectWakeEasingStyle = onSelectWakeEasingStyle,
            onSelectWakeFlashEffect = onSelectWakeFlashEffect,
            onSelectWakeFlashColor = onSelectWakeFlashColor,
            onToggleWakeFromBlack = onToggleWakeFromBlack,
            onToggleWakeStaggerWidgets = onToggleWakeStaggerWidgets,
            onRandomizeWakeCombo = onRandomizeWakeCombo,
            onTriggerWakePreview = onTriggerWakePreview,
            onSimulateSleepWake = onSimulateSleepWake,
            onOpenApplySheet = onOpenApplySheet,
          )
        StudioTab.CLOCK ->
          ClockControls(
            config = uiState.config,
            onSelectLayout = onSelectClockLayout,
            onSelectFrameShape = onSelectClockFrameShape,
            onSelectFrameStyle = onSelectClockFrameStyle,
            onUpdateFrameOpacity = onUpdateClockFrameOpacity,
            onSelectFont = onSelectClockFont,
            onSelectColor = onSelectClockColor,
            onSelectFillMode = onSelectClockFillMode,
            onUpdateScale = onUpdateClockScale,
            onUpdatePosX = onUpdateClockPosX,
            onUpdatePosY = onUpdateClockPosY,
            onUpdateRotation = onUpdateClockRotation,
            onUpdateAlpha = onUpdateClockAlpha,
            onToggleAttachDate = onToggleAttachDateToClock,
            onResetTransform = onResetClockTransform,
            onUpdateLetterSpacing = onUpdateClockLetterSpacing,
            onUpdateGlow = onUpdateClockGlow,
            onSelectVerticalAlign = onSelectClockVerticalAlign,
            onToggleAnalogNumbers = onToggleAnalogNumbers,
            onRandomize = onRandomizeClock,
            onToggle24Hour = onToggle24Hour,
            onToggleSeconds = onToggleSeconds,
          )
        StudioTab.TEXT ->
          TextControls(
            config = uiState.config,
            selectedTextId = uiState.selectedTextId,
            onSelectTextItem = onSelectTextItem,
            onAddCustomText = onAddCustomText,
            onUpdateContent = onUpdateCustomTextContent,
            onUpdateFont = onUpdateCustomTextFont,
            onUpdateColor = onUpdateCustomTextColor,
            onUpdateStyle = onUpdateCustomTextStyle,
            onUpdateSize = onUpdateCustomTextSize,
            onUpdatePosX = onUpdateCustomTextPosX,
            onUpdatePosY = onUpdateCustomTextPosY,
            onUpdateRotation = onUpdateCustomTextRotation,
            onResetTransform = onResetCustomTextTransform,
            onDeleteText = onDeleteCustomText,
          )
        StudioTab.WIDGETS ->
          WidgetsControls(
            config = uiState.config,
            batteryInfo = uiState.batteryInfo,
            nowBarTrack = uiState.currentNowBarTrack,
            customWidgetActions = customWidgetActions,
            nowBarStatus = uiState.nowBarPlaybackStatus,
            isNowBarExpanded = uiState.isNowBarExpanded,
            nowBarTrackTitle = uiState.currentNowBarTrack.title,
            onToggleNowBar = onToggleNowBar,
            onSelectNowBarStyle = onSelectNowBarStyle,
            onUpdateNowBarScale = onUpdateNowBarScale,
            onUpdateNowBarWidth = onUpdateNowBarWidth,
            onApplyNowBarSizePreset = onApplyNowBarSizePreset,
            onNowBarToggleExpand = onNowBarToggleExpand,
            onNowBarContinueOrPause = onNowBarContinueOrPause,
            onNowBarStop = onNowBarStop,
            onNowBarNext = onNowBarNext,
            onToggleDatePill = onToggleDatePill,
            onToggleBattery = onToggleBattery,
            onToggleWeather = onToggleWeather,
            onToggleFocus = onToggleFocus,
            onToggleMediaCard = onToggleMediaCard,
            onToggleSampleNotifs = onToggleSampleNotifs,
            onToggleQuotePill = onToggleQuotePill,
            onUpdateQuoteText = onUpdateQuoteText,
          )
        StudioTab.EDGE_PANEL ->
          EdgePanelStudioSection(
            config = uiState.config,
            lastExtractedText = uiState.lastExtractedText,
            actions = edgePanelActions,
          )
        StudioTab.PANELS ->
          PanelsAndIconsControls(
            config = uiState.config,
            streams = VolumeStreamLevels(
              media = uiState.volumeLevel,
              ring = uiState.ringVolumeLevel,
              notif = uiState.notifVolumeLevel,
              alarm = uiState.alarmVolumeLevel,
              isMuted = uiState.isVolumeMuted,
              ringerMode = uiState.volumeRingerMode,
            ),
            isVolumePanelExpanded = uiState.isVolumePanelExpanded,
            onSelectIconPack = onSelectIconPack,
            onSelectIconShape = onSelectIconShape,
            onUpdateIconScale = onUpdateIconScale,
            hudActions = volumeHudActions,
            studioActions = volumeStudioActions,
          )
        StudioTab.SHORTCUTS ->
          ShortcutsControls(
            config = uiState.config,
            onSelectLeft = onSelectLeftShortcut,
            onSelectRight = onSelectRightShortcut,
          )
        StudioTab.THEMES ->
          ThemesControls(
            builtInPresets = uiState.builtInPresets,
            savedPresets = uiState.savedPresets,
            onApplyPreset = onApplyPreset,
            onOpenSaveDialog = onOpenSavePresetDialog,
            onDeletePreset = onDeletePreset,
          )
      }
      Spacer(modifier = Modifier.height(14.dp).navigationBarsPadding())
    }
  }
}

private fun studioTabIcon(tab: StudioTab): ImageVector =
  when (tab) {
    StudioTab.BACKDROP -> Icons.Rounded.Image
    StudioTab.WAKE -> Icons.Rounded.Bolt
    StudioTab.CLOCK -> Icons.Rounded.Schedule
    StudioTab.TEXT -> Icons.Rounded.TextFields
    StudioTab.WIDGETS -> Icons.Rounded.AutoAwesome
    StudioTab.EDGE_PANEL -> Icons.Rounded.CropFree
    StudioTab.PANELS -> Icons.Rounded.Tune
    StudioTab.SHORTCUTS -> Icons.Rounded.TouchApp
    StudioTab.THEMES -> Icons.Rounded.BookmarkAdd
  }

@Composable
private fun StudioTabHeroBanner(tab: StudioTab) {
  val (title, subtitle) = when (tab) {
    StudioTab.BACKDROP -> "Backdrop & Atmosphere" to "Pick a wallpaper, photo, blur, dim & tint layer"
    StudioTab.WAKE -> "Wake-Up Motion Studio" to "Choreograph screen-on speed, glow & clock reveal"
    StudioTab.CLOCK -> "Clock Face Designer" to "Switch layouts, frames, fonts & drag directly on screen"
    StudioTab.TEXT -> "Custom Lock Typography" to "Write & place personal notes or Gujarati quotes anywhere"
    StudioTab.WIDGETS -> "Home & Lock Widgets" to "Customize interactive widgets, Now Bar & pin to Home"
    StudioTab.EDGE_PANEL -> "Edge Panel & Smart Select" to "Home edge bar, Screenshot Crop, Pin Clip & Offline Text OCR"
    StudioTab.PANELS -> "Icon Pack & Volume HUD" to "Style shortcut icons & build a floating volume panel"
    StudioTab.SHORTCUTS -> "Corner Quick Actions" to "Assign bottom left & right quick-launch tools"
    StudioTab.THEMES -> "Curated & Saved Looks" to "One-tap studio presets & your personal saved themes"
  }

  Surface(
    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
    shape = RoundedCornerShape(18.dp),
    border = BorderStroke(
      width = 1.dp,
      brush = Brush.horizontalGradient(
        listOf(
          MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
          MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f),
          MaterialTheme.colorScheme.outlineVariant,
        ),
      ),
    ),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.size(38.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = studioTabIcon(tab),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun BackdropControls(
  config: LockScreenConfig,
  userGalleryPaths: List<String>,
  onPickPhoto: () -> Unit,
  onSelectGalleryPhoto: (String) -> Unit,
  onRemoveGalleryPhoto: (String) -> Unit,
  onSelectCurated: (String) -> Unit,
  onSelectGradient: (String) -> Unit,
  onOpenWakeTab: () -> Unit,
  onTriggerWakePreview: () -> Unit,
  onUpdateBlur: (Float) -> Unit,
  onUpdateDim: (Float) -> Unit,
  onToggleVignette: (Boolean) -> Unit,
  onSelectTint: (Long) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    SectionHeading("Your Gallery & Backdrops")
    FilledTonalButton(
      onClick = onPickPhoto,
      modifier = Modifier.testTag("pick_photo_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.PhotoLibrary,
        contentDescription = null,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(stringResource(R.string.pick_from_gallery))
    }
  }

  if (userGalleryPaths.isNotEmpty()) {
    LazyRow(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      contentPadding = PaddingValues(vertical = 2.dp),
    ) {
      items(userGalleryPaths, key = { it }) { path ->
        val selected =
          config.wallpaperKind == WallpaperKind.CUSTOM_PHOTO &&
            config.customPhotoUri == path
        Surface(
          shape = RoundedCornerShape(16.dp),
          border =
            if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
            else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier
            .width(86.dp)
            .height(126.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onSelectGalleryPhoto(path) },
        ) {
          Box(modifier = Modifier.fillMaxSize()) {
            AsyncImage(
              model = File(path),
              contentDescription = "Gallery wallpaper",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .minimumInteractiveComponentSize()
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable { onRemoveGalleryPhoto(path) },
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Remove photo",
                tint = Color.White,
                modifier = Modifier.size(15.dp),
              )
            }
            if (selected) {
              Box(
                modifier = Modifier
                  .align(Alignment.BottomEnd)
                  .padding(6.dp)
                  .size(22.dp)
                  .clip(CircleShape)
                  .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = "Selected",
                  tint = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.size(14.dp),
                )
              }
            }
          }
        }
      }
    }
  }

  LazyRow(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    contentPadding = PaddingValues(vertical = 2.dp),
  ) {
    items(LockCraftCatalog.curatedWallpapers, key = { it.id }) { item ->
      val selected =
        config.wallpaperKind == WallpaperKind.CURATED_IMAGE &&
          config.curatedWallpaperId == item.id
      Surface(
        shape = RoundedCornerShape(16.dp),
        border =
          if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
          else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
          .testTag("curated_wall_${item.id}")
          .width(86.dp)
          .height(126.dp)
          .clip(RoundedCornerShape(16.dp))
          .clickable { onSelectCurated(item.id) },
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          Image(
            painter = painterResource(id = item.drawableRes),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .align(Alignment.BottomCenter)
              .background(Color.Black.copy(alpha = 0.55f))
              .padding(horizontal = 6.dp, vertical = 4.dp),
          ) {
            Text(
              text = item.title,
              color = Color.White,
              fontSize = 10.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          if (selected) {
            Box(
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
              contentAlignment = Alignment.Center,
            ) {
              Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Selected",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }
      }
    }
  }

  SectionHeading("Ambient Gradients")
  LazyRow(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    contentPadding = PaddingValues(vertical = 2.dp),
  ) {
    items(LockCraftCatalog.gradientWallpapers, key = { it.id }) { item ->
      val selected =
        config.wallpaperKind == WallpaperKind.GRADIENT_MESH &&
          config.gradientWallpaperId == item.id
      Surface(
        shape = RoundedCornerShape(16.dp),
        border =
          if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
          else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
          .testTag("gradient_wall_${item.id}")
          .width(86.dp)
          .height(92.dp)
          .clip(RoundedCornerShape(16.dp))
          .clickable { onSelectGradient(item.id) },
      ) {
        Box(modifier = Modifier.fillMaxSize()) {
          Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
              brush = Brush.linearGradient(
                colors = listOf(
                  Color(item.topColorHex),
                  Color(item.middleColorHex),
                  Color(item.bottomColorHex),
                ),
                start = Offset.Zero,
                end = Offset(size.width * 0.4f, size.height),
              ),
            )
          }
          Row(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .fillMaxWidth()
              .background(Color.Black.copy(alpha = 0.45f))
              .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Icon(
              imageVector = Icons.Rounded.Gradient,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(11.dp),
            )
            Text(
              text = item.title,
              color = Color.White,
              fontSize = 10.sp,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }
  }

  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onOpenWakeTab),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.Bolt,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Wakeup: ${config.wakeAnimation.label} • ${config.clockWakeAnimation.label}",
          style = MaterialTheme.typography.titleMedium,
        )
        Text(
          text = "Tap to customize screen-on motion, flash & clock reveal",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      FilledTonalButton(
        onClick = onTriggerWakePreview,
        modifier = Modifier.testTag("backdrop_quick_wake_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.PlayArrow,
          contentDescription = null,
          modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(stringResource(R.string.test_wake_animation))
      }
    }
  }

  SectionHeading("Atmosphere & Tint")
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    SliderRow(
      label = "Backdrop Blur",
      valueText = "${config.backdropBlurDp.roundToInt()} dp",
      value = config.backdropBlurDp,
      valueRange = 0f..24f,
      onValueChange = onUpdateBlur,
    )
    SliderRow(
      label = "Dim Scrim",
      valueText = "${(config.backdropDimAlpha * 100).roundToInt()}%",
      value = config.backdropDimAlpha,
      valueRange = 0f..0.65f,
      onValueChange = onUpdateDim,
    )
    ToggleRow(
      label = "Edge Vignette",
      subtitle = "Improves clock legibility at top & bottom",
      checked = config.vignetteEnabled,
      onCheckedChange = onToggleVignette,
    )
  }

  Row(
    horizontalArrangement = Arrangement.spacedBy(10.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = "Color Wash",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    LockCraftCatalog.tintOptions.forEach { option ->
      val selected = config.tintColorHex == option.colorHex
      val displayColor =
        if (option.colorHex == 0L) MaterialTheme.colorScheme.surfaceVariant
        else Color(option.colorHex).copy(alpha = 0.9f)
      Box(
        modifier = Modifier
          .minimumInteractiveComponentSize()
          .size(34.dp)
          .clip(CircleShape)
          .background(displayColor)
          .border(
            width = if (selected) 2.dp else 1.dp,
            color =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline,
            shape = CircleShape,
          )
          .clickable { onSelectTint(option.colorHex) },
        contentAlignment = Alignment.Center,
      ) {
        if (option.colorHex == 0L) {
          Text("Off", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else if (selected) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = option.label,
            tint = Color.White,
            modifier = Modifier.size(16.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun WakeUpControls(
  config: LockScreenConfig,
  onSelectWakeAnimation: (WallpaperWakeAnimation) -> Unit,
  onUpdateWakeDuration: (Int) -> Unit,
  onUpdateWakeStartDelay: (Int) -> Unit,
  onUpdateClockWakeDelay: (Int) -> Unit,
  onUpdateClockWakeDuration: (Int) -> Unit,
  onApplyWakeTimingPreset: (WakeTimingPreset) -> Unit,
  onResetWakeTiming: () -> Unit,
  onSelectClockWakeAnimation: (ClockWakeAnimation) -> Unit,
  onSelectWakeEasingStyle: (WakeEasingStyle) -> Unit,
  onSelectWakeFlashEffect: (WakeFlashEffect) -> Unit,
  onSelectWakeFlashColor: (Long) -> Unit,
  onToggleWakeFromBlack: (Boolean) -> Unit,
  onToggleWakeStaggerWidgets: (Boolean) -> Unit,
  onRandomizeWakeCombo: () -> Unit,
  onTriggerWakePreview: () -> Unit,
  onSimulateSleepWake: () -> Unit,
  onOpenApplySheet: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    FilledTonalButton(
      onClick = onSimulateSleepWake,
      modifier = Modifier
        .weight(1f)
        .testTag("simulate_sleep_wake_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.PowerSettingsNew,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(stringResource(R.string.simulate_sleep_wake))
    }
    OutlinedButton(
      onClick = onTriggerWakePreview,
      modifier = Modifier.testTag("test_wake_animation_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.PlayArrow,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(stringResource(R.string.test_wake_animation))
    }
    OutlinedButton(
      onClick = onRandomizeWakeCombo,
      modifier = Modifier.testTag("randomize_wake_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Shuffle,
        contentDescription = "Mix wake animations",
        modifier = Modifier.size(16.dp),
      )
    }
  }

  SectionHeading("Wallpaper Wake Animation")
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(WallpaperWakeAnimation.entries, key = { it.name }) { anim ->
      FilterChip(
        selected = config.wakeAnimation == anim,
        onClick = { onSelectWakeAnimation(anim) },
        label = { Text(anim.label) },
        modifier = Modifier.testTag("wake_anim_${anim.name.lowercase()}"),
      )
    }
  }
  Text(
    text = config.wakeAnimation.description,
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )

  SectionHeading("Clock & Widget Wake Reveal")
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(ClockWakeAnimation.entries, key = { it.name }) { anim ->
      FilterChip(
        selected = config.clockWakeAnimation == anim,
        onClick = { onSelectClockWakeAnimation(anim) },
        label = { Text(anim.label) },
        modifier = Modifier.testTag("clock_wake_${anim.name.lowercase()}"),
      )
    }
  }
  Text(
    text = config.clockWakeAnimation.description,
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )

  SectionHeading("Wake Light & Edge Flash")
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(WakeFlashEffect.entries, key = { it.name }) { effect ->
      FilterChip(
        selected = config.wakeFlashEffect == effect,
        onClick = { onSelectWakeFlashEffect(effect) },
        label = { Text(effect.label) },
        modifier = Modifier.testTag("wake_flash_${effect.name.lowercase()}"),
      )
    }
  }
  Text(
    text = config.wakeFlashEffect.description,
    style = MaterialTheme.typography.bodyMedium,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
  )

  AnimatedVisibility(
    visible = config.wakeFlashEffect != WakeFlashEffect.NONE &&
      config.wakeFlashEffect != WakeFlashEffect.RAINBOW_BORDER,
  ) {
    Row(
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Glow Color",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      LockCraftCatalog.wakeLightSwatches.forEach { swatch ->
        val selected = config.wakeFlashColorHex == swatch.colorHex
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(CircleShape)
            .background(Color(swatch.colorHex))
            .border(
              width = if (selected) 2.5.dp else 1.dp,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
              shape = CircleShape,
            )
            .clickable { onSelectWakeFlashColor(swatch.colorHex) },
          contentAlignment = Alignment.Center,
        ) {
          if (selected) {
            Icon(
              imageVector = Icons.Rounded.Check,
              contentDescription = swatch.label,
              tint = Color(0xFF11131E),
              modifier = Modifier.size(16.dp),
            )
          }
        }
      }
    }
  }

  SectionHeading("Motion Curve")
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(WakeEasingStyle.entries, key = { it.name }) { easing ->
      FilterChip(
        selected = config.wakeEasingStyle == easing,
        onClick = { onSelectWakeEasingStyle(easing) },
        label = { Text(easing.label) },
        modifier = Modifier.testTag("wake_easing_${easing.name.lowercase()}"),
      )
    }
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    SectionHeading("Wakeup Timing & Delays")
    OutlinedButton(
      onClick = onResetWakeTiming,
      modifier = Modifier.testTag("reset_wake_timing_button"),
    ) {
      Text("Reset Timing")
    }
  }

  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(WakeTimingPreset.entries, key = { it.name }) { preset ->
      val selected =
        config.wakeAnimDurationMs == preset.wallpaperDurationMs &&
          config.wakeStartDelayMs == preset.startDelayMs &&
          config.clockWakeDelayMs == preset.clockDelayMs &&
          config.clockWakeDurationMs == preset.clockDurationMs
      FilterChip(
        selected = selected,
        onClick = { onApplyWakeTimingPreset(preset) },
        label = { Text(preset.label) },
        modifier = Modifier.testTag("wake_timing_preset_${preset.name.lowercase()}"),
      )
    }
  }

  WakeTimingTimelineCard(config = config)

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    SliderRow(
      label = "Start Delay (Wait before wake)",
      valueText = formatMs(config.wakeStartDelayMs),
      value = config.wakeStartDelayMs.toFloat(),
      valueRange = 0f..800f,
      onValueChange = { onUpdateWakeStartDelay(it.roundToInt()) },
    )
    SliderRow(
      label = "Wallpaper Duration",
      valueText = formatMs(config.wakeAnimDurationMs),
      value = config.wakeAnimDurationMs.toFloat(),
      valueRange = 250f..3500f,
      onValueChange = { onUpdateWakeDuration(it.roundToInt()) },
    )
    SliderRow(
      label = "Clock Entrance Delay",
      valueText = formatMs(config.clockWakeDelayMs),
      value = config.clockWakeDelayMs.toFloat(),
      valueRange = 0f..700f,
      onValueChange = { onUpdateClockWakeDelay(it.roundToInt()) },
    )
    SliderRow(
      label = "Clock Reveal Speed",
      valueText = formatMs(config.clockWakeDurationMs),
      value = config.clockWakeDurationMs.toFloat(),
      valueRange = 250f..1800f,
      onValueChange = { onUpdateClockWakeDuration(it.roundToInt()) },
    )
  }

  SectionHeading("Wakeup Behavior Options")
  ToggleRow(
    label = "Wake from Screen-Off (Black)",
    subtitle = "Fade up cleanly from deep sleep instead of a dimmed frame",
    checked = config.wakeFromBlack,
    onCheckedChange = onToggleWakeFromBlack,
  )
  ToggleRow(
    label = "Stagger Clock Before Widgets",
    subtitle = "Clock locks in first, then date, widgets & shortcuts glide in",
    checked = config.wakeStaggerWidgets,
    onCheckedChange = onToggleWakeStaggerWidgets,
  )

  Surface(
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onOpenApplySheet)
      .testTag("wake_tab_apply_live_card"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Icon(
        imageVector = Icons.Rounded.MotionPhotosAuto,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(22.dp),
      )
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = "Use Live Wakeup on Your Phone",
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Tap to apply this animated wakeup wallpaper via LockCraft Live Wallpaper",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun ClockControls(
  config: LockScreenConfig,
  onSelectLayout: (ClockLayout) -> Unit,
  onSelectFrameShape: (ClockFrameShape) -> Unit,
  onSelectFrameStyle: (ClockFrameStyle) -> Unit,
  onUpdateFrameOpacity: (Float) -> Unit,
  onSelectFont: (ClockFont) -> Unit,
  onSelectColor: (Long) -> Unit,
  onSelectFillMode: (ClockFillMode) -> Unit,
  onUpdateScale: (Float) -> Unit,
  onUpdatePosX: (Float) -> Unit,
  onUpdatePosY: (Float) -> Unit,
  onUpdateRotation: (Float) -> Unit,
  onUpdateAlpha: (Float) -> Unit,
  onToggleAttachDate: (Boolean) -> Unit,
  onResetTransform: () -> Unit,
  onUpdateLetterSpacing: (Float) -> Unit,
  onUpdateGlow: (Float) -> Unit,
  onSelectVerticalAlign: (ClockVerticalAlign) -> Unit,
  onToggleAnalogNumbers: (Boolean) -> Unit,
  onRandomize: () -> Unit,
  onToggle24Hour: (Boolean) -> Unit,
  onToggleSeconds: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    SectionHeading("Clock Face")
    FilledTonalButton(
      onClick = onRandomize,
      modifier = Modifier.testTag("randomize_clock_button"),
    ) {
      Icon(
        imageVector = Icons.Rounded.Shuffle,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text("Mix & Match")
    }
  }

  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(ClockLayout.entries, key = { it.name }) { layout ->
      val selected = config.clockLayout == layout
      val previewTint =
        if (selected) MaterialTheme.colorScheme.onPrimaryContainer
        else MaterialTheme.colorScheme.onSurface
      val previewAccent = MaterialTheme.colorScheme.primary
      Surface(
        color =
          if (selected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        border =
          if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
          else null,
        modifier = Modifier
          .testTag("clock_layout_${layout.name.lowercase()}")
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(16.dp))
          .clickable { onSelectLayout(layout) },
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          ClockFaceMiniGlyph(
            layout = layout,
            tint = previewTint,
            accent = previewAccent,
            fontFamily = config.clockFont.fontFamily,
          )
          Text(
            text = layout.label,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color =
              if (selected) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }

  SectionHeading("Clock Frame Shape")
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(ClockFrameShape.entries, key = { it.name }) { shape ->
      val selected = config.clockFrameShape == shape
      val composeShape = resolveClockComposeShape(shape, 0.55f)
      Surface(
        color =
          if (selected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        border =
          if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
          else null,
        modifier = Modifier
          .testTag("clock_shape_${shape.name.lowercase()}")
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(14.dp))
          .clickable { onSelectFrameShape(shape) },
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          Box(
            modifier = Modifier
              .size(26.dp)
              .clip(composeShape)
              .background(
                if (shape == ClockFrameShape.NONE) Color.Transparent
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
              )
              .border(
                width = 1.4.dp,
                color =
                  if (selected) MaterialTheme.colorScheme.primary
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                shape = composeShape,
              ),
          )
          Text(
            text = shape.label,
            fontSize = 11.sp,
            color =
              if (selected) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }

  AnimatedVisibility(visible = config.clockFrameShape != ClockFrameShape.NONE) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SectionHeading("Frame Finish")
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(ClockFrameStyle.entries, key = { it.name }) { style ->
          FilterChip(
            selected = config.clockFrameStyle == style,
            onClick = { onSelectFrameStyle(style) },
            label = { Text(style.label) },
          )
        }
      }
      SliderRow(
        label = "Frame Opacity",
        valueText = "${(config.clockFrameOpacity * 100).roundToInt()}%",
        value = config.clockFrameOpacity,
        valueRange = 0.08f..0.75f,
        onValueChange = onUpdateFrameOpacity,
      )
    }
  }

  SectionHeading("Typography")
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(ClockFont.entries, key = { it.name }) { font ->
      val selected = config.clockFont == font
      Surface(
        color =
          if (selected) MaterialTheme.colorScheme.primaryContainer
          else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        border =
          if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
          else null,
        modifier = Modifier
          .testTag("clock_font_${font.name.lowercase()}")
          .minimumInteractiveComponentSize()
          .clip(RoundedCornerShape(14.dp))
          .clickable { onSelectFont(font) },
      ) {
        Column(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Text(
            text = "09:41",
            fontFamily = font.fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color =
              if (selected) MaterialTheme.colorScheme.onPrimaryContainer
              else MaterialTheme.colorScheme.onSurface,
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

  SectionHeading("Color & Gradient Fill")
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(ClockFillMode.entries, key = { it.name }) { mode ->
      val selected = config.clockFillMode == mode
      FilterChip(
        selected = selected,
        onClick = { onSelectFillMode(mode) },
        label = { Text(mode.label) },
        leadingIcon = {
          if (mode.colors.isNotEmpty()) {
            Box(
              modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(mode.colors.map { Color(it) })),
            )
          }
        },
      )
    }
  }

  LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    items(LockCraftCatalog.clockColorSwatches, key = { it.id }) { swatch ->
      val selected =
        config.clockFillMode == ClockFillMode.SOLID && config.clockColorHex == swatch.colorHex
      Box(
        modifier = Modifier
          .testTag("clock_color_${swatch.id}")
          .minimumInteractiveComponentSize()
          .size(38.dp)
          .clip(CircleShape)
          .background(Color(swatch.colorHex))
          .border(
            width = if (selected) 2.5.dp else 1.dp,
            color =
              if (selected) MaterialTheme.colorScheme.primary
              else MaterialTheme.colorScheme.outline,
            shape = CircleShape,
          )
          .clickable { onSelectColor(swatch.colorHex) },
        contentAlignment = Alignment.Center,
      ) {
        if (selected) {
          Icon(
            imageVector = Icons.Rounded.Check,
            contentDescription = swatch.label,
            tint = if (swatch.id == "ink") Color.White else Color(0xFF11131E),
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }
  }

  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    SectionHeading("Position & Freeform Adjust")
    OutlinedButton(
      onClick = onResetTransform,
      modifier = Modifier.testTag("reset_clock_transform_button"),
    ) {
      Text("Reset")
    }
  }

  Surface(
    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
    shape = RoundedCornerShape(12.dp),
  ) {
    Text(
      text = "Tip: Drag the clock directly on the preview screen, or pinch & twist with two fingers to resize and tilt.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
    )
  }

  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    ClockVerticalAlign.entries.forEach { align ->
      FilterChip(
        selected = config.clockVerticalAlign == align && kotlin.math.abs(config.clockPosX - 0.5f) < 0.02f,
        onClick = { onSelectVerticalAlign(align) },
        label = { Text(align.label) },
      )
    }
  }

  SliderRow(
    label = "Horizontal (X)",
    valueText = "${((config.clockPosX - 0.5f) * 200f).roundToInt()}%",
    value = config.clockPosX,
    valueRange = 0.10f..0.90f,
    onValueChange = onUpdatePosX,
  )

  SliderRow(
    label = "Vertical (Y)",
    valueText = "${(config.clockPosY * 100f).roundToInt()}%",
    value = config.clockPosY,
    valueRange = 0.12f..0.80f,
    onValueChange = onUpdatePosY,
  )

  SliderRow(
    label = "Clock Size",
    valueText = "${(config.clockScale * 100).roundToInt()}%",
    value = config.clockScale,
    valueRange = 0.55f..1.45f,
    onValueChange = onUpdateScale,
  )

  SliderRow(
    label = "Rotation / Tilt",
    valueText = "${config.clockRotationDeg.roundToInt()}°",
    value = config.clockRotationDeg,
    valueRange = -45f..45f,
    onValueChange = onUpdateRotation,
  )

  SliderRow(
    label = "Clock Opacity",
    valueText = "${(config.clockAlpha * 100).roundToInt()}%",
    value = config.clockAlpha,
    valueRange = 0.30f..1.0f,
    onValueChange = onUpdateAlpha,
  )

  ToggleRow(
    label = "Move Date & Widgets Together",
    subtitle = "Keep date & status chips attached to clock",
    checked = config.attachDateToClock,
    onCheckedChange = onToggleAttachDate,
  )

  SliderRow(
    label = "Letter Spacing",
    valueText = "${config.clockLetterSpacingSp.roundToInt()} sp",
    value = config.clockLetterSpacingSp,
    valueRange = -3f..8f,
    onValueChange = onUpdateLetterSpacing,
  )

  SliderRow(
    label = "Glow Intensity",
    valueText = "${(config.clockGlowIntensity * 100).roundToInt()}%",
    value = config.clockGlowIntensity,
    valueRange = 0f..1f,
    onValueChange = onUpdateGlow,
  )

  if (config.clockLayout == ClockLayout.ANALOG_MINIMAL) {
    ToggleRow(
      label = "Cardinal Dial Ticks",
      subtitle = "Bold 12, 3, 6, 9 markers on analog face",
      checked = config.analogShowNumbers,
      onCheckedChange = onToggleAnalogNumbers,
    )
  }

  ToggleRow(
    label = "24-Hour Format",
    subtitle = "Use 24-hour clock instead of AM/PM",
    checked = config.is24HourFormat,
    onCheckedChange = onToggle24Hour,
  )
  ToggleRow(
    label = "Show Seconds",
    subtitle = "Live ticking seconds readout / hand",
    checked = config.showSeconds,
    onCheckedChange = onToggleSeconds,
  )
}

@Composable
private fun TextControls(
  config: LockScreenConfig,
  selectedTextId: String?,
  onSelectTextItem: (String?) -> Unit,
  onAddCustomText: (String) -> Unit,
  onUpdateContent: (String, String) -> Unit,
  onUpdateFont: (String, ClockFont) -> Unit,
  onUpdateColor: (String, Long) -> Unit,
  onUpdateStyle: (String, LockTextStyle) -> Unit,
  onUpdateSize: (String, Float) -> Unit,
  onUpdatePosX: (String, Float) -> Unit,
  onUpdatePosY: (String, Float) -> Unit,
  onUpdateRotation: (String, Float) -> Unit,
  onResetTransform: (String) -> Unit,
  onDeleteText: (String) -> Unit,
) {
  var draftText by rememberSaveable { mutableStateOf("") }
  val selectedItem =
    config.customTexts.firstOrNull { it.id == selectedTextId }
      ?: config.customTexts.firstOrNull()

  SectionHeading("Write & Add Text on Lock Screen")
  OutlinedTextField(
    value = draftText,
    onValueChange = { draftText = it.take(120) },
    label = { Text("Write anything (Gujarati, English, Emoji)") },
    placeholder = { Text("e.g. જય શ્રી કૃષ્ણ ✨ or Your Name") },
    maxLines = 3,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("custom_text_composer_input"),
  )

  Button(
    onClick = {
      if (draftText.isNotBlank()) {
        onAddCustomText(draftText)
        draftText = ""
      }
    },
    enabled = draftText.isNotBlank(),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("add_custom_text_button"),
  ) {
    Icon(
      imageVector = Icons.Rounded.Add,
      contentDescription = null,
      modifier = Modifier.size(18.dp),
    )
    Spacer(modifier = Modifier.width(6.dp))
    Text("Add to Lock Screen")
  }

  val quickIdeas = listOf(
    "જય શ્રી કૃષ્ણ 🙏",
    "હર હર મહાદેવ 🔱",
    "Stay Focused ✨",
    "Dream Big",
    "Good Vibes Only",
  )
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(quickIdeas, key = { it }) { idea ->
      FilterChip(
        selected = false,
        onClick = { onAddCustomText(idea) },
        leadingIcon = {
          Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
          )
        },
        label = { Text(idea, maxLines = 1) },
      )
    }
  }

  if (config.customTexts.isNotEmpty()) {
    SectionHeading("Added Texts (${config.customTexts.size})")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(config.customTexts, key = { it.id }) { item ->
        val isSelected = selectedItem?.id == item.id
        Surface(
          color =
            if (isSelected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(14.dp),
          border =
            if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onSelectTextItem(item.id) }
            .testTag("custom_text_chip_${item.id}"),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
          ) {
            Text(
              text = item.text.ifBlank { "(Empty)" }.replace("\n", " "),
              style = MaterialTheme.typography.bodyMedium,
              color =
                if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.width(120.dp),
            )
            IconButton(
              onClick = { onDeleteText(item.id) },
              modifier = Modifier.testTag("delete_custom_text_${item.id}"),
            ) {
              Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Delete text",
                tint =
                  if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                  else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
              )
            }
          }
        }
      }
    }
  }

  if (selectedItem != null) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SectionHeading("Customize Selected Text")
      OutlinedButton(
        onClick = { onResetTransform(selectedItem.id) },
        modifier = Modifier.testTag("reset_custom_text_button"),
      ) {
        Text("Reset Pos")
      }
    }

    OutlinedTextField(
      value = selectedItem.text,
      onValueChange = { onUpdateContent(selectedItem.id, it) },
      label = { Text("Edit text") },
      maxLines = 3,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("selected_text_edit_input"),
    )

    Surface(
      color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
      shape = RoundedCornerShape(12.dp),
    ) {
      Text(
        text = "Tip: Drag or pinch-twist any text directly on the lock screen preview to move, resize, or tilt it.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      )
    }

    SectionHeading("Text Style")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(LockTextStyle.entries, key = { it.name }) { style ->
        FilterChip(
          selected = selectedItem.style == style,
          onClick = { onUpdateStyle(selectedItem.id, style) },
          label = { Text(style.label) },
          modifier = Modifier.testTag("text_style_${style.name.lowercase()}"),
        )
      }
    }

    SectionHeading("Text Font")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      items(ClockFont.entries, key = { it.name }) { font ->
        val selected = selectedItem.font == font
        Surface(
          color =
            if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant,
          shape = RoundedCornerShape(14.dp),
          border =
            if (selected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            else null,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onUpdateFont(selectedItem.id, font) },
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Text(
              text = "Aa",
              fontFamily = font.fontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.sp,
              color =
                if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface,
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

    SectionHeading("Text Color")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      items(LockCraftCatalog.clockColorSwatches, key = { it.id }) { swatch ->
        val selected = selectedItem.colorHex == swatch.colorHex
        Box(
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(36.dp)
            .clip(CircleShape)
            .background(Color(swatch.colorHex))
            .border(
              width = if (selected) 2.5.dp else 1.dp,
              color =
                if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline,
              shape = CircleShape,
            )
            .clickable { onUpdateColor(selectedItem.id, swatch.colorHex) },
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

    SliderRow(
      label = "Text Size",
      valueText = "${selectedItem.sizeSp.roundToInt()} sp",
      value = selectedItem.sizeSp,
      valueRange = 11f..44f,
      onValueChange = { onUpdateSize(selectedItem.id, it) },
    )
    SliderRow(
      label = "Tilt / Rotation",
      valueText = "${selectedItem.rotationDeg.roundToInt()}°",
      value = selectedItem.rotationDeg,
      valueRange = -45f..45f,
      onValueChange = { onUpdateRotation(selectedItem.id, it) },
    )
    SliderRow(
      label = "Horizontal (X)",
      valueText = "${((selectedItem.posX - 0.5f) * 200f).roundToInt()}%",
      value = selectedItem.posX,
      valueRange = 0.08f..0.92f,
      onValueChange = { onUpdatePosX(selectedItem.id, it) },
    )
    SliderRow(
      label = "Vertical (Y)",
      valueText = "${(selectedItem.posY * 100f).roundToInt()}%",
      value = selectedItem.posY,
      valueRange = 0.10f..0.88f,
      onValueChange = { onUpdatePosY(selectedItem.id, it) },
    )
  }
}

@Composable
private fun WidgetsControls(
  config: LockScreenConfig,
  batteryInfo: com.example.data.DeviceBatteryInfo,
  nowBarTrack: com.example.model.NowBarTrack,
  customWidgetActions: CustomWidgetStudioActions,
  nowBarStatus: NowBarPlaybackStatus,
  isNowBarExpanded: Boolean,
  nowBarTrackTitle: String,
  onToggleNowBar: (Boolean) -> Unit,
  onSelectNowBarStyle: (NowBarStyle) -> Unit,
  onUpdateNowBarScale: (Float) -> Unit,
  onUpdateNowBarWidth: (Float) -> Unit,
  onApplyNowBarSizePreset: (Float, Float) -> Unit,
  onNowBarToggleExpand: () -> Unit,
  onNowBarContinueOrPause: () -> Unit,
  onNowBarStop: () -> Unit,
  onNowBarNext: () -> Unit,
  onToggleDatePill: (Boolean) -> Unit,
  onToggleBattery: (Boolean) -> Unit,
  onToggleWeather: (Boolean) -> Unit,
  onToggleFocus: (Boolean) -> Unit,
  onToggleMediaCard: (Boolean) -> Unit,
  onToggleSampleNotifs: (Boolean) -> Unit,
  onToggleQuotePill: (Boolean) -> Unit,
  onUpdateQuoteText: (String) -> Unit,
) {
  CustomWidgetStudioSection(
    config = config,
    batteryInfo = batteryInfo,
    nowBarTrack = nowBarTrack,
    actions = customWidgetActions,
  )

  SectionHeading("Now Bar (Live Music Pill)")
  WidgetToggleItem(
    icon = Icons.Rounded.GraphicEq,
    title = "Lock Screen Now Bar",
    subtitle = "Tap on lock screen to expand • Continue, Pause & Stop",
    checked = config.showNowBar,
    onCheckedChange = onToggleNowBar,
  )

  AnimatedVisibility(visible = config.showNowBar) {
    Surface(
      color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
      shape = RoundedCornerShape(18.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val statusLabel = when (nowBarStatus) {
          NowBarPlaybackStatus.PLAYING -> "Playing"
          NowBarPlaybackStatus.PAUSED -> "Paused"
          NowBarPlaybackStatus.STOPPED -> "Stopped"
        }
        Text(
          text = "$nowBarTrackTitle • $statusLabel",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.primary,
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(NowBarStyle.entries, key = { it.name }) { style ->
            FilterChip(
              selected = config.nowBarStyle == style,
              onClick = { onSelectNowBarStyle(style) },
              label = { Text(style.label) },
              modifier = Modifier.testTag("now_bar_style_${style.name.lowercase()}"),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          val isPlaying = nowBarStatus == NowBarPlaybackStatus.PLAYING
          FilledTonalButton(
            onClick = onNowBarContinueOrPause,
            modifier = Modifier
              .weight(1f)
              .testTag("controls_now_bar_continue_pause"),
          ) {
            Icon(
              imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isPlaying) "Pause" else "Continue")
          }
          OutlinedButton(
            onClick = onNowBarStop,
            modifier = Modifier
              .weight(1f)
              .testTag("controls_now_bar_stop"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Stop,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Stop")
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          OutlinedButton(
            onClick = onNowBarToggleExpand,
            modifier = Modifier
              .weight(1f)
              .testTag("controls_now_bar_expand"),
          ) {
            Icon(
              imageVector =
                if (isNowBarExpanded) Icons.Rounded.UnfoldLess else Icons.Rounded.UnfoldMore,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (isNowBarExpanded) "Shrink Bar" else "Expand Bar")
          }
          OutlinedButton(
            onClick = onNowBarNext,
            modifier = Modifier
              .weight(1f)
              .testTag("controls_now_bar_next"),
          ) {
            Icon(
              imageVector = Icons.Rounded.SkipNext,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Next Track")
          }
        }

        SectionHeading("Now Bar Size")
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(LockCraftCatalog.nowBarSizePresets, key = { it.id }) { preset ->
            val selected =
              kotlin.math.abs(config.nowBarScale - preset.scale) < 0.03f &&
                kotlin.math.abs(config.nowBarWidthFraction - preset.widthFraction) < 0.03f
            FilterChip(
              selected = selected,
              onClick = { onApplyNowBarSizePreset(preset.scale, preset.widthFraction) },
              label = { Text(preset.label) },
              modifier = Modifier.testTag("now_bar_size_preset_${preset.id}"),
            )
          }
        }

        SliderRow(
          label = "Now Bar Size",
          valueText = "${(config.nowBarScale * 100f).roundToInt()}%",
          value = config.nowBarScale,
          valueRange = 0.72f..1.40f,
          onValueChange = onUpdateNowBarScale,
        )

        SliderRow(
          label = "Bar Width",
          valueText = "${(config.nowBarWidthFraction * 100f).roundToInt()}%",
          value = config.nowBarWidthFraction,
          valueRange = 0.58f..1.00f,
          onValueChange = onUpdateNowBarWidth,
        )
      }
    }
  }

  SectionHeading("Lock Screen Widgets")
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    WidgetToggleItem(
      icon = Icons.Rounded.Schedule,
      title = "Date Capsule",
      subtitle = "Day & month pill above the clock",
      checked = config.showDatePill,
      onCheckedChange = onToggleDatePill,
    )
    WidgetToggleItem(
      icon = Icons.Rounded.BatteryChargingFull,
      title = "Live Battery Status",
      subtitle = "Displays real device charge & charging bolt",
      checked = config.showBatteryWidget,
      onCheckedChange = onToggleBattery,
    )
    WidgetToggleItem(
      icon = Icons.Rounded.WbSunny,
      title = "Weather Pill",
      subtitle = "Compact temperature & sky condition chip",
      checked = config.showWeatherWidget,
      onCheckedChange = onToggleWeather,
    )
    WidgetToggleItem(
      icon = Icons.Rounded.SelfImprovement,
      title = "Focus Timer Tag",
      subtitle = "Mindful focus badge beneath the clock",
      checked = config.showFocusWidget,
      onCheckedChange = onToggleFocus,
    )
    WidgetToggleItem(
      icon = Icons.Rounded.MusicNote,
      title = "Media Player Card",
      subtitle = "Interactive now-playing glass card preview",
      checked = config.showMediaCard,
      onCheckedChange = onToggleMediaCard,
    )
    WidgetToggleItem(
      icon = Icons.Rounded.Notifications,
      title = "Notification Stack",
      subtitle = "Preview how alerts sit over your layout",
      checked = config.showSampleNotifs,
      onCheckedChange = onToggleSampleNotifs,
    )
  }

  SectionHeading("Custom Signature / Quote")
  ToggleRow(
    label = "Show Signature Pill",
    subtitle = "Personal motto or emergency contact note",
    checked = config.showQuotePill,
    onCheckedChange = onToggleQuotePill,
  )
  OutlinedTextField(
    value = config.quoteText,
    onValueChange = onUpdateQuoteText,
    label = { Text("Lock screen message") },
    leadingIcon = { Icon(Icons.Rounded.FormatQuote, contentDescription = null) },
    singleLine = true,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("quote_text_input"),
  )
  val quickQuotes = listOf(
    "Stay focused, stay curious",
    "One step at a time",
    "શાંત મન, મજબૂત સંકલ્પ",
    "Keep creating ✨",
  )
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(quickQuotes) { quote ->
      FilterChip(
        selected = config.quoteText == quote,
        onClick = { onUpdateQuoteText(quote) },
        label = { Text(quote, maxLines = 1) },
      )
    }
  }
}

@Composable
private fun ShortcutsControls(
  config: LockScreenConfig,
  onSelectLeft: (ShortcutAction) -> Unit,
  onSelectRight: (ShortcutAction) -> Unit,
) {
  SectionHeading("Bottom-Left Shortcut")
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(ShortcutAction.entries, key = { "left_${it.name}" }) { action ->
      FilterChip(
        selected = config.leftShortcut == action,
        onClick = { onSelectLeft(action) },
        leadingIcon = {
          Icon(
            imageVector = shortcutIconFor(action),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        label = { Text(action.label) },
      )
    }
  }

  SectionHeading("Bottom-Right Shortcut")
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(ShortcutAction.entries, key = { "right_${it.name}" }) { action ->
      FilterChip(
        selected = config.rightShortcut == action,
        onClick = { onSelectRight(action) },
        leadingIcon = {
          Icon(
            imageVector = shortcutIconFor(action),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
        },
        label = { Text(action.label) },
      )
    }
  }

  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    shape = RoundedCornerShape(14.dp),
  ) {
    Text(
      text = "Tip: Tap the bottom corner buttons directly inside Full Preview to test interactive shortcut toggles.",
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(12.dp),
    )
  }
}

@Composable
private fun ThemesControls(
  builtInPresets: List<LockScreenPreset>,
  savedPresets: List<LockScreenPreset>,
  onApplyPreset: (LockScreenPreset) -> Unit,
  onOpenSaveDialog: () -> Unit,
  onDeletePreset: (String) -> Unit,
) {
  FilledTonalButton(
    onClick = onOpenSaveDialog,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("save_preset_button"),
  ) {
    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
    Spacer(modifier = Modifier.width(8.dp))
    Text(stringResource(R.string.save_current_preset))
  }

  if (savedPresets.isNotEmpty()) {
    SectionHeading("Your Saved Themes")
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      savedPresets.forEach { preset ->
        PresetCard(
          preset = preset,
          onApply = { onApplyPreset(preset) },
          onDelete = { onDeletePreset(preset.id) },
        )
      }
    }
  }

  SectionHeading("Curated Starter Themes")
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    builtInPresets.forEach { preset ->
      PresetCard(
        preset = preset,
        onApply = { onApplyPreset(preset) },
        onDelete = null,
      )
    }
  }
}

@Composable
private fun PresetCard(
  preset: LockScreenPreset,
  onApply: () -> Unit,
  onDelete: (() -> Unit)?,
) {
  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant,
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onApply),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Box(
        modifier = Modifier
          .size(34.dp)
          .clip(CircleShape)
          .background(Color(preset.config.clockColorHex).copy(alpha = 0.22f))
          .border(1.dp, Color(preset.config.clockColorHex), CircleShape),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = "Aa",
          color = Color(preset.config.clockColorHex),
          fontFamily = preset.config.clockFont.fontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = preset.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = preset.subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      if (onDelete != null) {
        IconButton(onClick = onDelete) {
          Icon(
            imageVector = Icons.Rounded.DeleteOutline,
            contentDescription = "Delete ${preset.name}",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        OutlinedButton(onClick = onApply) {
          Text("Use")
        }
      }
    }
  }
}

@Composable
private fun SectionHeading(text: String) {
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
      color = MaterialTheme.colorScheme.onSurface,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

@Composable
private fun SliderRow(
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

@Composable
private fun ToggleRow(
  label: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  val borderColor by animateColorAsState(
    targetValue = if (checked) {
      MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    } else {
      MaterialTheme.colorScheme.outlineVariant
    },
    label = "toggle_row_border",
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
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
        Text(
          text = label,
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
private fun WidgetToggleItem(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  val borderColor by animateColorAsState(
    targetValue = if (checked) {
      MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    } else {
      MaterialTheme.colorScheme.outlineVariant
    },
    label = "widget_toggle_border",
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
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = if (checked) {
          MaterialTheme.colorScheme.primaryContainer
        } else {
          MaterialTheme.colorScheme.surfaceContainerHighest
        },
        shape = RoundedCornerShape(11.dp),
        modifier = Modifier.size(36.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (checked) {
              MaterialTheme.colorScheme.primary
            } else {
              MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.size(19.dp),
          )
        }
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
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
private fun WakeTimingTimelineCard(config: LockScreenConfig) {
  val totalMs = maxOf(
    config.wakeStartDelayMs + config.wakeAnimDurationMs,
    config.wakeStartDelayMs + config.clockWakeDelayMs + config.clockWakeDurationMs,
  ).coerceAtLeast(300)
  val primary = MaterialTheme.colorScheme.primary
  val secondary = Color(0xFFFFD180)
  val delayColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
  val trackBg = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)

  Surface(
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    shape = RoundedCornerShape(16.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("wake_timing_timeline_card"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "Timeline Preview",
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
          text = "Total ${formatMs(totalMs)}",
          style = MaterialTheme.typography.labelLarge,
          color = primary,
        )
      }

      Canvas(
        modifier = Modifier
          .fillMaxWidth()
          .height(26.dp),
      ) {
        val w = size.width
        val barH = 8.dp.toPx()
        val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        val totalF = totalMs.toFloat()

        // Track 1: Start Delay + Wallpaper Duration
        drawRoundRect(
          color = trackBg,
          topLeft = Offset(0f, 2.dp.toPx()),
          size = Size(w, barH),
          cornerRadius = radius,
        )
        val startDelayW = (config.wakeStartDelayMs / totalF) * w
        if (startDelayW > 1f) {
          drawRoundRect(
            color = delayColor,
            topLeft = Offset(0f, 2.dp.toPx()),
            size = Size(startDelayW, barH),
            cornerRadius = radius,
          )
        }
        val wallW = (config.wakeAnimDurationMs / totalF) * w
        drawRoundRect(
          color = primary,
          topLeft = Offset(startDelayW, 2.dp.toPx()),
          size = Size(wallW.coerceAtLeast(4f), barH),
          cornerRadius = radius,
        )

        // Track 2: Clock Delay + Clock Reveal Speed
        val row2Y = barH + 8.dp.toPx()
        drawRoundRect(
          color = trackBg,
          topLeft = Offset(0f, row2Y),
          size = Size(w, barH),
          cornerRadius = radius,
        )
        val clockStartX = ((config.wakeStartDelayMs + config.clockWakeDelayMs) / totalF) * w
        val clockW = (config.clockWakeDurationMs / totalF) * w
        drawRoundRect(
          color = secondary,
          topLeft = Offset(clockStartX, row2Y),
          size = Size(clockW.coerceAtLeast(4f), barH),
          cornerRadius = radius,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Wallpaper: ${formatMs(config.wakeAnimDurationMs)}",
          style = MaterialTheme.typography.bodySmall,
          color = primary,
        )
        Text(
          text = "Clock +${formatMs(config.clockWakeDelayMs)} (${formatMs(config.clockWakeDurationMs)})",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFFFFD180),
        )
      }
    }
  }
}

private fun formatMs(ms: Int): String =
  if (ms >= 1000) String.format(Locale.US, "%.2fs", ms / 1000f)
  else "$ms ms"
