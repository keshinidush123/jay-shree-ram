package com.example.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.view.KeyEvent
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smartselect.SmartSelectEngine
import com.example.smartselect.SmartSelectMediaHelper
import com.example.smartselect.SmartSelectState
import com.example.data.DeviceBatteryInfo
import com.example.data.LockScreenRepository
import com.example.model.ClockFillMode
import com.example.model.ClockFont
import com.example.model.ClockFrameShape
import com.example.model.ClockFrameStyle
import com.example.model.ClockLayout
import com.example.model.ClockVerticalAlign
import com.example.model.ClockWakeAnimation
import com.example.model.CustomWidgetPreset
import com.example.model.EdgeHandleShape
import com.example.model.EdgePanelPreset
import com.example.model.EdgePanelStyle
import com.example.model.EdgeSide
import com.example.model.EdgeTriggerMode
import com.example.model.IconPackStyle
import com.example.model.LockCraftCatalog
import com.example.model.LockIconShape
import com.example.model.LockScreenConfig
import com.example.model.LockScreenPreset
import com.example.model.LockScreenTextItem
import com.example.model.LockTextStyle
import com.example.model.NowBarPlaybackStatus
import com.example.model.NowBarStyle
import com.example.model.NowBarTrack
import com.example.model.ShortcutAction
import com.example.model.SmartSelectShape
import com.example.model.VolumePanelEffect
import com.example.model.VolumePanelOrientation
import com.example.model.VolumePanelPreset
import com.example.model.VolumePanelShape
import com.example.model.VolumePanelStyle
import com.example.model.VolumeRingerMode
import com.example.model.VolumeTrackStyle
import com.example.model.WakeEasingStyle
import com.example.model.WakeFlashEffect
import com.example.model.WakeTimingPreset
import com.example.model.WallpaperKind
import com.example.model.WallpaperWakeAnimation
import com.example.model.WidgetKind
import com.example.model.WidgetShape
import com.example.model.WidgetSurfaceStyle
import com.example.wallpaper.ApplyTargetMode
import com.example.wallpaper.LockScreenWallpaperApplier
import com.example.widget.EdgePanelAppWidgetProvider
import com.example.widget.LockCraftAppWidgetProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class StudioTab(val label: String) {
  BACKDROP("Backdrop"),
  WAKE("Wake Up"),
  CLOCK("Clock"),
  TEXT("Text"),
  WIDGETS("Widgets"),
  EDGE_PANEL("Edge Panel"),
  PANELS("Icons & Vol"),
  SHORTCUTS("Shortcuts"),
  THEMES("Themes"),
}

@Immutable
data class LockCraftUiState(
  val config: LockScreenConfig = LockScreenConfig(),
  val builtInPresets: List<LockScreenPreset> = LockCraftCatalog.builtInPresets,
  val savedPresets: List<LockScreenPreset> = emptyList(),
  val userGalleryPaths: List<String> = emptyList(),
  val batteryInfo: DeviceBatteryInfo = DeviceBatteryInfo(levelPercent = 88, isCharging = false),
  val selectedTab: StudioTab = StudioTab.BACKDROP,
  val selectedTextId: String? = null,
  val isFullscreenPreview: Boolean = false,
  val isAmbientDimMode: Boolean = false,
  val isFlashlightActive: Boolean = false,
  val isMediaPlaying: Boolean = true,
  val nowBarTrackIndex: Int = 0,
  val nowBarPlaybackStatus: NowBarPlaybackStatus = NowBarPlaybackStatus.PLAYING,
  val nowBarElapsedSec: Int = 46,
  val isNowBarExpanded: Boolean = false,
  val volumeLevel: Float = 0.68f,
  val ringVolumeLevel: Float = 0.75f,
  val notifVolumeLevel: Float = 0.70f,
  val alarmVolumeLevel: Float = 0.85f,
  val volumeRingerMode: VolumeRingerMode = VolumeRingerMode.SOUND,
  val isVolumeMuted: Boolean = false,
  val isVolumePanelExpanded: Boolean = false,
  val wakePlaybackNonce: Int = 0,
  val showApplySheet: Boolean = false,
  val showSavePresetDialog: Boolean = false,
  val isApplyingWallpaper: Boolean = false,
  val isEdgeDrawerOpen: Boolean = false,
  val smartSelectBitmap: Bitmap? = null,
  val smartSelectOcrMode: Boolean = false,
  val smartSelectState: SmartSelectState = SmartSelectState.Idle,
  val pinnedClipBitmap: Bitmap? = null,
  val lastExtractedText: String = "",
  val statusMessage: String? = null,
) {
  val currentNowBarTrack: NowBarTrack
    get() = LockCraftCatalog.nowBarTracks[nowBarTrackIndex.mod(LockCraftCatalog.nowBarTracks.size)]
}

class LockCraftViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = LockScreenRepository(application.applicationContext)
  private val smartSelectEngine by lazy { SmartSelectEngine() }
  private var smartSelectJob: Job? = null

  private val _uiState = MutableStateFlow(
    LockCraftUiState(
      batteryInfo = repository.readDeviceBattery(),
      volumeLevel = readSystemStreamVolumeFraction(application, AudioManager.STREAM_MUSIC, 0.68f),
      ringVolumeLevel = readSystemStreamVolumeFraction(application, AudioManager.STREAM_RING, 0.75f),
      notifVolumeLevel = readSystemStreamVolumeFraction(application, AudioManager.STREAM_NOTIFICATION, 0.70f),
      alarmVolumeLevel = readSystemStreamVolumeFraction(application, AudioManager.STREAM_ALARM, 0.85f),
      volumeRingerMode = readSystemRingerMode(application),
    ),
  )
  val uiState: StateFlow<LockCraftUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      combine(
        repository.activeConfigFlow,
        repository.savedPresetsFlow,
        repository.userGalleryPhotosFlow,
      ) { config, presets, galleryPaths ->
        Triple(config, presets, galleryPaths)
      }.collect { (config, presets, galleryPaths) ->
        _uiState.update { state ->
          val validSelectedId =
            state.selectedTextId?.takeIf { sel -> config.customTexts.any { it.id == sel } }
              ?: config.customTexts.firstOrNull()?.id
          state.copy(
            config = config,
            selectedTextId = validSelectedId,
            savedPresets = presets,
            userGalleryPaths = galleryPaths,
            batteryInfo = repository.readDeviceBattery(),
          )
        }
      }
    }

    viewModelScope.launch {
      while (true) {
        delay(1000L)
        val snapshot = _uiState.value
        if (snapshot.config.showNowBar &&
          snapshot.nowBarPlaybackStatus == NowBarPlaybackStatus.PLAYING
        ) {
          _uiState.update { state ->
            val track = state.currentNowBarTrack
            val nextSec = state.nowBarElapsedSec + 1
            if (nextSec >= track.durationSec) {
              state.copy(
                nowBarTrackIndex = (state.nowBarTrackIndex + 1) % LockCraftCatalog.nowBarTracks.size,
                nowBarElapsedSec = 0,
              )
            } else {
              state.copy(nowBarElapsedSec = nextSec)
            }
          }
        }
      }
    }
  }

  fun selectTab(tab: StudioTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun toggleFullscreenPreview(enabled: Boolean) {
    _uiState.update {
      it.copy(
        isFullscreenPreview = enabled,
        isAmbientDimMode = if (!enabled) false else it.isAmbientDimMode,
        wakePlaybackNonce = if (enabled) it.wakePlaybackNonce + 1 else it.wakePlaybackNonce,
      )
    }
  }

  fun triggerWakeAnimationPreview() {
    _uiState.update {
      it.copy(
        isAmbientDimMode = false,
        wakePlaybackNonce = it.wakePlaybackNonce + 1,
      )
    }
  }

  fun simulateSleepAndWake() {
    viewModelScope.launch {
      _uiState.update { it.copy(isAmbientDimMode = true) }
      delay(280L)
      _uiState.update {
        it.copy(
          isAmbientDimMode = false,
          wakePlaybackNonce = it.wakePlaybackNonce + 1,
        )
      }
    }
  }

  fun toggleAmbientDim() {
    _uiState.update { it.copy(isAmbientDimMode = !it.isAmbientDimMode) }
  }

  fun toggleFlashlightPreview() {
    _uiState.update { it.copy(isFlashlightActive = !it.isFlashlightActive) }
  }

  fun toggleMediaPlaying() {
    _uiState.update { it.copy(isMediaPlaying = !it.isMediaPlaying) }
  }

  fun setApplySheetVisible(visible: Boolean) {
    _uiState.update { it.copy(showApplySheet = visible) }
  }

  fun setSavePresetDialogVisible(visible: Boolean) {
    _uiState.update { it.copy(showSavePresetDialog = visible) }
  }

  fun clearStatusMessage() {
    _uiState.update { it.copy(statusMessage = null) }
  }

  fun showTransientMessage(message: String) {
    _uiState.update { it.copy(statusMessage = message) }
  }

  fun selectCuratedWallpaper(id: String) {
    val item = LockCraftCatalog.findCurated(id)
    updateConfig {
      copy(
        wallpaperKind = WallpaperKind.CURATED_IMAGE,
        curatedWallpaperId = item.id,
        clockColorHex = item.recommendedClockColorHex,
      )
    }
  }

  fun selectGradientWallpaper(id: String) {
    val item = LockCraftCatalog.findGradient(id)
    updateConfig {
      copy(
        wallpaperKind = WallpaperKind.GRADIENT_MESH,
        gradientWallpaperId = item.id,
        clockColorHex = item.recommendedClockColorHex,
      )
    }
  }

  fun selectCustomPhoto(uri: Uri) {
    viewModelScope.launch {
      val localPath = repository.importGalleryPhoto(uri)
      val target = localPath ?: uri.toString()
      updateConfig {
        copy(
          wallpaperKind = WallpaperKind.CUSTOM_PHOTO,
          customPhotoUri = target,
        )
      }
      _uiState.update {
        it.copy(
          wakePlaybackNonce = it.wakePlaybackNonce + 1,
          statusMessage = "Gallery photo added to your wallpapers!",
        )
      }
    }
  }

  fun selectGalleryPhotoPath(path: String) {
    updateConfig {
      copy(
        wallpaperKind = WallpaperKind.CUSTOM_PHOTO,
        customPhotoUri = path,
      )
    }
    triggerWakeAnimationPreview()
  }

  fun removeGalleryPhotoPath(path: String) {
    viewModelScope.launch {
      repository.removeGalleryPhoto(path)
      if (_uiState.value.config.customPhotoUri == path) {
        updateConfig {
          copy(
            wallpaperKind = WallpaperKind.CURATED_IMAGE,
            customPhotoUri = null,
          )
        }
      }
      _uiState.update { it.copy(statusMessage = "Photo removed from gallery strip") }
    }
  }

  fun selectWakeAnimation(animation: WallpaperWakeAnimation) {
    updateConfig { copy(wakeAnimation = animation) }
    triggerWakeAnimationPreview()
  }

  fun updateWakeDuration(durationMs: Int) {
    updateConfig { copy(wakeAnimDurationMs = durationMs.coerceIn(250, 3500)) }
  }

  fun updateWakeStartDelay(delayMs: Int) {
    updateConfig { copy(wakeStartDelayMs = delayMs.coerceIn(0, 800)) }
  }

  fun updateClockWakeDelay(delayMs: Int) {
    updateConfig { copy(clockWakeDelayMs = delayMs.coerceIn(0, 700)) }
  }

  fun updateClockWakeDuration(durationMs: Int) {
    updateConfig { copy(clockWakeDurationMs = durationMs.coerceIn(250, 1800)) }
  }

  fun applyWakeTimingPreset(preset: WakeTimingPreset) {
    updateConfig {
      copy(
        wakeAnimDurationMs = preset.wallpaperDurationMs,
        wakeStartDelayMs = preset.startDelayMs,
        clockWakeDelayMs = preset.clockDelayMs,
        clockWakeDurationMs = preset.clockDurationMs,
      )
    }
    triggerWakeAnimationPreview()
  }

  fun resetWakeTiming() {
    applyWakeTimingPreset(WakeTimingPreset.BALANCED)
  }

  fun selectClockWakeAnimation(animation: ClockWakeAnimation) {
    updateConfig { copy(clockWakeAnimation = animation) }
    triggerWakeAnimationPreview()
  }

  fun selectWakeEasingStyle(style: WakeEasingStyle) {
    updateConfig { copy(wakeEasingStyle = style) }
    triggerWakeAnimationPreview()
  }

  fun selectWakeFlashEffect(effect: WakeFlashEffect) {
    updateConfig { copy(wakeFlashEffect = effect) }
    triggerWakeAnimationPreview()
  }

  fun selectWakeFlashColor(colorHex: Long) {
    updateConfig { copy(wakeFlashColorHex = colorHex) }
    triggerWakeAnimationPreview()
  }

  fun toggleWakeFromBlack(enabled: Boolean) {
    updateConfig { copy(wakeFromBlack = enabled) }
    triggerWakeAnimationPreview()
  }

  fun toggleWakeStaggerWidgets(enabled: Boolean) {
    updateConfig { copy(wakeStaggerWidgets = enabled) }
    triggerWakeAnimationPreview()
  }

  fun randomizeWakeCombo() {
    val wall = WallpaperWakeAnimation.entries.filter { it != WallpaperWakeAnimation.NONE }.random()
    val clock = ClockWakeAnimation.entries.filter { it != ClockWakeAnimation.NONE }.random()
    val flash = WakeFlashEffect.entries.random()
    val easing = WakeEasingStyle.entries.random()
    updateConfig {
      copy(
        wakeAnimation = wall,
        clockWakeAnimation = clock,
        wakeFlashEffect = flash,
        wakeEasingStyle = easing,
      )
    }
    triggerWakeAnimationPreview()
  }

  fun updateBackdropBlur(blurDp: Float) {
    updateConfig { copy(backdropBlurDp = blurDp.coerceIn(0f, 24f)) }
  }

  fun updateBackdropDim(alpha: Float) {
    updateConfig { copy(backdropDimAlpha = alpha.coerceIn(0f, 0.7f)) }
  }

  fun toggleVignette(enabled: Boolean) {
    updateConfig { copy(vignetteEnabled = enabled) }
  }

  fun selectTintColor(colorHex: Long) {
    updateConfig { copy(tintColorHex = colorHex) }
  }

  fun selectClockLayout(layout: ClockLayout) {
    updateConfig { copy(clockLayout = layout) }
  }

  fun selectClockFont(font: ClockFont) {
    updateConfig { copy(clockFont = font) }
  }

  fun selectClockColor(colorHex: Long) {
    updateConfig { copy(clockColorHex = colorHex, clockFillMode = ClockFillMode.SOLID) }
  }

  fun selectClockFillMode(mode: ClockFillMode) {
    updateConfig { copy(clockFillMode = mode) }
  }

  fun selectClockFrameShape(shape: ClockFrameShape) {
    updateConfig { copy(clockFrameShape = shape) }
  }

  fun selectClockFrameStyle(style: ClockFrameStyle) {
    updateConfig { copy(clockFrameStyle = style) }
  }

  fun updateClockFrameOpacity(opacity: Float) {
    updateConfig { copy(clockFrameOpacity = opacity.coerceIn(0.08f, 0.75f)) }
  }

  fun updateClockScale(scale: Float) {
    updateConfig { copy(clockScale = scale.coerceIn(0.55f, 1.45f)) }
  }

  fun updateClockPosX(posX: Float) {
    updateConfig { copy(clockPosX = posX.coerceIn(0.10f, 0.90f)) }
  }

  fun updateClockPosY(posY: Float) {
    updateConfig { copy(clockPosY = posY.coerceIn(0.12f, 0.80f)) }
  }

  fun updateClockRotation(degrees: Float) {
    updateConfig { copy(clockRotationDeg = degrees.coerceIn(-45f, 45f)) }
  }

  fun updateClockAlpha(alpha: Float) {
    updateConfig { copy(clockAlpha = alpha.coerceIn(0.30f, 1.0f)) }
  }

  fun toggleAttachDateToClock(attach: Boolean) {
    updateConfig { copy(attachDateToClock = attach) }
  }

  fun transformClockByGesture(
    deltaXFraction: Float,
    deltaYFraction: Float,
    zoomChange: Float,
    rotationChange: Float,
  ) {
    updateConfig {
      copy(
        clockPosX = (clockPosX + deltaXFraction).coerceIn(0.10f, 0.90f),
        clockPosY = (clockPosY + deltaYFraction).coerceIn(0.12f, 0.80f),
        clockScale = (clockScale * zoomChange).coerceIn(0.55f, 1.45f),
        clockRotationDeg = (clockRotationDeg + rotationChange).coerceIn(-45f, 45f),
      )
    }
  }

  fun resetClockTransform() {
    updateConfig {
      copy(
        clockPosX = 0.5f,
        clockPosY = 0.27f,
        clockScale = 1.0f,
        clockRotationDeg = 0f,
        clockAlpha = 1.0f,
        clockVerticalAlign = ClockVerticalAlign.TOP,
      )
    }
  }

  fun updateClockLetterSpacing(spacing: Float) {
    updateConfig { copy(clockLetterSpacingSp = spacing.coerceIn(-3f, 8f)) }
  }

  fun updateClockGlowIntensity(glow: Float) {
    updateConfig { copy(clockGlowIntensity = glow.coerceIn(0f, 1f)) }
  }

  fun selectClockVerticalAlign(align: ClockVerticalAlign) {
    val targetY =
      when (align) {
        ClockVerticalAlign.TOP -> 0.25f
        ClockVerticalAlign.MIDDLE -> 0.48f
        ClockVerticalAlign.LOWER -> 0.68f
      }
    updateConfig {
      copy(
        clockVerticalAlign = align,
        clockPosX = 0.5f,
        clockPosY = targetY,
      )
    }
  }

  fun toggleAnalogNumbers(show: Boolean) {
    updateConfig { copy(analogShowNumbers = show) }
  }

  fun randomizeClockStyle() {
    val randomLayout = ClockLayout.entries.random()
    val randomShape = ClockFrameShape.entries.random()
    val randomFont = ClockFont.entries.random()
    val randomFill = ClockFillMode.entries.random()
    val randomFrameStyle = ClockFrameStyle.entries.random()
    updateConfig {
      copy(
        clockLayout = randomLayout,
        clockFrameShape = randomShape,
        clockFont = randomFont,
        clockFillMode = randomFill,
        clockFrameStyle = randomFrameStyle,
      )
    }
  }

  fun toggle24HourFormat(is24h: Boolean) {
    updateConfig { copy(is24HourFormat = is24h) }
  }

  fun toggleShowSeconds(show: Boolean) {
    updateConfig { copy(showSeconds = show) }
  }

  fun toggleDatePill(show: Boolean) {
    updateConfig { copy(showDatePill = show) }
  }

  fun toggleBatteryWidget(show: Boolean) {
    updateConfig { copy(showBatteryWidget = show) }
  }

  fun toggleWeatherWidget(show: Boolean) {
    updateConfig { copy(showWeatherWidget = show) }
  }

  fun toggleFocusWidget(show: Boolean) {
    updateConfig { copy(showFocusWidget = show) }
  }

  fun toggleMediaCard(show: Boolean) {
    updateConfig { copy(showMediaCard = show) }
  }

  fun toggleNowBar(show: Boolean) {
    updateConfig { copy(showNowBar = show) }
    if (!show) {
      _uiState.update { it.copy(isNowBarExpanded = false) }
    }
  }

  fun selectNowBarStyle(style: NowBarStyle) {
    updateConfig { copy(nowBarStyle = style) }
  }

  fun updateNowBarScale(scale: Float) {
    updateConfig { copy(nowBarScale = scale.coerceIn(0.72f, 1.40f)) }
  }

  fun updateNowBarWidth(widthFraction: Float) {
    updateConfig { copy(nowBarWidthFraction = widthFraction.coerceIn(0.58f, 1.00f)) }
  }

  fun applyNowBarSizePreset(scale: Float, widthFraction: Float) {
    updateConfig {
      copy(
        nowBarScale = scale.coerceIn(0.72f, 1.40f),
        nowBarWidthFraction = widthFraction.coerceIn(0.58f, 1.00f),
      )
    }
  }

  fun toggleNowBarExpanded(expanded: Boolean? = null) {
    _uiState.update { state ->
      state.copy(isNowBarExpanded = expanded ?: !state.isNowBarExpanded)
    }
  }

  fun continueOrPauseNowBar() {
    val current = _uiState.value.nowBarPlaybackStatus
    if (current == NowBarPlaybackStatus.PLAYING) {
      _uiState.update {
        it.copy(
          nowBarPlaybackStatus = NowBarPlaybackStatus.PAUSED,
          isMediaPlaying = false,
        )
      }
      dispatchSystemMediaKey(KeyEvent.KEYCODE_MEDIA_PAUSE)
    } else {
      _uiState.update {
        it.copy(
          nowBarPlaybackStatus = NowBarPlaybackStatus.PLAYING,
          isMediaPlaying = true,
        )
      }
      dispatchSystemMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY)
    }
  }

  fun stopNowBar() {
    _uiState.update {
      it.copy(
        nowBarPlaybackStatus = NowBarPlaybackStatus.STOPPED,
        nowBarElapsedSec = 0,
        isMediaPlaying = false,
      )
    }
    dispatchSystemMediaKey(KeyEvent.KEYCODE_MEDIA_STOP)
  }

  fun nextNowBarTrack() {
    _uiState.update { state ->
      state.copy(
        nowBarTrackIndex = (state.nowBarTrackIndex + 1) % LockCraftCatalog.nowBarTracks.size,
        nowBarElapsedSec = 0,
        nowBarPlaybackStatus = NowBarPlaybackStatus.PLAYING,
        isMediaPlaying = true,
      )
    }
    dispatchSystemMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
  }

  fun prevNowBarTrack() {
    _uiState.update { state ->
      val size = LockCraftCatalog.nowBarTracks.size
      state.copy(
        nowBarTrackIndex = (state.nowBarTrackIndex - 1 + size) % size,
        nowBarElapsedSec = 0,
        nowBarPlaybackStatus = NowBarPlaybackStatus.PLAYING,
        isMediaPlaying = true,
      )
    }
    dispatchSystemMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
  }

  fun seekNowBarProgress(fraction: Float) {
    _uiState.update { state ->
      val dur = state.currentNowBarTrack.durationSec.coerceAtLeast(1)
      state.copy(nowBarElapsedSec = (fraction.coerceIn(0f, 1f) * dur).toInt())
    }
  }

  private fun dispatchSystemMediaKey(keyCode: Int) {
    runCatching {
      val am = getApplication<Application>().getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      am?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
      am?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }
  }

  private fun readSystemStreamVolumeFraction(
    app: Application,
    streamType: Int,
    fallback: Float,
  ): Float =
    runCatching {
      val am = app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      val max = am?.getStreamMaxVolume(streamType)?.coerceAtLeast(1) ?: return@runCatching fallback
      val cur = am.getStreamVolume(streamType)
      (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }.getOrDefault(fallback)

  private fun readSystemRingerMode(app: Application): VolumeRingerMode =
    runCatching {
      val am = app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
      when (am?.ringerMode) {
        AudioManager.RINGER_MODE_VIBRATE -> VolumeRingerMode.VIBRATE
        AudioManager.RINGER_MODE_SILENT -> VolumeRingerMode.SILENT
        else -> VolumeRingerMode.SOUND
      }
    }.getOrDefault(VolumeRingerMode.SOUND)

  fun selectIconPackStyle(style: IconPackStyle) {
    updateConfig { copy(iconPackStyle = style) }
  }

  fun selectIconShape(shape: LockIconShape) {
    updateConfig { copy(iconShape = shape) }
  }

  fun updateIconScale(scale: Float) {
    updateConfig { copy(iconScale = scale.coerceIn(0.75f, 1.35f)) }
  }

  fun toggleVolumePanel(show: Boolean) {
    updateConfig { copy(showVolumePanel = show) }
    if (!show) {
      _uiState.update { it.copy(isVolumePanelExpanded = false) }
    }
  }

  fun selectVolumePanelStyle(style: VolumePanelStyle) {
    updateConfig { copy(volumePanelStyle = style) }
  }

  fun selectVolumePanelShape(shape: VolumePanelShape) {
    updateConfig { copy(volumePanelShape = shape) }
  }

  fun selectVolumePanelEffect(effect: VolumePanelEffect) {
    updateConfig { copy(volumePanelEffect = effect) }
  }

  fun selectVolumeTrackStyle(trackStyle: VolumeTrackStyle) {
    updateConfig { copy(volumeTrackStyle = trackStyle) }
  }

  fun selectVolumePanelOrientation(orientation: VolumePanelOrientation) {
    updateConfig { copy(volumePanelOrientation = orientation) }
  }

  fun updateVolumePanelScale(scale: Float) {
    updateConfig { copy(volumePanelScale = scale.coerceIn(0.72f, 1.40f)) }
  }

  fun updateVolumePanelLength(lengthScale: Float) {
    updateConfig { copy(volumePanelLengthScale = lengthScale.coerceIn(0.72f, 1.45f)) }
  }

  fun updateVolumeTrackThickness(thickness: Float) {
    updateConfig { copy(volumeTrackThickness = thickness.coerceIn(0.65f, 1.45f)) }
  }

  fun updateVolumePanelOpacity(opacity: Float) {
    updateConfig { copy(volumePanelOpacity = opacity.coerceIn(0.25f, 1.0f)) }
  }

  fun updateVolumeBorderWidth(widthDp: Float) {
    updateConfig { copy(volumeBorderWidthDp = widthDp.coerceIn(0f, 3.5f)) }
  }

  fun updateVolumePanelRotation(deg: Float) {
    updateConfig { copy(volumePanelRotationDeg = deg.coerceIn(-30f, 30f)) }
  }

  fun updateVolumePanelPosX(posX: Float) {
    updateConfig { copy(volumePanelPosX = posX.coerceIn(0.08f, 0.92f)) }
  }

  fun updateVolumePanelPosY(posY: Float) {
    updateConfig { copy(volumePanelPosY = posY.coerceIn(0.14f, 0.82f)) }
  }

  fun moveVolumePanelBy(deltaXFraction: Float, deltaYFraction: Float) {
    if (_uiState.value.config.volumePanelLockedPos) return
    updateConfig {
      copy(
        volumePanelPosX = (volumePanelPosX + deltaXFraction).coerceIn(0.08f, 0.92f),
        volumePanelPosY = (volumePanelPosY + deltaYFraction).coerceIn(0.14f, 0.82f),
      )
    }
  }

  fun snapVolumePanelToDock(posX: Float, posY: Float) {
    updateConfig {
      copy(
        volumePanelPosX = posX.coerceIn(0.08f, 0.92f),
        volumePanelPosY = posY.coerceIn(0.14f, 0.82f),
      )
    }
  }

  fun resetVolumePanelPosition() {
    updateConfig {
      copy(
        volumePanelPosX = 0.88f,
        volumePanelPosY = 0.44f,
        volumePanelScale = 1.0f,
        volumePanelLengthScale = 1.0f,
        volumeTrackThickness = 1.0f,
        volumePanelOpacity = 0.86f,
        volumeBorderWidthDp = 1.2f,
        volumePanelRotationDeg = 0f,
        volumePanelLockedPos = false,
      )
    }
  }

  fun selectVolumeAccentColor(colorHex: Long) {
    updateConfig { copy(volumeAccentColorHex = colorHex) }
  }

  fun selectVolumeSecondaryColor(colorHex: Long) {
    updateConfig { copy(volumeSecondaryColorHex = colorHex) }
  }

  fun toggleVolumeShowPercentage(show: Boolean) {
    updateConfig { copy(volumeShowPercentage = show) }
  }

  fun toggleVolumeShowMuteButton(show: Boolean) {
    updateConfig { copy(volumeShowMuteButton = show) }
  }

  fun toggleVolumeShowDragHandle(show: Boolean) {
    updateConfig { copy(volumeShowDragHandle = show) }
  }

  fun toggleVolumeShowExpandBtn(show: Boolean) {
    updateConfig { copy(volumeShowExpandBtn = show) }
  }

  fun toggleVolumePanelLockedPos(locked: Boolean) {
    updateConfig { copy(volumePanelLockedPos = locked) }
  }

  fun toggleVolumePanelExpanded(expanded: Boolean? = null) {
    _uiState.update { state ->
      state.copy(isVolumePanelExpanded = expanded ?: !state.isVolumePanelExpanded)
    }
  }

  fun applyVolumePanelPreset(preset: VolumePanelPreset) {
    updateConfig {
      val nextPosX =
        if (preset.orientation == VolumePanelOrientation.HORIZONTAL) 0.50f
        else if (volumePanelPosX in 0.35f..0.65f) 0.88f else volumePanelPosX
      val nextPosY =
        if (preset.orientation == VolumePanelOrientation.HORIZONTAL) 0.22f
        else 0.44f
      copy(
        showVolumePanel = true,
        volumePanelStyle = preset.style,
        volumePanelShape = preset.shape,
        volumePanelEffect = preset.effect,
        volumeTrackStyle = preset.trackStyle,
        volumePanelOrientation = preset.orientation,
        volumeAccentColorHex = preset.primaryColorHex,
        volumeSecondaryColorHex = preset.secondaryColorHex,
        volumePanelOpacity = preset.opacity,
        volumeBorderWidthDp = preset.borderWidthDp,
        volumePanelPosX = nextPosX,
        volumePanelPosY = nextPosY,
      )
    }
    _uiState.update { it.copy(statusMessage = "Applied ${preset.label} volume style") }
  }

  fun randomizeVolumePanel() {
    val styles = VolumePanelStyle.entries
    val shapes = VolumePanelShape.entries
    val effects = VolumePanelEffect.entries
    val tracks = VolumeTrackStyle.entries
    val swatches = LockCraftCatalog.wakeLightSwatches
    updateConfig {
      copy(
        showVolumePanel = true,
        volumePanelStyle = styles.random(),
        volumePanelShape = shapes.random(),
        volumePanelEffect = effects.random(),
        volumeTrackStyle = tracks.random(),
        volumeAccentColorHex = swatches.random().colorHex,
        volumeSecondaryColorHex = swatches.random().colorHex,
      )
    }
  }

  fun updateVolumeLevel(level: Float) {
    val clamped = level.coerceIn(0f, 1f)
    _uiState.update {
      it.copy(
        volumeLevel = clamped,
        isVolumeMuted = clamped <= 0.01f,
      )
    }
    applySystemStreamVolume(AudioManager.STREAM_MUSIC, clamped)
  }

  fun updateRingVolume(level: Float) {
    val clamped = level.coerceIn(0f, 1f)
    _uiState.update { it.copy(ringVolumeLevel = clamped) }
    applySystemStreamVolume(AudioManager.STREAM_RING, clamped)
  }

  fun updateNotifVolume(level: Float) {
    val clamped = level.coerceIn(0f, 1f)
    _uiState.update { it.copy(notifVolumeLevel = clamped) }
    applySystemStreamVolume(AudioManager.STREAM_NOTIFICATION, clamped)
  }

  fun updateAlarmVolume(level: Float) {
    val clamped = level.coerceIn(0f, 1f)
    _uiState.update { it.copy(alarmVolumeLevel = clamped) }
    applySystemStreamVolume(AudioManager.STREAM_ALARM, clamped)
  }

  fun selectVolumeRingerMode(mode: VolumeRingerMode) {
    _uiState.update { it.copy(volumeRingerMode = mode) }
    runCatching {
      val am = getApplication<Application>().getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
      am.ringerMode = when (mode) {
        VolumeRingerMode.SOUND -> AudioManager.RINGER_MODE_NORMAL
        VolumeRingerMode.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
        VolumeRingerMode.SILENT -> AudioManager.RINGER_MODE_SILENT
      }
    }
  }

  fun toggleVolumeMute() {
    val state = _uiState.value
    val nextMuted = !state.isVolumeMuted
    val targetLevel = if (nextMuted) 0f else if (state.volumeLevel < 0.05f) 0.65f else state.volumeLevel
    _uiState.update {
      it.copy(
        isVolumeMuted = nextMuted,
        volumeLevel = if (nextMuted) it.volumeLevel else targetLevel,
      )
    }
    applySystemStreamVolume(AudioManager.STREAM_MUSIC, if (nextMuted) 0f else targetLevel)
  }

  private fun applySystemStreamVolume(streamType: Int, fraction: Float) {
    runCatching {
      val am = getApplication<Application>().getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
      val max = am.getStreamMaxVolume(streamType).coerceAtLeast(1)
      val target = (fraction.coerceIn(0f, 1f) * max).toInt()
      am.setStreamVolume(streamType, target, 0)
    }
  }

  fun toggleSampleNotifs(show: Boolean) {
    updateConfig { copy(showSampleNotifs = show) }
  }

  fun toggleQuotePill(show: Boolean) {
    updateConfig { copy(showQuotePill = show) }
  }

  fun updateQuoteText(text: String) {
    updateConfig { copy(quoteText = text.take(64)) }
  }

  fun selectTextItem(id: String?) {
    _uiState.update { state ->
      val validId = id?.takeIf { sel -> state.config.customTexts.any { it.id == sel } }
      state.copy(selectedTextId = validId)
    }
  }

  fun addCustomText(rawText: String) {
    val trimmed = rawText.trim().take(120)
    if (trimmed.isEmpty()) return
    val currentConfig = _uiState.value.config
    val staggeredY = listOf(0.58f, 0.68f, 0.48f, 0.77f)[currentConfig.customTexts.size % 4]
    val newItem = LockScreenTextItem(
      id = UUID.randomUUID().toString(),
      text = trimmed,
      font = currentConfig.clockFont,
      colorHex = currentConfig.clockColorHex,
      style = LockTextStyle.FROSTED_PILL,
      sizeSp = 17f,
      posX = 0.5f,
      posY = staggeredY,
      rotationDeg = 0f,
    )
    updateConfig { copy(customTexts = customTexts + newItem) }
    _uiState.update {
      it.copy(
        selectedTextId = newItem.id,
        statusMessage = "Text added to lock screen",
      )
    }
  }

  fun updateCustomTextContent(id: String, text: String) {
    updateTextItem(id) { it.copy(text = text.take(120)) }
  }

  fun updateCustomTextFont(id: String, font: ClockFont) {
    updateTextItem(id) { it.copy(font = font) }
  }

  fun updateCustomTextColor(id: String, colorHex: Long) {
    updateTextItem(id) { it.copy(colorHex = colorHex) }
  }

  fun updateCustomTextStyle(id: String, style: LockTextStyle) {
    updateTextItem(id) { it.copy(style = style) }
  }

  fun updateCustomTextSize(id: String, sizeSp: Float) {
    updateTextItem(id) { it.copy(sizeSp = sizeSp.coerceIn(11f, 44f)) }
  }

  fun updateCustomTextPosX(id: String, posX: Float) {
    updateTextItem(id) { it.copy(posX = posX.coerceIn(0.08f, 0.92f)) }
  }

  fun updateCustomTextPosY(id: String, posY: Float) {
    updateTextItem(id) { it.copy(posY = posY.coerceIn(0.10f, 0.88f)) }
  }

  fun updateCustomTextRotation(id: String, degrees: Float) {
    updateTextItem(id) { it.copy(rotationDeg = degrees.coerceIn(-45f, 45f)) }
  }

  fun resetCustomTextTransform(id: String) {
    updateTextItem(id) {
      it.copy(
        posX = 0.5f,
        posY = 0.64f,
        sizeSp = 17f,
        rotationDeg = 0f,
      )
    }
  }

  fun transformCustomTextByGesture(
    id: String,
    deltaXFraction: Float,
    deltaYFraction: Float,
    zoomChange: Float,
    rotationChange: Float,
  ) {
    if (_uiState.value.selectedTextId != id) {
      _uiState.update { it.copy(selectedTextId = id) }
    }
    updateTextItem(id) { item ->
      item.copy(
        posX = (item.posX + deltaXFraction).coerceIn(0.08f, 0.92f),
        posY = (item.posY + deltaYFraction).coerceIn(0.10f, 0.88f),
        sizeSp = (item.sizeSp * zoomChange).coerceIn(11f, 44f),
        rotationDeg = (item.rotationDeg + rotationChange).coerceIn(-45f, 45f),
      )
    }
  }

  fun deleteCustomText(id: String) {
    val updatedList = _uiState.value.config.customTexts.filterNot { it.id == id }
    updateConfig { copy(customTexts = updatedList) }
    _uiState.update { state ->
      val nextSelected =
        if (state.selectedTextId == id) updatedList.firstOrNull()?.id
        else state.selectedTextId
      state.copy(
        selectedTextId = nextSelected,
        statusMessage = "Text removed",
      )
    }
  }

  private fun updateTextItem(
    id: String,
    transform: (LockScreenTextItem) -> LockScreenTextItem,
  ) {
    updateConfig {
      copy(
        customTexts = customTexts.map { item ->
          if (item.id == id) transform(item) else item
        },
      )
    }
  }

  fun selectLeftShortcut(action: ShortcutAction) {
    updateConfig { copy(leftShortcut = action) }
  }

  fun selectRightShortcut(action: ShortcutAction) {
    updateConfig { copy(rightShortcut = action) }
  }

  fun applyPreset(preset: LockScreenPreset) {
    updateConfig { preset.config }
    _uiState.update { it.copy(statusMessage = "Loaded \"${preset.name}\"") }
  }

  fun saveCurrentAsPreset(name: String) {
    val trimmed = name.trim().ifBlank { "Custom Look" }
    val currentConfig = _uiState.value.config
    val preset = LockScreenPreset(
      id = UUID.randomUUID().toString(),
      name = trimmed,
      subtitle = "${currentConfig.clockLayout.label} • ${currentConfig.clockFont.label}",
      config = currentConfig,
      isBuiltIn = false,
    )
    viewModelScope.launch {
      repository.saveCustomPreset(preset)
      _uiState.update {
        it.copy(
          showSavePresetDialog = false,
          statusMessage = "Saved theme \"$trimmed\"",
        )
      }
    }
  }

  fun deleteCustomPreset(presetId: String) {
    viewModelScope.launch {
      repository.deleteCustomPreset(presetId)
      _uiState.update { it.copy(statusMessage = "Theme removed") }
    }
  }

  fun applyWallpaperToDevice(mode: ApplyTargetMode) {
    val currentConfig = _uiState.value.config
    _uiState.update {
      it.copy(
        showApplySheet = false,
        isApplyingWallpaper = true,
      )
    }
    viewModelScope.launch {
      val result = LockScreenWallpaperApplier.applyToSystem(
        context = getApplication(),
        config = currentConfig,
        mode = mode,
      )
      _uiState.update { state ->
        state.copy(
          isApplyingWallpaper = false,
          statusMessage =
            if (result.isSuccess) {
              when (mode) {
                ApplyTargetMode.LOCK_DESIGNED ->
                  "Lock screen wallpaper & custom clock applied!"
                ApplyTargetMode.LOCK_CLEAN_BACKDROP ->
                  "Clean backdrop applied to your lock screen!"
                ApplyTargetMode.BOTH_CLEAN_BACKDROP ->
                  "Backdrop applied to Home & Lock screens!"
              }
            } else {
              "Could not set wallpaper: ${result.exceptionOrNull()?.localizedMessage ?: "Unknown error"}"
            },
        )
      }
    }
  }

  fun openLiveWallpaperChooser() {
    _uiState.update { it.copy(showApplySheet = false) }
    val opened = LockScreenWallpaperApplier.openLiveWallpaperChooser(getApplication())
    if (!opened) {
      _uiState.update {
        it.copy(statusMessage = "Live wallpaper picker is unavailable on this device.")
      }
    }
  }

  fun openSystemLockSettings() {
    val opened = LockScreenWallpaperApplier.openSystemLockSettings(getApplication())
    if (!opened) {
      _uiState.update { it.copy(statusMessage = "Open Android Settings > Display or Security to adjust system lock screen.") }
    }
  }

  // Custom Home & Lock Screen Widget controls
  fun toggleLockCustomWidget(show: Boolean) {
    updateConfig { copy(showLockCustomWidget = show) }
  }

  fun applyCustomWidgetPreset(preset: CustomWidgetPreset) {
    updateConfig {
      copy(
        showLockCustomWidget = true,
        widgetKind = preset.kind,
        widgetStyle = preset.style,
        widgetShape = preset.shape,
        widgetFont = preset.font,
        widgetPrimaryColorHex = preset.primaryColorHex,
        widgetSecondaryColorHex = preset.secondaryColorHex,
        widgetTextColorHex = preset.textColorHex,
        widgetOpacity = preset.opacity,
        widgetBorderWidthDp = preset.borderWidthDp,
        widgetCornerRadiusDp = preset.cornerRadiusDp,
      )
    }
    _uiState.update { it.copy(statusMessage = "Widget preset: ${preset.label}") }
  }

  fun randomizeCustomWidget() {
    val cur = _uiState.value.config
    val kinds = WidgetKind.entries.filter { it != cur.widgetKind }.ifEmpty { WidgetKind.entries }
    val styles = WidgetSurfaceStyle.entries.filter { it != cur.widgetStyle }.ifEmpty { WidgetSurfaceStyle.entries }
    val shapes = WidgetShape.entries.filter { it != cur.widgetShape }.ifEmpty { WidgetShape.entries }
    val fonts = ClockFont.entries.filter { it != cur.widgetFont }.ifEmpty { ClockFont.entries }
    val swatches = LockCraftCatalog.clockColorSwatches
    val nextPrimary = swatches.random().colorHex
    val nextSecondary = swatches.filter { it.colorHex != nextPrimary }.randomOrNull()?.colorHex ?: nextPrimary
    val nextStyle = styles.random()
    val nextText = if (nextStyle == WidgetSurfaceStyle.SOFT_PASTEL) 0xFF16202AL else 0xFFF4F6FBL

    updateConfig {
      copy(
        showLockCustomWidget = true,
        widgetKind = kinds.random(),
        widgetStyle = nextStyle,
        widgetShape = shapes.random(),
        widgetFont = fonts.random(),
        widgetPrimaryColorHex = nextPrimary,
        widgetSecondaryColorHex = nextSecondary,
        widgetTextColorHex = nextText,
      )
    }
    _uiState.update { it.copy(statusMessage = "Remixed widget style") }
  }

  fun selectWidgetKind(kind: WidgetKind) {
    updateConfig { copy(widgetKind = kind) }
  }

  fun selectWidgetStyle(style: WidgetSurfaceStyle) {
    updateConfig { copy(widgetStyle = style) }
  }

  fun selectWidgetShape(shape: WidgetShape) {
    updateConfig { copy(widgetShape = shape) }
  }

  fun selectWidgetFont(font: ClockFont) {
    updateConfig { copy(widgetFont = font) }
  }

  fun selectWidgetPrimaryColor(colorHex: Long) {
    updateConfig { copy(widgetPrimaryColorHex = colorHex) }
  }

  fun selectWidgetSecondaryColor(colorHex: Long) {
    updateConfig { copy(widgetSecondaryColorHex = colorHex) }
  }

  fun selectWidgetTextColor(colorHex: Long) {
    updateConfig { copy(widgetTextColorHex = colorHex) }
  }

  fun updateWidgetOpacity(opacity: Float) {
    updateConfig { copy(widgetOpacity = opacity.coerceIn(0.25f, 1.0f)) }
  }

  fun updateWidgetBorderWidth(borderWidthDp: Float) {
    updateConfig { copy(widgetBorderWidthDp = borderWidthDp.coerceIn(0f, 3.5f)) }
  }

  fun updateWidgetCornerRadius(cornerRadiusDp: Float) {
    updateConfig { copy(widgetCornerRadiusDp = cornerRadiusDp.coerceIn(4f, 36f)) }
  }

  fun updateWidgetScale(scale: Float) {
    updateConfig { copy(widgetScale = scale.coerceIn(0.75f, 1.35f)) }
  }

  fun updateWidgetWidthFraction(fraction: Float) {
    updateConfig { copy(widgetWidthFraction = fraction.coerceIn(0.45f, 0.94f)) }
  }

  fun updateWidgetPosX(posX: Float) {
    updateConfig { copy(widgetPosX = posX.coerceIn(0.12f, 0.88f)) }
  }

  fun updateWidgetPosY(posY: Float) {
    updateConfig { copy(widgetPosY = posY.coerceIn(0.12f, 0.85f)) }
  }

  fun moveCustomWidgetBy(deltaXFrac: Float, deltaYFrac: Float) {
    updateConfig {
      copy(
        widgetPosX = (widgetPosX + deltaXFrac).coerceIn(0.12f, 0.88f),
        widgetPosY = (widgetPosY + deltaYFrac).coerceIn(0.12f, 0.85f),
      )
    }
  }

  fun toggleWidgetShowTitle(show: Boolean) {
    updateConfig { copy(widgetShowTitle = show) }
  }

  fun toggleWidgetShowSubtitle(show: Boolean) {
    updateConfig { copy(widgetShowSubtitle = show) }
  }

  fun toggleWidgetShowIcon(show: Boolean) {
    updateConfig { copy(widgetShowIcon = show) }
  }

  fun toggleWidgetShowProgressBar(show: Boolean) {
    updateConfig { copy(widgetShowProgressBar = show) }
  }

  fun updateWidgetCustomTitle(title: String) {
    updateConfig { copy(widgetCustomTitle = title.take(32)) }
  }

  fun updateWidgetCustomSubtitle(subtitle: String) {
    updateConfig { copy(widgetCustomSubtitle = subtitle.take(54)) }
  }

  fun updateWidgetFocusMinutes(minutes: Int) {
    updateConfig { copy(widgetFocusMinutes = minutes.coerceIn(5, 90)) }
  }

  fun toggleWidget24Hour(is24h: Boolean) {
    updateConfig { copy(widgetIs24Hour = is24h) }
  }

  fun resetCustomWidgetTransform() {
    updateConfig {
      copy(
        widgetScale = 1.0f,
        widgetWidthFraction = 0.84f,
        widgetPosX = 0.50f,
        widgetPosY = 0.54f,
      )
    }
  }

  fun pinWidgetToHomeScreen() {
    val ctx = getApplication<Application>()
    viewModelScope.launch {
      repository.saveActiveConfig(_uiState.value.config)
      val requested = LockCraftAppWidgetProvider.requestPinToHomeScreen(ctx)
      _uiState.update {
        it.copy(
          statusMessage = if (requested) {
            "Confirm adding LockCraft Custom Widget to your Home Screen"
          } else {
            "Long-press Home Screen > Widgets > LockCraft to add it"
          },
        )
      }
    }
  }

  fun syncHomeScreenWidgets() {
    val ctx = getApplication<Application>()
    viewModelScope.launch {
      repository.saveActiveConfig(_uiState.value.config)
      LockCraftAppWidgetProvider.requestUpdateAll(ctx)
      EdgePanelAppWidgetProvider.requestUpdateAll(ctx)
      _uiState.update {
        it.copy(statusMessage = "Home & Lock Screen widgets synced!")
      }
    }
  }

  // Edge Panel & Offline Smart Select Controls
  fun setEdgeDrawerOpen(open: Boolean) {
    _uiState.update { it.copy(isEdgeDrawerOpen = open) }
  }

  fun launchSmartSelectWithBitmap(bitmap: Bitmap, ocrOnly: Boolean) {
    smartSelectJob?.cancel()
    _uiState.update {
      it.copy(
        isEdgeDrawerOpen = false,
        smartSelectBitmap = bitmap,
        smartSelectOcrMode = ocrOnly,
        smartSelectState = SmartSelectState.Idle,
      )
    }
  }

  fun launchSmartSelectFromUri(uri: Uri, ocrOnly: Boolean) {
    viewModelScope.launch {
      val decoded = withContext(Dispatchers.IO) {
        decodeUriToBitmap(getApplication(), uri)
      }
      if (decoded != null) {
        launchSmartSelectWithBitmap(decoded, ocrOnly)
      } else {
        _uiState.update {
          it.copy(statusMessage = "Could not load selected image for Smart Select.")
        }
      }
    }
  }

  fun extractTextFromRegion(cropped: Bitmap) {
    smartSelectJob?.cancel()
    smartSelectJob = viewModelScope.launch {
      _uiState.update { it.copy(smartSelectState = SmartSelectState.Analyzing) }
      try {
        val analysis = smartSelectEngine.analyzeSelectedRegion(cropped)
        _uiState.update { state ->
          state.copy(
            smartSelectState = SmartSelectState.Success(analysis),
            lastExtractedText = analysis.extractedText.ifBlank { state.lastExtractedText },
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        val message = e.localizedMessage?.takeIf { it.isNotBlank() }
          ?: "Could not scan text from selection."
        _uiState.update {
          it.copy(smartSelectState = SmartSelectState.Error(message))
        }
      }
    }
  }

  fun saveSmartSelectScreenshot(cropped: Bitmap, circular: Boolean, rounded: Boolean) {
    val ctx = getApplication<Application>()
    viewModelScope.launch {
      val result = SmartSelectMediaHelper.saveScreenshotToGallery(
        context = ctx,
        bitmap = cropped,
        circular = circular,
        rounded = rounded,
      )
      _uiState.update {
        it.copy(
          statusMessage = result.getOrElse { err ->
            "Save failed: ${err.localizedMessage ?: "Unknown error"}"
          },
        )
      }
    }
  }

  fun shareSmartSelectScreenshot(cropped: Bitmap, circular: Boolean, rounded: Boolean) {
    val ctx = getApplication<Application>()
    viewModelScope.launch {
      val result = SmartSelectMediaHelper.shareScreenshot(
        context = ctx,
        bitmap = cropped,
        circular = circular,
        rounded = rounded,
      )
      if (result.isFailure) {
        _uiState.update {
          it.copy(
            statusMessage = "Share failed: ${result.exceptionOrNull()?.localizedMessage ?: "Unavailable"}",
          )
        }
      }
    }
  }

  fun shareExtractedText(text: String) {
    SmartSelectMediaHelper.shareExtractedText(getApplication(), text)
  }

  fun useSmartSelectAsWallpaper(cropped: Bitmap) {
    viewModelScope.launch {
      val savedPath = repository.saveCapturedBitmapAsWallpaper(cropped)
      if (savedPath != null) {
        updateConfig {
          copy(
            wallpaperKind = WallpaperKind.CUSTOM_PHOTO,
            customPhotoUri = savedPath,
          )
        }
        dismissSmartSelect()
        selectTab(StudioTab.BACKDROP)
        _uiState.update {
          it.copy(statusMessage = "Cropped screenshot set as Lock Screen Wallpaper!")
        }
      } else {
        _uiState.update {
          it.copy(statusMessage = "Could not save cropped wallpaper.")
        }
      }
    }
  }

  fun pinSmartSelectClip(cropped: Bitmap, circular: Boolean, rounded: Boolean) {
    val masked = SmartSelectMediaHelper.applyShapeMaskIfNeeded(
      source = cropped,
      circular = circular,
      rounded = rounded,
    )
    _uiState.update {
      it.copy(
        pinnedClipBitmap = masked,
        smartSelectBitmap = null,
        smartSelectState = SmartSelectState.Idle,
        statusMessage = "Selection pinned! Drag anywhere on screen.",
      )
    }
  }

  fun dismissPinnedClip() {
    _uiState.update { it.copy(pinnedClipBitmap = null) }
  }

  fun applyPickedColorToClock(colorHex: Long) {
    updateConfig { copy(clockColorHex = colorHex) }
    _uiState.update { it.copy(statusMessage = "Applied picked color to Clock!") }
  }

  fun applyPickedColorToEdge(colorHex: Long) {
    updateConfig { copy(edgePrimaryColorHex = colorHex) }
    _uiState.update { it.copy(statusMessage = "Applied picked color to Edge Panel!") }
  }

  fun resetSmartSelectResult() {
    smartSelectJob?.cancel()
    _uiState.update { it.copy(smartSelectState = SmartSelectState.Idle) }
  }

  fun dismissSmartSelect() {
    smartSelectJob?.cancel()
    _uiState.update {
      it.copy(
        smartSelectBitmap = null,
        smartSelectState = SmartSelectState.Idle,
      )
    }
  }

  fun toggleEdgePanelEnabled(enabled: Boolean) {
    updateConfig { copy(edgePanelEnabled = enabled) }
    if (!enabled) {
      setEdgeDrawerOpen(false)
    }
  }

  fun applyEdgePanelPreset(preset: EdgePanelPreset) {
    updateConfig {
      copy(
        edgePanelEnabled = true,
        edgeSide = preset.side,
        edgePanelStyle = preset.style,
        edgeHandleShape = preset.handleShape,
        edgeSmartSelectShape = preset.smartSelectShape,
        edgePrimaryColorHex = preset.primaryColorHex,
        edgeSecondaryColorHex = preset.secondaryColorHex,
        edgePanelOpacity = preset.panelOpacity,
        edgePanelCornerRadiusDp = preset.cornerRadiusDp,
      )
    }
    _uiState.update { it.copy(statusMessage = "Edge preset: ${preset.label}") }
  }

  fun randomizeEdgePanel() {
    val cur = _uiState.value.config
    val styles = EdgePanelStyle.entries.filter { it != cur.edgePanelStyle }.ifEmpty { EdgePanelStyle.entries }
    val handles = EdgeHandleShape.entries.filter { it != cur.edgeHandleShape }.ifEmpty { EdgeHandleShape.entries }
    val reticles = SmartSelectShape.entries.filter { it != cur.edgeSmartSelectShape }.ifEmpty { SmartSelectShape.entries }
    val swatches = LockCraftCatalog.clockColorSwatches
    val primary = swatches.random().colorHex
    val secondary = swatches.filter { it.colorHex != primary }.randomOrNull()?.colorHex ?: primary
    updateConfig {
      copy(
        edgePanelEnabled = true,
        edgePanelStyle = styles.random(),
        edgeHandleShape = handles.random(),
        edgeSmartSelectShape = reticles.random(),
        edgePrimaryColorHex = primary,
        edgeSecondaryColorHex = secondary,
      )
    }
    _uiState.update { it.copy(statusMessage = "Remixed Edge Panel look") }
  }

  fun selectEdgeSide(side: EdgeSide) {
    updateConfig { copy(edgeSide = side) }
  }

  fun selectEdgePanelStyle(style: EdgePanelStyle) {
    updateConfig { copy(edgePanelStyle = style) }
  }

  fun selectEdgeHandleShape(shape: EdgeHandleShape) {
    updateConfig { copy(edgeHandleShape = shape) }
  }

  fun selectEdgeTriggerMode(mode: EdgeTriggerMode) {
    updateConfig { copy(edgeTriggerMode = mode) }
  }

  fun selectSmartSelectShape(shape: SmartSelectShape) {
    updateConfig { copy(edgeSmartSelectShape = shape) }
  }

  fun updateEdgeHandlePosY(posY: Float) {
    updateConfig { copy(edgeHandlePosY = posY.coerceIn(0.05f, 0.95f)) }
  }

  fun updateEdgeHandleWidth(widthDp: Float) {
    updateConfig { copy(edgeHandleWidthDp = widthDp.coerceIn(4f, 18f)) }
  }

  fun updateEdgeHandleHeight(heightDp: Float) {
    updateConfig { copy(edgeHandleHeightDp = heightDp.coerceIn(48f, 150f)) }
  }

  fun updateEdgeHandleOpacity(opacity: Float) {
    updateConfig { copy(edgeHandleOpacity = opacity.coerceIn(0.25f, 1.0f)) }
  }

  fun updateEdgePanelWidth(widthDp: Float) {
    updateConfig { copy(edgePanelWidthDp = widthDp.coerceIn(108f, 210f)) }
  }

  fun updateEdgePanelCornerRadius(radiusDp: Float) {
    updateConfig { copy(edgePanelCornerRadiusDp = radiusDp.coerceIn(10f, 36f)) }
  }

  fun updateEdgePanelOpacity(opacity: Float) {
    updateConfig { copy(edgePanelOpacity = opacity.coerceIn(0.45f, 1.0f)) }
  }

  fun selectEdgePrimaryColor(colorHex: Long) {
    updateConfig { copy(edgePrimaryColorHex = colorHex) }
  }

  fun selectEdgeSecondaryColor(colorHex: Long) {
    updateConfig { copy(edgeSecondaryColorHex = colorHex) }
  }

  fun toggleEdgeShowLabels(show: Boolean) {
    updateConfig { copy(edgeShowLabels = show) }
  }

  fun toggleEdgeShowSmartSelect(show: Boolean) {
    updateConfig { copy(edgeShowSmartSelect = show) }
  }

  fun toggleEdgeShowOcrCopy(show: Boolean) {
    updateConfig { copy(edgeShowOcrCopy = show) }
  }

  fun toggleEdgeShowScreenshotPick(show: Boolean) {
    updateConfig { copy(edgeShowScreenshotPick = show) }
  }

  fun toggleEdgeShowQuickTools(show: Boolean) {
    updateConfig { copy(edgeShowQuickTools = show) }
  }

  fun resetEdgePanelGeometry() {
    updateConfig {
      copy(
        edgeHandlePosY = 0.48f,
        edgeHandleWidthDp = 9f,
        edgeHandleHeightDp = 96f,
        edgeHandleOpacity = 0.88f,
        edgePanelWidthDp = 148f,
        edgePanelCornerRadiusDp = 24f,
        edgePanelOpacity = 0.90f,
      )
    }
  }

  fun pinEdgePanelToHomeScreen() {
    val ctx = getApplication<Application>()
    viewModelScope.launch {
      repository.saveActiveConfig(_uiState.value.config)
      val requested = EdgePanelAppWidgetProvider.requestPinToHomeScreen(ctx)
      _uiState.update {
        it.copy(
          statusMessage = if (requested) {
            "Confirm adding LockCraft Edge Panel to your Home Screen"
          } else {
            "Long-press Home Screen > Widgets > Edge AI Panel to add it"
          },
        )
      }
    }
  }

  fun syncEdgePanelWidgets() {
    val ctx = getApplication<Application>()
    viewModelScope.launch {
      repository.saveActiveConfig(_uiState.value.config)
      EdgePanelAppWidgetProvider.requestUpdateAll(ctx)
      _uiState.update {
        it.copy(statusMessage = "Home Screen Edge Panel synced!")
      }
    }
  }

  private fun decodeUriToBitmap(context: Context, uri: Uri): Bitmap? {
    return runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
          decoder.isMutableRequired = false
          decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
      } else {
        context.contentResolver.openInputStream(uri)?.use { stream ->
          BitmapFactory.decodeStream(stream)
        }
      }
    }.getOrNull()
  }

  private fun updateConfig(transform: LockScreenConfig.() -> LockScreenConfig) {
    val updated = _uiState.value.config.transform()
    _uiState.update { it.copy(config = updated) }
    viewModelScope.launch {
      repository.saveActiveConfig(updated)
      LockCraftAppWidgetProvider.requestUpdateAll(getApplication())
      EdgePanelAppWidgetProvider.requestUpdateAll(getApplication())
    }
  }
}
